(ns openai.beta.agents.sessions
  "Clojure wrapper for the beta Agent Sessions lifecycle API."
  (:require [clojure.string :as str]
            [clojure.walk :as walk]
            [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.core JsonValue)
           (com.openai.core.http StreamResponse)
           (com.openai.models.beta.agents AgentSession
                                           AgentSessionDeleted
                                           AgentSessionExpirationParam
                                           EnvironmentParam)
           (com.openai.models.beta.agents.sessions SessionCreateParams
                                                    SessionCreateParams$AccessPrograms
                                                    SessionCreateParams$AccessPrograms$Builder
                                                    SessionCreateParams$AccessPrograms$Cyber
                                                    SessionCreateParams$Agent
                                                    SessionCreateParams$Agent$Builder
                                                    SessionCreateParams$Agent$DefaultEnvironment
                                                    SessionCreateParams$Agent$ServiceTier
                                                    SessionCreateParams$Input
                                                    SessionCreateParams$Metadata
                                                    SessionCreateParams$PromptCacheOptions
                                                    SessionCreateParams$Review
                                                    SessionCreateParams$SpendControl
                                                    SessionCreateParams$SpendControl$Builder
                                                    SessionCreateParams$StreamOptions
                                                    SessionDeleteParams
                                                    SessionListPage
                                                    SessionListParams
                                                    SessionListParams$Order
                                                    SessionListParams$Metadata
                                                    SessionRetrieveParams
                                                    SessionUpdateParams
                                                    SessionUpdateParams$AccessPrograms
                                                    SessionUpdateParams$AccessPrograms$Builder
                                                    SessionUpdateParams$AccessPrograms$Cyber
                                                    SessionUpdateParams$Metadata
                                                    SessionUpdateParams$PromptCacheOptions
                                                    SessionUpdateParams$Review
                                                    SessionUpdateParams$SpendControl
                                                    SessionUpdateParams$SpendControl$Builder)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents SessionService)))

(set! *warn-on-reflection* true)

(defn- wire-name [x]
  (if (keyword? x)
    (let [n (name x)
          ns (namespace x)]
      (str/replace (if ns (str ns "/" n) n) "-" "_"))
    x))

(defn- ->wire [x]
  (walk/postwalk
   (fn [v]
     (cond
       (keyword? v) (wire-name v)
       (map-entry? v) v
       (map? v) (into {} (map (fn [[k value]] [(wire-name k) value])) v)
       :else v))
   x))

(defn- json-value ^JsonValue [x]
  (JsonValue/from (->wire x)))

(defn- sdk-value [x ^Class target]
  (.convert (json-value x) target))

(defn- normalize-map [x]
  (let [enum-keys #{"access" "container-size" "cyber" "object" "role" "review" "status" "type" "verdict"}]
    (walk/postwalk
     (fn [v]
       (if (map? v)
         (into {}
               (keep (fn [[k value]]
                       (let [n (name k)]
                         (when-not (= n "valid")
                           [(-> n (str/replace "_" "-") keyword)
                            (if (enum-keys n)
                              (some-> value str (str/replace "_" "-") keyword)
                              value)]))))
               v)
         v))
     x)))

(defn- sdk-object->map ^clojure.lang.IPersistentMap [x]
  (let [m (normalize-map (impl/sdk-object->clj x))]
    (cond-> m
      (string? (get-in m [:expires-after :anchor]))
      (update-in [:expires-after :anchor] impl/->keyword))))

(defn- ->environment ^EnvironmentParam [environment]
  (sdk-value environment EnvironmentParam))

(defn- ->agent-default-environment ^SessionCreateParams$Agent$DefaultEnvironment
  [environment]
  (sdk-value environment SessionCreateParams$Agent$DefaultEnvironment))

(defn- ->agent ^SessionCreateParams$Agent
  [{:keys [instructions model service-tier default-environment] :as agent}]
  (let [^SessionCreateParams$Agent$Builder b
        (SessionCreateParams$Agent/builder)]
    (when instructions (.instructions b ^String instructions))
    (when model
      (.model b ^String (if (keyword? model) (name model) (str model))))
    (when service-tier
      (.serviceTier b (SessionCreateParams$Agent$ServiceTier/of
                       (impl/enum-name service-tier))))
    (when default-environment
      (.defaultEnvironment b (->agent-default-environment default-environment)))
    (doseq [[k v] (dissoc agent :instructions :model :service-tier :default-environment)]
      (.putAdditionalProperty b (wire-name k) (json-value v)))
    (.build b)))

(defn- ->input ^SessionCreateParams$Input [input]
  (sdk-value input SessionCreateParams$Input))

(defn- ->create-metadata ^SessionCreateParams$Metadata [metadata]
  (sdk-value metadata SessionCreateParams$Metadata))

(defn- ->update-metadata ^SessionUpdateParams$Metadata [metadata]
  (sdk-value metadata SessionUpdateParams$Metadata))

(defn- ->session-list-metadata ^SessionListParams$Metadata [metadata]
  (let [^com.openai.models.beta.agents.sessions.SessionListParams$Metadata$Builder
        b (SessionListParams$Metadata/builder)]
    (doseq [[k v] metadata]
      (.putAdditionalProperty b (wire-name k) (str v)))
    (.build b)))

(defn- ->create-spend-control ^SessionCreateParams$SpendControl [{:keys [limit]}]
  (let [^SessionCreateParams$SpendControl$Builder b
        (SessionCreateParams$SpendControl/builder)]
    (when (some? limit) (.limit b (long limit)))
    (.build b)))

(defn- ->update-spend-control ^SessionUpdateParams$SpendControl [{:keys [limit]}]
  (let [^SessionUpdateParams$SpendControl$Builder b
        (SessionUpdateParams$SpendControl/builder)]
    (when (some? limit) (.limit b (long limit)))
    (.build b)))

(defn- ->expires-after ^AgentSessionExpirationParam [expires-after]
  (sdk-value expires-after AgentSessionExpirationParam))

(defn- ->create-access-programs ^SessionCreateParams$AccessPrograms [{:keys [cyber]}]
  (let [^SessionCreateParams$AccessPrograms$Builder b
        (SessionCreateParams$AccessPrograms/builder)]
    (when cyber
      (.cyber b (SessionCreateParams$AccessPrograms$Cyber/of (impl/enum-name cyber))))
    (.build b)))

(defn- ->update-access-programs ^SessionUpdateParams$AccessPrograms [{:keys [cyber]}]
  (let [^SessionUpdateParams$AccessPrograms$Builder b
        (SessionUpdateParams$AccessPrograms/builder)]
    (when cyber
      (.cyber b (SessionUpdateParams$AccessPrograms$Cyber/of (impl/enum-name cyber))))
    (.build b)))

(defn- ->create-prompt-cache-options ^SessionCreateParams$PromptCacheOptions [m]
  (sdk-value m SessionCreateParams$PromptCacheOptions))

(defn- ->update-prompt-cache-options ^SessionUpdateParams$PromptCacheOptions [m]
  (sdk-value m SessionUpdateParams$PromptCacheOptions))

(defn- ->stream-options ^SessionCreateParams$StreamOptions [m]
  (sdk-value m SessionCreateParams$StreamOptions))

(defn- ->session-create-params ^SessionCreateParams
  [{:keys [environment agent agent-id events expires-after input metadata review spend-control vault-ids prompt-cache-options stream-options access-programs] :as req}]
  (let [b (SessionCreateParams/builder)]
    (when environment (.environment b (->environment environment)))
    (when agent (.agent b (->agent agent)))
    (when agent-id (.agentId b ^String agent-id))
    (when events
      (.events b ^java.util.List
               (mapv #(impl/sdk-input-object % com.openai.models.beta.agents.AgentSessionInputParam)
                     events)))
    (when expires-after (.expiresAfter b (->expires-after expires-after)))
    (when input (.input b (->input input)))
    (when metadata (.metadata b (->create-metadata metadata)))
    (when review (.review b (SessionCreateParams$Review/of (impl/enum-name review))))
    (when spend-control (.spendControl b (->create-spend-control spend-control)))
    (when prompt-cache-options (.promptCacheOptions b (->create-prompt-cache-options prompt-cache-options)))
    (when stream-options (.streamOptions b (->stream-options stream-options)))
    (when access-programs (.accessPrograms b (->create-access-programs access-programs)))
    (when vault-ids (.vaultIds b ^java.util.List (vec vault-ids)))
    (doseq [[k v] (dissoc req :environment :agent :agent-id :events :expires-after :input
                          :metadata :review :spend-control :vault-ids :prompt-cache-options :stream-options
                          :access-programs)]
      (.putAdditionalBodyProperty b (wire-name k) (json-value v)))
    (.build b)))

(defn- ->session-retrieve-params ^SessionRetrieveParams [session-id]
  (when-not session-id (impl/missing-key! :session-id))
  (-> (SessionRetrieveParams/builder)
      (.sessionId ^String session-id)
      (.build)))

(defn- ->session-update-params ^SessionUpdateParams
  [session-id {:keys [expires-after metadata review spend-control prompt-cache-options vault-ids access-programs] :as req}]
  (when-not session-id (impl/missing-key! :session-id))
  (let [b (SessionUpdateParams/builder)]
    (.sessionId b ^String session-id)
    (when expires-after (.expiresAfter b (->expires-after expires-after)))
    (when metadata (.metadata b (->update-metadata metadata)))
    (when review (.review b (SessionUpdateParams$Review/of (impl/enum-name review))))
    (when spend-control (.spendControl b (->update-spend-control spend-control)))
    (when prompt-cache-options (.promptCacheOptions b (->update-prompt-cache-options prompt-cache-options)))
    (when vault-ids (.vaultIds b ^java.util.List (vec vault-ids)))
    (when access-programs (.accessPrograms b (->update-access-programs access-programs)))
    (doseq [[k v] (dissoc req :expires-after :metadata :review :spend-control :prompt-cache-options :vault-ids :access-programs)]
      (.putAdditionalBodyProperty b (wire-name k) (json-value v)))
    (.build b)))

(defn- ->session-list-params ^SessionListParams
  [{:keys [after agent-id limit metadata order]}]
  (let [b (SessionListParams/builder)]
    (when after (.after b ^String after))
    (when agent-id (.agentId b ^String agent-id))
    (when limit (.limit b (long limit)))
    (when metadata (.metadata b (->session-list-metadata metadata)))
    (when order
      (.order b (SessionListParams$Order/of (impl/enum-name order))))
    (.build b)))

(defn- ->session-delete-params ^SessionDeleteParams [session-id]
  (when-not session-id (impl/missing-key! :session-id))
  (-> (SessionDeleteParams/builder)
      (.sessionId ^String session-id)
      (.build)))

(defn- sessions-service ^SessionService [^OpenAIClient client]
  (let [^BetaService beta (.beta client)
        ^AgentService agents (.agents beta)]
    (.sessions agents)))

(defn session-create
  "Create an Agent session and return a normalized Clojure map.

  `req` may include `:expires-after {:minutes n :anchor :last-active-at}`;
  the anchor may also be the raw string `\"last_active_at\"`."
  ^clojure.lang.IPersistentMap [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^SessionService service (sessions-service client)
          ^AgentSession response (if (seq req)
                                   (.create service (->session-create-params req))
                                   (.create service))]
      (sdk-object->map response))))

(defn session-create-streaming
  "Create an Agent session and return its raw streaming response.

  The caller owns iteration and closing of the returned response."
  ^StreamResponse [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^SessionService service (sessions-service client)]
      (if (seq req)
        (.createStreaming service (->session-create-params req))
        (.createStreaming service)))))

(defn session-retrieve
  "Retrieve an Agent session by ID as a normalized Clojure map."
  ^clojure.lang.IPersistentMap [^OpenAIClient client session-id]
  (impl/with-api-errors
    (let [^SessionService service (sessions-service client)
          ^AgentSession response
          (.retrieve service (->session-retrieve-params session-id))]
      (sdk-object->map response))))

(defn session-update
  "Update an Agent session and return a normalized Clojure map.

  `req` may include `:expires-after {:minutes n :anchor :last-active-at}`;
  the anchor may also be the raw string `\"last_active_at\"`."
  ^clojure.lang.IPersistentMap [^OpenAIClient client session-id req]
  (impl/with-api-errors
    (let [^SessionService service (sessions-service client)
          ^AgentSession response
          (.update service (->session-update-params session-id req))]
      (sdk-object->map response))))

(defn session-list
  "List Agent sessions as normalized Clojure maps."
  (^clojure.lang.IPersistentVector [^OpenAIClient client]
   (session-list client {}))
  (^clojure.lang.IPersistentVector [^OpenAIClient client opts]
   (impl/with-api-errors
     (let [^SessionService service (sessions-service client)
           ^SessionListPage page (.list service (->session-list-params opts))]
       (mapv sdk-object->map (impl/all-pages page))))))

(defn session-delete
  "Delete an Agent session and return a normalized Clojure map."
  ^clojure.lang.IPersistentMap [^OpenAIClient client session-id]
  (impl/with-api-errors
    (let [^SessionService service (sessions-service client)
          ^AgentSessionDeleted response
          (.delete service (->session-delete-params session-id))]
      (sdk-object->map response))))
