(ns openai.beta.agents.history-stores.sessions
  "Clojure wrapper for beta Agents history-store sessions."
  (:refer-clojure :exclude [list])
  (:require [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.models.beta.agents AgentSession)
           (com.openai.models.beta.agents.historystores.sessions SessionListPage SessionListParams)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents HistoryStoreService)
           (com.openai.services.blocking.beta.agents.historystores SessionService)))

(set! *warn-on-reflection* true)
(defn- sessions ^SessionService [^OpenAIClient client]
  (let [^BetaService beta (.beta client) ^AgentService agents (.agents beta)
        ^HistoryStoreService stores (.historyStores agents)]
    (.sessions stores)))
(defn- ->list-params ^SessionListParams [store-id opts]
  (when-not store-id (impl/missing-key! :store-id))
  (let [b (SessionListParams/builder)]
    (.storeId b ^String store-id)
    (when-let [limit (:limit opts)] (.limit b (long limit)))
    (when-let [page (:page opts)] (.page b ^String page)) (.build b)))
(defn- session->map [^AgentSession session]
  (let [m (impl/sdk-object->clj session)]
    (cond-> m
      (string? (get-in m [:expires-after :anchor]))
      (update-in [:expires-after :anchor] impl/->keyword))))
(defn list
  ([^OpenAIClient client store-id] (list client store-id {}))
  ([^OpenAIClient client store-id opts]
   (impl/with-api-errors
     (let [^SessionListPage page (.list (sessions client) (->list-params store-id opts))]
       (mapv session->map (impl/all-pages page))))))
