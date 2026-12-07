(ns openai.beta.agents.history-stores
  "Clojure wrapper for beta Agents history stores."
  (:refer-clojure :exclude [list update])
  (:require [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.models.beta.agents.historystores HistoryStore HistoryStoreCreateParams HistoryStoreCreateParams$Builder HistoryStoreCreateParams$Metadata HistoryStoreDeleteParams HistoryStoreListParams HistoryStoreRetrieveParams HistoryStoreUpdateParams HistoryStoreUpdateParams$Builder HistoryStoreUpdateParams$Metadata)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents HistoryStoreService)))

(set! *warn-on-reflection* true)

(defn- history-stores ^HistoryStoreService [^OpenAIClient client]
  (let [^BetaService beta (.beta client) ^AgentService agents (.agents beta)]
    (.historyStores agents)))

(defn- ->create-params ^HistoryStoreCreateParams [{:keys [name metadata]}]
  (let [^HistoryStoreCreateParams$Builder b (HistoryStoreCreateParams/builder)
        ^HistoryStoreCreateParams$Metadata sdk-metadata (when metadata (impl/sdk-input-object metadata HistoryStoreCreateParams$Metadata))]
    (when name (.name b ^String name))
    (when sdk-metadata (.metadata b sdk-metadata))
    (.build b)))
(defn- ->retrieve-params ^HistoryStoreRetrieveParams [store-id]
  (when-not store-id (impl/missing-key! :store-id))
  (-> (HistoryStoreRetrieveParams/builder) (.storeId ^String store-id) (.build)))
(defn- ->update-params ^HistoryStoreUpdateParams [store-id opts]
  (when-not store-id (impl/missing-key! :store-id))
  (let [^HistoryStoreUpdateParams$Builder b (HistoryStoreUpdateParams/builder)
        ^HistoryStoreUpdateParams$Metadata sdk-metadata (when-let [metadata (:metadata opts)] (impl/sdk-input-object metadata HistoryStoreUpdateParams$Metadata))]
    (.storeId b ^String store-id)
    (when-let [name (:name opts)] (.name b ^String name))
    (when sdk-metadata (.metadata b sdk-metadata))
    (.build b)))
(defn- ->list-params ^HistoryStoreListParams [opts]
  (let [b (HistoryStoreListParams/builder)]
    (when-let [limit (:limit opts)] (.limit b (long limit)))
    (when-let [page (:page opts)] (.page b ^String page)) (.build b)))
(defn- ->delete-params ^HistoryStoreDeleteParams [store-id]
  (when-not store-id (impl/missing-key! :store-id))
  (-> (HistoryStoreDeleteParams/builder) (.storeId ^String store-id) (.build)))
(defn- store->map [^HistoryStore store] (impl/sdk-object->clj store))

(defn create [^OpenAIClient client opts]
  (impl/with-api-errors (store->map (.create (history-stores client) (->create-params opts)))))
(defn retrieve [^OpenAIClient client store-id]
  (impl/with-api-errors (store->map (.retrieve (history-stores client) (->retrieve-params store-id)))))
(defn update [^OpenAIClient client store-id opts]
  (impl/with-api-errors (store->map (.update (history-stores client) (->update-params store-id opts)))))
(defn list
  ([^OpenAIClient client] (list client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors (mapv store->map (impl/all-pages (.list (history-stores client) (->list-params opts)))))))
(defn delete [^OpenAIClient client store-id]
  (impl/with-api-errors
    (let [response (.delete (history-stores client) (->delete-params store-id))]
      {:id (impl/opt-get (.id response)) :deleted (impl/opt-get (.deleted response))})))
