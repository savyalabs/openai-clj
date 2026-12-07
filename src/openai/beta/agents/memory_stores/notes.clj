(ns openai.beta.agents.memory-stores.notes
  "Clojure wrapper for beta Agents memory-store notes."
  (:refer-clojure :exclude [list update])
  (:require [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.models.beta.agents.memorystores.notes MemoryNote NoteCreateParams NoteDeleteParams NoteListParams NoteRetrieveParams NoteUpdateParams)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents MemoryStoreService)
           (com.openai.services.blocking.beta.agents.memorystores NoteService)))

(set! *warn-on-reflection* true)
(defn- notes ^NoteService [^OpenAIClient client]
  (let [^BetaService beta (.beta client) ^AgentService agents (.agents beta)
        ^MemoryStoreService stores (.memoryStores agents)]
    (.notes stores)))
(defn- required [m ks]
  (doseq [k ks] (when-not (get m k) (impl/missing-key! k))) m)
(defn- ->create-params ^NoteCreateParams [store-id opts]
  (let [{:keys [content path]} (required (assoc opts :store-id store-id) [:store-id :content :path])]
    (-> (NoteCreateParams/builder) (.storeId ^String store-id) (.content ^String content) (.path ^String path) (.build))))
(defn- ->retrieve-params ^NoteRetrieveParams [store-id note-id]
  (required {:store-id store-id :note-id note-id} [:store-id :note-id])
  (-> (NoteRetrieveParams/builder) (.storeId ^String store-id) (.noteId ^String note-id) (.build)))
(defn- ->update-params ^NoteUpdateParams [store-id note-id opts]
  (let [{:keys [content expected-revision]} (required (assoc opts :store-id store-id :note-id note-id) [:store-id :note-id :content :expected-revision])]
    (-> (NoteUpdateParams/builder) (.storeId ^String store-id) (.noteId ^String note-id) (.content ^String content) (.expectedRevision (long expected-revision)) (.build))))
(defn- ->list-params ^NoteListParams [store-id opts]
  (let [{:keys [after limit]} (required (assoc (select-keys opts [:after :limit]) :store-id store-id) [:store-id])
        b (NoteListParams/builder)]
    (.storeId b ^String store-id) (when after (.after b ^String after)) (when limit (.limit b (long limit))) (.build b)))
(defn- ->delete-params ^NoteDeleteParams [store-id note-id {:keys [expected-revision] :as opts}]
  (required (assoc opts :store-id store-id :note-id note-id)
            [:store-id :note-id :expected-revision])
  (-> (NoteDeleteParams/builder) (.storeId ^String store-id) (.noteId ^String note-id)
      (.expectedRevision (long expected-revision)) (.build)))
(defn- note->map [^MemoryNote note] (impl/sdk-object->clj note))
(defn create [^OpenAIClient client store-id opts] (impl/with-api-errors (note->map (.create (notes client) (->create-params store-id opts)))))
(defn retrieve [^OpenAIClient client store-id note-id] (impl/with-api-errors (note->map (.retrieve (notes client) (->retrieve-params store-id note-id)))))
(defn update [^OpenAIClient client store-id note-id opts] (impl/with-api-errors (note->map (.update (notes client) (->update-params store-id note-id opts)))))
(defn list
  ([^OpenAIClient client store-id] (list client store-id {}))
  ([^OpenAIClient client store-id opts] (impl/with-api-errors (mapv note->map (impl/all-pages (.list (notes client) (->list-params store-id opts)))))))
(defn delete [^OpenAIClient client store-id note-id opts]
  (impl/with-api-errors (let [response (.delete (notes client) (->delete-params store-id note-id opts))]
                          {:id (impl/opt-get (.id response)) :deleted (impl/opt-get (.deleted response))})))
