(ns openai.beta.agents.sessions-test
  (:require [clojure.test :refer [deftest is]]
            [openai.beta.agents.sessions :as sessions]
            [openai.core :as openai]
            [openai.impl :as impl]
            [openai.wire-level-test :as wire])
  (:import (com.openai.models.beta.agents EnvironmentParam)
           (com.openai.models.beta.agents.sessions SessionCreateParams SessionUpdateParams)
           (com.sun.net.httpserver HttpExchange)))

(set! *warn-on-reflection* true)

(defn- error-data [f]
  (try
    (f)
    nil
    (catch Throwable e
      (ex-data e))))

(deftest session-create-accepts-empty-and-saved-agent-environment-params
  (let [response (impl/sdk-input-object
                  {:id "sess_empty" :created-at 1 :last-active-at 2
                   :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                   :metadata {} :object "agent_session" :status "idle"}
                  com.openai.models.beta.agents.AgentSession)
        service (proxy [com.openai.services.blocking.beta.agents.SessionService] []
                  (create [] response))
        agents (proxy [com.openai.services.blocking.beta.AgentService] []
                 (sessions [] service))
        beta (proxy [com.openai.services.blocking.BetaService] []
               (agents [] agents))
        client (proxy [com.openai.client.OpenAIClient] []
                 (beta [] beta))
        empty (#'sessions/->session-create-params {})
        params (#'sessions/->session-create-params
                {:agent {:model "gpt-5"
                         :default-environment
                         {:type :openai-hosted
                          :container-size :small
                          :network {:access :enabled}
                          :env [{:key "MODE" :value "test"}]}}})]
    (is (empty? (._additionalBodyProperties empty)))
    (is (.isOpenAIHosted
         (openai.impl/opt-get (-> params .agent .get .defaultEnvironment))))
    (is (nil? (get (._additionalBodyProperties params) "agent")))
    (is (= "sess_empty" (:id (sessions/session-create client {}))))))

(deftest session-create-accepts-prewarmed-environment-id
  (let [params (#'sessions/->session-create-params
                {:environment {:type :openai-hosted :environment-id "env_123"}
                 :agent-id "agent_123"})
        environment (.environmentOrThrow params)]
    (is (instance? EnvironmentParam environment))
    (is (= "env_123"
           (.get (.environmentId (.asOpenAIHosted environment)))))))

(deftest session-spend-control-uses-typed-sdk-properties
  (let [params (#'sessions/->session-create-params
                {:environment {:type :openai-hosted :environment-id "env_123"}
                 :agent-id "agent_123"
                 :spend-control {:limit 42}})
        ^SessionCreateParams create-params params
        ^SessionUpdateParams update-params (#'sessions/->session-update-params
                                            "sess_123" {:spend-control {:limit 24}})]
    (is (= 42 (-> create-params .spendControl .get .limit .get)))
    (is (= 24 (-> update-params .spendControl .get .limit .get)))
    (is (nil? (get (._additionalBodyProperties create-params) "spend_control")))
    (is (nil? (get (._additionalBodyProperties update-params) "spend_control")))))

(deftest session-create-events-reach-typed-sdk-params
  (let [^SessionCreateParams params
        (#'sessions/->session-create-params
         {:environment {:type :openai-hosted :environment-id "env_123"}
          :agent-id "agent_123"
          :events [{:type :agent.session.input.set-outcome
                    :outcome {:input "complete" :max-iterations 3 :model "gpt-5"}}
                   {:type :agent.session.input.clear-outcome}]})
        events (.eventsOrThrow params)]
    (is (= 2 (count events)))
    (is (.isAgentSessionInputSetOutcome (first events)))
    (is (= "complete"
           (-> events first .asAgentSessionInputSetOutcome .outcomeOrThrow .inputOrThrow .asString)))
    (is (.isClearOutcome (second events)))
    (is (nil? (get (._additionalBodyProperties params) "events")))))

(deftest session-output-includes-outcome
  (let [session (impl/sdk-input-object
                 {:id "sess_123" :created-at 1 :last-active-at 2
                  :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                  :metadata {} :object "agent_session" :status "idle"
                  :outcome {:id "outcome_123" :input "complete" :max-iterations 3
                            :remaining-iterations 2 :model "gpt-5"}}
                 com.openai.models.beta.agents.AgentSession)]
    (is (= {:id "outcome_123" :input "complete" :max-iterations 3
            :remaining-iterations 2 :model "gpt-5"}
           (:outcome (#'sessions/sdk-object->map session))))))

(deftest session-expires-after-uses-typed-sdk-properties
  (let [^SessionCreateParams create-params
        (#'sessions/->session-create-params
         {:environment {:type :openai-hosted :environment-id "env_123"}
          :agent-id "agent_123"
          :expires-after {:minutes 15 :anchor :last-active-at}})
        ^SessionUpdateParams update-params
        (#'sessions/->session-update-params
         "sess_123" {:expires-after {:minutes 30 :anchor "last_active_at"}})]
    (is (.isPresent (.expiresAfter create-params)))
    (is (.isPresent (.expiresAfter update-params)))
    (when (.isPresent (.expiresAfter create-params))
      (is (= 15 (-> create-params .expiresAfter .get .minutesOrThrow)))
      (is (= "last_active_at"
             (-> create-params .expiresAfter .get .anchorOrThrow .asString impl/opt-get))))
    (when (.isPresent (.expiresAfter update-params))
      (is (= 30 (-> update-params .expiresAfter .get .minutesOrThrow)))
      (is (= "last_active_at"
             (-> update-params .expiresAfter .get .anchorOrThrow .asString impl/opt-get))))
    (is (nil? (get (._additionalBodyProperties create-params) "expires_after")))
    (is (nil? (get (._additionalBodyProperties update-params) "expires_after")))))

(deftest session-output-includes-expires-after
  ;; sdk-input-object deserializes this wire-shaped JSON map through JsonValue.
  (let [session (impl/sdk-input-object
                 {:id "sess_123" :created-at 1 :last-active-at 2
                  :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                  :metadata {} :object "agent_session" :status "idle"
                  :expires-after {:anchor "last_active_at" :minutes 15}}
                 com.openai.models.beta.agents.AgentSession)]
    (is (= {:anchor :last-active-at :minutes 15}
           (:expires-after (#'sessions/sdk-object->map session))))))

(deftest session-output-includes-spend-control
  (let [session (impl/sdk-input-object
                 {:id "sess_123" :created-at 1 :last-active-at 2
                  :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                  :metadata {} :object "agent_session" :status "idle"
                  :spend-control {:limit 42 :consumed 7}}
                 com.openai.models.beta.agents.AgentSession)]
    (is (= {:limit 42 :consumed 7}
           (:spend-control (#'sessions/sdk-object->map session))))))

(deftest session-prompt-cache-options-and-stream-options-reach-params
  (let [create (#'sessions/->session-create-params
                {:environment {:type :openai-hosted :environment-id "env_123"}
                 :agent-id "agent_123"
                 :prompt-cache-options {:ttl :12h}
                 :stream-options {:include-obfuscation true}})
        update (#'sessions/->session-update-params "sess_123" {:prompt-cache-options {:ttl :30m}})]
    (is (= "12h" (.asString (.get (.ttl (.get (.promptCacheOptions create)))))))
    (is (-> create .streamOptions .get .includeObfuscation .get))
    (is (= "30m" (.asString (.get (.ttl (.get (.promptCacheOptions update)))))))))

(deftest session-update-vault-ids-reach-typed-sdk-params
  (let [^SessionUpdateParams params
        (#'sessions/->session-update-params "sess_123" {:vault-ids ["vault_1" "vault_2"]})]
    (is (= ["vault_1" "vault_2"] (vec (.get (.vaultIds params)))))
    (is (nil? (get (._additionalBodyProperties params) "vault_ids")))))

(deftest session-review-converts
  (let [session (impl/sdk-input-object
                 {:id "sess_123" :created-at 1 :last-active-at 2
                  :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                  :metadata {} :object "agent_session" :status "idle" :review "auto_review"}
                 com.openai.models.beta.agents.AgentSession)]
    (is (= :auto-review (:review (#'sessions/sdk-object->map session))))))

(deftest session-list-metadata-filter-reaches-params
  (let [params (#'sessions/->session-list-params {:metadata {:team "research"}})]
    (is (= ["research"]
           (vec (.values (._queryParams params) "metadata[team]"))))))

(deftest validates-session-retrieve-requires-id
  (is (= {:openai/error :missing-key :key :session-id}
         (error-data #(#'sessions/->session-retrieve-params nil)))))

(deftest validates-session-update-requires-id
  (is (= {:openai/error :missing-key :key :session-id}
         (error-data #(#'sessions/->session-update-params nil {})))))

(deftest validates-session-delete-requires-id
  (is (= {:openai/error :missing-key :key :session-id}
         (error-data #(#'sessions/->session-delete-params nil)))))

(deftest session-create-function-exists
  (is (some? (ns-resolve 'openai.beta.agents.sessions 'session-create))))

(deftest session-create-streaming-function-exists
  (is (some? (ns-resolve 'openai.beta.agents.sessions 'session-create-streaming))))

(deftest session-retrieve-function-exists
  (is (some? (ns-resolve 'openai.beta.agents.sessions 'session-retrieve))))

(deftest session-update-function-exists
  (is (some? (ns-resolve 'openai.beta.agents.sessions 'session-update))))

(deftest session-update-model-passthrough-preserves-reset-semantics-on-the-wire
  ;; Session updates intentionally use additional body properties: a present nil
  ;; becomes JSON null (reset), while an omitted key leaves the field untouched.
  (let [requests (atom [])
        fixture (wire/start-http-fixture!
                 (fn [^HttpExchange exchange]
                   (swap! requests conj (wire/read-bytes exchange))
                   (wire/respond! exchange 400 "application/json"
                                  "{\"error\":{\"message\":\"fixture\",\"type\":\"invalid_request_error\"}}")))
        client (openai/client {:api-key "test-key" :base-url (:base-url fixture)})]
    (try
      (doseq [request [{:model "gpt-4"} {:model nil} {}]]
        (try
          (sessions/session-update client "sess_123" request)
          (catch clojure.lang.ExceptionInfo _)))
      (is (= ["{\"model\":\"gpt-4\"}" "{\"model\":null}" "{}"] @requests))
      (finally (.close client) (wire/stop-http-fixture! fixture)))))

(deftest session-list-function-exists
  (is (some? (ns-resolve 'openai.beta.agents.sessions 'session-list))))

(deftest session-delete-function-exists
  (is (some? (ns-resolve 'openai.beta.agents.sessions 'session-delete))))

(deftest session-access-programs-reach-create-and-update-params
  (let [^SessionCreateParams create
        (#'sessions/->session-create-params
         {:environment {:type :openai-hosted :environment-id "env_123"}
          :agent-id "agent_123"
          :access-programs {:cyber :daybreak-blue}})
        ^SessionUpdateParams update
        (#'sessions/->session-update-params
         "sess_123" {:access-programs {:cyber :daybreak-red}})]
    (is (= "daybreak_blue"
           (-> create .accessPrograms .get .cyber .get .asString)))
    (is (= "daybreak_red"
           (-> update .accessPrograms .get .cyber .get .asString)))
    (is (nil? (get (._additionalBodyProperties create) "access_programs")))
    (is (nil? (get (._additionalBodyProperties update) "access_programs")))))

(deftest session-output-includes-access-programs
  (let [session (impl/sdk-input-object
                 {:id "sess_123" :created-at 1 :last-active-at 2
                  :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                  :metadata {} :object "agent_session" :status "idle"
                  :access-programs {:cyber "daybreak_blue"}}
                 com.openai.models.beta.agents.AgentSession)]
    (is (= {:cyber :daybreak-blue}
           (:access-programs (#'sessions/sdk-object->map session))))))

(deftest session-output-includes-saved-agent-environment
  (let [session (impl/sdk-input-object
                 {:id "sess_123" :created-at 1 :last-active-at 2
                  :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                  :metadata {} :object "agent_session" :status "idle"
                  :agent {:id "agent_123"
                          :default-environment {:type "openai_hosted"
                                                :container-size "small"
                                                :network {:access "enabled"}}}}
                 com.openai.models.beta.agents.AgentSession)]
    (is (= {:type :openai-hosted
            :container-size :small
            :network {:access :enabled}}
           (get-in (#'sessions/sdk-object->map session) [:agent :default-environment])))))

(deftest session-create-input-items-select-sdk-union
  (let [^SessionCreateParams params (#'sessions/->session-create-params
                                     {:input [{:type :message :role :user :content "hello"}
                                              {:type :message :role :developer :content "rules"}
                                              {:type :message :role :assistant :content "done" :phase :final-answer}
                                              {:type :function-call :call-id "call_1" :name "f" :arguments "{}"}
                                              {:type :function-call-output :call-id "call_1" :output "ok"}]})
        input (.inputOrThrow params)]
    (is (.isCreateSessionItemParams input))
    (when (.isCreateSessionItemParams input)
      (let [[^com.openai.models.beta.agents.sessions.SessionCreateParams$Input$CreateSessionItemParam u
             ^com.openai.models.beta.agents.sessions.SessionCreateParams$Input$CreateSessionItemParam d
             ^com.openai.models.beta.agents.sessions.SessionCreateParams$Input$CreateSessionItemParam a
             ^com.openai.models.beta.agents.sessions.SessionCreateParams$Input$CreateSessionItemParam f
             ^com.openai.models.beta.agents.sessions.SessionCreateParams$Input$CreateSessionItemParam o] (.asCreateSessionItemParams input)]
        (is (.isSessionMessageParamUser u))
        (is (.isSessionMessageParamDeveloper d))
        (is (.isSessionMessageParamAssistant a))
        (is (= "final_answer" (str (.phaseOrThrow ^com.openai.models.beta.agents.sessions.SessionCreateParams$Input$CreateSessionItemParam$SessionMessageParamAssistant (.asSessionMessageParamAssistant a)))))
        (is (.isFunctionCall f))
        (is (.isFunctionCallOutput o))))))

(deftest session-persistent-reasoning-reaches-create-and-update
  (let [^SessionCreateParams create (#'sessions/->session-create-params {:agent {:reasoning {:effort :persistent}}})
        ^SessionUpdateParams update (#'sessions/->session-update-params "sess_1" {:agent {:reasoning {:effort :persistent}}})]
    (is (= "persistent" (get-in (impl/json-value->clj (get (._allProperties ^com.openai.models.beta.agents.sessions.SessionCreateParams$Agent (.agentOrThrow create)) "reasoning")) ["effort"])))
    (is (= "persistent" (get-in (impl/json-value->clj (get (._additionalBodyProperties update) "agent")) ["reasoning" "effort"])))))

(deftest session-input-items-reach-both-create-methods
  (let [calls (atom [])
        response (impl/sdk-input-object {:id "sess_1" :created-at 1 :last-active-at 2 :metadata {} :object "agent_session" :status "idle"} com.openai.models.beta.agents.AgentSession)
        service (proxy [com.openai.services.blocking.beta.agents.SessionService] []
                  (create [params] (swap! calls conj params) response)
                  (createStreaming [params] (swap! calls conj params) nil))
        agents (proxy [com.openai.services.blocking.beta.AgentService] [] (sessions [] service))
        beta (proxy [com.openai.services.blocking.BetaService] [] (agents [] agents))
        client (proxy [com.openai.client.OpenAIClient] [] (beta [] beta))
        req {:input [{:type :function-call :call-id "call_1" :name "f" :arguments "{}"}]}]
    (sessions/session-create client req)
    (sessions/session-create-streaming client req)
    (is (= 2 (count @calls)))
    (doseq [^SessionCreateParams params @calls]
      (is (.isFunctionCall ^com.openai.models.beta.agents.sessions.SessionCreateParams$Input$CreateSessionItemParam (first (.asCreateSessionItemParams (.inputOrThrow params))))))))
