(ns openai.admin
  "OpenAI Admin API wrappers for an organization."
  (:require [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.core JsonValue)
           (com.openai.models.admin.organization OrganizationProfile OrganizationUpdateParams OrganizationUpdateParams$Body OrganizationUpdateParams$Body$DescriptionUpdate OrganizationUpdateParams$Body$TitleUpdate)
           (com.openai.models.admin.organization.textwatermarking OrganizationTextWatermarking TextWatermarkingUpdateParams TextWatermarkingUpdateParams$Builder)
           (com.openai.models.admin.organization.adminapikeys AdminApiKey AdminApiKey$Owner AdminApiKeyCreateParams AdminApiKeyCreateResponse AdminApiKeyDeleteResponse AdminApiKeyListPage AdminApiKeyListParams AdminApiKeyListParams$Order)
           (com.openai.models.admin.organization.apikeysettings ApiKeySettingUpdateParams ApiKeySettingUpdateParams$Builder ApiKeySettingUpdateParams$Creation OrganizationApiKeySettings)
           (com.openai.models.admin.organization.auditlogs AuditLogListPage AuditLogListParams AuditLogListParams$EffectiveAt AuditLogListParams$EventType AuditLogListResponse)
           (com.openai.models.admin.organization.certificates Certificate Certificate$CertificateDetails CertificateActivatePage CertificateActivateParams CertificateActivateResponse CertificateActivateResponse$CertificateDetails CertificateCreateParams CertificateDeactivatePage CertificateDeactivateParams CertificateDeactivateResponse CertificateDeactivateResponse$CertificateDetails CertificateDeleteResponse CertificateListPage CertificateListParams CertificateListParams$Order CertificateListResponse CertificateListResponse$CertificateDetails CertificateRetrieveParams CertificateRetrieveParams$Include CertificateUpdateParams)
           (com.openai.models.admin.organization.dataretention DataRetentionUpdateParams DataRetentionUpdateParams$RetentionType OrganizationDataRetention)
           (com.openai.models.admin.organization.externalstorage ExternalStorageConfiguration ExternalStorageCreateParams ExternalStorageCreateParams$Provider ExternalStorageCreateParams$Provider$CustomEndpoint ExternalStorageDeleted ExternalStorageDeleteParams ExternalStorageListPage ExternalStorageListParams ExternalStorageListParams$Order ExternalStorageRetrieveParams ExternalStorageValidateParams)
           (com.openai.models.admin.organization.externalkeys ExternalKey ExternalKeyCreateParams ExternalKeyCreateParams$Body ExternalKeyDeleteParams ExternalKeyListPage ExternalKeyListParams ExternalKeyListParams$Order ExternalKeyListParams$Purpose ExternalKeyRetrieveParams ExternalKeyValidateParams ExternalKeyValidateResponse)
           (com.openai.models.admin.organization.groups Group GroupCreateParams GroupDeleteResponse GroupListPage GroupListParams GroupListParams$Order GroupUpdateParams GroupUpdateResponse)
           (com.openai.models.admin.organization.invites Invite Invite$Project InviteCreateParams InviteCreateParams$Project InviteCreateParams$Project$Role InviteCreateParams$Role InviteDeleteResponse InviteListPage InviteListParams)
           (com.openai.models.admin.organization.projects Project ProjectCreateParams ProjectListPage ProjectListParams ProjectUpdateParams)
           (com.openai.models.admin.organization.spendlimit OrganizationSpendLimit OrganizationSpendLimit$NotificationChannel OrganizationSpendLimitDeleted SpendLimitUpdateParams SpendLimitUpdateParams$Currency SpendLimitUpdateParams$Interval SpendLimitUpdateParams$NotificationChannel SpendLimitUpdateParams$NotificationChannel$Builder)
           (com.openai.models.admin.organization.spendalerts OrganizationSpendAlert OrganizationSpendAlertDeleted OrganizationSpendAlert$NotificationChannel SpendAlertCreateParams SpendAlertCreateParams$Currency SpendAlertCreateParams$Interval SpendAlertCreateParams$NotificationChannel SpendAlertListPage SpendAlertListParams SpendAlertListParams$Order SpendAlertUpdateParams SpendAlertUpdateParams$Currency SpendAlertUpdateParams$Interval SpendAlertUpdateParams$NotificationChannel)
           (com.openai.models.admin.organization.servicetiersettings OrganizationServiceTierSettings ServiceTierSettingUpdateParams ServiceTierSettingUpdateParams$EnabledTiers)
           (com.openai.models.admin.organization.health.alertrules AlertRuleCreateParams AlertRuleCreateParams$Body AlertRuleDeleteParams AlertRuleListPage AlertRuleListParams AlertRuleListParams$Type AlertRuleUpdateParams AlertRuleUpdateParams$Body)
           (com.openai.models.admin.organization.health.alerts AlertRetrieveParams)
           (com.openai.models.admin.organization.roles Role RoleCreateParams RoleDeleteResponse RoleListPage RoleListParams RoleListParams$Order RoleUpdateParams)
           (com.openai.models.admin.organization.users OrganizationUser UserDeleteResponse UserListPage UserListParams UserUpdateParams)
           (com.openai.models.admin.organization.workloadidentityproviders WorkloadIdentityProvider WorkloadIdentityProviderCreateParams WorkloadIdentityProviderCreateParams$Body WorkloadIdentityProviderDeleteParams WorkloadIdentityProviderListPage WorkloadIdentityProviderListParams WorkloadIdentityProviderListParams$Order WorkloadIdentityProviderRetrieveParams WorkloadIdentityProviderUpdateParams WorkloadIdentityProviderUpdateParams$Body)
           (com.openai.models.admin.organization.workloadidentityproviders.federationrules FederationRule FederationRuleCreateParams FederationRuleCreateParams$Body FederationRuleDeleteParams FederationRuleListPage FederationRuleListParams FederationRuleListParams$Order FederationRuleRetrieveParams FederationRuleUpdateParams FederationRuleUpdateParams$Body)
           (com.openai.models.admin.organization.webhooks OrganizationWebhookDeletion OrganizationWebhookEndpoint OrganizationWebhookEndpointWithSecret OrganizationWebhookTestResult WebhookCreateParams WebhookDeleteParams WebhookListPage WebhookListParams WebhookListParams$Order WebhookRetrieveParams WebhookRotateSecretParams WebhookTestParams WebhookUpdateParams)
           (com.openai.models.admin.organization.webhooks.eventtypes EventTypeListParams)
           (com.openai.services.blocking.admin OrganizationService)
           (com.openai.services.blocking.admin.organization AdminApiKeyService ApiKeySettingService AuditLogService CertificateService DataRetentionService ExternalKeyService ExternalStorageService GroupService HealthService InviteService ProjectService RoleService ServiceTierSettingService SpendAlertService SpendLimitService TextWatermarkingService UsageService UserService WebhookService WorkloadIdentityProviderService)
           (com.openai.services.blocking.admin.organization.health AlertRuleService AlertService)
           (com.openai.services.blocking.admin.organization.webhooks EventTypeService)
           (com.openai.services.blocking.admin.organization.workloadidentityproviders FederationRuleService)))
(set! *warn-on-reflection* true)

(defn- ->project-create-params ^ProjectCreateParams [{:keys [name external-key-id geography residency]}]
  (when-not name (impl/missing-key! :name))
  (let [b (ProjectCreateParams/builder)]
    (.name b ^String name)
    (when external-key-id (.externalKeyId b ^String external-key-id))
    (when geography (.geography b ^String geography))
    (when residency (.residency b (com.openai.models.admin.organization.projects.ProjectResidency/of
                                  (impl/enum-name residency))))
    (.build b)))

(defn- organization ^OrganizationService [^OpenAIClient client]
  (.organization (.admin client)))

(defn- organization-profile->map [^OrganizationProfile profile]
  (cond-> {:id (.idOrThrow profile) :created-at (.createdAtOrThrow profile) :personal (.personalOrThrow profile)}
    (.isPresent (.name profile)) (assoc :name (impl/opt-get (.name profile)))
    (.isPresent (.description profile)) (assoc :description (impl/opt-get (.description profile)))
    (.isPresent (.title profile)) (assoc :title (impl/opt-get (.title profile)))))

(defn- ->organization-update-params ^OrganizationUpdateParams [{:keys [description title]}]
  (when-not (or description title) (impl/missing-key! :description))
  (let [^OrganizationUpdateParams$Body body
        (if description
          (let [b (OrganizationUpdateParams$Body$DescriptionUpdate/builder)]
            (.description b ^String description)
            (when title (.title b ^String title))
            (OrganizationUpdateParams$Body/ofDescriptionUpdate (.build b)))
          (let [b (OrganizationUpdateParams$Body$TitleUpdate/builder)]
            (.title b ^String title)
            (when description (.description b ^String description))
            (OrganizationUpdateParams$Body/ofTitleUpdate (.build b))))]
    (-> (OrganizationUpdateParams/builder) (.body body) (.build))))

(defn get-organization [^OpenAIClient client]
  (impl/with-api-errors (organization-profile->map (.retrieve (organization client)))))

(defn update-organization [^OpenAIClient client opts]
  (impl/with-api-errors
    (organization-profile->map (.update (organization client) (->organization-update-params opts)))))

(defn api-key-expiry-policy-retrieve
  "Retrieve the organization API key expiry policy. A nil maximum means no limit."
  [^OpenAIClient client]
  (impl/with-api-errors
    (let [^com.openai.models.admin.organization.apikeyexpirypolicy.OrganizationApiKeyExpiryPolicy p
          (.retrieve ^com.openai.services.blocking.admin.organization.ApiKeyExpiryPolicyService
                     (.apiKeyExpiryPolicy (organization client)))]
      {:object (some-> (.object_ p) impl/opt-get impl/json-value->clj)
       :max-expiry-seconds (impl/opt-get (.maxExpirySeconds p))})))

(defn project-api-key-expiry-policy-retrieve
  "Retrieve a project's API key expiry policy. A nil maximum means no limit."
  [^OpenAIClient client ^String project-id]
  (impl/with-api-errors
    (let [^ProjectService projects (.projects (organization client))
          ^com.openai.models.admin.organization.projects.apikeyexpirypolicy.ProjectApiKeyExpiryPolicy p
          (.retrieve ^com.openai.services.blocking.admin.organization.projects.ApiKeyExpiryPolicyService
                     (.apiKeyExpiryPolicy projects) project-id)
          ^com.openai.models.admin.organization.projects.apikeyexpirypolicy.ProjectApiKeyExpiryPolicy$EffectiveMaxExpirySeconds effective
          (impl/opt-get (.effectiveMaxExpirySeconds p))]
      {:object (some-> (.object_ p) impl/opt-get impl/json-value->clj)
       :max-expiry-seconds (impl/opt-get (.maxExpirySeconds p))
       :effective-max-expiry-seconds
       (when effective {:value (impl/opt-get (.value effective))
                        :source (some-> (.source effective) impl/opt-get str impl/->keyword)})})))

(defn- organization-webhook-endpoint->map [^OrganizationWebhookEndpoint endpoint]
  (cond-> {:id (impl/opt-get (.id endpoint))
           :created-at (impl/opt-get (.createdAt endpoint))
           :event-types (vec (impl/opt-get (.eventTypes endpoint)))
           :name (impl/opt-get (.name endpoint))
           :url (impl/opt-get (.url endpoint))}
    (.isPresent (.signingSecretHint endpoint))
    (assoc :signing-secret-hint (impl/opt-get (.signingSecretHint endpoint)))
    (.isPresent (.updatedAt endpoint))
    (assoc :updated-at (impl/opt-get (.updatedAt endpoint)))))

(defn- organization-webhook-endpoint-with-secret->map
  [^OrganizationWebhookEndpointWithSecret endpoint]
  (assoc (cond-> {:id (impl/opt-get (.id endpoint))
                  :created-at (impl/opt-get (.createdAt endpoint))
                  :event-types (vec (impl/opt-get (.eventTypes endpoint)))
                  :name (impl/opt-get (.name endpoint))
                  :url (impl/opt-get (.url endpoint))}
           (.isPresent (.signingSecretHint endpoint))
           (assoc :signing-secret-hint (impl/opt-get (.signingSecretHint endpoint)))
           (.isPresent (.updatedAt endpoint))
           (assoc :updated-at (impl/opt-get (.updatedAt endpoint))))
         :signing-secret (impl/opt-get (.signingSecret endpoint))))

(defn- organization-webhook-deletion->map [^OrganizationWebhookDeletion deletion]
  {:id (impl/opt-get (.id deletion))
   :deleted (impl/json-value->clj (impl/opt-get (.deleted deletion)))})

(defn- organization-webhook-test-result->map [^OrganizationWebhookTestResult result]
  {:event-type (impl/opt-get (.eventType result))
   :status-code (impl/opt-get (.statusCode result))
   :success (impl/json-value->clj (impl/opt-get (.success result)))
   :webhook-endpoint-id (impl/opt-get (.webhookEndpointId result))})

(defn- ->organization-webhook-create-params ^WebhookCreateParams
  [{:keys [name url event-types]}]
  (when-not name (impl/missing-key! :name))
  (when-not url (impl/missing-key! :url))
  (when-not event-types (impl/missing-key! :event-types))
  (let [b (WebhookCreateParams/builder)]
    (.name b ^String name)
    (.url b ^String url)
    (.eventTypes b ^java.util.List (mapv impl/enum-name event-types))
    (.build b)))

(defn- ->organization-webhook-retrieve-params ^WebhookRetrieveParams [id]
  (when-not id (impl/missing-key! :id))
  (-> (WebhookRetrieveParams/builder) (.webhookEndpointId ^String id) (.build)))

(defn- ->organization-webhook-update-params ^WebhookUpdateParams
  [id {:keys [name url event-types]}]
  (when-not id (impl/missing-key! :id))
  (let [b (WebhookUpdateParams/builder)]
    (.webhookEndpointId b ^String id)
    (when name (.name b ^String name))
    (when url (.url b ^String url))
    (when event-types (.eventTypes b ^java.util.List (mapv impl/enum-name event-types)))
    (.build b)))

(defn- ->organization-webhook-list-params ^WebhookListParams [{:keys [after limit order]}]
  (let [b (WebhookListParams/builder)]
    (when after (.after b ^String after))
    (when limit (.limit b (long limit)))
    (when order (.order b (WebhookListParams$Order/of (impl/enum-name order))))
    (.build b)))

(defn- ->organization-webhook-delete-params ^WebhookDeleteParams [id]
  (when-not id (impl/missing-key! :id))
  (-> (WebhookDeleteParams/builder) (.webhookEndpointId ^String id) (.build)))

(defn- ->organization-webhook-rotate-secret-params ^WebhookRotateSecretParams
  [id {:keys [keep-old-secret-active-for-24-hours]}]
  (when-not id (impl/missing-key! :id))
  (let [b (WebhookRotateSecretParams/builder)]
    (.webhookEndpointId b ^String id)
    (when (some? keep-old-secret-active-for-24-hours)
      (.keepOldSecretActiveFor24Hours b (boolean keep-old-secret-active-for-24-hours)))
    (.build b)))

(defn- ->organization-webhook-test-params ^WebhookTestParams [id {:keys [event-type]}]
  (when-not id (impl/missing-key! :id))
  (when-not event-type (impl/missing-key! :event-type))
  (let [b (WebhookTestParams/builder)]
    (.webhookEndpointId b ^String id)
    (.eventType b ^String (impl/enum-name event-type))
    (.build b)))

(defn create-organization-webhook
  "Create an organization webhook with `:name`, `:url`, and `:event-types`."
  [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^WebhookService service (.webhooks (organization client))]
      (organization-webhook-endpoint-with-secret->map
       (.create service (->organization-webhook-create-params req))))))

(defn get-organization-webhook
  "Retrieve an organization webhook by ID."
  [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^WebhookService service (.webhooks (organization client))]
      (organization-webhook-endpoint->map
       (.retrieve service (->organization-webhook-retrieve-params id))))))

(defn update-organization-webhook
  "Update an organization webhook by ID."
  [^OpenAIClient client id opts]
  (impl/with-api-errors
    (let [^WebhookService service (.webhooks (organization client))]
      (organization-webhook-endpoint->map
       (.update service (->organization-webhook-update-params id opts))))))

(defn list-organization-webhooks
  "List organization webhooks, optionally filtered with `:after`, `:limit`, and `:order`."
  ([^OpenAIClient client] (list-organization-webhooks client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors
     (let [^WebhookService service (.webhooks (organization client))
           ^WebhookListPage page (.list service (->organization-webhook-list-params opts))]
       (mapv organization-webhook-endpoint->map (impl/all-pages page))))))

(defn delete-organization-webhook
  "Delete an organization webhook by ID."
  [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^WebhookService service (.webhooks (organization client))]
      (organization-webhook-deletion->map
       (.delete service (->organization-webhook-delete-params id))))))

(defn rotate-organization-webhook-secret
  "Rotate an organization webhook secret."
  [^OpenAIClient client id opts]
  (impl/with-api-errors
    (let [^WebhookService service (.webhooks (organization client))]
      (organization-webhook-endpoint-with-secret->map
       (.rotateSecret service (->organization-webhook-rotate-secret-params id opts))))))

(defn test-organization-webhook
  "Send a test event to an organization webhook."
  [^OpenAIClient client id req]
  (impl/with-api-errors
    (let [^WebhookService service (.webhooks (organization client))]
      (organization-webhook-test-result->map
       (.test service (->organization-webhook-test-params id req))))))

(defn list-organization-webhook-event-types
  "List event types available to organization webhooks."
  [^OpenAIClient client]
  (impl/with-api-errors
    (let [^EventTypeService service (.eventTypes ^WebhookService (.webhooks (organization client)))]
      (vec (impl/opt-get (.data (.list service (-> (EventTypeListParams/builder) (.build)))))))))

(defn- api-key-settings->map [^OrganizationApiKeySettings settings]
  (impl/sdk-object->clj settings))

(defn- ->api-key-settings-update-params ^ApiKeySettingUpdateParams [opts]
  (let [^ApiKeySettingUpdateParams$Builder b (ApiKeySettingUpdateParams/builder)
        ^ApiKeySettingUpdateParams$Creation creation
        (impl/sdk-input-object (:creation opts) ApiKeySettingUpdateParams$Creation)]
    (.creation b creation)
    (.build b)))

(defn get-api-key-settings [^OpenAIClient client]
  (impl/with-api-errors (api-key-settings->map (.retrieve ^ApiKeySettingService (.apiKeySettings (organization client))))))

(defn update-api-key-settings [^OpenAIClient client opts]
  (impl/with-api-errors
    (api-key-settings->map (.update ^ApiKeySettingService (.apiKeySettings (organization client))
                                   (->api-key-settings-update-params opts)))))

(defn- organization-text-watermarking->map [^OrganizationTextWatermarking watermarking]
  (cond-> {}
    (.isPresent (.object_ watermarking)) (assoc :object (impl/json-value->clj (._object_ watermarking)))
    (.isPresent (.enabledModelIds watermarking))
    (assoc :enabled-model-ids (vec (impl/opt-get (.enabledModelIds watermarking))))))

(defn- ->organization-text-watermarking-update-params ^TextWatermarkingUpdateParams
  [{:keys [enabled-model-ids]}]
  (let [^TextWatermarkingUpdateParams$Builder b (TextWatermarkingUpdateParams/builder)]
    (when (some? enabled-model-ids) (.enabledModelIds b ^java.util.List enabled-model-ids))
    (.build b)))

(defn get-organization-text-watermarking
  "Retrieve the organization's text-watermarking configuration."
  [^OpenAIClient client]
  (impl/with-api-errors
    (organization-text-watermarking->map
     (.retrieve ^TextWatermarkingService (.textWatermarking (organization client))))))

(defn update-organization-text-watermarking
  "Update the organization's text-watermarking configuration with `:enabled-model-ids`."
  [^OpenAIClient client opts]
  (impl/with-api-errors
    (organization-text-watermarking->map
     (.update ^TextWatermarkingService (.textWatermarking (organization client))
              (->organization-text-watermarking-update-params opts)))))

(defn- service-tier-settings->map [^OrganizationServiceTierSettings settings]
  {:enabled-tiers (let [tiers (.enabledTiersOrThrow settings)]
                    (if (.isAll tiers) :all
                        (mapv #(impl/->keyword (str %))
                              (.asProjectOptionalService tiers))))})

(defn- ->service-tier-settings-update-params ^ServiceTierSettingUpdateParams [{:keys [enabled-tiers]}]
  (when-not enabled-tiers (impl/missing-key! :enabled-tiers))
  (-> (ServiceTierSettingUpdateParams/builder)
      (.enabledTiers (if (= :all enabled-tiers)
                       (ServiceTierSettingUpdateParams$EnabledTiers/ofAll)
                       (ServiceTierSettingUpdateParams$EnabledTiers/ofProjectOptionalService
                        (mapv #(com.openai.models.admin.organization.projects.servicetiersettings.ProjectOptionalServiceTier/of
                                (impl/enum-name %)) enabled-tiers))))
      (.build)))

(defn get-service-tier-settings [^OpenAIClient client]
  (impl/with-api-errors (service-tier-settings->map (.retrieve ^ServiceTierSettingService (.serviceTierSettings (organization client))))))

(defn update-service-tier-settings [^OpenAIClient client opts]
  (impl/with-api-errors
    (service-tier-settings->map (.update ^ServiceTierSettingService (.serviceTierSettings (organization client))
                                        (->service-tier-settings-update-params opts)))))

(defn- ->external-key-create-params ^ExternalKeyCreateParams [req]
  (when-not (:type req) (impl/missing-key! :type))
  (let [^com.openai.models.admin.organization.externalkeys.ExternalKeyCreateParams$Builder
        b (ExternalKeyCreateParams/builder)
        ^ExternalKeyCreateParams$Body body (impl/sdk-input-object req ExternalKeyCreateParams$Body)]
    (.body b body)
    (.build b)))

(defn- ->external-key-retrieve-params ^ExternalKeyRetrieveParams [id]
  (when-not id (impl/missing-key! :id))
  (-> (ExternalKeyRetrieveParams/builder) (.externalKeyId ^String id) (.build)))

(defn- ->external-key-delete-params ^ExternalKeyDeleteParams [id]
  (when-not id (impl/missing-key! :id))
  (-> (ExternalKeyDeleteParams/builder) (.externalKeyId ^String id) (.build)))

(defn- ->external-key-validate-params ^ExternalKeyValidateParams [id]
  (when-not id (impl/missing-key! :id))
  (-> (ExternalKeyValidateParams/builder) (.externalKeyId ^String id) (.build)))

(defn- ->external-key-list-params ^ExternalKeyListParams
  [{:keys [after limit order purpose]}]
  (let [b (ExternalKeyListParams/builder)]
    (when after (.after b ^String after))
    (when limit (.limit b (long limit)))
    (when order (.order b (ExternalKeyListParams$Order/of (impl/enum-name order))))
    (when purpose (.purpose b (ExternalKeyListParams$Purpose/of (impl/enum-name purpose))))
    (.build b)))

(defn- external-key->map [^ExternalKey key]
  (cond-> {:id (.idOrThrow key)
           :api-project-ids (vec (.apiProjectIdsOrThrow key))
           :created-at (.createdAtOrThrow key)
           :name (.nameOrThrow key)
           :object (.object_OrThrow key)
           :type (.typeOrThrow key)
           :workspace-id (.workspaceIdOrThrow key)}
    (.isPresent (.audience key)) (assoc :audience (impl/opt-get (.audience key)))
    (.isPresent (.externalId key)) (assoc :external-id (impl/opt-get (.externalId key)))
    (.isPresent (.keyName key)) (assoc :key-name (impl/opt-get (.keyName key)))
    (.isPresent (.keyOcid key)) (assoc :key-ocid (impl/opt-get (.keyOcid key)))
    (.isPresent (.keyVersion key)) (assoc :key-version (impl/opt-get (.keyVersion key)))
    (.isPresent (.keyVersionOcid key)) (assoc :key-version-ocid (impl/opt-get (.keyVersionOcid key)))
    (.isPresent (.region key)) (assoc :region (impl/opt-get (.region key)))
    (.isPresent (.kmsArn key)) (assoc :kms-arn (impl/opt-get (.kmsArn key)))
    (.isPresent (.kmsKeyLocation key)) (assoc :kms-key-location (impl/opt-get (.kmsKeyLocation key)))
    (.isPresent (.kmsKeyName key)) (assoc :kms-key-name (impl/opt-get (.kmsKeyName key)))
    (.isPresent (.kmsKeyRingName key)) (assoc :kms-key-ring-name (impl/opt-get (.kmsKeyRingName key)))
    (.isPresent (.kmsKeyVersion key)) (assoc :kms-key-version (impl/opt-get (.kmsKeyVersion key)))
    (.isPresent (.kmsProjectId key)) (assoc :kms-project-id (impl/opt-get (.kmsProjectId key)))
    (.isPresent (.purpose key)) (assoc :purpose (impl/->keyword (impl/opt-get (.purpose key))))
    (.isPresent (.roleArn key)) (assoc :role-arn (impl/opt-get (.roleArn key)))
    (.isPresent (.tenantId key)) (assoc :tenant-id (impl/opt-get (.tenantId key)))
    (.isPresent (.vaultUri key)) (assoc :vault-uri (impl/opt-get (.vaultUri key)))
    (.isPresent (.vaultOcid key)) (assoc :vault-ocid (impl/opt-get (.vaultOcid key)))
    (.isPresent (.workloadIdentityPoolId key)) (assoc :workload-identity-pool-id (impl/opt-get (.workloadIdentityPoolId key)))
    (.isPresent (.workloadIdentityProjectNumber key)) (assoc :workload-identity-project-number (impl/opt-get (.workloadIdentityProjectNumber key)))
    (.isPresent (.workloadIdentityProviderId key)) (assoc :workload-identity-provider-id (impl/opt-get (.workloadIdentityProviderId key)))))

(defn external-key-create [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^ExternalKeyService svc (.externalKeys (organization client))]
      (external-key->map (.create svc (->external-key-create-params req))))))

(defn external-key-retrieve [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^ExternalKeyService svc (.externalKeys (organization client))]
      (external-key->map (.retrieve svc (->external-key-retrieve-params id))))))

(defn external-key-list
  ([^OpenAIClient client] (external-key-list client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors
     (let [^ExternalKeyService svc (.externalKeys (organization client))
           ^ExternalKeyListPage page (.list svc (->external-key-list-params opts))]
       (mapv external-key->map (impl/all-pages page))))))

(defn external-key-delete [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^ExternalKeyService svc (.externalKeys (organization client))]
      (external-key->map (.delete svc (->external-key-delete-params id))))))

(defn external-key-validate [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^ExternalKeyService svc (.externalKeys (organization client))
          ^ExternalKeyValidateResponse response (.validate svc (->external-key-validate-params id))]
      {:status (.status response)})))

(defn- ->external-storage-create-params ^ExternalStorageCreateParams
  [{:keys [project-id provider custom-endpoint-provider]}]
  (when-not project-id (impl/missing-key! :project-id))
  (when-not (or provider custom-endpoint-provider) (impl/missing-key! :provider))
  (let [^com.openai.models.admin.organization.externalstorage.ExternalStorageCreateParams$Builder b
        (ExternalStorageCreateParams/builder)
        ^ExternalStorageCreateParams$Provider sdk-provider
        (if custom-endpoint-provider
          (ExternalStorageCreateParams$Provider/ofCustomEndpoint
           (impl/sdk-input-object custom-endpoint-provider
                                  ExternalStorageCreateParams$Provider$CustomEndpoint))
          (impl/sdk-input-object provider ExternalStorageCreateParams$Provider))]
    (.projectId b ^String project-id)
    (.provider b sdk-provider)
    (.build b)))

(defn- ->external-storage-retrieve-params ^ExternalStorageRetrieveParams [^String id]
  (when-not id (impl/missing-key! :id))
  (-> (ExternalStorageRetrieveParams/builder) (.externalStorageId id) (.build)))

(defn- ->external-storage-delete-params ^ExternalStorageDeleteParams [^String id]
  (when-not id (impl/missing-key! :id))
  (-> (ExternalStorageDeleteParams/builder) (.externalStorageId id) (.build)))

(defn- ->external-storage-validate-params ^ExternalStorageValidateParams [^String id]
  (when-not id (impl/missing-key! :id))
  (-> (ExternalStorageValidateParams/builder) (.externalStorageId id) (.build)))

(defn- ->external-storage-list-params ^ExternalStorageListParams
  [{:keys [after limit order project-id]}]
  (let [b (ExternalStorageListParams/builder)]
    (when after (.after b ^String after))
    (when limit (.limit b (long limit)))
    (when order (.order b (ExternalStorageListParams$Order/of (impl/enum-name order))))
    (when project-id (.projectId b ^String project-id))
    (.build b)))

(defn- keywordize-types [x]
  (cond
    (map? x) (cond-> (into {} (map (fn [[k v]] [k (keywordize-types v)])) x)
              (string? (:type x)) (update :type impl/->keyword))
    (vector? x) (mapv keywordize-types x)
    :else x))

(defn- ->workload-identity-provider-create-params ^WorkloadIdentityProviderCreateParams [req]
  (doseq [k [:audience :issuer :name :type]]
    (when-not (get req k) (impl/missing-key! k)))
  (let [^WorkloadIdentityProviderCreateParams$Body body
        (impl/sdk-input-object req WorkloadIdentityProviderCreateParams$Body)]
    (-> (WorkloadIdentityProviderCreateParams/builder)
        (.body body)
        (.build))))

(defn- ->workload-identity-provider-retrieve-params ^WorkloadIdentityProviderRetrieveParams [id]
  (when-not id (impl/missing-key! :id))
  (-> (WorkloadIdentityProviderRetrieveParams/builder)
      (.workloadIdentityProviderId ^String id)
      (.build)))

(defn- ->workload-identity-provider-update-params ^WorkloadIdentityProviderUpdateParams [id req]
  (when-not id (impl/missing-key! :id))
  (let [^WorkloadIdentityProviderUpdateParams$Body body
        (impl/sdk-input-object req WorkloadIdentityProviderUpdateParams$Body)]
    (-> (WorkloadIdentityProviderUpdateParams/builder)
        (.workloadIdentityProviderId ^String id)
        (.body body)
        (.build))))

(defn- ->workload-identity-provider-delete-params ^WorkloadIdentityProviderDeleteParams [id]
  (when-not id (impl/missing-key! :id))
  (-> (WorkloadIdentityProviderDeleteParams/builder)
      (.workloadIdentityProviderId ^String id)
      (.build)))

(defn- ->workload-identity-provider-list-params ^WorkloadIdentityProviderListParams
  [{:keys [after limit order]}]
  (let [b (WorkloadIdentityProviderListParams/builder)]
    (when after (.after b ^String after))
    (when limit (.limit b (long limit)))
    (when order (.order b (WorkloadIdentityProviderListParams$Order/of (impl/enum-name order))))
    (.build b)))

(defn- workload-identity-provider->map [^WorkloadIdentityProvider provider]
  (keywordize-types (impl/sdk-object->clj provider)))

(defn workload-identity-provider-create [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^WorkloadIdentityProviderService svc (.workloadIdentityProviders (organization client))]
      (workload-identity-provider->map (.create svc (->workload-identity-provider-create-params req))))))

(defn workload-identity-provider-retrieve [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^WorkloadIdentityProviderService svc (.workloadIdentityProviders (organization client))]
      (workload-identity-provider->map (.retrieve svc (->workload-identity-provider-retrieve-params id))))))

(defn workload-identity-provider-update [^OpenAIClient client id req]
  (impl/with-api-errors
    (let [^WorkloadIdentityProviderService svc (.workloadIdentityProviders (organization client))]
      (workload-identity-provider->map (.update svc (->workload-identity-provider-update-params id req))))))

(defn workload-identity-provider-delete [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^WorkloadIdentityProviderService svc (.workloadIdentityProviders (organization client))]
      (keywordize-types (impl/sdk-object->clj (.delete svc (->workload-identity-provider-delete-params id)))))))

(defn workload-identity-provider-list
  ([^OpenAIClient client] (workload-identity-provider-list client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors
     (let [^WorkloadIdentityProviderService svc (.workloadIdentityProviders (organization client))
           ^WorkloadIdentityProviderListPage page (.list svc (->workload-identity-provider-list-params opts))]
       (mapv workload-identity-provider->map (impl/all-pages page))))))

(defn- ->federation-rule-create-params ^FederationRuleCreateParams [provider-id req]
  (when-not provider-id (impl/missing-key! :provider-id))
  (doseq [k [:attribute-matchers :project-id :service-account-id]]
    (when-not (get req k) (impl/missing-key! k)))
  (let [^FederationRuleCreateParams$Body body
        (impl/sdk-input-object req FederationRuleCreateParams$Body)]
    (-> (FederationRuleCreateParams/builder)
        (.workloadIdentityProviderId ^String provider-id)
        (.body body)
        (.build))))

(defn- ->federation-rule-retrieve-params ^FederationRuleRetrieveParams [provider-id id]
  (when-not provider-id (impl/missing-key! :provider-id))
  (when-not id (impl/missing-key! :id))
  (-> (FederationRuleRetrieveParams/builder)
      (.workloadIdentityProviderId ^String provider-id)
      (.workloadIdentityFederationRuleId ^String id)
      (.build)))

(defn- ->federation-rule-update-params ^FederationRuleUpdateParams [provider-id id req]
  (when-not provider-id (impl/missing-key! :provider-id))
  (when-not id (impl/missing-key! :id))
  (let [^FederationRuleUpdateParams$Body body
        (impl/sdk-input-object req FederationRuleUpdateParams$Body)]
    (-> (FederationRuleUpdateParams/builder)
        (.workloadIdentityProviderId ^String provider-id)
        (.workloadIdentityFederationRuleId ^String id)
        (.body body)
        (.build))))

(defn- ->federation-rule-delete-params ^FederationRuleDeleteParams [provider-id id]
  (when-not provider-id (impl/missing-key! :provider-id))
  (when-not id (impl/missing-key! :id))
  (-> (FederationRuleDeleteParams/builder)
      (.workloadIdentityProviderId ^String provider-id)
      (.workloadIdentityFederationRuleId ^String id)
      (.build)))

(defn- ->federation-rule-list-params ^FederationRuleListParams [provider-id {:keys [after limit order service-account-id]}]
  (when-not provider-id (impl/missing-key! :provider-id))
  (let [b (FederationRuleListParams/builder)]
    (.workloadIdentityProviderId b ^String provider-id)
    (when after (.after b ^String after))
    (when limit (.limit b (long limit)))
    (when order (.order b (FederationRuleListParams$Order/of (impl/enum-name order))))
    (when service-account-id (.serviceAccountId b ^String service-account-id))
    (.build b)))

(defn- federation-rule->map [^FederationRule rule]
  (keywordize-types (impl/sdk-object->clj rule)))

(defn- federation-rules ^FederationRuleService [^OpenAIClient client]
  (.federationRules (.workloadIdentityProviders (organization client))))

(defn federation-rule-create [^OpenAIClient client provider-id req]
  (impl/with-api-errors
    (federation-rule->map (.create (federation-rules client)
                                  (->federation-rule-create-params provider-id req)))))

(defn federation-rule-retrieve [^OpenAIClient client provider-id id]
  (impl/with-api-errors
    (federation-rule->map (.retrieve (federation-rules client)
                                    (->federation-rule-retrieve-params provider-id id)))))

(defn federation-rule-update [^OpenAIClient client provider-id id req]
  (impl/with-api-errors
    (federation-rule->map (.update (federation-rules client)
                                  (->federation-rule-update-params provider-id id req)))))

(defn federation-rule-delete [^OpenAIClient client provider-id id]
  (impl/with-api-errors
    (keywordize-types (impl/sdk-object->clj
                       (.delete (federation-rules client)
                                (->federation-rule-delete-params provider-id id))))))

(defn federation-rule-list
  ([^OpenAIClient client provider-id] (federation-rule-list client provider-id {}))
  ([^OpenAIClient client provider-id opts]
   (impl/with-api-errors
     (let [^FederationRuleListPage page (.list (federation-rules client)
                                               (->federation-rule-list-params provider-id opts))]
       (mapv federation-rule->map (impl/all-pages page))))))

(defn- external-storage->map [^ExternalStorageConfiguration configuration]
  {:id (.idOrThrow configuration)
   :created-at (.createdAtOrThrow configuration)
   :geography (.geographyOrThrow configuration)
   :project-id (.projectIdOrThrow configuration)
   :provider (keywordize-types (impl/sdk-object->clj (.providerOrThrow configuration)))
   :status (impl/->keyword (.asString (.statusOrThrow configuration)))})

(defn external-storage-create [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^ExternalStorageService svc (.externalStorage (organization client))]
      (external-storage->map (.create svc (->external-storage-create-params req))))))

(defn external-storage-retrieve [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^ExternalStorageService svc (.externalStorage (organization client))]
      (external-storage->map (.retrieve svc (->external-storage-retrieve-params id))))))

(defn external-storage-list
  ([^OpenAIClient client] (external-storage-list client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors
     (let [^ExternalStorageService svc (.externalStorage (organization client))
           ^ExternalStorageListPage page (.list svc (->external-storage-list-params opts))]
       (mapv external-storage->map (impl/all-pages page))))))

(defn external-storage-delete [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^ExternalStorageService svc (.externalStorage (organization client))
          ^ExternalStorageDeleted response (.delete svc (->external-storage-delete-params id))]
      {:id (.id response) :deleted (.deleted response)})))

(defn external-storage-validate [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^ExternalStorageService svc (.externalStorage (organization client))]
      (external-storage->map (.validate svc (->external-storage-validate-params id))))))

(defn- ->admin-api-key-create-params ^AdminApiKeyCreateParams [{:keys [name expires-in-seconds]}]
  (when-not name (impl/missing-key! :name))
  (let [b (AdminApiKeyCreateParams/builder)]
    (.name b ^String name)
    (when expires-in-seconds (.expiresInSeconds b (long expires-in-seconds)))
    (.build b)))

(defn- ->admin-api-key-list-params ^AdminApiKeyListParams [{:keys [after limit order]}]
  (let [b (AdminApiKeyListParams/builder)]
    (when after (.after b ^String after))
    (when limit (.limit b (long limit)))
    (when order (.order b (AdminApiKeyListParams$Order/of (impl/enum-name order))))
    (.build b)))

(defn- admin-api-key-owner->map [^AdminApiKey$Owner o]
  (cond-> {}
    (.isPresent (.id o)) (assoc :id (impl/opt-get (.id o)))
    (.isPresent (.createdAt o)) (assoc :created-at (impl/opt-get (.createdAt o)))
    (.isPresent (.name o)) (assoc :name (impl/opt-get (.name o)))
    (.isPresent (.role o)) (assoc :role (impl/opt-get (.role o)))
    (.isPresent (.type o)) (assoc :type (impl/opt-get (.type o)))))
(defn- admin-api-key->map [^AdminApiKey k]
  (cond-> {:id (.id k) :created-at (.createdAt k) :owner (admin-api-key-owner->map (.owner k))
           :redacted-value (.redactedValue k)}
    (.isPresent (.expiresAt k)) (assoc :expires-at (impl/opt-get (.expiresAt k)))
    (.isPresent (.lastUsedAt k)) (assoc :last-used-at (impl/opt-get (.lastUsedAt k)))
    (.isPresent (.name k)) (assoc :name (impl/opt-get (.name k)))))

(defn- admin-api-key-create-response->map [^AdminApiKeyCreateResponse k]
  (assoc (admin-api-key->map (.toAdminApiKey k)) :value (.value k)))

(defn admin-api-key-create [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^AdminApiKeyService svc (.adminApiKeys (organization client))]
      (admin-api-key-create-response->map (.create svc (->admin-api-key-create-params req))))))
(defn admin-api-key-retrieve [^OpenAIClient client ^String key-id]
  (impl/with-api-errors
    (let [^AdminApiKeyService svc (.adminApiKeys (organization client))]
      (admin-api-key->map (.retrieve svc key-id)))))
(defn admin-api-key-list
  ([^OpenAIClient client] (admin-api-key-list client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors
     (let [^AdminApiKeyService svc (.adminApiKeys (organization client))
           ^AdminApiKeyListPage page (.list svc (->admin-api-key-list-params opts))]
       (mapv admin-api-key->map (impl/all-pages page))))))
(defn admin-api-key-delete [^OpenAIClient client ^String key-id]
  (impl/with-api-errors
    (let [^AdminApiKeyService svc (.adminApiKeys (organization client))
          ^AdminApiKeyDeleteResponse r (.delete svc key-id)]
      {:id (.id r) :deleted (.deleted r)})))

(defn- ->effective-at ^AuditLogListParams$EffectiveAt [{:keys [gt gte lt lte]}]
  (let [b (AuditLogListParams$EffectiveAt/builder)]
    (when gt (.gt b (long gt))) (when gte (.gte b (long gte)))
    (when lt (.lt b (long lt))) (when lte (.lte b (long lte))) (.build b)))
(defn- ->audit-log-list-params ^AuditLogListParams [{:keys [effective-at project-ids event-types actor-ids actor-emails resource-ids limit after before]}]
  (let [b (AuditLogListParams/builder)]
    (when effective-at (.effectiveAt b (->effective-at effective-at)))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when event-types (.eventTypes b ^java.util.List (mapv #(AuditLogListParams$EventType/of (impl/enum-name %)) event-types)))
    (when actor-ids (.actorIds b ^java.util.List actor-ids))
    (when actor-emails (.actorEmails b ^java.util.List actor-emails))
    (when resource-ids (.resourceIds b ^java.util.List resource-ids))
    (when limit (.limit b (long limit))) (when after (.after b ^String after))
    (when before (.before b ^String before)) (.build b)))
(defn- audit-log->map [^AuditLogListResponse a]
  (cond-> {:id (.idOrThrow a) :effective-at (.effectiveAtOrThrow a) :type (impl/->keyword (.typeOrThrow a))}
    (.isPresent (.projectUpdated a))
    (assoc :project-updated
           (keywordize-types (impl/sdk-object->clj (impl/opt-get (.projectUpdated a)))))
    (.isPresent (.externalStorageRegistered a))
    (assoc :external-storage-registered
           (keywordize-types
            (impl/sdk-object->clj
             (impl/opt-get (.externalStorageRegistered a)))))))
(defn audit-log-list
  ([^OpenAIClient client] (audit-log-list client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors
     (let [^AuditLogService svc (.auditLogs (organization client))
           ^AuditLogListPage page (.list svc (->audit-log-list-params opts))]
       (mapv audit-log->map (impl/all-pages page))))))

(defn- ->certificate-create-params ^CertificateCreateParams [{:keys [certificate name]}]
  (when-not certificate (impl/missing-key! :certificate))
  (let [b (CertificateCreateParams/builder)] (.certificate b ^String certificate)
        (when name (.name b ^String name)) (.build b)))
(defn- ->certificate-retrieve-params ^CertificateRetrieveParams [^String id {:keys [include]}]
  (let [b (CertificateRetrieveParams/builder)] (.certificateId b id)
    (when include (.include b ^java.util.List (mapv #(CertificateRetrieveParams$Include/of (impl/enum-name %)) include))) (.build b)))
(defn- ->certificate-update-params ^CertificateUpdateParams [^String id {:keys [name]}]
  (when-not name (impl/missing-key! :name))
  (-> (CertificateUpdateParams/builder) (.certificateId id) (.name ^String name) (.build)))
(defn- ->certificate-list-params ^CertificateListParams [{:keys [after limit order]}]
  (let [b (CertificateListParams/builder)] (when after (.after b ^String after))
    (when limit (.limit b (long limit))) (when order (.order b (CertificateListParams$Order/of (impl/enum-name order)))) (.build b)))
(defn- certificate-details->map [^Certificate$CertificateDetails d]
  (cond-> {} (.isPresent (.content d)) (assoc :content (impl/opt-get (.content d)))
    (.isPresent (.expiresAt d)) (assoc :expires-at (impl/opt-get (.expiresAt d)))
    (.isPresent (.validAt d)) (assoc :valid-at (impl/opt-get (.validAt d)))))
(defn- certificate-list-details->map [^CertificateListResponse$CertificateDetails d]
  (cond-> {} (.isPresent (.expiresAt d)) (assoc :expires-at (impl/opt-get (.expiresAt d)))
    (.isPresent (.validAt d)) (assoc :valid-at (impl/opt-get (.validAt d)))))
(defn- certificate-activate-details->map [^CertificateActivateResponse$CertificateDetails d]
  (cond-> {} (.isPresent (.expiresAt d)) (assoc :expires-at (impl/opt-get (.expiresAt d)))
    (.isPresent (.validAt d)) (assoc :valid-at (impl/opt-get (.validAt d)))))
(defn- certificate-deactivate-details->map [^CertificateDeactivateResponse$CertificateDetails d]
  (cond-> {} (.isPresent (.expiresAt d)) (assoc :expires-at (impl/opt-get (.expiresAt d)))
    (.isPresent (.validAt d)) (assoc :valid-at (impl/opt-get (.validAt d)))))
(defn- certificate->map [^Certificate c]
  (cond-> {:id (.id c) :certificate-details (certificate-details->map (.certificateDetails c)) :created-at (.createdAt c)}
    (.isPresent (.name c)) (assoc :name (impl/opt-get (.name c)))
    (.isPresent (.active c)) (assoc :active (impl/opt-get (.active c)))))
(defn- certificate-list->map [^CertificateListResponse c]
  (cond-> {:id (.id c) :active (.active c) :certificate-details (certificate-list-details->map (.certificateDetails c)) :created-at (.createdAt c)}
    (.isPresent (.name c)) (assoc :name (impl/opt-get (.name c)))))
(defn certificate-create [^OpenAIClient client req] (impl/with-api-errors (let [^CertificateService s (.certificates (organization client))] (certificate->map (.create s (->certificate-create-params req))))))
(defn certificate-retrieve
  ([^OpenAIClient client ^String id] (certificate-retrieve client id {}))
  ([^OpenAIClient client ^String id opts] (impl/with-api-errors (let [^CertificateService s (.certificates (organization client))] (certificate->map (.retrieve s (->certificate-retrieve-params id opts)))))))
(defn certificate-update [^OpenAIClient client ^String id opts] (impl/with-api-errors (let [^CertificateService s (.certificates (organization client))] (certificate->map (.update s (->certificate-update-params id opts))))))
(defn certificate-list
  ([^OpenAIClient client] (certificate-list client {}))
  ([^OpenAIClient client opts] (impl/with-api-errors (let [^CertificateService s (.certificates (organization client)) ^CertificateListPage p (.list s (->certificate-list-params opts))] (mapv certificate-list->map (impl/all-pages p))))))
(defn certificate-delete [^OpenAIClient client ^String id] (impl/with-api-errors (let [^CertificateService s (.certificates (organization client)) ^CertificateDeleteResponse r (.delete s id)] {:id (.id r)})))
(defn- ->certificate-activate-params ^CertificateActivateParams [^String id]
  (let [b (CertificateActivateParams/builder)
        ids (doto (java.util.ArrayList.) (.add id))]
    (.certificateIds b ids) (.build b)))
(defn- ->certificate-deactivate-params ^CertificateDeactivateParams [^String id]
  (let [b (CertificateDeactivateParams/builder)
        ids (doto (java.util.ArrayList.) (.add id))]
    (.certificateIds b ids) (.build b)))
(defn- certificate-activate->map [^CertificateActivateResponse c] (cond-> {:id (.id c) :active (.active c) :certificate-details (certificate-activate-details->map (.certificateDetails c)) :created-at (.createdAt c)} (.isPresent (.name c)) (assoc :name (impl/opt-get (.name c)))))
(defn- certificate-deactivate->map [^CertificateDeactivateResponse c] (cond-> {:id (.id c) :active (.active c) :certificate-details (certificate-deactivate-details->map (.certificateDetails c)) :created-at (.createdAt c)} (.isPresent (.name c)) (assoc :name (impl/opt-get (.name c)))))
(defn certificate-activate [^OpenAIClient client ^String id] (impl/with-api-errors (let [^CertificateService s (.certificates (organization client)) ^CertificateActivatePage p (.activate s (->certificate-activate-params id))] (mapv certificate-activate->map (impl/all-pages p)))))
(defn certificate-deactivate [^OpenAIClient client ^String id] (impl/with-api-errors (let [^CertificateService s (.certificates (organization client)) ^CertificateDeactivatePage p (.deactivate s (->certificate-deactivate-params id))] (mapv certificate-deactivate->map (impl/all-pages p)))))

(defn- data-retention->map [^OrganizationDataRetention d] {:type (impl/->keyword (.type d))})
(defn- ->data-retention-update-params ^DataRetentionUpdateParams [{:keys [retention-type]}]
  (when-not retention-type (impl/missing-key! :retention-type))
  (-> (DataRetentionUpdateParams/builder) (.retentionType (DataRetentionUpdateParams$RetentionType/of (impl/enum-name retention-type))) (.build)))
(defn data-retention-retrieve [^OpenAIClient client] (impl/with-api-errors (let [^DataRetentionService s (.dataRetention (organization client))] (data-retention->map (.retrieve s)))))
(defn data-retention-update [^OpenAIClient client req] (impl/with-api-errors (let [^DataRetentionService s (.dataRetention (organization client))] (data-retention->map (.update s (->data-retention-update-params req))))))
(defn- ->group-create-params ^GroupCreateParams [{:keys [name]}]
  (when-not name (impl/missing-key! :name))
  (-> (GroupCreateParams/builder) (.name ^String name) (.build)))
(defn- ->group-update-params ^GroupUpdateParams [^String id {:keys [name]}]
  (when-not name (impl/missing-key! :name))
  (-> (GroupUpdateParams/builder) (.groupId id) (.name ^String name) (.build)))
(defn- ->group-list-params ^GroupListParams [{:keys [after limit order]}]
  (let [b (GroupListParams/builder)]
    (when after (.after b ^String after))
    (when limit (.limit b (long limit)))
    (when order (.order b (GroupListParams$Order/of (impl/enum-name order))))
    (.build b)))
(defn- group->map [^Group g]
  {:id (.idOrThrow g) :created-at (.createdAtOrThrow g) :group-type (impl/->keyword (.groupTypeOrThrow g))
   :is-scim-managed (.isScimManagedOrThrow g) :name (.nameOrThrow g)})
(defn- group-update->map [^GroupUpdateResponse g]
  {:id (.id g) :created-at (.createdAt g) :is-scim-managed (.isScimManaged g) :name (.name g)})
(defn group-create [^OpenAIClient client req]
  (impl/with-api-errors (let [^GroupService s (.groups (organization client))] (group->map (.create s (->group-create-params req))))))
(defn group-retrieve [^OpenAIClient client ^String id]
  (impl/with-api-errors (let [^GroupService s (.groups (organization client))] (group->map (.retrieve s id)))))
(defn group-update [^OpenAIClient client ^String id req]
  (impl/with-api-errors (let [^GroupService s (.groups (organization client))] (group-update->map (.update s (->group-update-params id req))))))
(defn group-list
  ([^OpenAIClient client] (group-list client {}))
  ([^OpenAIClient client opts] (impl/with-api-errors (let [^GroupService s (.groups (organization client)) ^GroupListPage p (.list s (->group-list-params opts))] (mapv group->map (impl/all-pages p))))))
(defn group-delete [^OpenAIClient client ^String id]
  (impl/with-api-errors (let [^GroupService s (.groups (organization client)) ^GroupDeleteResponse r (.delete s id)] {:id (.id r) :deleted (.deleted r)})))
(defn- ->invite-project ^InviteCreateParams$Project [{:keys [id role]}]
  (when-not id (impl/missing-key! :id)) (when-not role (impl/missing-key! :role))
  (-> (InviteCreateParams$Project/builder) (.id ^String id) (.role (InviteCreateParams$Project$Role/of (impl/enum-name role))) (.build)))
(defn- ->invite-create-params ^InviteCreateParams [{:keys [email role projects]}]
  (when-not email (impl/missing-key! :email)) (when-not role (impl/missing-key! :role))
  (let [b (InviteCreateParams/builder)] (.email b ^String email) (.role b (InviteCreateParams$Role/of (impl/enum-name role)))
    (when projects (.projects b ^java.util.List (mapv ->invite-project projects))) (.build b)))
(defn- ->invite-list-params ^InviteListParams [{:keys [after limit]}]
  (let [b (InviteListParams/builder)] (when after (.after b ^String after)) (when limit (.limit b (long limit))) (.build b)))
(defn- invite-project->map [^Invite$Project p] {:id (.id p) :role (impl/->keyword (.role p))})
(defn- invite->map [^Invite i]
  (cond-> {:id (.idOrThrow i) :created-at (.createdAtOrThrow i) :email (.emailOrThrow i) :projects (mapv invite-project->map (.projectsOrThrow i)) :role (impl/->keyword (.roleOrThrow i)) :status (impl/->keyword (.statusOrThrow i))}
    (.isPresent (.acceptedAt i)) (assoc :accepted-at (impl/opt-get (.acceptedAt i)))
    (.isPresent (.expiresAt i)) (assoc :expires-at (impl/opt-get (.expiresAt i)))))
(defn invite-create [^OpenAIClient client req] (impl/with-api-errors (let [^InviteService s (.invites (organization client))] (invite->map (.create s (->invite-create-params req))))))
(defn invite-retrieve [^OpenAIClient client ^String id] (impl/with-api-errors (let [^InviteService s (.invites (organization client))] (invite->map (.retrieve s id)))))
(defn invite-list
  ([^OpenAIClient client] (invite-list client {}))
  ([^OpenAIClient client opts] (impl/with-api-errors (let [^InviteService s (.invites (organization client)) ^InviteListPage p (.list s (->invite-list-params opts))] (mapv invite->map (impl/all-pages p))))))
(defn invite-delete [^OpenAIClient client ^String id] (impl/with-api-errors (let [^InviteService s (.invites (organization client)) ^InviteDeleteResponse r (.delete s id)] {:id (.id r) :deleted (.deleted r)})))
(defn- ->project-update-params ^ProjectUpdateParams [^String project-id {:keys [name external-key-id geography access-programs]}]
  (when-not name (impl/missing-key! :name))
  (let [b (ProjectUpdateParams/builder)]
    (.projectId b project-id)
    (.name b ^String name)
    (when access-programs (.accessPrograms b ^com.openai.models.admin.organization.projects.ProjectUpdateParams$AccessPrograms (impl/sdk-input-object access-programs com.openai.models.admin.organization.projects.ProjectUpdateParams$AccessPrograms)))
    (when external-key-id (.externalKeyId b ^String external-key-id))
    (when geography (.geography b ^String geography))
    (.build b)))
(defn- ->project-list-params ^ProjectListParams [{:keys [after include-archived limit]}]
  (let [b (ProjectListParams/builder)]
    (when after (.after b ^String after))
    (when (some? include-archived) (.includeArchived b (boolean include-archived)))
    (when limit (.limit b (long limit)))
    (.build b)))
(defn- project->map [^Project p]
  (cond-> {:id (.idOrThrow p) :created-at (.createdAtOrThrow p)}
    (.isPresent (.accessPrograms p)) (assoc :access-programs (let [programs (impl/sdk-object->clj (impl/opt-get (.accessPrograms p)))]
                              (cond-> programs (:cyber programs) (update :cyber impl/->keyword))))
    (.isPresent (.archivedAt p)) (assoc :archived-at (impl/opt-get (.archivedAt p)))
    (.isPresent (.externalKeyId p)) (assoc :external-key-id (impl/opt-get (.externalKeyId p)))
    (.isPresent (.name p)) (assoc :name (impl/opt-get (.name p)))
    (.isPresent (.residency p))
    (assoc :residency
           (impl/->keyword
            (.asString ^com.openai.models.admin.organization.projects.ProjectResidency
                       (impl/opt-get (.residency p)))))
    (.isPresent (.status p)) (assoc :status (impl/opt-get (.status p)))))
(defn project-create [^OpenAIClient client req]
  (impl/with-api-errors (let [^ProjectService s (.projects (organization client))] (project->map (.create s (->project-create-params req))))))
(defn project-retrieve [^OpenAIClient client ^String project-id]
  (impl/with-api-errors (let [^ProjectService s (.projects (organization client))] (project->map (.retrieve s project-id)))))
(defn project-update "Update a project. Send :external-key-id changes in a separate request." [^OpenAIClient client ^String project-id opts]
  (impl/with-api-errors (let [^ProjectService s (.projects (organization client))] (project->map (.update s (->project-update-params project-id opts))))))
(defn project-list
  ([^OpenAIClient client] (project-list client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors (let [^ProjectService s (.projects (organization client)) ^ProjectListPage p (.list s (->project-list-params opts))] (mapv project->map (impl/all-pages p))))))
(defn project-archive [^OpenAIClient client ^String project-id]
  (impl/with-api-errors (let [^ProjectService s (.projects (organization client))] (project->map (.archive s project-id)))))

(defn- project-text-watermarking->map
  [^com.openai.models.admin.organization.projects.textwatermarking.ProjectTextWatermarking watermarking]
  (cond-> {}
    (.isPresent (.object_ watermarking)) (assoc :object (impl/json-value->clj (._object_ watermarking)))
    (.isPresent (.enabledModelIds watermarking))
    (assoc :enabled-model-ids (vec (impl/opt-get (.enabledModelIds watermarking))))
    (.isPresent (.source watermarking))
    (assoc :source (impl/->keyword (impl/opt-get (.source watermarking))))))

(defn- ->project-text-watermarking-retrieve-params
  ^com.openai.models.admin.organization.projects.textwatermarking.TextWatermarkingRetrieveParams
  [project-id]
  (when-not project-id (impl/missing-key! :project-id))
  (-> (com.openai.models.admin.organization.projects.textwatermarking.TextWatermarkingRetrieveParams/builder)
      (.projectId ^String project-id)
      (.build)))

(defn- ->project-text-watermarking-update-params
  ^com.openai.models.admin.organization.projects.textwatermarking.TextWatermarkingUpdateParams
  [project-id {:keys [enabled-model-ids source]}]
  (when-not project-id (impl/missing-key! :project-id))
  (let [^com.openai.models.admin.organization.projects.textwatermarking.TextWatermarkingUpdateParams$Builder b
        (com.openai.models.admin.organization.projects.textwatermarking.TextWatermarkingUpdateParams/builder)]
    (.projectId b ^String project-id)
    (when (some? enabled-model-ids) (.enabledModelIds b ^java.util.List enabled-model-ids))
    (when source
      (.source b (com.openai.models.admin.organization.projects.textwatermarking.TextWatermarkingUpdateParams$Source/of
                  (impl/enum-name source))))
    (.build b)))

(defn get-project-text-watermarking
  "Retrieve a project's text-watermarking configuration."
  [^OpenAIClient client project-id]
  (impl/with-api-errors
    (let [^ProjectService projects (.projects (organization client))
          ^com.openai.services.blocking.admin.organization.projects.TextWatermarkingService service
          (.textWatermarking projects)]
      (project-text-watermarking->map
       (.retrieve service (->project-text-watermarking-retrieve-params project-id))))))

(defn update-project-text-watermarking
  "Update a project's text-watermarking configuration with `:enabled-model-ids` and `:source`."
  [^OpenAIClient client project-id opts]
  (impl/with-api-errors
    (let [^ProjectService projects (.projects (organization client))
          ^com.openai.services.blocking.admin.organization.projects.TextWatermarkingService service
          (.textWatermarking projects)]
      (project-text-watermarking->map
       (.update service (->project-text-watermarking-update-params project-id opts))))))
(defn- ->role-create-params ^RoleCreateParams [{:keys [role-name permissions description]}]
  (when-not role-name (impl/missing-key! :role-name))
  (when-not permissions (impl/missing-key! :permissions))
  (let [b (RoleCreateParams/builder)] (.roleName b ^String role-name) (.permissions b ^java.util.List permissions)
    (when description (.description b ^String description)) (.build b)))
(defn- ->role-update-params ^RoleUpdateParams [^String id {:keys [description permissions]}]
  (let [b (RoleUpdateParams/builder)] (.roleId b id)
    (when description (.description b ^String description))
    (when permissions (.permissions b ^java.util.List permissions)) (.build b)))
(defn- ->role-list-params ^RoleListParams [{:keys [after limit order]}]
  (let [b (RoleListParams/builder)] (when after (.after b ^String after)) (when limit (.limit b (long limit)))
    (when order (.order b (RoleListParams$Order/of (impl/enum-name order)))) (.build b)))
(defn- role->map [^Role r]
  (cond-> {:id (.id r) :name (.name r) :permissions (vec (.permissions r))
           :predefined-role (.predefinedRole r) :resource-type (.resourceType r)}
    (.isPresent (.description r)) (assoc :description (impl/opt-get (.description r)))))
(defn role-create [^OpenAIClient client req] (impl/with-api-errors (let [^RoleService s (.roles (organization client))] (role->map (.create s (->role-create-params req))))))
(defn role-retrieve [^OpenAIClient client ^String id] (impl/with-api-errors (let [^RoleService s (.roles (organization client))] (role->map (.retrieve s id)))))
(defn role-update [^OpenAIClient client ^String id opts] (impl/with-api-errors (let [^RoleService s (.roles (organization client))] (role->map (.update s (->role-update-params id opts))))))
(defn role-list
  ([^OpenAIClient client] (role-list client {}))
  ([^OpenAIClient client opts] (impl/with-api-errors (let [^RoleService s (.roles (organization client)) ^RoleListPage p (.list s (->role-list-params opts))] (mapv role->map (impl/all-pages p))))))
(defn role-delete [^OpenAIClient client ^String id] (impl/with-api-errors (let [^RoleService s (.roles (organization client)) ^RoleDeleteResponse r (.delete s id)] {:id (.id r) :deleted (.deleted r)})))
(defn- ->spend-alert-create-channel ^SpendAlertCreateParams$NotificationChannel [{:keys [recipients subject-prefix type]}]
  (when-not recipients (impl/missing-key! :recipients)) (when-not type (impl/missing-key! :type))
  (let [b (SpendAlertCreateParams$NotificationChannel/builder)]
    (.recipients b ^java.util.List recipients) (.type b (JsonValue/from (impl/enum-name type)))
    (when subject-prefix (.subjectPrefix b ^String subject-prefix)) (.build b)))
(defn- ->spend-alert-create-params ^SpendAlertCreateParams [{:keys [currency interval notification-channel threshold-amount]}]
  (when-not currency (impl/missing-key! :currency)) (when-not interval (impl/missing-key! :interval))
  (when-not notification-channel (impl/missing-key! :notification-channel))
  (when-not threshold-amount (impl/missing-key! :threshold-amount))
  (-> (SpendAlertCreateParams/builder)
      (.currency (SpendAlertCreateParams$Currency/of (impl/enum-name currency)))
      (.interval (SpendAlertCreateParams$Interval/of (impl/enum-name interval)))
      (.notificationChannel (->spend-alert-create-channel notification-channel))
      (.thresholdAmount (long threshold-amount)) (.build)))
(defn- ->spend-alert-update-channel ^SpendAlertUpdateParams$NotificationChannel [{:keys [recipients subject-prefix type]}]
  (when-not recipients (impl/missing-key! :recipients)) (when-not type (impl/missing-key! :type))
  (let [b (SpendAlertUpdateParams$NotificationChannel/builder)]
    (.recipients b ^java.util.List recipients) (.type b (JsonValue/from (impl/enum-name type)))
    (when subject-prefix (.subjectPrefix b ^String subject-prefix)) (.build b)))
(defn- ->spend-alert-update-params ^SpendAlertUpdateParams [^String alert-id {:keys [currency interval notification-channel threshold-amount]}]
  (let [b (SpendAlertUpdateParams/builder)] (.alertId b alert-id)
    (when currency (.currency b (SpendAlertUpdateParams$Currency/of (impl/enum-name currency))))
    (when interval (.interval b (SpendAlertUpdateParams$Interval/of (impl/enum-name interval))))
    (when notification-channel (.notificationChannel b (->spend-alert-update-channel notification-channel)))
    (when threshold-amount (.thresholdAmount b (long threshold-amount))) (.build b)))
(defn- ->spend-alert-list-params ^SpendAlertListParams [{:keys [after before limit order]}]
  (let [b (SpendAlertListParams/builder)]
    (when after (.after b ^String after)) (when before (.before b ^String before))
    (when limit (.limit b (long limit)))
    (when order (.order b (SpendAlertListParams$Order/of (impl/enum-name order)))) (.build b)))
(defn- spend-alert-channel->map [^OrganizationSpendAlert$NotificationChannel c]
  (cond-> {:recipients (vec (.recipientsOrThrow c)) :type (impl/json-value->clj (._type c))}
    (.isPresent (.subjectPrefix c)) (assoc :subject-prefix (impl/opt-get (.subjectPrefix c)))))
(defn- spend-alert->map [^OrganizationSpendAlert a]
  {:id (.idOrThrow a) :currency (impl/->keyword (.currencyOrThrow a)) :interval (impl/->keyword (.intervalOrThrow a))
   :notification-channel (spend-alert-channel->map (.notificationChannelOrThrow a)) :threshold-amount (.thresholdAmountOrThrow a)})
(defn spend-alert-create [^OpenAIClient client req] (impl/with-api-errors (let [^SpendAlertService s (.spendAlerts (organization client))] (spend-alert->map (.create s (->spend-alert-create-params req))))))
(defn spend-alert-retrieve [^OpenAIClient client ^String alert-id] (impl/with-api-errors (let [^SpendAlertService s (.spendAlerts (organization client))] (spend-alert->map (.retrieve s alert-id)))))
(defn spend-alert-update [^OpenAIClient client ^String alert-id opts] (impl/with-api-errors (let [^SpendAlertService s (.spendAlerts (organization client))] (spend-alert->map (.update s (->spend-alert-update-params alert-id opts))))))
(defn spend-alert-list
  ([^OpenAIClient client] (spend-alert-list client {}))
  ([^OpenAIClient client opts] (impl/with-api-errors (let [^SpendAlertService s (.spendAlerts (organization client)) ^SpendAlertListPage p (.list s (->spend-alert-list-params opts))] (mapv spend-alert->map (impl/all-pages p))))))
(defn spend-alert-delete [^OpenAIClient client ^String alert-id]
  (impl/with-api-errors (let [^SpendAlertService s (.spendAlerts (organization client)) ^OrganizationSpendAlertDeleted r (.delete s alert-id)] {:id (.id r) :deleted (.deleted r)})))

;; Spend limits

(defn- ->spend-limit-notification-channel ^SpendLimitUpdateParams$NotificationChannel
  [{:keys [recipients subject-prefix]}]
  (let [^SpendLimitUpdateParams$NotificationChannel$Builder b
        (SpendLimitUpdateParams$NotificationChannel/builder)]
    (when recipients (.recipients b ^java.util.List (vec recipients)))
    (when subject-prefix (.subjectPrefix b ^String subject-prefix))
    (.build b)))

(defn- ->spend-limit-update-params ^SpendLimitUpdateParams
  [{:keys [currency interval threshold-amount notification-channel]}]
  (when-not currency (impl/missing-key! :currency)) (when-not interval (impl/missing-key! :interval))
  (when-not (some? threshold-amount) (impl/missing-key! :threshold-amount))
  (let [b (SpendLimitUpdateParams/builder)]
    (.currency b (SpendLimitUpdateParams$Currency/of (impl/enum-name currency)))
    (.interval b (SpendLimitUpdateParams$Interval/of (impl/enum-name interval)))
    (.thresholdAmount b (long threshold-amount))
    (when notification-channel
      (.notificationChannel b (->spend-limit-notification-channel notification-channel)))
    (.build b)))
(defn- spend-limit->map [^OrganizationSpendLimit a]
  (cond-> {:currency (impl/->keyword (.currencyOrThrow a)) :enforcement (impl/->keyword (.statusOrThrow (.enforcementOrThrow a)))
           :interval (impl/->keyword (.intervalOrThrow a)) :threshold-amount (.thresholdAmountOrThrow a)}
    (.isPresent (.notificationChannel a))
    (assoc :notification-channel
           (let [^OrganizationSpendLimit$NotificationChannel channel (impl/opt-get (.notificationChannel a))]
             (cond-> {:recipients (vec (.recipientsOrThrow channel))}
               (.isPresent (.subjectPrefix channel))
               (assoc :subject-prefix (impl/opt-get (.subjectPrefix channel))))))))
(defn- spend-limit-deleted->map [^OrganizationSpendLimitDeleted a] {:deleted (.deletedOrThrow a)})
(defn spend-limit-retrieve [^OpenAIClient client]
  (impl/with-api-errors (let [^SpendLimitService s (.spendLimit (organization client))] (spend-limit->map (.retrieve s)))))
(defn spend-limit-update [^OpenAIClient client opts]
  (impl/with-api-errors (let [^SpendLimitService s (.spendLimit (organization client))] (spend-limit->map (.update s (->spend-limit-update-params opts))))))
(defn spend-limit-delete [^OpenAIClient client]
  (impl/with-api-errors (let [^SpendLimitService s (.spendLimit (organization client))] (spend-limit-deleted->map (.delete s)))))

;; Health alert rules

(defn- health-map [value]
  (letfn [(convert [x]
            (cond
              (map? x) (into {} (map (fn [[k v]] [k (cond
                                                        (and (#{:type :object :status-class :metric :source-tier} k) (string? v)) (impl/->keyword v)
                                                        (= :service-tiers k) (mapv impl/->keyword v)
                                                        :else (convert v))]) x))
              (vector? x) (mapv convert x)
              :else x))]
    (convert (impl/sdk-object->clj value))))

(defn- ->health-alert-rule-create-params ^AlertRuleCreateParams [req]
  (doseq [k [:condition :name]] (when-not (get req k) (impl/missing-key! k)))
  (-> (AlertRuleCreateParams/builder)
      (.body ^AlertRuleCreateParams$Body (impl/sdk-input-object req AlertRuleCreateParams$Body))
      (.build)))

(defn- ->health-alert-rule-update-params ^AlertRuleUpdateParams [id req]
  (when-not id (impl/missing-key! :id))
  (when-not (some? (:expected-version req)) (impl/missing-key! :expected-version))
  (-> (AlertRuleUpdateParams/builder)
      (.alertRuleId ^String id)
      (.body ^AlertRuleUpdateParams$Body (impl/sdk-input-object req AlertRuleUpdateParams$Body))
      (.build)))

(defn- ->health-alert-rule-list-params ^AlertRuleListParams [{:keys [enabled limit page type]}]
  (let [b (AlertRuleListParams/builder)]
    (when (some? enabled) (.enabled b (boolean enabled)))
    (when limit (.limit b (long limit)))
    (when page (.page b ^String page))
    (when type (.type b (AlertRuleListParams$Type/of (impl/enum-name type))))
    (.build b)))

(defn- ->health-alert-rule-delete-params ^AlertRuleDeleteParams [id expected-version]
  (when-not id (impl/missing-key! :id))
  (when-not (some? expected-version) (impl/missing-key! :expected-version))
  (-> (AlertRuleDeleteParams/builder) (.alertRuleId ^String id)
      (.expectedVersion (long expected-version)) (.build)))

(defn- ->health-alert-retrieve-params ^AlertRetrieveParams [id]
  (when-not id (impl/missing-key! :id))
  (-> (AlertRetrieveParams/builder) (.alertId ^String id) (.build)))

(defn- health-service ^HealthService [^OpenAIClient client]
  (.health (organization client)))

(defn create-health-alert-rule [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^AlertRuleService s (.alertRules (health-service client))]
      (health-map (.create s (->health-alert-rule-create-params req))))))

(defn get-health-alert-rule [^OpenAIClient client id]
  (when-not id (impl/missing-key! :id))
  (impl/with-api-errors
    (let [^AlertRuleService s (.alertRules (health-service client))]
      (health-map (.retrieve s ^String id)))))

(defn update-health-alert-rule [^OpenAIClient client id req]
  (impl/with-api-errors
    (let [^AlertRuleService s (.alertRules (health-service client))]
      (health-map (.update s (->health-alert-rule-update-params id req))))))

(defn list-health-alert-rules
  ([^OpenAIClient client] (list-health-alert-rules client {}))
  ([^OpenAIClient client opts]
   (impl/with-api-errors
     (let [^AlertRuleService s (.alertRules (health-service client))
           ^AlertRuleListPage p (.list s (->health-alert-rule-list-params opts))]
       (mapv health-map (impl/all-pages p))))))

(defn delete-health-alert-rule [^OpenAIClient client id expected-version]
  (impl/with-api-errors
    (let [^AlertRuleService s (.alertRules (health-service client))]
      (health-map (.delete s (->health-alert-rule-delete-params id expected-version))))))

(defn get-health-alert [^OpenAIClient client id]
  (impl/with-api-errors
    (let [^AlertService s (.alerts (health-service client))]
      (health-map (.retrieve s (->health-alert-retrieve-params id))))))
(defn- ->user-update-params ^UserUpdateParams [^String id {:keys [developer-persona role role-id technical-level]}]
  (let [b (UserUpdateParams/builder)] (.userId b id)
    (when developer-persona (.developerPersona b ^String developer-persona))
    (when role (.role b ^String role)) (when role-id (.roleId b ^String role-id))
    (when technical-level (.technicalLevel b ^String technical-level)) (.build b)))
(defn- ->user-list-params ^UserListParams [{:keys [after limit]}]
  (let [b (UserListParams/builder)] (when after (.after b ^String after)) (when limit (.limit b (long limit))) (.build b)))
(defn- organization-user->map [^OrganizationUser u]
  (cond-> {:id (.id u) :added-at (.addedAt u)}
    (.isPresent (.apiKeyLastUsedAt u)) (assoc :api-key-last-used-at (impl/opt-get (.apiKeyLastUsedAt u)))
    (.isPresent (.created u)) (assoc :created (impl/opt-get (.created u)))
    (.isPresent (.developerPersona u)) (assoc :developer-persona (impl/opt-get (.developerPersona u)))
    (.isPresent (.email u)) (assoc :email (impl/opt-get (.email u)))
    (.isPresent (.isDefault u)) (assoc :is-default (impl/opt-get (.isDefault u)))
    (.isPresent (.isScaleTierAuthorizedPurchaser u)) (assoc :is-scale-tier-authorized-purchaser (impl/opt-get (.isScaleTierAuthorizedPurchaser u)))
    (.isPresent (.isScimManaged u)) (assoc :is-scim-managed (impl/opt-get (.isScimManaged u)))
    (.isPresent (.isServiceAccount u)) (assoc :is-service-account (impl/opt-get (.isServiceAccount u)))
    (.isPresent (.name u)) (assoc :name (impl/opt-get (.name u)))
    (.isPresent (.role u)) (assoc :role (impl/opt-get (.role u)))
    (.isPresent (.technicalLevel u)) (assoc :technical-level (impl/opt-get (.technicalLevel u)))))
(defn user-retrieve [^OpenAIClient client ^String id] (impl/with-api-errors (let [^UserService s (.users (organization client))] (organization-user->map (.retrieve s id)))))
(defn user-update [^OpenAIClient client ^String id opts] (impl/with-api-errors (let [^UserService s (.users (organization client))] (organization-user->map (.update s (->user-update-params id opts))))))
(defn user-list
  ([^OpenAIClient client] (user-list client {}))
  ([^OpenAIClient client opts] (impl/with-api-errors (let [^UserService s (.users (organization client)) ^UserListPage p (.list s (->user-list-params opts))] (mapv organization-user->map (impl/all-pages p))))))
(defn user-delete [^OpenAIClient client ^String id] (impl/with-api-errors (let [^UserService s (.users (organization client)) ^UserDeleteResponse r (.delete s id)] {:id (.id r) :deleted (.deleted r)})))

(defn- ->group-role-create-params ^com.openai.models.admin.organization.groups.roles.RoleCreateParams [^String group-id {:keys [role-id]}]
  (when-not role-id (impl/missing-key! :role-id))
  (-> (com.openai.models.admin.organization.groups.roles.RoleCreateParams/builder) (.groupId group-id) (.roleId ^String role-id) (.build)))
(defn- ->group-role-retrieve-params ^com.openai.models.admin.organization.groups.roles.RoleRetrieveParams [^String group-id ^String role-id]
  (-> (com.openai.models.admin.organization.groups.roles.RoleRetrieveParams/builder) (.groupId group-id) (.roleId role-id) (.build)))
(defn- ->group-role-list-params ^com.openai.models.admin.organization.groups.roles.RoleListParams [^String group-id {:keys [after limit order]}]
  (let [b (com.openai.models.admin.organization.groups.roles.RoleListParams/builder)] (.groupId b group-id)
    (when after (.after b ^String after)) (when limit (.limit b (long limit)))
    (when order (.order b (com.openai.models.admin.organization.groups.roles.RoleListParams$Order/of (impl/enum-name order)))) (.build b)))
(defn- group-role-retrieve->map [^com.openai.models.admin.organization.groups.roles.RoleRetrieveResponse r]
  (cond-> {:id (.id r) :name (.name r) :permissions (vec (.permissions r)) :predefined-role (.predefinedRole r) :resource-type (.resourceType r)}
    (.isPresent (.createdAt r)) (assoc :created-at (impl/opt-get (.createdAt r)))
    (.isPresent (.createdBy r)) (assoc :created-by (impl/opt-get (.createdBy r)))
    (.isPresent (.description r)) (assoc :description (impl/opt-get (.description r)))
    (.isPresent (.updatedAt r)) (assoc :updated-at (impl/opt-get (.updatedAt r)))))
(defn- group-role-list->map [^com.openai.models.admin.organization.groups.roles.RoleListResponse r]
  (cond-> {:id (.id r) :name (.name r) :permissions (vec (.permissions r)) :predefined-role (.predefinedRole r) :resource-type (.resourceType r)}
    (.isPresent (.createdAt r)) (assoc :created-at (impl/opt-get (.createdAt r)))
    (.isPresent (.createdBy r)) (assoc :created-by (impl/opt-get (.createdBy r)))
    (.isPresent (.description r)) (assoc :description (impl/opt-get (.description r)))
    (.isPresent (.updatedAt r)) (assoc :updated-at (impl/opt-get (.updatedAt r)))))
(defn- group-role-create->map [^com.openai.models.admin.organization.groups.roles.RoleCreateResponse r]
  (let [^com.openai.models.admin.organization.groups.roles.RoleCreateResponse$Group g (.group r)]
    {:group {:id (.id g) :created-at (.createdAt g) :name (.name g) :scim-managed (.scimManaged g)} :role (role->map (.role r))}))
(defn group-role-create [^OpenAIClient client ^String group-id req] (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.groups.RoleService s (.roles (.groups (organization client)))] (group-role-create->map (.create s (->group-role-create-params group-id req))))))
(defn group-role-retrieve [^OpenAIClient client ^String group-id ^String role-id] (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.groups.RoleService s (.roles (.groups (organization client)))] (group-role-retrieve->map (.retrieve s (->group-role-retrieve-params group-id role-id))))))
(defn group-role-list
  ([^OpenAIClient client ^String group-id] (group-role-list client group-id {}))
  ([^OpenAIClient client ^String group-id opts] (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.groups.RoleService s (.roles (.groups (organization client))) ^com.openai.models.admin.organization.groups.roles.RoleListPage p (.list s (->group-role-list-params group-id opts))] (mapv group-role-list->map (impl/all-pages p))))))
(defn group-role-delete [^OpenAIClient client ^String group-id ^String role-id]
  (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.groups.RoleService s (.roles (.groups (organization client))) p (-> (com.openai.models.admin.organization.groups.roles.RoleDeleteParams/builder) (.groupId group-id) (.roleId role-id) (.build)) ^com.openai.models.admin.organization.groups.roles.RoleDeleteResponse r (.delete s p)] {:deleted (.deleted r)})))

(defn- ->group-user-create-params ^com.openai.models.admin.organization.groups.users.UserCreateParams [^String group-id {:keys [user-id]}]
  (when-not user-id (impl/missing-key! :user-id))
  (-> (com.openai.models.admin.organization.groups.users.UserCreateParams/builder) (.groupId group-id) (.userId ^String user-id) (.build)))
(defn- ->group-user-retrieve-params ^com.openai.models.admin.organization.groups.users.UserRetrieveParams [^String group-id ^String user-id]
  (-> (com.openai.models.admin.organization.groups.users.UserRetrieveParams/builder) (.groupId group-id) (.userId user-id) (.build)))
(defn- ->group-user-list-params ^com.openai.models.admin.organization.groups.users.UserListParams [^String group-id {:keys [after limit order]}]
  (let [b (com.openai.models.admin.organization.groups.users.UserListParams/builder)] (.groupId b group-id)
    (when after (.after b ^String after)) (when limit (.limit b (long limit)))
    (when order (.order b (com.openai.models.admin.organization.groups.users.UserListParams$Order/of (impl/enum-name order)))) (.build b)))
(defn- group-user-retrieve->map [^com.openai.models.admin.organization.groups.users.UserRetrieveResponse u]
  (cond-> {:id (.id u) :name (.name u) :user-type (impl/->keyword (.userType u))}
    (.isPresent (.email u)) (assoc :email (impl/opt-get (.email u)))
    (.isPresent (.isServiceAccount u)) (assoc :is-service-account (impl/opt-get (.isServiceAccount u)))
    (.isPresent (.picture u)) (assoc :picture (impl/opt-get (.picture u)))))
(defn- group-user-list->map [^com.openai.models.admin.organization.groups.users.OrganizationGroupUser u]
  (cond-> {:id (.id u) :name (.name u)} (.isPresent (.email u)) (assoc :email (impl/opt-get (.email u)))))
(defn group-user-create [^OpenAIClient client ^String group-id req] (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.groups.UserService s (.users (.groups (organization client))) ^com.openai.models.admin.organization.groups.users.UserCreateResponse r (.create s (->group-user-create-params group-id req))] {:group-id (.groupId r) :user-id (.userId r)})))
(defn group-user-retrieve [^OpenAIClient client ^String group-id ^String user-id] (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.groups.UserService s (.users (.groups (organization client)))] (group-user-retrieve->map (.retrieve s (->group-user-retrieve-params group-id user-id))))))
(defn group-user-list
  ([^OpenAIClient client ^String group-id] (group-user-list client group-id {}))
  ([^OpenAIClient client ^String group-id opts] (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.groups.UserService s (.users (.groups (organization client))) ^com.openai.models.admin.organization.groups.users.UserListPage p (.list s (->group-user-list-params group-id opts))] (mapv group-user-list->map (impl/all-pages p))))))
(defn group-user-delete [^OpenAIClient client ^String group-id ^String user-id]
  (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.groups.UserService s (.users (.groups (organization client))) p (-> (com.openai.models.admin.organization.groups.users.UserDeleteParams/builder) (.groupId group-id) (.userId user-id) (.build)) ^com.openai.models.admin.organization.groups.users.UserDeleteResponse r (.delete s p)] {:deleted (.deleted r)})))

(defn- ->user-role-create-params ^com.openai.models.admin.organization.users.roles.RoleCreateParams [^String user-id {:keys [role-id]}]
  (when-not role-id (impl/missing-key! :role-id))
  (-> (com.openai.models.admin.organization.users.roles.RoleCreateParams/builder) (.userId user-id) (.roleId ^String role-id) (.build)))
(defn- ->user-role-retrieve-params ^com.openai.models.admin.organization.users.roles.RoleRetrieveParams [^String user-id ^String role-id]
  (-> (com.openai.models.admin.organization.users.roles.RoleRetrieveParams/builder) (.userId user-id) (.roleId role-id) (.build)))
(defn- ->user-role-list-params ^com.openai.models.admin.organization.users.roles.RoleListParams [^String user-id {:keys [after limit order]}]
  (let [b (com.openai.models.admin.organization.users.roles.RoleListParams/builder)] (.userId b user-id)
    (when after (.after b ^String after)) (when limit (.limit b (long limit)))
    (when order (.order b (com.openai.models.admin.organization.users.roles.RoleListParams$Order/of (impl/enum-name order)))) (.build b)))
(defn- user-role-retrieve->map [^com.openai.models.admin.organization.users.roles.RoleRetrieveResponse r]
  (cond-> {:id (.id r) :name (.name r) :permissions (vec (.permissions r)) :predefined-role (.predefinedRole r) :resource-type (.resourceType r)}
    (.isPresent (.createdAt r)) (assoc :created-at (impl/opt-get (.createdAt r)))
    (.isPresent (.createdBy r)) (assoc :created-by (impl/opt-get (.createdBy r)))
    (.isPresent (.description r)) (assoc :description (impl/opt-get (.description r)))
    (.isPresent (.updatedAt r)) (assoc :updated-at (impl/opt-get (.updatedAt r)))))
(defn- user-role-list->map [^com.openai.models.admin.organization.users.roles.RoleListResponse r]
  (cond-> {:id (.id r) :name (.name r) :permissions (vec (.permissions r)) :predefined-role (.predefinedRole r) :resource-type (.resourceType r)}
    (.isPresent (.createdAt r)) (assoc :created-at (impl/opt-get (.createdAt r)))
    (.isPresent (.createdBy r)) (assoc :created-by (impl/opt-get (.createdBy r)))
    (.isPresent (.description r)) (assoc :description (impl/opt-get (.description r)))
    (.isPresent (.updatedAt r)) (assoc :updated-at (impl/opt-get (.updatedAt r)))))
(defn user-role-create [^OpenAIClient client ^String user-id req]
  (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.users.RoleService s (.roles (.users (organization client))) ^com.openai.models.admin.organization.users.roles.RoleCreateResponse r (.create s (->user-role-create-params user-id req))] {:role (role->map (.role r)) :user (organization-user->map (.user r))})))
(defn user-role-retrieve [^OpenAIClient client ^String user-id ^String role-id] (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.users.RoleService s (.roles (.users (organization client)))] (user-role-retrieve->map (.retrieve s (->user-role-retrieve-params user-id role-id))))))
(defn user-role-list
  ([^OpenAIClient client ^String user-id] (user-role-list client user-id {}))
  ([^OpenAIClient client ^String user-id opts] (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.users.RoleService s (.roles (.users (organization client))) ^com.openai.models.admin.organization.users.roles.RoleListPage p (.list s (->user-role-list-params user-id opts))] (mapv user-role-list->map (impl/all-pages p))))))
(defn user-role-delete [^OpenAIClient client ^String user-id ^String role-id]
  (impl/with-api-errors (let [^com.openai.services.blocking.admin.organization.users.RoleService s (.roles (.users (organization client))) p (-> (com.openai.models.admin.organization.users.roles.RoleDeleteParams/builder) (.userId user-id) (.roleId role-id) (.build)) ^com.openai.models.admin.organization.users.roles.RoleDeleteResponse r (.delete s p)] {:deleted (.deleted r)})))
(defn- usage-bucket-width [bucket-width]
  (case bucket-width :minute "1m" :hour "1h" :day "1d" (impl/enum-name bucket-width)))

(defn- usage-completion-window-result->map [result]
  (let [mapped (impl/sdk-object->clj result)]
    (cond-> mapped
      (:completion-window mapped) (update :completion-window impl/->keyword))))

(defn- ->usage-audio-speeches-params ^com.openai.models.admin.organization.usage.UsageAudioSpeechesParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids models project-ids user-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageAudioSpeechesParams$Builder b (com.openai.models.admin.organization.usage.UsageAudioSpeechesParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageAudioSpeechesParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageAudioSpeechesParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when models (.models b ^java.util.List models))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (.build b)))
(defn- usage-audio-speeches-result->map [^com.openai.models.admin.organization.usage.UsageAudioSpeechesResponse$Data$Result$OrganizationUsageAudioSpeechesResult r]
  (cond-> {:characters (.characters r) :num-model-requests (.numModelRequests r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.model r)) (assoc :model (impl/opt-get (.model r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-audio-speeches-bucket->map [^com.openai.models.admin.organization.usage.UsageAudioSpeechesResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageAudioSpeechesResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-audio-speeches-result->map (.asOrganizationUsageAudioSpeeches r))))
                  (.resultsOrThrow bucket))})
(defn usage-audio-speeches [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageAudioSpeechesResponse response (.audioSpeeches s (->usage-audio-speeches-params request))
              result (into result (map usage-audio-speeches-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-audio-transcriptions-params ^com.openai.models.admin.organization.usage.UsageAudioTranscriptionsParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids models project-ids user-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageAudioTranscriptionsParams$Builder b (com.openai.models.admin.organization.usage.UsageAudioTranscriptionsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageAudioTranscriptionsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageAudioTranscriptionsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when models (.models b ^java.util.List models))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (.build b)))
(defn- usage-audio-transcriptions-result->map [^com.openai.models.admin.organization.usage.UsageAudioTranscriptionsResponse$Data$Result$OrganizationUsageAudioTranscriptionsResult r]
  (cond-> {:num-model-requests (.numModelRequests r) :seconds (.seconds r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.model r)) (assoc :model (impl/opt-get (.model r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-audio-transcriptions-bucket->map [^com.openai.models.admin.organization.usage.UsageAudioTranscriptionsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageAudioTranscriptionsResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-audio-transcriptions-result->map (.asOrganizationUsageAudioTranscriptions r))))
                  (.resultsOrThrow bucket))})
(defn usage-audio-transcriptions [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageAudioTranscriptionsResponse response (.audioTranscriptions s (->usage-audio-transcriptions-params request))
              result (into result (map usage-audio-transcriptions-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-code-interpreter-sessions-params ^com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsParams [{:keys [start-time end-time bucket-width group-by limit page project-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsParams$Builder b (com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (.build b)))
(defn- usage-code-interpreter-sessions-result->map [^com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsResponse$Data$Result$OrganizationUsageCodeInterpreterSessionsResult r]
  (cond-> {:num-sessions (.numSessions r)}
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))))
(defn- usage-code-interpreter-sessions-bucket->map [^com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-code-interpreter-sessions-result->map (.asOrganizationUsageCodeInterpreterSessions r))))
                  (.resultsOrThrow bucket))})
(defn usage-code-interpreter-sessions [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageCodeInterpreterSessionsResponse response (.codeInterpreterSessions s (->usage-code-interpreter-sessions-params request))
              result (into result (map usage-code-interpreter-sessions-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-completions-params ^com.openai.models.admin.organization.usage.UsageCompletionsParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids api-source models project-ids user-ids batch]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageCompletionsParams$Builder b (com.openai.models.admin.organization.usage.UsageCompletionsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageCompletionsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageCompletionsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when api-source (.apiSource b (com.openai.models.admin.organization.usage.UsageCompletionsParams$ApiSource/of (impl/enum-name api-source))))
    (when models (.models b ^java.util.List models))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (when (some? batch) (.batch b (boolean batch)))
    (.build b)))
(defn- usage-completions-result->map [^com.openai.models.admin.organization.usage.UsageCompletionsResponse$Data$Result$OrganizationUsageCompletionsResult r]
  (cond-> {:input-tokens (.inputTokensOrThrow r) :num-model-requests (.numModelRequestsOrThrow r) :output-tokens (.outputTokensOrThrow r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.apiSource r)) (assoc :api-source (impl/->keyword (str (impl/opt-get (.apiSource r)))) )
    (.isPresent (.batch r)) (assoc :batch (impl/opt-get (.batch r)))
    (.isPresent (.completionWindow r)) (assoc :completion-window (impl/->keyword (str (impl/opt-get (.completionWindow r)))) )
    (.isPresent (.inputAudioTokens r)) (assoc :input-audio-tokens (impl/opt-get (.inputAudioTokens r)))
    (.isPresent (.inputCacheWrite12hTokens r)) (assoc :input-cache-write-12h-tokens (impl/opt-get (.inputCacheWrite12hTokens r)))
    (.isPresent (.inputCachedTokens r)) (assoc :input-cached-tokens (impl/opt-get (.inputCachedTokens r)))
    (.isPresent (.model r)) (assoc :model (impl/opt-get (.model r)))
    (.isPresent (.outputAudioTokens r)) (assoc :output-audio-tokens (impl/opt-get (.outputAudioTokens r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.serviceTier r)) (assoc :service-tier (impl/opt-get (.serviceTier r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-completions-bucket->map [^com.openai.models.admin.organization.usage.UsageCompletionsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageCompletionsResponse$Data$Result r] (usage-completions-result->map (.asOrganizationUsageCompletions r))) (.resultsOrThrow bucket))})
(defn usage-completions
  "List organization completions usage, optionally filtered with `:api-source`."
  [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageCompletionsResponse response (.completions s (->usage-completions-params request))
              result (into result (map usage-completions-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-costs-params ^com.openai.models.admin.organization.usage.UsageCostsParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids api-source line-items project-ids model-families]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageCostsParams$Builder b (com.openai.models.admin.organization.usage.UsageCostsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageCostsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageCostsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when api-source (.apiSource b (com.openai.models.admin.organization.usage.UsageCostsParams$ApiSource/of (impl/enum-name api-source))))
    (when line-items (.lineItems b ^java.util.List line-items))
    (when model-families (.modelFamilies b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.CostModelFamily/of (if (keyword? %) (name %) %)) model-families)))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (.build b)))
(defn- usage-cost-amount->map [^com.openai.models.admin.organization.usage.UsageCostsResponse$Data$Result$OrganizationCostsResult$Amount a]
  (cond-> {} (.isPresent (.currency a)) (assoc :currency (impl/opt-get (.currency a)))
    (.isPresent (.value a)) (assoc :value (impl/opt-get (.value a)))))
(defn- usage-costs-result->map [^com.openai.models.admin.organization.usage.UsageCostsResponse$Data$Result$OrganizationCostsResult r]
  (cond-> {}
    (.isPresent (.amount r)) (assoc :amount (usage-cost-amount->map (impl/opt-get (.amount r))))
    (.isPresent (.listAmount r)) (assoc :list-amount (impl/sdk-object->clj (impl/opt-get (.listAmount r))))
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.apiSource r)) (assoc :api-source (impl/->keyword (str (impl/opt-get (.apiSource r)))) )
    (.isPresent (.completionWindow r)) (assoc :completion-window (impl/->keyword (str (impl/opt-get (.completionWindow r)))) )
    (.isPresent (.lineItem r)) (assoc :line-item (impl/opt-get (.lineItem r)))
    (.isPresent (.modelFamily r)) (assoc :model-family (impl/opt-get (.modelFamily r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.quantity r)) (assoc :quantity (impl/opt-get (.quantity r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-costs-bucket->map [^com.openai.models.admin.organization.usage.UsageCostsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageCostsResponse$Data$Result r] (usage-costs-result->map (.asOrganizationCosts r))) (.resultsOrThrow bucket))})
(defn usage-costs
  "List organization usage costs.

  Options include `:start-time` (required), `:end-time`, `:bucket-width`,
  `:group-by`, `:limit`, `:page`, `:api-key-ids`, `:api-source`, `:line-items`, and
  `:project-ids`."
  [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageCostsResponse response (.costs s (->usage-costs-params request))
              result (into result (map usage-costs-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-decisions-params ^com.openai.models.admin.organization.usage.UsageDecisionsParams
  [{:keys [start-time end-time bucket-width group-by limit page api-key-ids models project-ids user-ids batch]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageDecisionsParams$Builder b
        (com.openai.models.admin.organization.usage.UsageDecisionsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageDecisionsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageDecisionsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when (some? batch) (.batch b (boolean batch)))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when models (.models b ^java.util.List models))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (.build b)))
(defn- usage-decisions-result->map [^com.openai.models.admin.organization.usage.UsageDecisionsResponse$Data$Result r]
  (cond-> {:input-tokens (.inputTokensOrThrow r) :output-tokens (.outputTokensOrThrow r)
           :num-model-requests (.numModelRequestsOrThrow r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.apiSource r)) (assoc :api-source (impl/->keyword (.asString ^com.openai.models.admin.organization.usage.UsageDecisionsResponse$Data$Result$ApiSource (impl/opt-get (.apiSource r)))))
    (.isPresent (.batch r)) (assoc :batch (impl/opt-get (.batch r)))
    (.isPresent (.inputAudioTokens r)) (assoc :input-audio-tokens (impl/opt-get (.inputAudioTokens r)))
    (.isPresent (.inputCacheWrite12hTokens r)) (assoc :input-cache-write-12h-tokens (impl/opt-get (.inputCacheWrite12hTokens r)))
    (.isPresent (.inputCacheWriteTokens r)) (assoc :input-cache-write-tokens (impl/opt-get (.inputCacheWriteTokens r)))
    (.isPresent (.inputCachedAudioTokens r)) (assoc :input-cached-audio-tokens (impl/opt-get (.inputCachedAudioTokens r)))
    (.isPresent (.inputCachedImageTokens r)) (assoc :input-cached-image-tokens (impl/opt-get (.inputCachedImageTokens r)))
    (.isPresent (.inputCachedTextTokens r)) (assoc :input-cached-text-tokens (impl/opt-get (.inputCachedTextTokens r)))
    (.isPresent (.inputCachedTokens r)) (assoc :input-cached-tokens (impl/opt-get (.inputCachedTokens r)))
    (.isPresent (.inputImageTokens r)) (assoc :input-image-tokens (impl/opt-get (.inputImageTokens r)))
    (.isPresent (.inputTextTokens r)) (assoc :input-text-tokens (impl/opt-get (.inputTextTokens r)))
    (.isPresent (.inputUncachedTokens r)) (assoc :input-uncached-tokens (impl/opt-get (.inputUncachedTokens r)))
    (.isPresent (.model r)) (assoc :model (impl/opt-get (.model r)))
    (.isPresent (.outputAudioTokens r)) (assoc :output-audio-tokens (impl/opt-get (.outputAudioTokens r)))
    (.isPresent (.outputImageTokens r)) (assoc :output-image-tokens (impl/opt-get (.outputImageTokens r)))
    (.isPresent (.outputTextTokens r)) (assoc :output-text-tokens (impl/opt-get (.outputTextTokens r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.serviceTier r)) (assoc :service-tier (impl/opt-get (.serviceTier r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-decisions-bucket->map [^com.openai.models.admin.organization.usage.UsageDecisionsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv usage-decisions-result->map (.resultsOrThrow bucket))})
(defn usage-decisions
  "Return organization Decisions usage buckets. Opts accepts `:start-time`,
  `:end-time`, `:bucket-width`, `:group-by`, `:limit`, `:page`, `:batch`,
  `:api-key-ids`, `:models`, `:project-ids`, and `:user-ids`."
  [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageDecisionsResponse response (.decisions s (->usage-decisions-params request))
              result (into result (map usage-decisions-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-embeddings-params ^com.openai.models.admin.organization.usage.UsageEmbeddingsParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids models project-ids user-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageEmbeddingsParams$Builder b (com.openai.models.admin.organization.usage.UsageEmbeddingsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageEmbeddingsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageEmbeddingsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when models (.models b ^java.util.List models))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (.build b)))
(defn- usage-embeddings-result->map [^com.openai.models.admin.organization.usage.UsageEmbeddingsResponse$Data$Result$OrganizationUsageEmbeddingsResult r]
  (cond-> {:input-tokens (.inputTokens r) :num-model-requests (.numModelRequests r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.model r)) (assoc :model (impl/opt-get (.model r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-embeddings-bucket->map [^com.openai.models.admin.organization.usage.UsageEmbeddingsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageEmbeddingsResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-embeddings-result->map (.asOrganizationUsageEmbeddings r))))
                  (.resultsOrThrow bucket))})
(defn usage-embeddings [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageEmbeddingsResponse response (.embeddings s (->usage-embeddings-params request))
              result (into result (map usage-embeddings-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-file-search-calls-params ^com.openai.models.admin.organization.usage.UsageFileSearchCallsParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids project-ids user-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageFileSearchCallsParams$Builder b (com.openai.models.admin.organization.usage.UsageFileSearchCallsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageFileSearchCallsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageFileSearchCallsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (.build b)))
(defn- usage-file-search-calls-result->map [^com.openai.models.admin.organization.usage.UsageFileSearchCallsResponse$Data$Result$OrganizationUsageFileSearchesResult r]
  (cond-> {:num-requests (.numRequests r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))
    (.isPresent (.vectorStoreId r)) (assoc :vector-store-id (impl/opt-get (.vectorStoreId r)))))
(defn- usage-file-search-calls-bucket->map [^com.openai.models.admin.organization.usage.UsageFileSearchCallsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageFileSearchCallsResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-file-search-calls-result->map (.asOrganizationUsageFileSearches r))))
                  (.resultsOrThrow bucket))})
(defn usage-file-search-calls [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageFileSearchCallsResponse response (.fileSearchCalls s (->usage-file-search-calls-params request))
              result (into result (map usage-file-search-calls-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-images-params ^com.openai.models.admin.organization.usage.UsageImagesParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids models project-ids user-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageImagesParams$Builder b (com.openai.models.admin.organization.usage.UsageImagesParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageImagesParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageImagesParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when models (.models b ^java.util.List models))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (.build b)))
(defn- usage-images-result->map [^com.openai.models.admin.organization.usage.UsageImagesResponse$Data$Result$OrganizationUsageImagesResult r]
  (cond-> {:images (.images r) :num-model-requests (.numModelRequests r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.model r)) (assoc :model (impl/opt-get (.model r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.size r)) (assoc :size (impl/opt-get (.size r)))
    (.isPresent (.source r)) (assoc :source (impl/opt-get (.source r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-images-bucket->map [^com.openai.models.admin.organization.usage.UsageImagesResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageImagesResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-images-result->map (.asOrganizationUsageImages r))))
                  (.resultsOrThrow bucket))})
(defn usage-images [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageImagesResponse response (.images s (->usage-images-params request))
              result (into result (map usage-images-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-moderations-params ^com.openai.models.admin.organization.usage.UsageModerationsParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids models project-ids user-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageModerationsParams$Builder b (com.openai.models.admin.organization.usage.UsageModerationsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageModerationsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageModerationsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when models (.models b ^java.util.List models))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (.build b)))
(defn- usage-moderations-result->map [^com.openai.models.admin.organization.usage.UsageModerationsResponse$Data$Result$OrganizationUsageModerationsResult r]
  (cond-> {:input-tokens (.inputTokens r) :num-model-requests (.numModelRequests r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.model r)) (assoc :model (impl/opt-get (.model r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-moderations-bucket->map [^com.openai.models.admin.organization.usage.UsageModerationsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageModerationsResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-moderations-result->map (.asOrganizationUsageModerations r))))
                  (.resultsOrThrow bucket))})
(defn usage-moderations [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageModerationsResponse response (.moderations s (->usage-moderations-params request))
              result (into result (map usage-moderations-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-vector-stores-params ^com.openai.models.admin.organization.usage.UsageVectorStoresParams [{:keys [start-time end-time bucket-width group-by limit page project-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageVectorStoresParams$Builder b (com.openai.models.admin.organization.usage.UsageVectorStoresParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageVectorStoresParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageVectorStoresParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (.build b)))
(defn- usage-vector-stores-result->map [^com.openai.models.admin.organization.usage.UsageVectorStoresResponse$Data$Result$OrganizationUsageVectorStoresResult r]
  (cond-> {:usage-bytes (.usageBytes r)}
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))))
(defn- usage-vector-stores-bucket->map [^com.openai.models.admin.organization.usage.UsageVectorStoresResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageVectorStoresResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-vector-stores-result->map (.asOrganizationUsageVectorStores r))))
                  (.resultsOrThrow bucket))})
(defn usage-vector-stores [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageVectorStoresResponse response (.vectorStores s (->usage-vector-stores-params request))
              result (into result (map usage-vector-stores-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))

(defn- ->usage-web-search-calls-params ^com.openai.models.admin.organization.usage.UsageWebSearchCallsParams [{:keys [start-time end-time bucket-width group-by limit page api-key-ids models project-ids user-ids]}]
  (when-not (some? start-time) (impl/missing-key! :start-time))
  (let [^com.openai.models.admin.organization.usage.UsageWebSearchCallsParams$Builder b (com.openai.models.admin.organization.usage.UsageWebSearchCallsParams/builder)]
    (.startTime b (long start-time))
    (when end-time (.endTime b (long end-time)))
    (when bucket-width (.bucketWidth b (com.openai.models.admin.organization.usage.UsageWebSearchCallsParams$BucketWidth/of (usage-bucket-width bucket-width))))
    (when group-by (.groupBy b ^java.util.List (mapv #(com.openai.models.admin.organization.usage.UsageWebSearchCallsParams$GroupBy/of (impl/enum-name %)) group-by)))
    (when limit (.limit b (long limit))) (when page (.page b ^String page))
    (when api-key-ids (.apiKeyIds b ^java.util.List api-key-ids))
    (when models (.models b ^java.util.List models))
    (when project-ids (.projectIds b ^java.util.List project-ids))
    (when user-ids (.userIds b ^java.util.List user-ids))
    (.build b)))
(defn- usage-web-search-calls-result->map [^com.openai.models.admin.organization.usage.UsageWebSearchCallsResponse$Data$Result$OrganizationUsageWebSearchesResult r]
  (cond-> {:num-model-requests (.numModelRequests r) :num-requests (.numRequests r)}
    (.isPresent (.apiKeyId r)) (assoc :api-key-id (impl/opt-get (.apiKeyId r)))
    (.isPresent (.apiSource r)) (assoc :api-source (impl/->keyword (str (impl/opt-get (.apiSource r)))) )
    (.isPresent (.contextLevel r)) (assoc :context-level (impl/opt-get (.contextLevel r)))
    (.isPresent (.model r)) (assoc :model (impl/opt-get (.model r)))
    (.isPresent (.projectId r)) (assoc :project-id (impl/opt-get (.projectId r)))
    (.isPresent (.userId r)) (assoc :user-id (impl/opt-get (.userId r)))))
(defn- usage-web-search-calls-bucket->map [^com.openai.models.admin.organization.usage.UsageWebSearchCallsResponse$Data bucket]
  {:start-time (.startTimeOrThrow bucket) :end-time (.endTimeOrThrow bucket)
   :results (mapv (fn [^com.openai.models.admin.organization.usage.UsageWebSearchCallsResponse$Data$Result r]
                    (if (.isOrganizationUsageCompletions r)
                      (usage-completion-window-result->map (.asOrganizationUsageCompletions r))
                      (usage-web-search-calls-result->map (.asOrganizationUsageWebSearches r))))
                  (.resultsOrThrow bucket))})
(defn usage-web-search-calls [^OpenAIClient client opts]
  (impl/with-api-errors
    (let [^UsageService s (.usage (organization client))]
      (loop [request opts, result []]
        (let [^com.openai.models.admin.organization.usage.UsageWebSearchCallsResponse response (.webSearchCalls s (->usage-web-search-calls-params request))
              result (into result (map usage-web-search-calls-bucket->map (.data response)))
              next-page (impl/opt-get (.nextPage response))]
          (if next-page (recur (assoc opts :page next-page) result) result))))))
