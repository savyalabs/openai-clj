(ns openai.beta.agents.memory-stores-test
  (:refer-clojure :exclude [list update])
  (:require [clojure.test :refer [deftest is]]
            [openai.beta.agents.memory-stores :as stores]
            [openai.beta.agents.memory-stores.notes :as notes]
            [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.core JsonValue)
           (com.openai.models.beta.agents.memorystores MemoryStore MemoryStore$Metadata)
           (com.openai.models.beta.agents.memorystores.notes MemoryNote)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents MemoryStoreService)
           (com.openai.services.blocking.beta.agents.memorystores NoteService)))

(set! *warn-on-reflection* true)

(defn- client-for [store-service]
  (let [agents (proxy [AgentService] [] (memoryStores [] store-service))
        beta (proxy [BetaService] [] (agents [] agents))]
    (proxy [OpenAIClient] [] (beta [] beta))))

(deftest memory-store-builders-use-sdk-fields
  (let [create (#'stores/->create-params {:name "Facts" :metadata {:team "research"}})
        retrieve (#'stores/->retrieve-params "ms_123")
        update (#'stores/->update-params "ms_123" {:name "Renamed"})
        listed (#'stores/->list-params {:page "next" :limit 2})]
    (is (= "Facts" (.get (.name create))))
    (is (= "research" (.convert (get (._allProperties (.get (.metadata create))) "team") String)))
    (is (= "ms_123" (.get (.storeId retrieve))))
    (is (= "ms_123" (.get (.storeId update))))
    (is (= "Renamed" (.get (.name update))))
    (is (= "next" (.get (.page listed))))
    (is (= 2 (.get (.limit listed))))))

(deftest memory-store-and-note-round-trip-and-required-ids
  (let [metadata (-> (MemoryStore$Metadata/builder) (.putAdditionalProperty "team" (JsonValue/from "research")) .build)
        store (-> (MemoryStore/builder) (.id "ms_123") (.createdAt 12) (.metadata metadata) (.name "Facts") .build)
        note (-> (MemoryNote/builder) (.id "note_123") (.content "Remember this") (.createdAt 1) (.path "/facts") (.revision 2) (.updatedAt 3) .build)
        create (#'notes/->create-params "ms_123" {:content "Remember this" :path "/facts"})
        update (#'notes/->update-params "ms_123" "note_123" {:content "New" :expected-revision 2})]
    (is (= {:id "ms_123" :created-at 12 :metadata {:team "research"} :name "Facts"} (#'stores/store->map store)))
    (is (= {:id "note_123" :content "Remember this" :created-at 1 :path "/facts" :revision 2 :updated-at 3} (#'notes/note->map note)))
    (is (= "ms_123" (.get (.storeId create))))
    (is (= "New" (openai.impl/opt-get (.content update))))
    (is (= 2 (openai.impl/opt-get (.expectedRevision update))))
    (doseq [f [#(#'stores/->retrieve-params nil)
               #(#'stores/->update-params nil {})
               #(#'notes/->create-params nil {})
               #(#'notes/->retrieve-params "ms_123" nil)
               #(#'notes/->update-params "ms_123" nil {})
               #(#'notes/->list-params nil {})
               #(#'notes/->delete-params "ms_123" nil {})
               #(#'notes/->delete-params "ms_123" "note_123" {})]]
      (is (= :missing-key (:openai/error (try (f) nil (catch clojure.lang.ExceptionInfo e (ex-data e)))))))))

(deftest memory-store-and-note-public-functions-round-trip
  (let [metadata (-> (MemoryStore$Metadata/builder) (.putAdditionalProperty "team" (JsonValue/from "research")) .build)
        store (-> (MemoryStore/builder) (.id "ms_123") (.createdAt 12) (.metadata metadata) (.name "Facts") .build)
        note (-> (MemoryNote/builder) (.id "note_123") (.content "Remember this") (.createdAt 1) (.path "/facts") (.revision 2) (.updatedAt 3) .build)
        note-deleted (impl/sdk-input-object {:id "note_123" :deleted true}
                                            (Class/forName "com.openai.models.beta.agents.memorystores.notes.MemoryNoteDeleted"))
        note-service (proxy [NoteService] []
                       (create [_] note) (retrieve [_] note) (update [_] note) (delete [_] note-deleted) (list [_] nil))
        service (proxy [MemoryStoreService] []
                  (create [_] store) (retrieve [_] store) (update [_] store) (list [_] nil) (notes [] note-service))
        client (client-for service)
        expected-store {:id "ms_123" :created-at 12 :metadata {:team "research"} :name "Facts"}
        expected-note {:id "note_123" :content "Remember this" :created-at 1 :path "/facts" :revision 2 :updated-at 3}]
    (is (= expected-store (stores/create client {:name "Facts"})))
    (is (= expected-store (stores/retrieve client "ms_123")))
    (is (= expected-store (stores/update client "ms_123" {:name "Facts"})))
    (with-redefs [impl/all-pages (fn [_] [store])]
      (is (= [expected-store] (stores/list client))))
    (is (= expected-note (notes/create client "ms_123" {:content "Remember this" :path "/facts"})))
    (is (= expected-note (notes/retrieve client "ms_123" "note_123")))
    (is (= expected-note (notes/update client "ms_123" "note_123" {:content "Remember this" :expected-revision 2})))
    (is (= {:id "note_123" :deleted true} (notes/delete client "ms_123" "note_123" {:expected-revision 2})))
    (with-redefs [impl/all-pages (fn [_] [note])]
      (is (= [expected-note] (notes/list client "ms_123"))))))
