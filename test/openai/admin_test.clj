(ns openai.admin-test
  (:require [clojure.test :refer [deftest is]]
            [openai.admin :as admin]
            [openai.admin.projects :as projects]
            [openai.impl :as impl])
  (:import (com.openai.core JsonValue)
           (com.openai.client OpenAIClient)
           (com.openai.models.admin.organization OrganizationProfile)
           (com.openai.models.admin.organization.textwatermarking OrganizationTextWatermarking TextWatermarkingUpdateParams)
           (com.openai.models.admin.organization.apikeysettings OrganizationApiKeySettings)
           (com.openai.models.admin.organization.servicetiersettings OrganizationServiceTierSettings)
           (com.openai.models.admin.organization.adminapikeys AdminApiKeyCreateParams)
           (com.openai.models.admin.organization.auditlogs AuditLogListParams AuditLogListParams$EventType AuditLogListResponse AuditLogListResponse$Builder AuditLogListResponse$ExternalStorageRegistered AuditLogListResponse$Type)
           (com.openai.models.admin.organization.externalstorage CustomEndpointProvider ExternalStorageConfiguration ExternalStorageConfiguration$Status ExternalStorageCreateParams ExternalStorageDeleteParams ExternalStorageListParams ExternalStorageListParams$Order ExternalStorageRetrieveParams ExternalStorageValidateParams GcpExternalStorageProvider OciExternalStorageProvider)
           (com.openai.models.admin.organization.externalkeys ExternalKey ExternalKeyCreateParams ExternalKeyListParams)
           (com.openai.models.admin.organization.groups Group Group$Builder GroupCreateParams)
           (com.openai.models.admin.organization.groups.users UserCreateParams)
           (com.openai.models.admin.organization.invites Invite Invite$Builder Invite$Role Invite$Status)
           (com.openai.models.admin.organization.projects Project ProjectApiKeySpendLimit ProjectApiKeySpendLimit$Enforcement ProjectApiKeySpendLimit$Enforcement$Status ProjectCreateParams)
           (com.openai.models.admin.organization.projects.textwatermarking ProjectTextWatermarking)
           (com.openai.models.admin.organization.projects.apikeys ApiKeyListParams ApiKeyListParams$OwnerProjectAccess ApiKeyUpdateParams ApiKeyUpdateParams$SpendLimit ProjectApiKey ProjectApiKey$Owner ProjectApiKey$OwnerProjectAccess)
           (com.openai.models.admin.organization.projects.servicetiersettings ProjectOptionalServiceTier ProjectServiceTierSettings ProjectServiceTierSettings$Default ServiceTierSettingRetrieveParams ServiceTierSettingUpdateParams ServiceTierSettingUpdateParams$Default ServiceTierSettingUpdateParams$EnabledTiers)
           (com.openai.models.admin.organization.projects.ratelimits ProjectRateLimit RateLimitUpdateRateLimitParams)
           (com.openai.models.admin.organization.projects.serviceaccounts ProjectServiceAccount ServiceAccountCreateParams ServiceAccountCreateParams$SpendLimit ServiceAccountCreateResponse ServiceAccountCreateResponse$ApiKey ServiceAccountCreateResponse$Role)
           (com.openai.models.admin.organization.projects.serviceaccounts.apikeys ApiKeyCreateResponse)
           (com.openai.models.admin.organization.projects.users.roles RoleListResponse)
           (com.openai.models.admin.organization.projects.spendlimit ProjectSpendLimit ProjectSpendLimitDeleted ProjectSpendLimit$Currency ProjectSpendLimit$Interval ProjectSpendLimit$Enforcement ProjectSpendLimit$Enforcement$Status)
           (com.openai.models.admin.organization.spendlimit OrganizationSpendLimit OrganizationSpendLimitDeleted OrganizationSpendLimit$Currency OrganizationSpendLimit$Interval OrganizationSpendLimit$Enforcement OrganizationSpendLimit$Enforcement$Status)
           (com.openai.models.admin.organization.spendalerts OrganizationSpendAlert OrganizationSpendAlert$Currency OrganizationSpendAlert$Interval OrganizationSpendAlert$NotificationChannel)
           (com.openai.models.admin.organization.health.alertrules AlertRuleCreateParams AlertRuleUpdateParams AlertRuleListParams AlertRuleDeleteParams)
           (com.openai.models.admin.organization.health.alerts AlertRetrieveParams)
           (com.openai.models.admin.organization.workloadidentityproviders WorkloadIdentityProvider WorkloadIdentityProviderCreateParams WorkloadIdentityProviderListParams)
           (com.openai.models.admin.organization.workloadidentityproviders.federationrules FederationRule FederationRuleCreateParams FederationRuleListParams)
           (com.openai.models.admin.organization.webhooks OrganizationWebhookDeletion OrganizationWebhookEndpoint OrganizationWebhookEndpointWithSecret OrganizationWebhookEventTypeList OrganizationWebhookTestResult WebhookCreateParams WebhookDeleteParams WebhookListPage WebhookListParams WebhookRetrieveParams WebhookRotateSecretParams WebhookTestParams WebhookUpdateParams)
           (com.openai.models.admin.organization.usage UsageCompletionsParams UsageCostsParams UsageDecisionsParams
                                                      UsageWebSearchCallsParams
                                                      UsageDecisionsResponse$Data
                                                      UsageDecisionsResponse$Data$Result
                                                      UsageCompletionsResponse$Data
                                                      UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult
                                                      UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult$ApiSource
                                                      UsageWebSearchCallsResponse$Data$Result$OrganizationUsageWebSearchesResult
                                                      UsageWebSearchCallsResponse$Data$Result$OrganizationUsageWebSearchesResult$ApiSource
                                                      UsageCostsResponse$Data$Result$OrganizationCostsResult
                                                      UsageCostsResponse$Data$Result$OrganizationCostsResult$ApiSource)
           (com.openai.services.blocking AdminService)
           (com.openai.services.blocking.admin OrganizationService)
           (com.openai.services.blocking.admin.organization ApiKeySettingService ProjectService ServiceTierSettingService TextWatermarkingService WebhookService)
           (com.openai.services.blocking.admin.organization.webhooks EventTypeService)))
(set! *warn-on-reflection* true)

(defn- client-for-organization [organization]
  (let [admin-service (proxy [AdminService] [] (organization [] organization))]
    (proxy [OpenAIClient] [] (admin [] admin-service))))

(defn- opt [value]
  (impl/opt-get value))

(defn- admin-api [sym]
  (some-> (ns-resolve 'openai.admin sym) deref))

(defn- organization-webhook-endpoint []
  (impl/sdk-input-object
   {:id "we_123" :created-at 1 :event-types ["response.completed"] :name "primary"
    :object "organization.webhook" :signing-secret-hint "whsec_..." :updated-at 2
    :url "https://example.test/webhooks"}
   OrganizationWebhookEndpoint))

(defn- organization-webhook-endpoint-with-secret []
  (impl/sdk-input-object
   {:id "we_123" :created-at 1 :event-types ["response.completed"] :name "primary"
    :object "organization.webhook" :signing-secret "whsec_secret"
    :signing-secret-hint "whsec_..." :updated-at 2 :url "https://example.test/webhooks"}
   OrganizationWebhookEndpointWithSecret))

(deftest organization-webhook-params-and-sdk-wire-responses
  (let [create-params (admin-api '->organization-webhook-create-params)
        update-params (admin-api '->organization-webhook-update-params)
        retrieve-params (admin-api '->organization-webhook-retrieve-params)
        delete-params (admin-api '->organization-webhook-delete-params)
        rotate-params (admin-api '->organization-webhook-rotate-secret-params)
        test-params (admin-api '->organization-webhook-test-params)
        list-params (admin-api '->organization-webhook-list-params)
        endpoint->map (admin-api 'organization-webhook-endpoint->map)
        endpoint-with-secret->map (admin-api 'organization-webhook-endpoint-with-secret->map)
        deletion->map (admin-api 'organization-webhook-deletion->map)
        test-result->map (admin-api 'organization-webhook-test-result->map)]
    (if (every? some? [create-params update-params retrieve-params delete-params rotate-params test-params
                        list-params endpoint->map endpoint-with-secret->map deletion->map test-result->map])
      (let [^WebhookCreateParams create
        (create-params
         {:name "primary" :url "https://example.test/webhooks"
          :event-types [:response.completed :batch.completed]})
        ^WebhookUpdateParams update
        (update-params
         "we_123" {:name "secondary" :url "https://example.test/updated"
                   :event-types [:response.completed]})
        ^WebhookRetrieveParams retrieve (retrieve-params "we_123")
        ^WebhookDeleteParams delete (delete-params "we_123")
        ^WebhookRotateSecretParams rotate
        (rotate-params
         "we_123" {:keep-old-secret-active-for-24-hours true})
        ^WebhookTestParams test (test-params
                                 "we_123" {:event-type :response.completed})
        ^WebhookListParams list (list-params
                                 {:after "we_122" :limit 10 :order :desc})
        endpoint (organization-webhook-endpoint)
        endpoint-with-secret (organization-webhook-endpoint-with-secret)
        deletion (impl/sdk-input-object {:id "we_123" :deleted true :object "organization.webhook.deleted"}
                                        OrganizationWebhookDeletion)
        result (impl/sdk-input-object {:event-type "response.completed" :object "organization.webhook.test"
                                       :status-code 200 :success true :webhook-endpoint-id "we_123"}
                                      OrganizationWebhookTestResult)]
    (is (= ["response.completed" "batch.completed"] (opt (.eventTypes create))))
    (is (= "primary" (opt (.name create))))
    (is (= "https://example.test/webhooks" (opt (.url create))))
    (is (= "we_123" (opt (.webhookEndpointId update))))
    (is (= ["response.completed"] (opt (.eventTypes update))))
    (is (= "secondary" (opt (.name update))))
    (is (= "https://example.test/updated" (opt (.url update))))
    (is (= "we_123" (opt (.webhookEndpointId retrieve))))
    (is (= "we_123" (opt (.webhookEndpointId delete))))
    (is (= "we_123" (opt (.webhookEndpointId rotate))))
    (is (= "we_123" (opt (.webhookEndpointId test))))
    (is (true? (opt (.keepOldSecretActiveFor24Hours rotate))))
    (is (= "response.completed" (opt (.eventType test))))
    (is (= "we_122" (opt (.after list))))
    (is (= 10 (opt (.limit list))))
    (is (= "desc" (.asString ^com.openai.models.admin.organization.webhooks.WebhookListParams$Order
                               (opt (.order list)))))
    (is (= {:id "we_123" :created-at 1 :event-types ["response.completed"] :name "primary"
            :signing-secret-hint "whsec_..." :updated-at 2 :url "https://example.test/webhooks"}
           (endpoint->map endpoint)))
    (is (= "whsec_secret" (:signing-secret
                             (endpoint-with-secret->map endpoint-with-secret))))
    (is (= {:id "we_123" :deleted true}
           (deletion->map deletion)))
    (is (= {:event-type "response.completed" :status-code 200 :success true
            :webhook-endpoint-id "we_123"}
           (test-result->map result))))
      (is false "organization webhook parameter and response helpers are not implemented"))))

(deftest organization-webhook-public-functions-reach-sdk-services
  (let [create (admin-api 'create-organization-webhook)
        get (admin-api 'get-organization-webhook)
        update (admin-api 'update-organization-webhook)
        list-webhooks (admin-api 'list-organization-webhooks)
        delete (admin-api 'delete-organization-webhook)
        rotate (admin-api 'rotate-organization-webhook-secret)
        test-webhook (admin-api 'test-organization-webhook)
        list-event-types (admin-api 'list-organization-webhook-event-types)]
    (if (every? some? [create get update list-webhooks delete rotate test-webhook list-event-types])
      (let [calls (atom [])
        event-types (proxy [EventTypeService] []
                      (list [params]
                        (swap! calls conj [:event-types params])
                        (impl/sdk-input-object {:data ["response.completed" "batch.completed"]
                                                :object "list"}
                                               OrganizationWebhookEventTypeList)))
        service-ref (atom nil)
        service (proxy [WebhookService] []
                  (create [params] (swap! calls conj [:create params]) (organization-webhook-endpoint-with-secret))
                  (retrieve [params] (swap! calls conj [:retrieve params]) (organization-webhook-endpoint))
                  (update [params] (swap! calls conj [:update params]) (organization-webhook-endpoint))
                  (delete [params]
                    (swap! calls conj [:delete params])
                    (impl/sdk-input-object {:id "we_123" :deleted true :object "organization.webhook.deleted"}
                                           OrganizationWebhookDeletion))
                  (rotateSecret [params] (swap! calls conj [:rotate-secret params]) (organization-webhook-endpoint-with-secret))
                  (test [params]
                    (swap! calls conj [:test params])
                    (impl/sdk-input-object {:event-type "response.completed" :object "organization.webhook.test"
                                            :status-code 200 :success true :webhook-endpoint-id "we_123"}
                                           OrganizationWebhookTestResult))
                  (list [params]
                    (swap! calls conj [:list params])
                    (-> (WebhookListPage/builder) (.service @service-ref) (.params params)
                        (.response (impl/sdk-input-object
                                    {:data [(impl/sdk-object->clj (organization-webhook-endpoint))]
                                     :first-id "we_123" :has-more false :last-id "we_123" :object "list"}
                                    (Class/forName "com.openai.models.admin.organization.webhooks.WebhookListPageResponse")))
                        (.build)))
                  (eventTypes [] event-types))
        _ (reset! service-ref service)
        organization (proxy [OrganizationService] [] (webhooks [] service))
        client (client-for-organization organization)]
    (is (= "whsec_secret" (:signing-secret
                             (create
                              client {:name "primary" :url "https://example.test/webhooks"
                                      :event-types [:response.completed]}))))
    (is (= "we_123" (:id (get client "we_123"))))
    (is (= "primary" (:name (update
                               client "we_123" {:name "primary" :url "https://example.test/webhooks"
                                                :event-types [:response.completed]}))))
    (is (= [{:id "we_123" :created-at 1 :event-types ["response.completed"] :name "primary"
            :signing-secret-hint "whsec_..." :updated-at 2 :url "https://example.test/webhooks"}]
           (list-webhooks client {:after "we_122" :limit 10 :order :desc})))
    (is (= {:id "we_123" :deleted true}
           (delete client "we_123")))
    (is (= "whsec_secret" (:signing-secret
                             (rotate
                              client "we_123" {:keep-old-secret-active-for-24-hours true}))))
    (is (= {:event-type "response.completed" :status-code 200 :success true :webhook-endpoint-id "we_123"}
           (test-webhook client "we_123" {:event-type :response.completed})))
    (is (= ["response.completed" "batch.completed"]
           (list-event-types client)))
    (is (= [:create :retrieve :update :list :delete :rotate-secret :test :event-types]
           (mapv first @calls))))
      (is false "organization webhook public functions are not implemented"))))

(deftest text-watermarking-builds-all-update-params
  (let [^TextWatermarkingUpdateParams organization
        (#'admin/->organization-text-watermarking-update-params
         {:enabled-model-ids ["gpt-5" "gpt-5-mini"]})
        project (#'admin/->project-text-watermarking-update-params
                 "proj_123" {:enabled-model-ids ["gpt-5"] :source :project-override})
        retrieve (#'admin/->project-text-watermarking-retrieve-params "proj_123")]
    (is (= ["gpt-5" "gpt-5-mini"] (impl/opt-get (.enabledModelIds organization))))
    (is (= "proj_123" (impl/opt-get (.projectId project))))
    (is (= ["gpt-5"] (impl/opt-get (.enabledModelIds project))))
    (is (= "project_override" (str (impl/opt-get (.source project)))))
    (is (= "proj_123" (impl/opt-get (.projectId retrieve))))))

(deftest text-watermarking-public-functions-reach-sdk-services
  (let [organization-result (impl/sdk-input-object
                             {:object "organization.text_watermarking"
                              :enabled-model-ids ["gpt-5"]}
                             OrganizationTextWatermarking)
        project-result (impl/sdk-input-object
                        {:object "project.text_watermarking" :enabled-model-ids ["gpt-5-mini"]
                         :source "project_override"}
                        ProjectTextWatermarking)
        organization-update (atom nil)
        project-retrieve (atom nil)
        project-update (atom nil)
        organization-watermarking (proxy [TextWatermarkingService] []
                                  (retrieve [] organization-result)
                                  (update [params] (reset! organization-update params) organization-result))
        project-watermarking (proxy [com.openai.services.blocking.admin.organization.projects.TextWatermarkingService] []
                             (retrieve [params] (reset! project-retrieve params) project-result)
                             (update [params] (reset! project-update params) project-result))
        projects (proxy [ProjectService] []
                   (textWatermarking [] project-watermarking))
        organization (proxy [OrganizationService] []
                       (textWatermarking [] organization-watermarking)
                       (projects [] projects))
        client (client-for-organization organization)]
    (is (= {:object "organization.text_watermarking" :enabled-model-ids ["gpt-5"]}
           (admin/get-organization-text-watermarking client)))
    (is (= {:object "organization.text_watermarking" :enabled-model-ids ["gpt-5"]}
           (admin/update-organization-text-watermarking client {:enabled-model-ids ["gpt-5"]})))
    (is (= ["gpt-5"] (impl/opt-get (.enabledModelIds @organization-update))))
    (is (= {:object "project.text_watermarking" :enabled-model-ids ["gpt-5-mini"]
            :source :project-override}
           (admin/get-project-text-watermarking client "proj_123")))
    (is (= "proj_123" (impl/opt-get (.projectId @project-retrieve))))
    (is (= {:object "project.text_watermarking" :enabled-model-ids ["gpt-5-mini"]
            :source :project-override}
           (admin/update-project-text-watermarking
            client "proj_123" {:enabled-model-ids ["gpt-5-mini"] :source :project-override})))
    (is (= "proj_123" (impl/opt-get (.projectId @project-update))))
    (is (= ["gpt-5-mini"] (impl/opt-get (.enabledModelIds @project-update))))
    (is (= "project_override" (str (impl/opt-get (.source @project-update)))))))

(deftest organization-settings-build-new-sdk-params
  (let [p (#'admin/->organization-update-params {:description "Research" :title "Lab"})
        keys (#'admin/->api-key-settings-update-params
              {:creation {:service-account-keys {:allowed true}
                          :user-owned-project-keys {:allowed false}}})
        tiers (#'admin/->service-tier-settings-update-params {:enabled-tiers [:flex :ultrafast]})]
    (is (= "Research" (-> p .body opt .asDescriptionUpdate .description opt)))
    (is (true? (-> keys .creation opt .serviceAccountKeys opt .allowed opt)))
    (is (false? (-> keys .creation opt .userOwnedProjectKeys opt .allowed opt)))
    (is (= ["flex" "ultrafast"]
           (mapv str (-> tiers .enabledTiers opt .asProjectOptionalService))))))

(deftest organization-settings-require-update-values
  (is (thrown? clojure.lang.ExceptionInfo (#'admin/->organization-update-params {})))
  (is (thrown? clojure.lang.ExceptionInfo
               (#'admin/->service-tier-settings-update-params {}))))

(deftest organization-settings-public-functions-round-trip-kebab-maps
  (let [profile (-> (OrganizationProfile/builder) (.id "org_123") (.createdAt 1)
                    (.name "Research") (.description "Labs") (.title "AI") (.personal false)
                    (.object_ (JsonValue/from "organization")) (.build))
        api-settings (impl/sdk-input-object
                      {:creation {:service-account-keys {:allowed true}
                                  :user-owned-project-keys {:allowed false}}}
                      OrganizationApiKeySettings)
        tiers (-> (OrganizationServiceTierSettings/builder)
                  (.enabledTiersOfProjectOptionalService
                   [(ProjectOptionalServiceTier/of "flex")])
                  (.object_ (JsonValue/from "organization.service_tier_settings")) (.build))
        api-service (proxy [ApiKeySettingService] []
                      (retrieve [] api-settings) (update [_] api-settings))
        tier-service (proxy [ServiceTierSettingService] []
                       (retrieve [] tiers) (update [_] tiers))
        organization (proxy [OrganizationService] []
                       (retrieve [] profile) (update [_] profile)
                       (apiKeySettings [] api-service) (serviceTierSettings [] tier-service))
        client (client-for-organization organization)]
    (is (= {:id "org_123" :created-at 1 :name "Research" :description "Labs"
            :title "AI" :personal false}
           (admin/get-organization client)))
    (is (= {:id "org_123" :created-at 1 :name "Research" :description "Labs"
            :title "AI" :personal false}
           (admin/update-organization client {:title "AI"})))
    (is (= {:creation {:service-account-keys {:allowed true}
                       :user-owned-project-keys {:allowed false}}}
           (admin/get-api-key-settings client)))
    (is (= {:creation {:service-account-keys {:allowed true}
                       :user-owned-project-keys {:allowed false}}}
           (admin/update-api-key-settings client {:creation {:service-account-keys {:allowed true}}})))
    (is (= {:enabled-tiers [:flex]} (admin/get-service-tier-settings client)))
    (is (= {:enabled-tiers [:flex]}
           (admin/update-service-tier-settings client {:enabled-tiers [:flex]})))))

(deftest new-usage-group-by-values-reach-sdk-builders
  (is (= ["completion_window"]
         (mapv str (impl/opt-get (.groupBy (#'admin/->usage-completions-params
                                             {:start-time 1 :group-by [:completion-window]}))))))
  (is (= ["completion_window"]
         (mapv str (impl/opt-get (.groupBy (#'admin/->usage-costs-params
                                             {:start-time 1 :group-by [:completion-window]})))))))

(deftest every-usage-kind-maps-completion-window-results
  (let [result-classes ["UsageAudioSpeechesResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageAudioTranscriptionsResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageCodeInterpreterSessionsResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageCostsResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageEmbeddingsResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageFileSearchCallsResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageImagesResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageModerationsResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageVectorStoresResponse$Data$Result$OrganizationUsageCompletionsResult"
                        "UsageWebSearchCallsResponse$Data$Result$OrganizationUsageCompletionsResult"]
        mapper (some-> (ns-resolve 'openai.admin 'usage-completion-window-result->map) deref)]
    (is (fn? mapper))
    (doseq [class-name result-classes]
      (let [result (impl/sdk-input-object
                    {:input-tokens 1 :num-model-requests 2 :output-tokens 3
                     :completion-window "2h"}
                    (Class/forName (str "com.openai.models.admin.organization.usage." class-name)))]
        (is (= :2h (:completion-window (mapper result))) class-name)))))

(deftest external-key-create-aws-builds-params
  (let [^ExternalKeyCreateParams p (#'admin/->external-key-create-params
                                     {:type :aws :name "key" :external-id "id"
                                      :kms-arn "arn:kms" :role-arn "arn:role"
                                      :purpose :ekm})
        body (.body p)]
    (is (.isAws body))
    (is (= "key" (opt (.name (.asAws body)))))
    (is (= "arn:role" (opt (.roleArn (.asAws body)))))))

(deftest external-key-create-azure-builds-params
  (let [^ExternalKeyCreateParams p (#'admin/->external-key-create-params
                                     {:type :azure :name "key" :key-name "master"
                                      :tenant-id "tenant" :vault-uri "https://vault"})
        body (.body p)]
    (is (.isAzure body))
    (is (= "master" (opt (.keyName (.asAzure body)))))
    (is (= "tenant" (opt (.tenantId (.asAzure body)))))))

(deftest external-key-create-gcp-builds-params
  (let [^ExternalKeyCreateParams p (#'admin/->external-key-create-params
                                     {:type :gcp :name "key" :audience "aud"
                                      :kms-key-location "us" :kms-key-name "key"
                                      :kms-key-ring-name "ring" :kms-project-id "project"
                                      :workload-identity-pool-id "pool"
                                      :workload-identity-project-number "123"
                                      :workload-identity-provider-id "provider"})
        body (.body p)]
    (is (.isGcp body))
    (is (= "project" (opt (.kmsProjectId (.asGcp body)))))
    (is (= "pool" (opt (.workloadIdentityPoolId (.asGcp body)))))))

(deftest external-key-create-oci-builds-params
  (let [^ExternalKeyCreateParams p (#'admin/->external-key-create-params
                                     {:type :oci :name "key" :key-ocid "ocid1.key"
                                      :vault-ocid "ocid1.vault" :region "us-ashburn-1"
                                      :key-version-ocid "ocid1.version" :purpose :ekm})
        body (.body p)]
    (is (.isOci body))
    (is (= "ocid1.key" (opt (.keyOcid (.asOci body)))))
    (is (= "ocid1.vault" (opt (.vaultOcid (.asOci body)))))))

(deftest external-key-create-requires-type
  (is (= {:openai/error :missing-key :key :type}
         (try (#'admin/->external-key-create-params {})
              (catch clojure.lang.ExceptionInfo e (ex-data e))))))

(deftest external-key-validate-round-trips
  (let [key (impl/sdk-input-object
             {:id "ek_1" :api-project-ids ["proj_1"] :created-at 1 :name "key"
              :object "external_key" :type "aws" :workspace-id "ws_1"
              :purpose "ekm" :role-arn "arn:role"}
             ExternalKey)]
    (is (= {:id "ek_1" :api-project-ids ["proj_1"] :created-at 1 :name "key"
            :object "external_key" :type "aws" :workspace-id "ws_1"
            :purpose :ekm :role-arn "arn:role"}
           (#'admin/external-key->map key)))))

(deftest external-key-list-builds-params
  (let [^ExternalKeyListParams p (#'admin/->external-key-list-params
                                    {:after "ek_1" :limit 10 :order :asc :purpose :psp-decryption})]
    (is (= "ek_1" (impl/opt-get (.after p))))
    (is (= 10 (impl/opt-get (.limit p))))
    (is (= "asc" (str (impl/opt-get (.order p)))))
    (is (= "psp_decryption" (str (impl/opt-get (.purpose p)))))))

(deftest workload-identity-provider-operations-are-exposed
  (doseq [sym '[workload-identity-provider-create
                workload-identity-provider-retrieve
                workload-identity-provider-update
                workload-identity-provider-delete
                workload-identity-provider-list
                federation-rule-create
                federation-rule-retrieve
                federation-rule-update
                federation-rule-delete
                federation-rule-list]]
    (is (fn? (some-> (ns-resolve 'openai.admin sym) deref))
        (str sym " should be callable"))))

(deftest workload-identity-provider-create-builds-params
  (let [^WorkloadIdentityProviderCreateParams p
        (#'admin/->workload-identity-provider-create-params
         {:audience "api://openai" :issuer "https://issuer.example" :name "production"
          :type :oidc :enabled true :attribute-transformations [{:claim "sub" :attribute "subject"}]
          :verification {:type :discovery}})]
    (is (= "api://openai" (opt (.audience p))))
    (is (= "https://issuer.example" (opt (.issuer p))))
    (is (= "production" (opt (.name p))))
    (is (true? (impl/opt-get (.enabled p))))
    (is (= 1 (count (impl/opt-get (.attributeTransformations p)))))))

(deftest workload-identity-provider-create-requires-fields
  (doseq [req [{} {:audience "a"} {:audience "a" :issuer "i"}
               {:audience "a" :issuer "i" :name "n"}]]
    (is (thrown? clojure.lang.ExceptionInfo
                 (#'admin/->workload-identity-provider-create-params req)))))

(deftest workload-identity-provider-round-trips
  (let [provider (impl/sdk-input-object
                  {:id "wip_1" :audience "api://openai" :attribute-transformations []
                   :created-at 1 :enabled true :issuer "https://issuer.example" :name "production"
                   :object "workload_identity_provider" :type "oidc" :updated-at 2
                   :verification {:type "discovery"}}
                  WorkloadIdentityProvider)]
    (is (= {:id "wip_1" :audience "api://openai" :attribute-transformations []
            :created-at 1 :enabled true :issuer "https://issuer.example" :name "production"
            :object "workload_identity_provider" :type :oidc :updated-at 2
            :verification {:type :discovery}}
           (#'admin/workload-identity-provider->map provider)))))

(deftest workload-identity-provider-list-builds-params
  (let [^WorkloadIdentityProviderListParams p
        (#'admin/->workload-identity-provider-list-params {:after "wip_1" :limit 10 :order :asc})]
    (is (= "wip_1" (impl/opt-get (.after p))))
    (is (= 10 (impl/opt-get (.limit p))))
    (is (= "asc" (str (impl/opt-get (.order p)))))))

(deftest workload-identity-provider-retrieve-update-and-delete-build-params
  (let [retrieve (#'admin/->workload-identity-provider-retrieve-params "wip_1")
        update (#'admin/->workload-identity-provider-update-params "wip_1" {:name "renamed"})
        delete (#'admin/->workload-identity-provider-delete-params "wip_1")]
    (is (= "wip_1" (impl/opt-get (.workloadIdentityProviderId retrieve))))
    (is (= "wip_1" (impl/opt-get (.workloadIdentityProviderId update))))
    (is (= "renamed" (impl/opt-get (.name update))))
    (is (= "wip_1" (impl/opt-get (.workloadIdentityProviderId delete))))))

(deftest workload-identity-provider-resource-operations-require-id
  (doseq [f [#'admin/->workload-identity-provider-retrieve-params
             #'admin/->workload-identity-provider-delete-params]]
    (is (thrown? clojure.lang.ExceptionInfo (f nil))))
  (is (thrown? clojure.lang.ExceptionInfo
               (#'admin/->workload-identity-provider-update-params nil {}))))

(deftest federation-rule-create-builds-params
  (let [^FederationRuleCreateParams p
        (#'admin/->federation-rule-create-params
         "wip_1" {:attribute-matchers {:subject "user@example.com"}
                  :project-id "proj_1" :service-account-id "svc_1"
                  :enabled true :permissions {:type :restricted :scopes ["responses.write"]}})]
    (is (= "wip_1" (impl/opt-get (.workloadIdentityProviderId p))))
    (is (= "proj_1" (opt (.projectId p))))
    (is (= "svc_1" (opt (.serviceAccountId p))))
    (is (true? (impl/opt-get (.enabled p))))))

(deftest federation-rule-create-requires-fields
  (doseq [req [{} {:attribute-matchers {}} {:attribute-matchers {} :project-id "proj_1"}]]
    (is (thrown? clojure.lang.ExceptionInfo
                 (#'admin/->federation-rule-create-params "wip_1" req))))
  (is (thrown? clojure.lang.ExceptionInfo
               (#'admin/->federation-rule-create-params nil {}))))

(deftest federation-rule-round-trips
  (let [rule (impl/sdk-input-object
              {:id "rule_1" :attribute-matchers {:subject "user@example.com"}
               :created-at 1 :enabled true :name "production" :object "federation_rule"
               :permissions {:type "restricted" :scopes ["responses.write"]}
               :project-id "proj_1" :service-account-id "svc_1" :updated-at 2
               :workload-identity-provider-id "wip_1"}
              FederationRule)]
    (is (= {:id "rule_1" :attribute-matchers {:subject "user@example.com"}
            :created-at 1 :enabled true :name "production" :object "federation_rule"
            :permissions {:type :restricted :scopes ["responses.write"]}
            :project-id "proj_1" :service-account-id "svc_1" :updated-at 2
            :workload-identity-provider-id "wip_1"}
           (#'admin/federation-rule->map rule)))))

(deftest federation-rule-list-builds-params
  (let [^FederationRuleListParams p
        (#'admin/->federation-rule-list-params "wip_1"
                                                {:after "rule_1" :limit 10 :order :desc
                                                 :service-account-id "svc_1"})]
    (is (= "wip_1" (impl/opt-get (.workloadIdentityProviderId p))))
    (is (= "rule_1" (impl/opt-get (.after p))))
    (is (= 10 (impl/opt-get (.limit p))))
    (is (= "desc" (str (impl/opt-get (.order p)))))
    (is (= "svc_1" (impl/opt-get (.serviceAccountId p))))))

(deftest federation-rule-retrieve-update-and-delete-build-params
  (let [retrieve (#'admin/->federation-rule-retrieve-params "wip_1" "rule_1")
        update (#'admin/->federation-rule-update-params "wip_1" "rule_1" {:enabled false})
        delete (#'admin/->federation-rule-delete-params "wip_1" "rule_1")]
    (is (= "wip_1" (.workloadIdentityProviderId retrieve)))
    (is (= "rule_1" (impl/opt-get (.workloadIdentityFederationRuleId retrieve))))
    (is (= "wip_1" (.workloadIdentityProviderId update)))
    (is (false? (impl/opt-get (.enabled update))))
    (is (= "rule_1" (impl/opt-get (.workloadIdentityFederationRuleId delete))))))

(deftest federation-rule-resource-operations-require-ids
  (doseq [f [#'admin/->federation-rule-retrieve-params
             #'admin/->federation-rule-delete-params]]
    (is (thrown? clojure.lang.ExceptionInfo (f nil "rule_1")))
    (is (thrown? clojure.lang.ExceptionInfo (f "wip_1" nil))))
  (is (thrown? clojure.lang.ExceptionInfo
               (#'admin/->federation-rule-update-params nil "rule_1" {})))
  (is (thrown? clojure.lang.ExceptionInfo
               (#'admin/->federation-rule-update-params "wip_1" nil {}))))
(deftest translates-project-create
  (let [^ProjectCreateParams p (#'admin/->project-create-params
                                 {:name "research" :external-key-id "ext_123"
                                  :geography "au" :residency :au-storage-processing})]
    (is (= "research" (opt (.name p))))
    (is (= "ext_123" (impl/opt-get (.externalKeyId p))))
    (is (= "au" (impl/opt-get (.geography p))))
    (is (= "au_storage_processing" (.asString (impl/opt-get (.residency p)))))))

(deftest converts-project-present-only
  (let [project (-> (Project/builder) (.id "proj_1") (.createdAt 123)
                    (.name "Research") (.status "active") (.build))]
    (is (= {:id "proj_1" :created-at 123 :name "Research" :status "active"}
           (#'admin/project->map project)))))

(deftest converts-spend-alert
  (let [channel (-> (OrganizationSpendAlert$NotificationChannel/builder)
                    (.recipients ["ops@example.com"]) (.type (com.openai.core.JsonValue/from "email")) (.build))
        alert (-> (OrganizationSpendAlert/builder) (.id "alert_1")
                  (.currency (OrganizationSpendAlert$Currency/of "usd"))
                  (.interval (OrganizationSpendAlert$Interval/of "monthly"))
                  (.notificationChannel channel) (.thresholdAmount 1000) (.build))]
    (is (= {:id "alert_1" :currency :usd :interval :monthly
            :notification-channel {:recipients ["ops@example.com"] :type "email"}
            :threshold-amount 1000}
           (#'admin/spend-alert->map alert)))))

(deftest converts-organization-spend-limit
  (let [enforcement (-> (OrganizationSpendLimit$Enforcement/builder)
                        (.status (OrganizationSpendLimit$Enforcement$Status/of "enforcing")) (.build))
        limit (-> (OrganizationSpendLimit/builder) (.currency (OrganizationSpendLimit$Currency/of "usd"))
                  (.enforcement enforcement) (.interval (OrganizationSpendLimit$Interval/of "month"))
                  (.thresholdAmount 2500) (.build))
        deleted (-> (OrganizationSpendLimitDeleted/builder) (.deleted true) (.build))
        f (some-> (ns-resolve 'openai.admin 'spend-limit->map) deref)
        deleted-f (some-> (ns-resolve 'openai.admin 'spend-limit-deleted->map) deref)]
    (is (= {:currency :usd :enforcement :enforcing :interval :month :threshold-amount 2500}
           (f limit)))
    (is (= {:deleted true} (deleted-f deleted)))))

(deftest builds-organization-spend-limit-update-params
  (let [f (some-> (ns-resolve 'openai.admin '->spend-limit-update-params) deref)
        ^com.openai.models.admin.organization.spendlimit.SpendLimitUpdateParams p
        (f {:currency :usd :interval :month :threshold-amount 2500
            :notification-channel {:recipients ["ops@example.com"]
                                   :subject-prefix "OpenAI spend"}})]
    (is (= :usd (impl/->keyword (opt (.currency p)))))
    (is (= :month (impl/->keyword (opt (.interval p)))))
    (is (= 2500 (opt (.thresholdAmount p))))
    (is (= ["ops@example.com"] (vec (impl/opt-get (.recipients (impl/opt-get (.notificationChannel p)))))))
    (is (= "OpenAI spend" (impl/opt-get (.subjectPrefix (impl/opt-get (.notificationChannel p))))))))

(deftest maps-organization-spend-limit-notification-channel
  (let [channel (-> (com.openai.models.admin.organization.spendlimit.OrganizationSpendLimit$NotificationChannel/builder)
                    (.recipients ["ops@example.com"])
                    (.subjectPrefix "OpenAI spend")
                    (.build))
        limit (-> (OrganizationSpendLimit/builder)
                  (.currency (OrganizationSpendLimit$Currency/of "usd"))
                  (.enforcement (-> (OrganizationSpendLimit$Enforcement/builder)
                                    (.status (OrganizationSpendLimit$Enforcement$Status/of "enforcing"))
                                    (.build)))
                  (.interval (OrganizationSpendLimit$Interval/of "month"))
                  (.notificationChannel channel)
                  (.thresholdAmount 2500)
                  (.build))]
    (is (= {:recipients ["ops@example.com"] :subject-prefix "OpenAI spend"}
           (:notification-channel (#'admin/spend-limit->map limit))))))

(deftest converts-project-spend-limit
  (let [enforcement (-> (ProjectSpendLimit$Enforcement/builder)
                        (.status (ProjectSpendLimit$Enforcement$Status/of "inactive")) (.build))
        limit (-> (ProjectSpendLimit/builder) (.currency (ProjectSpendLimit$Currency/of "usd"))
                  (.enforcement enforcement) (.interval (ProjectSpendLimit$Interval/of "month"))
                  (.thresholdAmount 3500) (.build))
        deleted (-> (ProjectSpendLimitDeleted/builder) (.deleted true) (.build))
        f (some-> (ns-resolve 'openai.admin.projects 'spend-limit->map) deref)
        deleted-f (some-> (ns-resolve 'openai.admin.projects 'spend-limit-deleted->map) deref)]
    (is (= {:currency :usd :enforcement :inactive :interval :month :threshold-amount 3500} (f limit)))
    (is (= {:deleted true} (deleted-f deleted)))))

(deftest builds-project-spend-limit-update-params
  (let [f (some-> (ns-resolve 'openai.admin.projects '->spend-limit-update-params) deref)
        ^com.openai.models.admin.organization.projects.spendlimit.SpendLimitUpdateParams p
        (f "proj_1" {:currency :usd :interval :month :threshold-amount 3500
                      :notification-channel {:recipients ["ops@example.com"]
                                             :subject-prefix "OpenAI spend"}})]
    (is (= "proj_1" (impl/opt-get (.projectId p))))
    (is (= :usd (impl/->keyword (opt (.currency p)))))
    (is (= :month (impl/->keyword (opt (.interval p)))))
    (is (= 3500 (opt (.thresholdAmount p))))
    (is (= ["ops@example.com"] (vec (impl/opt-get (.recipients (impl/opt-get (.notificationChannel p)))))))
    (is (= "OpenAI spend" (impl/opt-get (.subjectPrefix (impl/opt-get (.notificationChannel p))))))))

(deftest maps-project-spend-limit-notification-channel
  (let [channel (-> (com.openai.models.admin.organization.projects.spendlimit.ProjectSpendLimit$NotificationChannel/builder)
                    (.recipients ["ops@example.com"])
                    (.subjectPrefix "OpenAI spend")
                    (.build))
        limit (-> (ProjectSpendLimit/builder)
                  (.currency (ProjectSpendLimit$Currency/of "usd"))
                  (.enforcement (-> (ProjectSpendLimit$Enforcement/builder)
                                    (.status (ProjectSpendLimit$Enforcement$Status/of "inactive"))
                                    (.build)))
                  (.interval (ProjectSpendLimit$Interval/of "month"))
                  (.notificationChannel channel)
                  (.thresholdAmount 3500)
                  (.build))]
    (is (= {:recipients ["ops@example.com"] :subject-prefix "OpenAI spend"}
           (:notification-channel (#'projects/spend-limit->map limit))))))

(deftest builds-service-account-api-key-create-params
  (let [f (some-> (ns-resolve 'openai.admin.projects '->service-account-api-key-create-params) deref)
        ^com.openai.models.admin.organization.projects.serviceaccounts.apikeys.ApiKeyCreateParams p
        (f "proj_1" "svc_1" {:name "deploy"
                              :scopes ["api.responses.write"]
                              :expires-in-seconds 3600})]
    (is (= "proj_1" (.projectId p)))
    (is (= "svc_1" (impl/opt-get (.serviceAccountId p))))
    (is (= 3600 (impl/opt-get (.expiresInSeconds p))))
    (is (= "deploy" (impl/opt-get (.name p))))
    (is (= ["api.responses.write"] (impl/opt-get (.scopes p))))))

(deftest service-account-api-key-spend-limit-reaches-sdk-builders
  (let [f (some-> (ns-resolve 'openai.admin.projects '->service-account-api-key-create-params) deref)
        p (f "proj_1" "svc_1" {:spend-limit {:currency :usd :interval :month
                                                :threshold-amount 2500}})
        limit (impl/opt-get (.spendLimit p))]
    (is (= "usd" (impl/json-value->clj (._currency limit))))
    (is (= "month" (impl/json-value->clj (._interval limit))))
    (is (= 2500 (opt (.thresholdAmount limit))))))

(deftest converts-service-account-api-key-create-response
  (let [response (-> (ApiKeyCreateResponse/builder) (.id "key_1") (.createdAt 456)
                     (.name "deploy") (.value "sk-secret") (.expiresAt 4056) (.build))
        f (some-> (ns-resolve 'openai.admin.projects 'service-account-api-key-create-response->map) deref)]
    (is (= {:id "key_1" :created-at 456 :name "deploy" :value "sk-secret"
            :expires-at 4056}
           (f response)))))

(deftest builds-usage-completions-params
  (let [^UsageCompletionsParams p (#'admin/->usage-completions-params
                                    {:start-time 100 :bucket-width :day
                                     :group-by [:model] :batch true
                                     :api-source :agents-api})]
    (is (= 100 (.startTime p)))
    (is (= "1d" (str (impl/opt-get (.bucketWidth p)))))
    (is (= ["model"] (mapv str (impl/opt-get (.groupBy p)))))
    (is (true? (impl/opt-get (.batch p))))
    (is (= "agents_api" (str (impl/opt-get (.apiSource p)))))))

(deftest usage-decisions-builds-params
  (let [f (some-> (ns-resolve 'openai.admin '->usage-decisions-params) deref)
        ^UsageDecisionsParams p (f {:start-time 100 :end-time 200 :bucket-width :day
                                    :limit 10 :page "page_1" :batch true
                                    :api-key-ids ["key_1"] :models ["gpt-5"]
                                    :project-ids ["proj_1"] :user-ids ["user_1"]
                                    :group-by [:api-key-id :service-tier]})]
    (is (= 100 (.startTime p)))
    (is (= 200 (impl/opt-get (.endTime p))))
    (is (= "1d" (str (impl/opt-get (.bucketWidth p)))))
    (is (= 10 (impl/opt-get (.limit p))))
    (is (= "page_1" (impl/opt-get (.page p))))
    (is (true? (impl/opt-get (.batch p))))
    (is (= ["key_1"] (impl/opt-get (.apiKeyIds p))))
    (is (= ["gpt-5"] (impl/opt-get (.models p))))
    (is (= ["proj_1"] (impl/opt-get (.projectIds p))))
    (is (= ["user_1"] (impl/opt-get (.userIds p))))
    (is (= ["api_key_id" "service_tier"]
           (mapv str (impl/opt-get (.groupBy p)))))))

(deftest usage-decisions-requires-start-time
  (let [f (some-> (ns-resolve 'openai.admin '->usage-decisions-params) deref)]
    (is (thrown? clojure.lang.ExceptionInfo (f {})))))

(deftest usage-decisions-round-trips
  (let [result (-> (UsageDecisionsResponse$Data$Result/builder)
                   (.inputTokens 10) (.outputTokens 4) (.numModelRequests 2)
                   (.serviceTier "priority") (.build))
        bucket (-> (UsageDecisionsResponse$Data/builder) (.startTime 100) (.endTime 200)
                   (.addResult result) (.build))
        f (some-> (ns-resolve 'openai.admin 'usage-decisions-bucket->map) deref)]
    (is (= {:start-time 100 :end-time 200
            :results [{:input-tokens 10 :output-tokens 4 :num-model-requests 2
                       :service-tier "priority"}]}
           (f bucket)))))

(deftest builds-usage-costs-params-with-line-items
  (let [^UsageCostsParams p (#'admin/->usage-costs-params
                             {:start-time 100 :line-items ["tokens" "storage"]
                              :api-source "unlabeled"})]
    (is (= ["tokens" "storage"] (impl/opt-get (.lineItems p))))
    (is (= "unlabeled" (str (impl/opt-get (.apiSource p)))))))

(deftest converts-usage-completions-bucket
  (let [result (-> (UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult/builder)
                   (.inputTokens 10) (.numModelRequests 2) (.outputTokens 4)
                   (.model "gpt-4.1") (.build))
        bucket (-> (UsageCompletionsResponse$Data/builder) (.startTime 100) (.endTime 200)
                   (.addResult result) (.build))]
    (is (= {:start-time 100 :end-time 200
            :results [{:input-tokens 10 :num-model-requests 2 :output-tokens 4
                       :model "gpt-4.1"}]}
           (#'admin/usage-completions-bucket->map bucket)))))

(deftest converts-usage-completions-cache-write-12h-tokens
  (let [present (-> (UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult/builder)
                    (.inputTokens 10) (.numModelRequests 2) (.outputTokens 4)
                    (.inputCacheWrite12hTokens 7) (.build))
        absent (-> (UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult/builder)
                   (.inputTokens 10) (.numModelRequests 2) (.outputTokens 4) (.build))]
    (is (= 7 (:input-cache-write-12h-tokens
              (#'admin/usage-completions-result->map present))))
    (is (not (contains? (#'admin/usage-completions-result->map absent)
                        :input-cache-write-12h-tokens)))))

(deftest converts-usage-api-source-on-completions
  (let [present (-> (UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult/builder)
                    (.inputTokens 10) (.numModelRequests 2) (.outputTokens 4)
                    (.apiSource UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult$ApiSource/AGENTS_API)
                    (.build))
        absent (-> (UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult/builder)
                   (.inputTokens 10) (.numModelRequests 2) (.outputTokens 4) (.build))]
    (is (= :agents-api (:api-source (#'admin/usage-completions-result->map present))))
    (is (not (contains? (#'admin/usage-completions-result->map absent) :api-source)))))

(deftest converts-usage-api-source-on-web-search-calls
  (let [present (-> (UsageWebSearchCallsResponse$Data$Result$OrganizationUsageWebSearchesResult/builder)
                    (.numModelRequests 2) (.numRequests 4)
                    (.apiSource UsageWebSearchCallsResponse$Data$Result$OrganizationUsageWebSearchesResult$ApiSource/AGENTS_API)
                    (.build))
        absent (-> (UsageWebSearchCallsResponse$Data$Result$OrganizationUsageWebSearchesResult/builder)
                   (.numModelRequests 2) (.numRequests 4) (.build))]
    (is (= :agents-api (:api-source (#'admin/usage-web-search-calls-result->map present))))
    (is (not (contains? (#'admin/usage-web-search-calls-result->map absent) :api-source)))))

(deftest converts-usage-api-source-and-user-id-on-costs
  (let [present (-> (UsageCostsResponse$Data$Result$OrganizationCostsResult/builder)
                    (.apiSource UsageCostsResponse$Data$Result$OrganizationCostsResult$ApiSource/AGENTS_API)
                    (.userId "user_1")
                    (.build))
        absent (-> (UsageCostsResponse$Data$Result$OrganizationCostsResult/builder)
                   (.build))]
    (is (= :agents-api (:api-source (#'admin/usage-costs-result->map present))))
    (is (= "user_1" (:user-id (#'admin/usage-costs-result->map present))))
    (is (not (contains? (#'admin/usage-costs-result->map absent) :api-source)))
    (is (not (contains? (#'admin/usage-costs-result->map absent) :user-id)))))

(deftest converts-sdk-deserialized-cost-model-family
  (let [result (impl/sdk-input-object
                {:model_family "gpt-5"}
                UsageCostsResponse$Data$Result$OrganizationCostsResult)]
    (is (= {:model-family "gpt-5"}
           (#'admin/usage-costs-result->map result)))))

(deftest builds-usage-group-by-api-source
  (let [^UsageCompletionsParams completions
        (#'admin/->usage-completions-params {:start-time 100 :group-by [:api-source]})
        ^UsageWebSearchCallsParams web-search-calls
        (#'admin/->usage-web-search-calls-params {:start-time 100 :group-by [:api-source]})
        ^UsageCostsParams costs
        (#'admin/->usage-costs-params {:start-time 100 :group-by [:api-source :user-id]})]
    (is (= ["api_source"] (mapv str (impl/opt-get (.groupBy completions)))))
    (is (= ["api_source"] (mapv str (impl/opt-get (.groupBy web-search-calls)))))
    (is (= ["api_source" "user_id"] (mapv str (impl/opt-get (.groupBy costs)))))))

(deftest exposes-organization-and-project-service-operations
  (doseq [v [#'admin/admin-api-key-create #'admin/audit-log-list
             #'admin/certificate-activate #'admin/group-user-create
             #'admin/project-archive #'admin/usage-completions
             #'projects/api-key-list #'projects/model-permission-update
             #'projects/rate-limit-update-rate-limit
             #'projects/service-account-create #'projects/user-role-delete]]
    (is (fn? @v) (str (:name (meta v)) " should be callable"))))

(deftest exposes-typed-project-admin-helpers
  (doseq [sym '[->group-create-params project-api-key->map user-role-list->map
                ->service-account-create-params service-account->map
                ->service-tier-settings-retrieve-params ->service-tier-settings-update-params
                project-service-tier-settings->map
                ->rate-limit-update-params rate-limit->map]]
    (is (fn? (some-> (ns-resolve 'openai.admin.projects sym) deref))
        (str sym " should be defined"))))

(deftest exposes-project-service-tier-settings-helpers
  (doseq [sym '[service-tier-settings-retrieve service-tier-settings-update]]
    (is (fn? (some-> (ns-resolve 'openai.admin.projects sym) deref))
        (str sym " should be callable"))))

(deftest builds-project-group-create-params
  (when-let [f (some-> (ns-resolve 'openai.admin.projects '->group-create-params) deref)]
    (let [^com.openai.models.admin.organization.projects.groups.GroupCreateParams p
          (f "proj_1" {:group-id "group_1" :role "member"})]
      (is (= "proj_1" (impl/opt-get (.projectId p))))
      (is (= "group_1" (opt (.groupId p))))
      (is (= "member" (opt (.role p)))))))

(deftest builds-project-api-key-list-params
  (when-let [f (some-> (ns-resolve 'openai.admin.projects '->api-key-list-params) deref)]
    (doseq [[option expected] [[:active ApiKeyListParams$OwnerProjectAccess/ACTIVE]
                               [:inactive ApiKeyListParams$OwnerProjectAccess/INACTIVE]
                               [:any ApiKeyListParams$OwnerProjectAccess/ANY]]]
      (let [^ApiKeyListParams p (f "proj_1" {:owner-project-access option})]
        (is (= expected (impl/opt-get (.ownerProjectAccess p))))))
    (let [^ApiKeyListParams p (f "proj_1" {})]
      (is (false? (.isPresent (.ownerProjectAccess p)))))))

(deftest project-api-key-update-builds-params
  (let [f (some-> (ns-resolve 'openai.admin.projects '->api-key-update-params) deref)
        ^ApiKeyUpdateParams p (f "proj_1" "key_1" {:expires-in-seconds 3600})]
    (is (= "proj_1" (.projectId p)))
    (is (= "key_1" (impl/opt-get (.apiKeyId p))))
    (is (= 3600 (opt (.expiresInSeconds p))))))

(deftest project-api-key-update-spend-limit-reaches-sdk-builder
  (let [f (some-> (ns-resolve 'openai.admin.projects '->api-key-update-params) deref)
        ^ApiKeyUpdateParams p
        (f "proj_1" "key_1" {:expires-in-seconds 3600
                               :spend-limit {:currency :usd :interval :month
                                             :threshold-amount 2500}})
        ^ApiKeyUpdateParams$SpendLimit limit (impl/opt-get (.spendLimit p))]
    (is (= "usd" (impl/json-value->clj (._currency limit))))
    (is (= "month" (impl/json-value->clj (._interval limit))))
    (is (= 2500 (opt (.thresholdAmount limit))))))

(deftest project-api-key-update-requires-fields
  (let [f (some-> (ns-resolve 'openai.admin.projects '->api-key-update-params) deref)]
    (is (thrown? clojure.lang.ExceptionInfo (f nil "key_1" {:expires-in-seconds 3600})))
    (is (thrown? clojure.lang.ExceptionInfo (f "proj_1" nil {:expires-in-seconds 3600})))
    (is (thrown? clojure.lang.ExceptionInfo (f "proj_1" "key_1" {})))))

(deftest project-api-key-update-round-trips
  (let [missing (com.openai.core.JsonField/ofNullable nil)
        key (-> (ProjectApiKey/builder) (.id "key_1") (.createdAt 123)
                (.name "Deploy") (.owner (-> (ProjectApiKey$Owner/builder) (.build)))
                (.lastUsedAt (java.util.Optional/empty))
                (.ownerProjectAccess ^com.openai.core.JsonField missing)
                (.redactedValue "sk-...abc") (.build))
        f (some-> (ns-resolve 'openai.admin.projects 'project-api-key->map) deref)]
    (is (= {:id "key_1" :created-at 123 :name "Deploy" :owner {}
            :redacted-value "sk-...abc"}
           (f key)))))

(deftest service-tier-settings-retrieve-builds-params
  (let [^ServiceTierSettingRetrieveParams p
        (#'projects/->service-tier-settings-retrieve-params "proj_1")]
    (is (= "proj_1" (impl/opt-get (.projectId p))))))

(deftest service-tier-settings-retrieve-requires-project-id
  (is (thrown? clojure.lang.ExceptionInfo
               (#'projects/->service-tier-settings-retrieve-params nil))))

(deftest service-tier-settings-retrieve-round-trips
  (let [settings (-> (ProjectServiceTierSettings/builder)
                     (.default_ ProjectServiceTierSettings$Default/FAST)
                     (.enabledTiersOfProjectOptionalService
                      [ProjectOptionalServiceTier/FLEX ProjectOptionalServiceTier/ULTRAFAST])
                     (.build))]
    (is (= {:default :fast :enabled-tiers [:flex :ultrafast]}
           (#'projects/project-service-tier-settings->map settings)))
    (is (thrown? IllegalStateException
                 (-> (ProjectServiceTierSettings/builder)
                     (.enabledTiersAll)
                     (.build))))))

(deftest service-tier-settings-update-builds-params
  (let [^ServiceTierSettingUpdateParams p
        (#'projects/->service-tier-settings-update-params
         "proj_1" {:default :scale :enabled-tiers [:fast :ultrafast]})]
    (is (= "proj_1" (impl/opt-get (.projectId p))))
    (is (= "scale" (.asString ^ServiceTierSettingUpdateParams$Default
                                (impl/opt-get (.default_ p)))))
    (is (= ["fast" "ultrafast"]
           (mapv #(.asString ^ProjectOptionalServiceTier %)
                 (.asProjectOptionalService
                  ^ServiceTierSettingUpdateParams$EnabledTiers
                  (impl/opt-get (.enabledTiers p))))))))

(deftest service-tier-settings-update-requires-project-id
  (is (thrown? clojure.lang.ExceptionInfo
               (#'projects/->service-tier-settings-update-params
                nil {:default :standard :enabled-tiers :all}))))

(deftest service-tier-settings-update-round-trips
  (let [settings (-> (ProjectServiceTierSettings/builder)
                     (.default_ ProjectServiceTierSettings$Default/STANDARD)
                     (.enabledTiersAll)
                     (.build))]
    (is (= {:default :standard :enabled-tiers :all}
           (#'projects/project-service-tier-settings->map settings)))
    (is (thrown? IllegalStateException
                 (-> (ProjectServiceTierSettings/builder)
                     (.default_ ProjectServiceTierSettings$Default/STANDARD)
                     (.build))))))

(deftest converts-project-api-key-present-only
  (when-let [f (some-> (ns-resolve 'openai.admin.projects 'project-api-key->map) deref)]
    (let [empty (java.util.Optional/empty)
          missing (com.openai.core.JsonField/ofNullable nil)
          ^com.openai.models.admin.organization.projects.apikeys.ProjectApiKey$Owner$Builder ob
          (ProjectApiKey$Owner/builder)
          owner (do (.serviceAccount ob ^com.openai.core.JsonField missing)
                    (.type ob ^com.openai.core.JsonField missing)
                    (.user ob ^com.openai.core.JsonField missing)
                    (.build ob))
          ^com.openai.models.admin.organization.projects.apikeys.ProjectApiKey$Builder kb
          (ProjectApiKey/builder)
          k (do (.id kb "key_1") (.createdAt kb 123) (.lastUsedAt kb empty)
                (.name kb "Deploy") (.owner kb owner)
                (.ownerProjectAccess kb ^com.openai.core.JsonField missing)
                (.redactedValue kb "sk-...abc") (.build kb))]
      (is (= {:id "key_1" :created-at 123 :name "Deploy"
              :owner {} :redacted-value "sk-...abc"}
             (f k)))
      (let [k (-> (ProjectApiKey/builder) (.id "key_2") (.createdAt 456)
                  (.expiresAt 789)
                  (.lastUsedAt ^com.openai.core.JsonField missing)
                  (.name "Deploy") (.owner owner)
                  (.ownerProjectAccess ProjectApiKey$OwnerProjectAccess/ACTIVE)
                  (.redactedValue "sk-...def") (.build))]
        (is (= {:id "key_2" :created-at 456 :name "Deploy" :owner {}
                :expires-at 789 :owner-project-access :active
                :redacted-value "sk-...def"}
               (f k)))))))

(deftest converts-project-user-role-present-only
  (when-let [f (some-> (ns-resolve 'openai.admin.projects 'user-role-list->map) deref)]
    (let [empty (java.util.Optional/empty)
          r (-> (RoleListResponse/builder) (.id "role_1")
                (.assignmentSources empty) (.createdAt empty) (.createdBy empty)
                (.createdByUserObj empty) (.description empty) (.metadata empty)
                (.name "Reader")
                (.permissions ["project.read"]) (.predefinedRole true)
                (.resourceType "project") (.updatedAt empty) (.build))]
      (is (= {:id "role_1" :name "Reader" :permissions ["project.read"]
              :predefined-role true :resource-type "project"}
             (f r))))))

(deftest builds-project-service-account-create-params
  (when-let [f (some-> (ns-resolve 'openai.admin.projects '->service-account-create-params) deref)]
    (let [^ServiceAccountCreateParams p
          (f "proj_1" {:name "deploy" :expires-in-seconds 3600})]
      (is (= "proj_1" (impl/opt-get (.projectId p))))
      (is (= "deploy" (opt (.name p))))
      (is (= 3600 (impl/opt-get (.expiresInSeconds p)))))))

(deftest project-service-account-spend-limit-reaches-sdk-builder
  (let [f (some-> (ns-resolve 'openai.admin.projects '->service-account-create-params) deref)
        ^ServiceAccountCreateParams p
        (f "proj_1" {:name "deploy"
                      :spend-limit {:currency :usd :interval :month
                                    :threshold-amount 2500}})
        ^ServiceAccountCreateParams$SpendLimit limit (impl/opt-get (.spendLimit p))]
    (is (= "usd" (impl/json-value->clj (._currency limit))))
    (is (= "month" (impl/json-value->clj (._interval limit))))
    (is (= 2500 (opt (.thresholdAmount limit))))))

(deftest project-api-key-spend-limits-round-trip
  (let [limit (-> (ProjectApiKeySpendLimit/builder)
                  (.currency (com.openai.core.JsonValue/from "usd"))
                  (.enforcement (-> (ProjectApiKeySpendLimit$Enforcement/builder)
                                    (.status (ProjectApiKeySpendLimit$Enforcement$Status/of "enforcing"))
                                    (.build)))
                  (.interval (com.openai.core.JsonValue/from "month"))
                  (.thresholdAmount 2500)
                  (.build))
        expected {:currency :usd :enforcement :enforcing :interval :month :threshold-amount 2500}
        api-key (-> (ProjectApiKey/builder) (.id "key_1") (.createdAt 123)
                    (.name "Deploy") (.owner (-> (ProjectApiKey$Owner/builder) (.build)))
                    (.ownerProjectAccess (ProjectApiKey$OwnerProjectAccess/of "active"))
                    (.redactedValue "sk-...abc") (.spendLimit limit) (.build))
        service-account-api-key (-> (ServiceAccountCreateResponse$ApiKey/builder)
                                    (.id "key_1") (.createdAt 456) (.name "Initial key")
                                    (.value "sk-secret") (.spendLimit limit) (.build))
        api-key-response (-> (ApiKeyCreateResponse/builder) (.id "key_1") (.createdAt 456)
                             (.name "deploy") (.value "sk-secret") (.spendLimit limit) (.build))]
    (is (= expected (:spend-limit (#'projects/project-api-key->map api-key))))
    (is (= expected (get-in (#'projects/service-account-create->map
                             (-> (ServiceAccountCreateResponse/builder) (.id "svc_1")
                                 (.createdAt 123) (.name "Deploy")
                                 (.role (ServiceAccountCreateResponse$Role/of "member"))
                                 (.apiKey service-account-api-key) (.build)))
                            [:api-key :spend-limit])))
    (is (= expected (:spend-limit (#'projects/service-account-api-key-create-response->map
                                    api-key-response))))))

(deftest converts-project-service-account-create-response
  (when-let [f (some-> (ns-resolve 'openai.admin.projects 'service-account-create->map) deref)]
    (let [api-key (-> (ServiceAccountCreateResponse$ApiKey/builder)
                      (.id "key_1") (.createdAt 456) (.expiresAt 789)
                      (.name "Initial key") (.value "sk-secret") (.build))
          response (-> (ServiceAccountCreateResponse/builder)
                       (.id "svc_1") (.apiKey api-key) (.createdAt 123)
                       (.name "Deploy") (.role (ServiceAccountCreateResponse$Role/of "member"))
                       (.build))]
      (is (= {:id "svc_1" :created-at 123 :name "Deploy"
              :api-key {:id "key_1" :created-at 456 :expires-at 789
                        :name "Initial key" :value "sk-secret"}}
             (f response))))))

(deftest converts-project-service-account
  (when-let [f (some-> (ns-resolve 'openai.admin.projects 'service-account->map) deref)]
    (let [a (-> (ProjectServiceAccount/builder) (.id "svc_1") (.createdAt 123)
                (.name "Deploy") (.role (com.openai.models.admin.organization.projects.serviceaccounts.ProjectServiceAccount$Role/of "member"))
                (.build))]
      (is (= {:id "svc_1" :created-at 123 :name "Deploy" :role :member} (f a))))))

(deftest builds-project-rate-limit-update-params
  (when-let [f (some-> (ns-resolve 'openai.admin.projects '->rate-limit-update-params) deref)]
    (let [^RateLimitUpdateRateLimitParams p
          (f "proj_1" "rl_1" {:max-requests-per-1-minute 100})]
      (is (= "proj_1" (.projectId p)))
      (is (= "rl_1" (impl/opt-get (.rateLimitId p))))
      (is (= 100 (impl/opt-get (.maxRequestsPer1Minute p)))))))

(deftest converts-project-rate-limit-present-only
  (when-let [f (some-> (ns-resolve 'openai.admin.projects 'rate-limit->map) deref)]
    (let [r (-> (ProjectRateLimit/builder) (.id "rl_1") (.maxRequestsPer1Minute 100)
                (.maxTokensPer1Minute 2000) (.model "gpt-4.1") (.build))]
      (is (= {:id "rl_1" :max-requests-per-1-minute 100
              :max-tokens-per-1-minute 2000 :model "gpt-4.1"}
             (f r))))))

(deftest builds-admin-api-key-create-params
  (let [^AdminApiKeyCreateParams p (#'admin/->admin-api-key-create-params
                                     {:name "deploy" :expires-in-seconds 3600})]
    (is (= "deploy" (opt (.name p))))
    (is (= 3600 (impl/opt-get (.expiresInSeconds p))))))

(deftest builds-audit-log-list-params-with-new-event-type
  (let [^AuditLogListParams p (#'admin/->audit-log-list-params
                                {:event-types [:tenant-workload-identity-access-token-issued]})]
    (is (= ["tenant_workload_identity_access_token_issued"]
           (mapv #(.asString ^AuditLogListParams$EventType %) (impl/opt-get (.eventTypes p)))))))

(deftest converts-invite-present-only
  (let [^Invite$Builder b (Invite/builder)
        invite (do (.id b "invite_1") (.createdAt b 123) (.email b "dev@example.com")
                   (.projects b (java.util.ArrayList.)) (.role b (Invite$Role/of "reader"))
                   (.status b (Invite$Status/of "pending")) (.build b))]
    (is (= {:id "invite_1" :created-at 123 :email "dev@example.com"
            :projects [] :role :reader :status :pending}
           (#'admin/invite->map invite)))))

(deftest builds-group-create-params
  (let [^GroupCreateParams p (#'admin/->group-create-params {:name "platform"})]
    (is (= "platform" (opt (.name p))))))

(deftest converts-group
  (let [^Group$Builder b (Group/builder)
        group (-> b (.id "group_1") (.createdAt 123)
                  (.groupType (com.openai.models.admin.organization.groups.Group$GroupType/of "custom"))
                  (.isScimManaged false) (.name "Platform") (.build))]
    (is (= {:id "group_1" :created-at 123 :group-type :custom
            :is-scim-managed false :name "Platform"}
           (#'admin/group->map group)))))

(deftest builds-group-user-create-params
  (let [^UserCreateParams p (#'admin/->group-user-create-params
                              "group_1" {:user-id "user_1"})]
    (is (= "group_1" (impl/opt-get (.groupId p))))
    (is (= "user_1" (opt (.userId p))))))

(deftest exposes-external-storage-operations
  (doseq [operation '[external-storage-create external-storage-retrieve
                      external-storage-list external-storage-delete
                      external-storage-validate]]
    (is (fn? (some-> (ns-resolve 'openai.admin operation) deref))
        (str "missing wrapper " operation))))

(deftest builds-external-storage-params
  (let [^ExternalStorageCreateParams create
        (#'admin/->external-storage-create-params
         {:project-id "proj_1"
          :provider {:type :aws :bucket "exports" :role-arn "arn:aws:iam::1:role/openai"
                     :handler {:name "audit" :enabled true}}})
        ^ExternalStorageRetrieveParams retrieve
        (#'admin/->external-storage-retrieve-params "storage_1")
        ^ExternalStorageDeleteParams delete
        (#'admin/->external-storage-delete-params "storage_1")
        ^ExternalStorageValidateParams validate
        (#'admin/->external-storage-validate-params "storage_1")
        ^ExternalStorageListParams list
        (#'admin/->external-storage-list-params
         {:after "storage_0" :limit 20 :order :desc :project-id "proj_1"})]
    (is (= "proj_1" (opt (.projectId create))))
    (is (.isAws (opt (.provider create))))
    (is (= "exports" (opt (.bucket (.asAws (opt (.provider create)))))))
    (is (= {:name "audit" :enabled true}
           (:handler (impl/sdk-object->clj (.asAws (opt (.provider create)))))))
    (is (= "storage_1" (.get (.externalStorageId retrieve))))
    (is (= "storage_1" (.get (.externalStorageId delete))))
    (is (= "storage_1" (.get (.externalStorageId validate))))
    (is (= "storage_0" (.get (.after list))))
    (is (= 20 (.get (.limit list))))
    (is (= "desc" (.asString ^ExternalStorageListParams$Order
                               (.get (.order list)))))
    (is (= "proj_1" (.get (.projectId list))))))

(deftest builds-external-storage-gcp-provider-params
  (let [^ExternalStorageCreateParams params
        (#'admin/->external-storage-create-params
         {:project-id "proj_1"
          :provider {:type :gcp
                     :audience "https://api.openai.com"
                     :bucket "exports"
                     :region "us-central1"
                     :workload-identity-pool-id "pool_1"
                     :workload-identity-project-number "123456789"
                     :workload-identity-provider-id "provider_1"}})
        provider (.asGcp (opt (.provider params)))
        provider-map (impl/sdk-object->clj provider)]
    (is (.isGcp (opt (.provider params))))
    (is (= "https://api.openai.com" (:audience provider-map)))
    (is (= "exports" (opt (.bucket provider))))
    (is (= "us-central1" (:region provider-map)))
    (is (= "pool_1" (opt (.workloadIdentityPoolId provider))))
    (is (= "123456789" (opt (.workloadIdentityProjectNumber provider))))
    (is (= "provider_1" (opt (.workloadIdentityProviderId provider))))))

(deftest converts-external-storage-configuration
  (let [configuration (impl/sdk-input-object
                       {:id "storage_1" :created-at 123 :geography "us"
                        :object "external_storage" :project-id "proj_1"
                        :provider {:type :aws :bucket "exports" :role-arn "arn:aws:iam::1:role/openai"
                                   :handler {:name "audit" :enabled true}}
                        :status "active"}
                       ExternalStorageConfiguration)]
    (is (= {:id "storage_1" :created-at 123 :geography "us" :project-id "proj_1"
            :provider {:type :aws :bucket "exports" :role-arn "arn:aws:iam::1:role/openai"
                       :handler {:name "audit" :enabled true}}
            :status :active}
           (#'admin/external-storage->map configuration)))))

(deftest converts-gcp-external-storage-configuration
  (let [provider (-> (GcpExternalStorageProvider/builder)
                     (.audience "https://api.openai.com")
                     (.bucket "exports")
                     (.region "us-central1")
                     (.type (com.openai.core.JsonValue/from "gcp"))
                     (.workloadIdentityPoolId "pool_1")
                     (.workloadIdentityProjectNumber "123456789")
                     (.workloadIdentityProviderId "provider_1")
                     (.build))
        configuration (-> (ExternalStorageConfiguration/builder)
                          (.id "storage_1")
                          (.createdAt 123)
                          (.geography "us")
                          (.object_ (com.openai.core.JsonValue/from "external_storage"))
                          (.projectId "proj_1")
                          (.provider provider)
                          (.status (ExternalStorageConfiguration$Status/of "active"))
                          (.build))]
    (is (= {:type :gcp
            :audience "https://api.openai.com"
            :bucket "exports"
            :region "us-central1"
            :workload-identity-pool-id "pool_1"
            :workload-identity-project-number "123456789"
            :workload-identity-provider-id "provider_1"}
           (:provider (#'admin/external-storage->map configuration))))))

(deftest create-health-alert-rule-builds-params
  (let [f (some-> (ns-resolve 'openai.admin 'create-health-alert-rule) deref)]
    (is (fn? f) "organization health-rule create wrapper is public")))

(deftest get-health-alert-rule-builds-params
  (let [f (some-> (ns-resolve 'openai.admin 'get-health-alert-rule) deref)]
    (is (fn? f) "organization health-rule retrieval wrapper is public")))

(deftest update-health-alert-rule-builds-params
  (let [f (some-> (ns-resolve 'openai.admin 'update-health-alert-rule) deref)]
    (is (fn? f) "organization health-rule update wrapper is public")))

(deftest list-health-alert-rules-builds-params
  (let [f (some-> (ns-resolve 'openai.admin 'list-health-alert-rules) deref)]
    (is (fn? f) "organization health-rule list wrapper is public")))

(deftest delete-health-alert-rule-builds-params
  (let [f (some-> (ns-resolve 'openai.admin 'delete-health-alert-rule) deref)]
    (is (fn? f) "organization health-rule delete wrapper is public")))

(deftest get-health-alert-builds-params
  (let [f (some-> (ns-resolve 'openai.admin 'get-health-alert) deref)]
    (is (fn? f) "organization health-alert retrieval wrapper is public")))

(deftest project-create-health-alert-rule-builds-params
  (is (fn? (some-> (ns-resolve 'openai.admin.projects 'create-health-alert-rule) deref))))

(deftest project-get-health-alert-rule-builds-params
  (is (fn? (some-> (ns-resolve 'openai.admin.projects 'get-health-alert-rule) deref))))

(deftest project-update-health-alert-rule-builds-params
  (is (fn? (some-> (ns-resolve 'openai.admin.projects 'update-health-alert-rule) deref))))

(deftest project-list-health-alert-rules-builds-params
  (is (fn? (some-> (ns-resolve 'openai.admin.projects 'list-health-alert-rules) deref))))

(deftest project-delete-health-alert-rule-builds-params
  (is (fn? (some-> (ns-resolve 'openai.admin.projects 'delete-health-alert-rule) deref))))

(deftest project-get-health-alert-builds-params
  (is (fn? (some-> (ns-resolve 'openai.admin.projects 'get-health-alert) deref))))

(deftest health-alert-rule-params-preserve-ids-enums-and-unions
  (let [req {:name "latency" :condition {:type :error-rate :status-class :5xx
                                           :threshold 0.1 :window-seconds 60}
             :filters {:models ["gpt-5"] :service-tiers [:priority]}
             :notifications {:email {:enabled true :addresses ["ops@example.test"]}
                             :webhook {:enabled true}}}
        ^AlertRuleCreateParams create (#'admin/->health-alert-rule-create-params req)
        ^AlertRuleUpdateParams update (#'admin/->health-alert-rule-update-params "rule_1"
                                                                                  {:expected-version 2 :enabled false})
        ^AlertRuleListParams list (#'admin/->health-alert-rule-list-params
                                   {:enabled false :limit 10 :page "next" :type :error-rate})
        ^AlertRuleDeleteParams delete (#'admin/->health-alert-rule-delete-params "rule_1" 2)
        ^AlertRetrieveParams alert (#'admin/->health-alert-retrieve-params "alert_1")]
    (is (= "latency" (opt (.name create))))
    (is (.isErrorRate (opt (.condition create))))
    (is (= ["priority"] (mapv #(.asString %) (impl/opt-get (.serviceTiers (impl/opt-get (.filters create)))))))
    (is (= "rule_1" (impl/opt-get (.alertRuleId update))))
    (is (= 2 (opt (.expectedVersion update))))
    (is (= false (impl/opt-get (.enabled list))))
    (is (= "error_rate" (.asString (impl/opt-get (.type list)))))
    (is (= "rule_1" (impl/opt-get (.alertRuleId delete))))
    (is (= "alert_1" (impl/opt-get (.alertId alert))))))

(deftest health-alert-rule-required-ids-raise-missing-key
  (doseq [[f args key] [[#'admin/->health-alert-rule-update-params [nil {:expected-version 1}] :id]
                        [#'admin/->health-alert-rule-delete-params [nil 1] :id]
                        [#'admin/->health-alert-retrieve-params [nil] :id]
                        [#'projects/->health-alert-rule-create-params [nil {:name "r" :condition {:type :prompt-cache-hit-rate :threshold 1}}] :project-id]
                        [#'projects/->health-alert-rule-update-params [nil "rule_1" {:expected-version 1}] :project-id]
                        [#'projects/->health-alert-rule-delete-params ["proj_1" nil 1] :id]
                        [#'projects/->health-alert-retrieve-params ["proj_1" nil] :id]]]
    (is (= {:openai/error :missing-key :key key}
           (try (apply f args) (catch clojure.lang.ExceptionInfo e (ex-data e)))))))

(deftest external-storage-oci-provider-builds-and-converts
  (let [^ExternalStorageCreateParams params
        (#'admin/->external-storage-create-params
         {:project-id "proj_1"
          :provider {:type :oci :bucket "exports" :region "us-ashburn-1"
                     :tenancy-ocid "ocid1.tenancy.oc1..example"}})
        create-provider (.asOci (opt (.provider params)))
        configuration-provider (-> (OciExternalStorageProvider/builder)
                                   (.bucket "exports") (.region "us-ashburn-1")
                                   (.tenancyOcid "ocid1.tenancy.oc1..example")
                                   (.type (com.openai.core.JsonValue/from "oci"))
                                   (.build))
        configuration (-> (ExternalStorageConfiguration/builder)
                          (.id "storage_1") (.createdAt 123) (.geography "us")
                          (.object_ (com.openai.core.JsonValue/from "external_storage"))
                          (.projectId "proj_1") (.provider configuration-provider)
                          (.status (ExternalStorageConfiguration$Status/of "active"))
                          (.build))]
    (is (.isOci (opt (.provider params))))
    (is (= "exports" (opt (.bucket create-provider))))
    (is (= "us-ashburn-1" (opt (.region create-provider))))
    (is (= "ocid1.tenancy.oc1..example" (opt (.tenancyOcid create-provider))))
    (is (= {:type :oci :bucket "exports" :region "us-ashburn-1"
            :tenancy-ocid "ocid1.tenancy.oc1..example"}
           (:provider (#'admin/external-storage->map configuration))))))

(deftest converts-external-storage-registered-audit-log-provider-handler
  (let [^AuditLogListResponse$ExternalStorageRegistered registered
        (impl/sdk-input-object
                    {:id "storage_1"
                     :data {:geography "us"
                            :provider {:type :azure :account-name "acct"
                                       :container "exports" :resource-group "rg"
                                       :subscription-id "sub" :tenant-id "tenant"
                                       :handler {:name "audit" :enabled true}}}}
                    com.openai.models.admin.organization.auditlogs.AuditLogListResponse$ExternalStorageRegistered)
        ^AuditLogListResponse$Builder builder (AuditLogListResponse/builder)
        event (do (.id builder "log_1")
                  (.effectiveAt builder 123)
                  (.type builder (AuditLogListResponse$Type/of "external_storage_registered"))
                  (.externalStorageRegistered builder registered)
                  (.build builder))]
    (is (= {:id "log_1" :effective-at 123 :type :external-storage-registered
            :external-storage-registered
            {:id "storage_1"
             :data {:geography "us"
                    :provider {:type :azure :account-name "acct"
                               :container "exports" :resource-group "rg"
                               :subscription-id "sub" :tenant-id "tenant"
                               :handler {:name "audit" :enabled true}}}}}
           (#'admin/audit-log->map event)))))

(deftest converts-gcp-external-storage-registered-audit-log-provider
  (let [provider (-> (GcpExternalStorageProvider/builder)
                     (.audience "https://api.openai.com")
                     (.bucket "exports")
                     (.region "us-central1")
                     (.type (com.openai.core.JsonValue/from "gcp"))
                     (.workloadIdentityPoolId "pool_1")
                     (.workloadIdentityProjectNumber "123456789")
                     (.workloadIdentityProviderId "provider_1")
                     (.build))
        data (-> (com.openai.models.admin.organization.auditlogs.AuditLogListResponse$ExternalStorageRegistered$Data/builder)
                 (.geography "us")
                 (.provider provider)
                 (.build))
        registered (-> (AuditLogListResponse$ExternalStorageRegistered/builder)
                       (.id "storage_1")
                       (.data data)
                       (.build))
        event (-> (AuditLogListResponse/builder)
                  (.id "log_1")
                  (.effectiveAt 123)
                  (.type (AuditLogListResponse$Type/of "external_storage_registered"))
                  (.externalStorageRegistered registered)
                  (.build))]
    (is (= {:type :gcp
            :audience "https://api.openai.com"
            :bucket "exports"
            :region "us-central1"
            :workload-identity-pool-id "pool_1"
            :workload-identity-project-number "123456789"
            :workload-identity-provider-id "provider_1"}
           (get-in (#'admin/audit-log->map event)
                   [:external-storage-registered :data :provider])))))

(deftest audit-log-external-storage-oci-provider-converts
  (let [provider (-> (OciExternalStorageProvider/builder)
                     (.bucket "exports") (.region "us-ashburn-1")
                     (.tenancyOcid "ocid1.tenancy.oc1..example")
                     (.type (com.openai.core.JsonValue/from "oci"))
                     (.build))
        data (-> (com.openai.models.admin.organization.auditlogs.AuditLogListResponse$ExternalStorageRegistered$Data/builder)
                 (.geography "us") (.provider provider) (.build))
        registered (-> (AuditLogListResponse$ExternalStorageRegistered/builder)
                       (.id "storage_1") (.data data) (.build))
        event (-> (AuditLogListResponse/builder)
                  (.id "log_1") (.effectiveAt 123)
                  (.type (AuditLogListResponse$Type/of "external_storage_registered"))
                  (.externalStorageRegistered registered) (.build))]
    (is (= {:type :oci :bucket "exports" :region "us-ashburn-1"
            :tenancy-ocid "ocid1.tenancy.oc1..example"}
           (get-in (#'admin/audit-log->map event)
                   [:external-storage-registered :data :provider])))))

(deftest custom-endpoint-external-storage-and-audit-log-providers-convert
  (let [provider (-> (CustomEndpointProvider/builder)
                     (.endpointUrl "https://storage.example")
                     (.signingSecretHint "secret_…")
                     (.type (JsonValue/from "custom_endpoint"))
                     (.build))
        configuration (-> (ExternalStorageConfiguration/builder)
                          (.id "storage_1") (.createdAt 123) (.geography "us")
                          (.object_ (JsonValue/from "external_storage")) (.projectId "proj_1")
                          (.provider provider) (.status (ExternalStorageConfiguration$Status/of "active"))
                          (.build))
        audit-provider
        (com.openai.models.admin.organization.auditlogs.AuditLogListResponse$ExternalStorageRegistered$Data$Provider/ofCustomEndpoint)
        data (-> (com.openai.models.admin.organization.auditlogs.AuditLogListResponse$ExternalStorageRegistered$Data/builder)
                 (.geography "us") (.provider audit-provider) (.build))
        registered (-> (AuditLogListResponse$ExternalStorageRegistered/builder)
                       (.id "storage_1") (.data data) (.build))
        event (-> (AuditLogListResponse/builder) (.id "log_1") (.effectiveAt 123)
                  (.type (AuditLogListResponse$Type/of "external_storage_registered"))
                  (.externalStorageRegistered registered) (.build))]
    (is (= {:type :custom-endpoint :endpoint-url "https://storage.example"
            :signing-secret-hint "secret_…"}
           (:provider (#'admin/external-storage->map configuration))))
    (is (= {:type :custom-endpoint}
           (get-in (#'admin/audit-log->map event)
                   [:external-storage-registered :data :provider])))))

(deftest converts-project-updated-audit-log
  (let [updated (impl/sdk-input-object
                 {:id "proj_1" :previous {:daybreak-blue-enabled false}
                  :changes-requested {:daybreak-blue-enabled true :daybreak-red-enabled false}}
                 com.openai.models.admin.organization.auditlogs.AuditLogListResponse$ProjectUpdated)
        event (-> (AuditLogListResponse/builder)
                  (.id "log_1") (.effectiveAt 123)
                  (.type (AuditLogListResponse$Type/of "project.updated"))
                  (.projectUpdated updated) (.build))]
    (is (= {:id "proj_1" :previous {:daybreak-blue-enabled false}
            :changes-requested {:daybreak-blue-enabled true :daybreak-red-enabled false}}
           (:project-updated (#'admin/audit-log->map event))))))

(deftest sdk-5130-project-and-cost-fields
  (let [^com.openai.models.admin.organization.projects.ProjectUpdateParams update
        (#'admin/->project-update-params "proj_1" {:name "name" :access-programs {:cyber :enabled}})
        project (impl/sdk-input-object {:id "proj_1" :created-at 1 :access-programs {:cyber "enabled"}} Project)
        ^UsageCostsParams costs (#'admin/->usage-costs-params {:start-time 1 :model-families ["gpt-4.1" :gpt-5] :group-by [:model-family]})
        result (impl/sdk-input-object {:list-amount {:currency "usd" :value 1.5}} UsageCostsResponse$Data$Result$OrganizationCostsResult)]
    (is (= "enabled" (str (-> update .accessProgramsOrThrow .cyberOrThrow))))
    (is (= {:cyber :enabled} (:access-programs (#'admin/project->map project))))
    (is (= {} (:access-programs (#'admin/project->map (impl/sdk-input-object {:id "proj_2" :created-at 1 :access-programs {}} Project)))))
    (is (= ["gpt-4.1" "gpt-5"] (mapv str (opt (.modelFamilies costs)))))
    (is (= ["model_family"] (mapv str (opt (.groupBy costs)))))
    (is (= {:currency "usd" :value 1.5} (:list-amount (#'admin/usage-costs-result->map result))))))

(deftest sdk-5130-expiry-policy-operations
  (let [org (impl/sdk-input-object {:object "organization.api_key_expiry_policy" :max-expiry-seconds nil}
                                  com.openai.models.admin.organization.apikeyexpirypolicy.OrganizationApiKeyExpiryPolicy)
        project (impl/sdk-input-object {:object "project.api_key_expiry_policy" :max-expiry-seconds 60
                                        :effective-max-expiry-seconds {:value 30 :source "organization"}}
                                      com.openai.models.admin.organization.projects.apikeyexpirypolicy.ProjectApiKeyExpiryPolicy)
        org-service (proxy [com.openai.services.blocking.admin.organization.ApiKeyExpiryPolicyService] [] (retrieve [] org))
        project-service (proxy [com.openai.services.blocking.admin.organization.projects.ApiKeyExpiryPolicyService] [] (retrieve [id] (is (= "proj_1" id)) project))
        projects (proxy [ProjectService] [] (apiKeyExpiryPolicy [] project-service))
        organization (proxy [OrganizationService] [] (apiKeyExpiryPolicy [] org-service) (projects [] projects))
        client (client-for-organization organization)
        org-op (admin-api 'api-key-expiry-policy-retrieve)
        project-op (admin-api 'project-api-key-expiry-policy-retrieve)]
    (is (some? org-op))
    (is (some? project-op))
    (when (and org-op project-op)
      (is (= {:object "organization.api_key_expiry_policy" :max-expiry-seconds nil} (org-op client)))
      (is (= {:object "project.api_key_expiry_policy" :max-expiry-seconds 60 :effective-max-expiry-seconds {:value 30 :source :organization}} (project-op client "proj_1"))))))
