(ns openai.beta.agents.history-stores-test
  (:refer-clojure :exclude [list update])
  (:require [clojure.test :refer [deftest is]]
            [openai.beta.agents.history-stores :as stores]
            [openai.beta.agents.history-stores.sessions :as sessions]
            [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.core JsonValue)
           (com.openai.models.beta.agents AgentSession)
           (com.openai.models.beta.agents.historystores HistoryStore HistoryStore$Metadata)
           (com.openai.services.blocking BetaService)
           (com.openai.services.blocking.beta AgentService)
           (com.openai.services.blocking.beta.agents HistoryStoreService)
           (com.openai.services.blocking.beta.agents.historystores SessionService)))

(set! *warn-on-reflection* true)

(defn- client-for [store-service]
  (let [agents (proxy [AgentService] [] (historyStores [] store-service))
        beta (proxy [BetaService] [] (agents [] agents))]
    (proxy [OpenAIClient] [] (beta [] beta))))

(deftest history-store-builders-use-sdk-fields
  (let [create (#'stores/->create-params {:name "Transcript" :metadata {:team "research"}})
        retrieve (#'stores/->retrieve-params "hs_123")
        update (#'stores/->update-params "hs_123" {:name "Renamed"})
        listed (#'stores/->list-params {:page "next" :limit 2})
        deleted (#'stores/->delete-params "hs_123")]
    (is (= "Transcript" (.get (.name create))))
    (is (= "research" (.convert (get (._allProperties (.get (.metadata create))) "team") String)))
    (is (= "hs_123" (.get (.storeId retrieve))))
    (is (= "hs_123" (.get (.storeId update))))
    (is (= "Renamed" (.get (.name update))))
    (is (= "next" (.get (.page listed))))
    (is (= 2 (.get (.limit listed))))
    (is (= "hs_123" (.get (.storeId deleted))))))

(deftest history-store-maps-and-required-ids
  (let [metadata (-> (HistoryStore$Metadata/builder) (.putAdditionalProperty "team" (JsonValue/from "research")) .build)
        store (-> (HistoryStore/builder) (.id "hs_123") (.createdAt 12) (.metadata metadata) (.name "Transcript") .build)]
    (is (= {:id "hs_123" :created-at 12 :metadata {:team "research"} :name "Transcript"}
           (#'stores/store->map store)))
    (doseq [f [#(#'stores/->retrieve-params nil)
               #(#'stores/->update-params nil {})
               #(#'stores/->delete-params nil)
               #(#'sessions/->list-params nil {})]]
      (is (= {:openai/error :missing-key :key :store-id}
             (try (f) nil (catch clojure.lang.ExceptionInfo e (ex-data e))))))))

(deftest history-store-public-functions-round-trip
  (let [metadata (-> (HistoryStore$Metadata/builder) (.putAdditionalProperty "team" (JsonValue/from "research")) .build)
        store (-> (HistoryStore/builder) (.id "hs_123") (.createdAt 12) (.metadata metadata) (.name "Transcript") .build)
        deleted (impl/sdk-input-object {:id "hs_123" :deleted true}
                                       (Class/forName "com.openai.models.beta.agents.historystores.HistoryStoreDeleted"))
        session (impl/sdk-input-object {:id "sess_123" :created-at 1 :last-active-at 2
                                        :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                                        :metadata {} :object "agent_session" :status "idle"}
                                       AgentSession)
        session-service (proxy [SessionService] [] (list [_] nil))
        service (proxy [HistoryStoreService] []
                  (create [_] store) (retrieve [_] store) (update [_] store) (delete [_] deleted)
                  (list [_] nil) (sessions [] session-service))
        client (client-for service)
        expected {:id "hs_123" :created-at 12 :metadata {:team "research"} :name "Transcript"}]
    (is (= expected (stores/create client {:name "Transcript"})))
    (is (= expected (stores/retrieve client "hs_123")))
    (is (= expected (stores/update client "hs_123" {:name "Transcript"})))
    (is (= {:id "hs_123" :deleted true} (stores/delete client "hs_123")))
    (with-redefs [impl/all-pages (fn [_] [store])]
      (is (= [expected] (stores/list client))))
    (with-redefs [impl/all-pages (fn [_] [session])]
      (is (= "sess_123" (:id (first (sessions/list client "hs_123"))))))))

(deftest history-store-session-output-includes-expires-after
  (let [session (impl/sdk-input-object
                 {:id "sess_123" :created-at 1 :last-active-at 2
                  :environment {:id "env_123" :status "ready" :type "openai_hosted"}
                  :metadata {} :object "agent_session" :status "idle"
                  :expires-after {:anchor "last_active_at" :minutes 15}}
                 AgentSession)]
    (is (= {:anchor :last-active-at :minutes 15}
           (:expires-after (#'sessions/session->map session))))))
