(ns openai.beta.agents.sessions.outcome-evaluations-test
  (:require [clojure.test :refer [deftest is]]
            [openai.beta.agents.sessions.outcome-evaluations :as evaluations]
            [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.core JsonValue)
           (com.openai.models.beta.agents.sessions.outcomeevaluations OutcomeEvaluation
                                                                      OutcomeEvaluationListPage
                                                                      OutcomeEvaluationListPageResponse
                                                                      OutcomeEvaluationListParams
                                                                      OutcomeEvaluationListParams$Order
                                                                      OutcomeEvaluationRetrieveParams)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents SessionService)
           (com.openai.services.blocking.beta.agents.sessions OutcomeEvaluationService)))

(defn- implementation-var [symbol]
  (try
    (requiring-resolve symbol)
    (catch java.io.FileNotFoundException _ nil)))

(defn- evaluation []
  (impl/sdk-input-object
   {:id "eval_123" :outcome-id "outcome_123" :session-id "sess_123"
    :status "completed" :verdict "pass" :iteration 1}
   OutcomeEvaluation))

(defn- client-for [^OutcomeEvaluationService outcome-evaluation-service]
  (let [sessions (proxy [SessionService] []
                   (outcomeEvaluations [] outcome-evaluation-service))
        agents (proxy [AgentService] []
                 (sessions [] sessions))
        beta (proxy [BetaService] []
               (agents [] agents))]
    (proxy [OpenAIClient] []
      (beta [] beta))))

(deftest outcome-evaluation-api-is-available
  (let [retrieve-params (implementation-var 'openai.beta.agents.sessions.outcome-evaluations/->retrieve-params)
        list-params (implementation-var 'openai.beta.agents.sessions.outcome-evaluations/->list-params)
        retrieve (implementation-var 'openai.beta.agents.sessions.outcome-evaluations/retrieve)
        list-evaluations (implementation-var 'openai.beta.agents.sessions.outcome-evaluations/list)]
    (is (some? retrieve-params))
    (is (some? list-params))
    (is (some? retrieve))
    (is (some? list-evaluations))))

(deftest outcome-evaluation-response-maps-enums-to-keywords
  (let [evaluation (evaluation)
        evaluation->map (implementation-var 'openai.beta.agents.sessions.outcome-evaluations/evaluation->map)]
    (is (= {:id "eval_123" :outcome-id "outcome_123" :session-id "sess_123"
            :status :completed :verdict :pass :iteration 1}
           (evaluation->map evaluation)))))

(deftest outcome-evaluation-operations-reach-sdk-service-with-params
  (let [retrieved (atom nil)
        listed (atom nil)
        service-ref (atom nil)
        response (-> (OutcomeEvaluationListPageResponse/builder)
                     (.data [(evaluation)])
                     (.firstId "eval_123")
                     (.hasMore false)
                     (.lastId "eval_123")
                     (.object_ (JsonValue/from "list"))
                     (.build))
        service (proxy [OutcomeEvaluationService] []
                  (retrieve [params]
                    (reset! retrieved params)
                    (evaluation))
                  (list [params]
                    (reset! listed params)
                    (-> (OutcomeEvaluationListPage/builder)
                        (.service ^OutcomeEvaluationService @service-ref)
                        (.params ^OutcomeEvaluationListParams params)
                        (.response response)
                        (.build))))
        _ (reset! service-ref service)
        client (client-for service)
        retrieve-params (evaluations/->retrieve-params "sess_123" "outcome_123" "eval_123")
        list-params (evaluations/->list-params
                     "sess_123" {:outcome-id "outcome_123" :after "eval_000"
                                  :limit 10 :order :desc})]
    (is (= "sess_123" (.sessionId ^OutcomeEvaluationRetrieveParams retrieve-params)))
    (is (= "outcome_123" (.outcomeId ^OutcomeEvaluationRetrieveParams retrieve-params)))
    (is (= "eval_123" (.get (.evaluationId ^OutcomeEvaluationRetrieveParams retrieve-params))))
    (is (= "outcome_123" (.get (.outcomeId ^OutcomeEvaluationListParams list-params))))
    (is (= "eval_000" (.get (.after ^OutcomeEvaluationListParams list-params))))
    (is (= 10 (.get (.limit ^OutcomeEvaluationListParams list-params))))
    (is (= "desc" (.asString ^OutcomeEvaluationListParams$Order
                               (.get (.order ^OutcomeEvaluationListParams list-params)))))
    (is (= :completed (:status (evaluations/retrieve client "sess_123" "outcome_123" "eval_123"))))
    (is (= "eval_123" (-> ^OutcomeEvaluationRetrieveParams @retrieved .evaluationId .get)))
    (is (= [{:id "eval_123" :outcome-id "outcome_123" :session-id "sess_123"
             :status :completed :verdict :pass :iteration 1}]
           (evaluations/list client "sess_123" {:outcome-id "outcome_123" :after "eval_000"
                                                  :limit 10 :order :desc})))
    (is (= "outcome_123" (-> ^OutcomeEvaluationListParams @listed .outcomeId .get)))))
