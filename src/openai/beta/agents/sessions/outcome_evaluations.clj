(ns openai.beta.agents.sessions.outcome-evaluations
  "Clojure wrapper for beta Agent Session outcome evaluations."
  (:refer-clojure :exclude [list])
  (:require [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.models.beta.agents.sessions.outcomeevaluations OutcomeEvaluation
                                                                      OutcomeEvaluationListPage
                                                                      OutcomeEvaluationListParams
                                                                      OutcomeEvaluationListParams$Builder
                                                                      OutcomeEvaluationListParams$Order
                                                                      OutcomeEvaluationRetrieveParams)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents SessionService)
           (com.openai.services.blocking.beta.agents.sessions OutcomeEvaluationService)))

(set! *warn-on-reflection* true)

(defn- outcome-evaluation-service ^OutcomeEvaluationService [^OpenAIClient client]
  (let [^BetaService beta (.beta client)
        ^AgentService agents (.agents beta)
        ^SessionService sessions (.sessions agents)]
    (.outcomeEvaluations sessions)))

(defn- require-ids! [session-id outcome-id]
  (when-not session-id (impl/missing-key! :session-id))
  (when-not outcome-id (impl/missing-key! :outcome-id)))

(defn ->retrieve-params ^OutcomeEvaluationRetrieveParams
  [^String session-id ^String outcome-id ^String evaluation-id]
  (require-ids! session-id outcome-id)
  (when-not evaluation-id (impl/missing-key! :evaluation-id))
  (-> (OutcomeEvaluationRetrieveParams/builder)
      (.sessionId session-id)
      (.outcomeId outcome-id)
      (.evaluationId evaluation-id)
      (.build)))

(defn ->list-params ^OutcomeEvaluationListParams
  [^String session-id {:keys [outcome-id after limit order]}]
  (when-not session-id (impl/missing-key! :session-id))
  (let [^OutcomeEvaluationListParams$Builder b (OutcomeEvaluationListParams/builder)]
    (.sessionId b session-id)
    (when outcome-id (.outcomeId b ^String outcome-id))
    (when after (.after b ^String after))
    (when limit (.limit b (long limit)))
    (when order (.order b (OutcomeEvaluationListParams$Order/of (impl/enum-name order))))
    (.build b)))

(defn- evaluation->map ^clojure.lang.IPersistentMap [^OutcomeEvaluation evaluation]
  (let [m (impl/sdk-object->clj evaluation)]
    (cond-> m
      (string? (:status m)) (update :status impl/->keyword)
      (string? (:verdict m)) (update :verdict impl/->keyword))))

(defn retrieve
  "Retrieve one Agent Session outcome evaluation."
  ^clojure.lang.IPersistentMap
  [^OpenAIClient client ^String session-id ^String outcome-id ^String evaluation-id]
  (impl/with-api-errors
    (evaluation->map
     (.retrieve (outcome-evaluation-service client)
                (->retrieve-params session-id outcome-id evaluation-id)))))

(defn list
  "List outcome evaluations for an Agent Session.

  `opts` accepts `:outcome-id`, `:after`, `:limit`, and `:order`."
  (^clojure.lang.IPersistentVector [^OpenAIClient client ^String session-id]
   (list client session-id {}))
  (^clojure.lang.IPersistentVector [^OpenAIClient client ^String session-id opts]
   (impl/with-api-errors
     (let [^OutcomeEvaluationListPage page
           (.list (outcome-evaluation-service client) (->list-params session-id opts))]
       (mapv evaluation->map (impl/all-pages page))))))
