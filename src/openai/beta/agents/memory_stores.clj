(ns openai.beta.agents.memory-stores
  "Clojure wrapper for beta Agents memory stores."
  (:refer-clojure :exclude [list update])
  (:require [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.models.beta.agents.memorystores MemoryStore MemoryStoreCreateParams MemoryStoreCreateParams$Builder MemoryStoreCreateParams$Metadata MemoryStoreListParams MemoryStoreRetrieveParams MemoryStoreUpdateParams MemoryStoreUpdateParams$Builder MemoryStoreUpdateParams$Metadata)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents MemoryStoreService)))

(set! *warn-on-reflection* true)
(defn- memory-stores ^MemoryStoreService [^OpenAIClient client]
  (let [^BetaService beta (.beta client) ^AgentService agents (.agents beta)]
    (.memoryStores agents)))
(defn- ->create-params ^MemoryStoreCreateParams [{:keys [name metadata]}]
  (let [^MemoryStoreCreateParams$Builder b (MemoryStoreCreateParams/builder)
        ^MemoryStoreCreateParams$Metadata sdk-metadata (when metadata (impl/sdk-input-object metadata MemoryStoreCreateParams$Metadata))]
    (when name (.name b ^String name))
    (when sdk-metadata (.metadata b sdk-metadata)) (.build b)))
(defn- ->retrieve-params ^MemoryStoreRetrieveParams [store-id]
  (when-not store-id (impl/missing-key! :store-id))
  (-> (MemoryStoreRetrieveParams/builder) (.storeId ^String store-id) (.build)))
(defn- ->update-params ^MemoryStoreUpdateParams [store-id opts]
  (when-not store-id (impl/missing-key! :store-id))
  (let [^MemoryStoreUpdateParams$Builder b (MemoryStoreUpdateParams/builder)
        ^MemoryStoreUpdateParams$Metadata sdk-metadata (when-let [metadata (:metadata opts)] (impl/sdk-input-object metadata MemoryStoreUpdateParams$Metadata))]
    (.storeId b ^String store-id) (when-let [name (:name opts)] (.name b ^String name))
    (when sdk-metadata (.metadata b sdk-metadata)) (.build b)))
(defn- ->list-params ^MemoryStoreListParams [opts]
  (let [b (MemoryStoreListParams/builder)]
    (when-let [limit (:limit opts)] (.limit b (long limit)))
    (when-let [page (:page opts)] (.page b ^String page)) (.build b)))
(defn- store->map [^MemoryStore store] (impl/sdk-object->clj store))
(defn create [^OpenAIClient client opts] (impl/with-api-errors (store->map (.create (memory-stores client) (->create-params opts)))))
(defn retrieve [^OpenAIClient client store-id] (impl/with-api-errors (store->map (.retrieve (memory-stores client) (->retrieve-params store-id)))))
(defn update [^OpenAIClient client store-id opts] (impl/with-api-errors (store->map (.update (memory-stores client) (->update-params store-id opts)))))
(defn list
  ([^OpenAIClient client] (list client {}))
  ([^OpenAIClient client opts] (impl/with-api-errors (mapv store->map (impl/all-pages (.list (memory-stores client) (->list-params opts)))))))
