(ns openai.beta.agents.sessions.events-test
  (:require [clojure.test :refer [deftest is testing]]
            [openai.impl :as impl]
            [jsonista.core :as json])
  (:import (com.openai.client OpenAIClient)
           (com.openai.core.http StreamResponse)
           (com.openai.models.beta.agents AgentFunctionCallOutputParam
                                           AgentSessionEvent
                                           AgentSessionEnvironmentExpiredEvent
                                           AgentSessionEnvironmentResetEvent
                                           AgentSessionEnvironmentState$Error
                                           AgentSessionEnvironmentState
                                           AgentSessionEnvironmentState$Status
                                           AgentSessionEnvironmentSuspendedEvent
                                           AgentSessionInputParam
                                           AgentSessionInputParam$AgentSessionInputToolResult
                                           AgentSessionTurnOutputTextDeltaEvent)
           (com.openai.models.beta.agents.sessions.events EventCreateParams
                                                           EventStreamParams)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents SessionService)
           (com.openai.services.blocking.beta.agents.sessions EventService)))

(set! *warn-on-reflection* true)

(def mapper (json/object-mapper {:decode-key-fn true}))

(defn- json-value->clj [x]
  (json/read-value (json/write-value-as-string x) mapper))

(defn- error-data [f]
  (try
    (f)
    nil
    (catch Throwable e
      (ex-data e))))

(defn- implementation-var [symbol]
  (try
    (requiring-resolve symbol)
    (catch java.io.FileNotFoundException _
      nil)))

(defn- client-for [^EventService event-service]
  (let [sessions (proxy [SessionService] []
                   (events [] event-service))
        agents (proxy [AgentService] []
                 (sessions [] sessions))
        beta (proxy [BetaService] []
               (agents [] agents))]
    (proxy [OpenAIClient] []
      (beta [] beta))))

(deftest creates-session-events
  (let [build-params (implementation-var
                      'openai.beta.agents.sessions.events/->create-params)
        create (implementation-var 'openai.beta.agents.sessions.events/create)]
    (if (and build-params create)
      (let [request {:events [{:type :agent.session.input.tool-result
                               :call-id "call_1"
                               :success true
                               :turn-id "turn_1"
                               :output "done"}]
                     :idempotency-key "idem_1"
                     :client-context {:trace-id "trace_1"}}
            ^EventCreateParams params (build-params "sess_1" request)
            captured (atom nil)
            event-service (proxy [EventService] []
                            (create [p] (reset! captured p) nil))
            client (client-for event-service)
            ^AgentSessionInputParam event (first (.eventsOrThrow params))
            ^AgentSessionInputParam$AgentSessionInputToolResult tool-result
            (.asAgentSessionInputToolResult event)]
        (testing "request parameters and generic event payloads"
          (is (= "sess_1" (.get (.sessionId params))))
          (is (= "idem_1" (.get (.idempotencyKey params))))
          (is (.isAgentSessionInputToolResult event))
          (is (= "call_1" (openai.impl/opt-get (.callId tool-result))))
          (is (= "done" (.asString ^AgentFunctionCallOutputParam
                                    (.get (.output tool-result)))))
          (is (= {:trace_id "trace_1"}
                 (-> params ._additionalBodyProperties
                     (get "client_context") json-value->clj))))
        (testing "service call"
          (is (nil? (create client "sess_1" request)))
          (is (= "turn_1"
                 (openai.impl/opt-get (.turnId ^AgentSessionInputParam$AgentSessionInputToolResult
                          (.asAgentSessionInputToolResult
                           ^AgentSessionInputParam
                           (first (.eventsOrThrow ^EventCreateParams @captured))))))))
        (testing "required fields"
          (is (= {:openai/error :missing-key :key :session-id}
                 (error-data #(create client nil request))))
          (is (= {:openai/error :missing-key :key :events}
                 (error-data #(create client "sess_1" {}))))))
      (is false "openai.beta.agents.sessions.events/create is not implemented"))))

(deftest streams-session-events
  (let [build-params (implementation-var
                      'openai.beta.agents.sessions.events/->stream-params)
        stream (implementation-var 'openai.beta.agents.sessions.events/stream)]
    (if (and build-params stream)
      (let [event (AgentSessionEvent/ofTurnOutputTextDelta
                   (-> (AgentSessionTurnOutputTextDeltaEvent/builder)
                       (.contentIndex 0)
                       (.delta "hello")
                       (.eventId "event_1")
                       (.itemId "item_1")
                       (.outputIndex 0)
                       (.sessionId "sess_1")
                       (.turnId "turn_1")
                       (.build)))
            captured (atom nil)
            received (atom [])
            closed? (atom false)
            ^java.util.ArrayList streamed-events (java.util.ArrayList.)
            _ (.add streamed-events event)
            response (proxy [StreamResponse] []
                       (stream [] (.stream streamed-events))
                       (close [] (reset! closed? true)))
            event-service (proxy [EventService] []
                            (streamStreaming [p]
                              (reset! captured p)
                              response))
            client (client-for event-service)
            ^EventStreamParams params (build-params "sess_1")]
        (is (= "sess_1" (.get (.sessionId params))))
        (is (nil? (stream client "sess_1" #(swap! received conj %))))
        (is (= [{:content-index 0
                 :delta "hello"
                 :event-id "event_1"
                 :item-id "item_1"
                 :output-index 0
                 :session-id "sess_1"
                 :turn-id "turn_1"
                 :type :agent.session.turn.output-text.delta}]
               @received))
        (is (= "sess_1" (-> ^EventStreamParams @captured .sessionId .get)))
        (is @closed?)
        (is (= {:openai/error :missing-key :key :session-id}
               (error-data #(stream client nil identity)))))
      (is false "openai.beta.agents.sessions.events/stream is not implemented"))))

(deftest streams-session-environment-reset-events
  (let [stream (implementation-var 'openai.beta.agents.sessions.events/stream)]
    (if stream
      (let [event (AgentSessionEvent/ofEnvironmentReset
                   (-> (AgentSessionEnvironmentResetEvent/builder)
                       (.environmentId "env_1")
                       (.eventId "event_2")
                       (.resetCount 3)
                       (.sessionId "sess_1")
                       (.turnId (java.util.Optional/empty))
                       (.build)))
            received (atom [])
            ^java.util.ArrayList streamed-events (java.util.ArrayList.)
            _ (.add streamed-events event)
            response (proxy [StreamResponse] []
                       (stream [] (.stream streamed-events))
                       (close [] nil))
            event-service (proxy [EventService] []
                            (streamStreaming [_] response))]
        (is (nil? (stream (client-for event-service) "sess_1"
                          #(swap! received conj %))))
        (is (= [{:environment-id "env_1"
                 :event-id "event_2"
                 :reset-count 3
                 :session-id "sess_1"
                 :turn-id nil
                 :type :agent.session.environment.reset}]
               @received)))
      (is false "openai.beta.agents.sessions.events/stream is not implemented"))))

(deftest session-environment-expired-and-suspended-events-convert
  (let [environment (-> (AgentSessionEnvironmentState/builder)
                        (.id "env_1")
                        (.error (-> (AgentSessionEnvironmentState$Error/builder)
                                    (.code "none") (.message "none") (.type "none")
                                    (.build)))
                        (.status (AgentSessionEnvironmentState$Status/of "ready"))
                        (.type "openai_hosted")
                        (.build))
        expired (AgentSessionEvent/ofEnvironmentExpired
                 (-> (AgentSessionEnvironmentExpiredEvent/builder)
                     (.environment environment) (.eventId "event_expired")
                     (.sessionId "sess_expired") (.turnId "turn_1")
                     (.build)))
        suspended (AgentSessionEvent/ofEnvironmentSuspended
                   (-> (AgentSessionEnvironmentSuspendedEvent/builder)
                       (.environment environment) (.eventId "event_suspended")
                       (.sessionId "sess_suspended") (.turnId "turn_2")
                       (.build)))
        event->map (implementation-var 'openai.beta.agents.sessions.events/event->map)]
    (is (= :agent.session.environment.expired (:type (event->map expired))))
    (is (= "sess_expired" (:session-id (event->map expired))))
    (is (= :agent.session.environment.suspended (:type (event->map suspended))))
    (is (= "sess_suspended" (:session-id (event->map suspended))))))

(deftest session-budget-reached-event-converts
  (let [session (impl/sdk-input-object
                 {:id "sess_123" :created-at 1 :last-active-at 2
                  :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                  :metadata {} :object "agent_session" :status "idle"
                  :spend-control {:limit 42 :consumed 42}}
                 com.openai.models.beta.agents.AgentSession)
        event (com.openai.models.beta.agents.AgentSessionEvent/ofBudgetReached
               (-> (com.openai.models.beta.agents.AgentSessionBudgetReachedEvent/builder)
                   (.eventId "event_1") (.session session) (.build)))
        event->map (implementation-var 'openai.beta.agents.sessions.events/event->map)]
    (is (= :agent.session.budget-reached (:type (event->map event))))
    (is (= 42 (get-in (event->map event) [:session :spend-control :consumed])))))

(deftest session-budget-consumed-percentage-event-converts-from-sdk-json
  (let [event (impl/sdk-input-object
               {:type "agent.session.budget.consumed_percentage"
                :event-id "event_1"
                :session-id "sess_123"
                :threshold-percentage 80
                :obfuscation "opaque"
                :spend-control {:currency "usd" :limit 100}}
               AgentSessionEvent)
        event->map (implementation-var 'openai.beta.agents.sessions.events/event->map)]
    (is (= {:type :agent.session.budget.consumed-percentage
            :event-id "event_1"
            :session-id "sess_123"
            :threshold-percentage 80
            :obfuscation "opaque"
            :spend-control {:currency "usd" :limit 100}}
           (select-keys (event->map event)
                        [:type :event-id :session-id :threshold-percentage :obfuscation :spend-control])))))

(deftest session-outcome-events-convert-from-sdk-json
  (let [event (impl/sdk-input-object
               {:type "agent.session.outcome.evaluation.completed"
                :event-id "event_1" :session-id "sess_123" :turn-id "turn_123"
                :evaluation {:id "eval_123" :outcome-id "outcome_123" :session-id "sess_123"
                             :status "completed" :verdict "pass" :iteration 1}}
               AgentSessionEvent)
        event->map (implementation-var 'openai.beta.agents.sessions.events/event->map)]
    (is (= {:type :agent.session.outcome.evaluation.completed
            :event-id "event_1" :session-id "sess_123" :turn-id "turn_123"
            :evaluation {:id "eval_123" :outcome-id "outcome_123" :session-id "sess_123"
                         :status :completed :verdict :pass :iteration 1}}
           (select-keys (event->map event)
                        [:type :event-id :session-id :turn-id :evaluation])))))

(deftest session-expired-event-converts
  ;; sdk-input-object deserializes this wire-shaped event JSON map through JsonValue.
  (let [event (impl/sdk-input-object
               {:type "agent.session.expired"
                :event-id "event_expired"
                :session {:id "sess_123" :created-at 1 :last-active-at 2
                          :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                          :metadata {} :object "agent_session" :status "expired"
                          :expires-after {:anchor "last_active_at" :minutes 15}}}
               AgentSessionEvent)
        event->map (implementation-var 'openai.beta.agents.sessions.events/event->map)]
    (is (= {:type :agent.session.expired
            :event-id "event_expired"
            :session {:id "sess_123" :status "expired"
                      :expires-after {:anchor "last_active_at" :minutes 15}}}
           (select-keys (update (event->map event) :session
                                #(select-keys % [:id :status :expires-after]))
                        [:type :event-id :session])))))
