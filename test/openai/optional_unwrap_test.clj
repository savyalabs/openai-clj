(ns openai.optional-unwrap-test
  "Converters must hand back plain values, never java.util.Optional.
  Each test builds the SDK object, converts it, and asserts the plain result."
  (:require [clojure.test :refer [deftest is]]
            [clojure.walk :as walk]
            [openai.admin.projects :as projects]
            [openai.audio :as audio]
            [openai.conversations :as conversations]
            [openai.core :as core]
            [openai.fine-tuning :as fine-tuning]
            [openai.images :as images]
            [openai.impl :as impl]
            [openai.vector-stores :as vector-stores])
  (:import (java.lang.reflect InvocationHandler Method Proxy)))

(set! *warn-on-reflection* true)

(defn- obj [m ^String cls]
  (impl/sdk-input-object m (Class/forName cls)))

(defn- no-optionals? [x]
  (let [found (atom false)]
    (walk/postwalk (fn [v] (when (instance? java.util.Optional v) (reset! found true)) v) x)
    (not @found)))

(defn- stub
  "Proxy `iface`; each method name in `m` maps to a fn of the call args."
  [^Class iface m]
  (Proxy/newProxyInstance
   (.getClassLoader iface) (into-array Class [iface])
   (reify InvocationHandler
     (invoke [_ _ method args]
       (let [^Method method method]
         (if-let [f (get m (.getName method))]
           (f (vec args))
           (throw (UnsupportedOperationException. (.getName method)))))))))

(defn- chain
  "Build nested service stubs for `path` (method names) under `root`,
  with `leaf` handling the final method calls."
  [^Class root path leaf]
  (if (empty? path)
    (stub root leaf)
    (let [^Method m (.getMethod root (first path) (into-array Class []))]
      (stub root {(first path) (fn [_] (chain (.getReturnType m) (rest path) leaf))}))))

(defn- deleted-call [path ^String resp-cls resp-map f & args]
  (let [root (chain com.openai.services.blocking.admin.organization.ProjectService
                    path {"delete" (fn [_] (obj resp-map resp-cls))})]
    (with-redefs [projects/projects-service (fn [_] root)]
      (apply f nil args))))

(def ^:private pkg "com.openai.models.admin.organization.projects.")

(deftest project-delete-results-are-plain
  (is (= {:id "key_1" :deleted true}
         (deleted-call ["apiKeys"] (str pkg "apikeys.ApiKeyDeleteResponse")
                       {:id "key_1" :deleted true :object "organization.project.api_key.deleted"}
                       projects/api-key-delete "p" "key_1")))
  (is (= {:deleted true}
         (deleted-call ["groups"] (str pkg "groups.GroupDeleteResponse")
                       {:deleted true :object "project.group.deleted"}
                       projects/group-delete "p" "g")))
  (is (= {:deleted true}
         (deleted-call ["groups" "roles"] (str pkg "groups.roles.RoleDeleteResponse")
                       {:deleted true :object "role.deleted"}
                       projects/group-role-delete "p" "g" "r")))
  (is (= {:deleted true}
         (deleted-call ["users" "roles"] (str pkg "users.roles.RoleDeleteResponse")
                       {:deleted true :object "role.deleted"}
                       projects/user-role-delete "p" "u" "r")))
  (is (= {:deleted true}
         (deleted-call ["modelPermissions"] (str pkg "modelpermissions.ProjectModelPermissionsDeleted")
                       {:deleted true :object "project.model_permissions.deleted"}
                       projects/model-permission-delete "p")))
  (is (= {:id "role_1" :deleted true}
         (deleted-call ["roles"] (str pkg "roles.RoleDeleteResponse")
                       {:id "role_1" :deleted true :object "role.deleted"}
                       projects/role-delete "p" "role_1")))
  (is (= {:id "sa_1" :deleted true}
         (deleted-call ["serviceAccounts"] (str pkg "serviceaccounts.ServiceAccountDeleteResponse")
                       {:id "sa_1" :deleted true :object "organization.project.service_account.deleted"}
                       projects/service-account-delete "p" "sa_1")))
  (is (= {:id "alert_1" :deleted true}
         (deleted-call ["spendAlerts"] (str pkg "spendalerts.ProjectSpendAlertDeleted")
                       {:id "alert_1" :deleted true :object "project.spend_alert.deleted"}
                       projects/spend-alert-delete "p" "alert_1")))
  (is (= {:id "user_1" :deleted true}
         (deleted-call ["users"] (str pkg "users.UserDeleteResponse")
                       {:id "user_1" :deleted true :object "organization.project.user.deleted"}
                       projects/user-delete "p" "user_1"))))

(deftest project-certificate-converters-are-plain
  (doseq [[f cls] [[#'projects/certificate-list->map "CertificateListResponse"]
                        [#'projects/certificate-activate->map "CertificateActivateResponse"]
                        [#'projects/certificate-deactivate->map "CertificateDeactivateResponse"]]]
    (let [c (obj {:id "cert_1" :active true :created-at 5 :name "ca"
                  :certificate-details {:expires-at 20 :valid-at 10} :object "organization.project.certificate"}
                 (str pkg "certificates." cls))]
      (is (= {:id "cert_1" :active true :created-at 5 :name "ca"
              :certificate-details {:expires-at 20 :valid-at 10}}
             (f c))))))

(deftest project-small-converters-are-plain
  (is (= {:type :default}
         (#'projects/data-retention->map
          (obj {:type "default"} (str pkg "dataretention.ProjectDataRetention")))))
  (is (= {:created-at 7 :group-id "grp_1" :group-name "Eng" :group-type :scim :project-id "p"}
         (#'projects/project-group->map
          (obj {:created-at 7 :group-id "grp_1" :group-name "Eng" :group-type "scim" :project-id "p"
                :object "project.group"}
               (str pkg "groups.ProjectGroup")))))
  (is (= {:mode :allow :model-ids ["gpt-4.1"]}
         (#'projects/model-permission->map
          (obj {:mode "allow" :model-ids ["gpt-4.1"] :object "project.model_permissions"}
               (str pkg "modelpermissions.ProjectModelPermissions")))))
  (is (= {:id "u" :added-at 3 :role "owner" :email "a@b.test" :name "Ada"}
         (#'projects/user->map
          (obj {:id "u" :added-at 3 :role "owner" :email "a@b.test" :name "Ada"
                :object "organization.project.user"}
               (str pkg "users.ProjectUser"))))))

(deftest project-role-converters-are-plain
  (let [base {:id "role_1" :name "reader" :permissions ["a" "b"] :predefined-role false
              :resource_type "api.project" :resource-type "api.project"}
        expected {:id "role_1" :name "reader" :permissions ["a" "b"]
                  :predefined-role false :resource-type "api.project"}]
    (is (= expected (#'projects/role->map (obj base "com.openai.models.admin.organization.roles.Role"))))
    (is (= expected (#'projects/group-role-retrieve->map
                     (obj base (str pkg "groups.roles.RoleRetrieveResponse")))))
    (is (= expected (#'projects/group-role-list->map
                     (obj base (str pkg "groups.roles.RoleListResponse")))))
    (is (= expected (#'projects/user-role-retrieve->map
                     (obj base (str pkg "users.roles.RoleRetrieveResponse")))))
    (is (= {:group {:id "g" :created-at 1 :name "Eng" :scim-managed false} :role expected}
           (#'projects/group-role-create->map
            (obj {:group {:id "g" :created-at 1 :name "Eng" :scim-managed false :object "group"}
                  :role base :object "project.group.role"}
                 (str pkg "groups.roles.RoleCreateResponse")))))))

(deftest organization-user-converter-is-plain
  (is (= {:id "user_1" :added-at 9 :email "a@b.test" :name "Ada" :role "owner"}
         (#'projects/organization-user->map
          (obj {:id "user_1" :added-at 9 :email "a@b.test" :name "Ada" :role "owner"
                :object "organization.user"}
               "com.openai.models.admin.organization.users.OrganizationUser")))))

(deftest hosted-tool-permissions-are-plain
  (let [t {:enabled true}
        p (obj {:code-interpreter t :file-search {:enabled false} :image-generation t :mcp t :web-search t
                :object "project.hosted_tool_permissions"}
               (str pkg "hostedtoolpermissions.ProjectHostedToolPermissions"))]
    (is (= {:code-interpreter {:enabled true} :file-search {:enabled false}
            :image-generation {:enabled true} :mcp {:enabled true} :web-search {:enabled true}}
           (#'projects/hosted-tool-permission->map p)))))

(deftest audio-converters-are-plain
  (let [usage-cls "com.openai.models.audio.transcriptions.Transcription$Usage"
        duration (obj {:type "duration" :seconds 3.5} "com.openai.models.audio.transcriptions.Transcription$Usage$Duration")
        usage (.invoke (.getMethod (Class/forName usage-cls) "ofDuration"
                                   (into-array Class [(Class/forName "com.openai.models.audio.transcriptions.Transcription$Usage$Duration")]))
                       nil (object-array [duration]))]
    (is (= {:seconds 3.5} (#'audio/usage->map usage))))
  (let [ev-cls (Class/forName "com.openai.models.audio.transcriptions.TranscriptionStreamEvent")
        pkg-a "com.openai.models.audio.transcriptions."
        wrap (fn [^String factory ^String member m]
               (let [mc (Class/forName (str pkg-a member))]
                 (#'audio/transcription-event->map
                  (.invoke (.getMethod ev-cls factory (into-array Class [mc])) nil (object-array [(obj m (str pkg-a member))])))))]
    (is (= {:type :text-delta :delta "hi"}
           (wrap "ofTranscriptTextDelta" "TranscriptionTextDeltaEvent"
                 {:type "transcript.text.delta" :delta "hi"})))
    (is (= {:type :text-done :text "hello"}
           (wrap "ofTranscriptTextDone" "TranscriptionTextDoneEvent"
                 {:type "transcript.text.done" :text "hello"})))
    (is (= {:type :text-segment :id "seg_1" :start 0.5 :end 1.5 :speaker "A" :text "yo"}
           (wrap "ofTranscriptTextSegment" "TranscriptionTextSegmentEvent"
                 {:type "transcript.text.segment" :id "seg_1" :start 0.5 :end 1.5
                  :speaker "A" :text "yo"})))))

(deftest audio-verbose-transcription-usage-is-plain
  (let [pkg-a "com.openai.models.audio.transcriptions."
        verbose (obj {:text "hi" :language "en" :duration 2.0 :usage {:seconds 2.0 :type "duration"}}
                     (str pkg-a "TranscriptionVerbose"))
        resp-cls (Class/forName (str pkg-a "TranscriptionCreateResponse"))
        resp (.invoke (.getMethod resp-cls "ofVerbose" (into-array Class [(Class/forName (str pkg-a "TranscriptionVerbose"))]))
                      nil (object-array [verbose]))
        out (#'audio/transcription-response->map resp)]
    (is (= {:seconds 2.0} (:usage out)))
    (is (no-optionals? out))))

(def ^:private image-details {:image-tokens 3 :text-tokens 4})
(def ^:private image-usage
  {:input-tokens 7 :input-tokens-details image-details :output-tokens 9 :total-tokens 16})
(def ^:private image-expected-usage
  {:input-tokens 7 :input-tokens-details {:image-tokens 3 :text-tokens 4}
   :output-tokens 9 :total-tokens 16})

(deftest image-completed-events-are-plain
  (doseq [[member] [["ImageGenCompletedEvent"] ["ImageEditCompletedEvent"]]]
    (let [e (obj {:type (if (= member "ImageGenCompletedEvent")
                          "image_generation.completed" "image_edit.completed")
                  :b64-json "abc" :created-at 11 :background "opaque" :output-format "png"
                  :quality "high" :size "1024x1024" :usage image-usage}
                 (str "com.openai.models.images." member))
          out (#'images/completed-event->map e)]
      (is (= {:type :completed :b64-json "abc" :created-at 11 :background :opaque
              :output-format :png :quality :high :size :1024x1024 :usage image-expected-usage}
             out))
      (is (no-optionals? out)))))

(deftest image-partial-events-are-plain
  (doseq [[member t] [["ImageGenPartialImageEvent" "image_generation.partial_image"]
                      ["ImageEditPartialImageEvent" "image_edit.partial_image"]]]
    (let [e (obj {:type t :b64-json "abc" :created-at 11 :partial-image-index 2 :background "opaque"
                  :output-format "png" :quality "high" :size "1024x1024"}
                 (str "com.openai.models.images." member))
          out (#'images/partial-event->map e)]
      (is (= {:type :partial-image :index 2 :b64-json "abc" :created-at 11 :background :opaque
              :output-format :png :quality :high :size :1024x1024}
             out))
      (is (no-optionals? out)))))

(deftest vector-store-converters-are-plain
  (let [out (#'vector-stores/search-result->map
             (obj {:file-id "f" :filename "a.txt" :score 0.5 :attributes {:k "v"}
                   :content [{:type "text" :text "hello"}]}
                  "com.openai.models.vectorstores.VectorStoreSearchResponse"))]
    (is (= {:file-id "f" :filename "a.txt" :score 0.5 :content [{:type :text :text "hello"}]}
           (select-keys out [:file-id :filename :score :content])))
    (is (no-optionals? out)))
  (let [out (#'vector-stores/file-batch->map
             (obj {:id "b" :vector-store-id "vs" :created-at 4 :status "in_progress"
                   :object "vector_store.files_batch"
                   :file-counts {:cancelled 0 :completed 1 :failed 2 :in-progress 3 :total 6}}
                  "com.openai.models.vectorstores.filebatches.VectorStoreFileBatch"))]
    (is (= {:id "b" :vector-store-id "vs" :created-at 4 :status :in-progress
            :file-counts {:cancelled 0 :completed 1 :failed 2 :in-progress 3 :total 6}}
           out))))

(deftest conversation-create-items-is-plain
  (let [item (impl/sdk-input-object {:type "message" :id "msg_1" :role "user" :status "completed"
                                     :content [{:type "input_text" :text "hi"}]}
                                    com.openai.models.conversations.items.ConversationItem)
        listing (-> (com.openai.models.conversations.items.ConversationItemList/builder)
                    (.data [item]) (.firstId "msg_1") (.hasMore false) (.lastId "msg_1")
                    (.object_ (com.openai.core.JsonValue/from "list")) (.build))
        items (stub com.openai.services.blocking.conversations.ItemService {"create" (fn [_] listing)})
        convs (stub com.openai.services.blocking.ConversationService {"items" (fn [_] items)})
        client (stub com.openai.client.OpenAIClient {"conversations" (fn [_] convs)})
        out (conversations/create-items client "conv_1" {:items [{:role :user :content "hi"}]})]
    (is (= 1 (count out)))
    (is (= "msg_1" (get (first out) "id")))
    (is (no-optionals? out))))

(deftest count-input-tokens-is-plain
  (let [resp (-> (com.openai.models.responses.inputtokens.InputTokenCountResponse/builder)
                 (.inputTokens 42) (.object_ (com.openai.core.JsonValue/from "response.input_tokens"))
                 (.build))
        tokens (stub com.openai.services.blocking.responses.InputTokenService {"count" (fn [_] resp)})
        responses (stub com.openai.services.blocking.ResponseService {"inputTokens" (fn [_] tokens)})
        client (stub com.openai.client.OpenAIClient {"responses" (fn [_] responses)})]
    (is (= {:input-tokens 42} (core/count-input-tokens client {:model "gpt-4.1" :input "hi"})))))

(deftest structured-grader-token-usage-is-plain
  (let [md (obj {:token-usage {:prompt-tokens 5 :total-tokens 8 :cached-tokens 1 :completion-tokens 3}}
                "com.openai.models.finetuning.alpha.graders.GraderRunResponse$Metadata")]
    (is (= {:prompt-tokens 5 :total-tokens 8 :cached-tokens 1 :completion-tokens 3}
           (#'fine-tuning/token-usage->clj md))))
  (is (= 20 (#'fine-tuning/token-usage->clj
             (obj {:token-usage 20}
                  "com.openai.models.finetuning.alpha.graders.GraderRunResponse$Metadata"))))
  (is (nil? (#'fine-tuning/token-usage->clj
             (obj {} "com.openai.models.finetuning.alpha.graders.GraderRunResponse$Metadata")))))
