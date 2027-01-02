# Admin

`openai.admin` covers organization resources and usage. `openai.admin.projects`
covers project-scoped API keys, service accounts, limits, permissions, users,
groups, roles, retention, spend alerts, health alerts, certificates, and service-tier settings.

Admin wrappers take positional resource IDs such as project, group, user, and
role. They then take a kebab-case map for optional body or query values. This
matches the other library functions.

Organization spend limits use `spend-limit-retrieve`, `spend-limit-update`,
and `spend-limit-delete`. Project spend limits use the same functions in
`openai.admin.projects`, with a project ID. Use `service-account-api-key-create`
with project and service-account IDs to create a service-account API key.
Use `service-tier-settings-retrieve` and `service-tier-settings-update` with a
project ID to manage the project default and enabled service tiers.

Health alert rules use `create-health-alert-rule`, `get-health-alert-rule`,
`update-health-alert-rule`, `list-health-alert-rules`, and
`delete-health-alert-rule`; `get-health-alert` retrieves a generated alert.
The project variants live in `openai.admin.projects` and take the project ID
first. Rules accept the SDK's complete kebab-case condition, filters, and
notification maps; enum values are keywords.

External key management uses `external-key-create`, `external-key-retrieve`,
`external-key-list`, `external-key-delete`, and `external-key-validate`.
Create requests use a tagged provider map, such as `{:type :aws :name "..."
:external-id "..." :kms-arn "..." :role-arn "..."}`. Azure and GCP variants
use their SDK provider fields with kebab-case keys.

Text watermarking uses `get-organization-text-watermarking` and
`update-organization-text-watermarking` for the organization default, and
`get-project-text-watermarking` and `update-project-text-watermarking` for a
project. Update maps accept `:enabled-model-ids`; project updates also accept
`:source` as `:organization-default` or `:project-override`.

`usage-costs` requires `:start-time` and accepts `:end-time`, `:bucket-width`,
`:group-by`, `:limit`, `:page`, `:api-key-ids`, `:line-items`,
`:project-ids`, and `:model-families` with wire names such as `"gpt-4.1"`.
Group by `:model-family` and read `:list-amount` from cost results.

Use `api-key-expiry-policy-retrieve` for the organization policy and
`project-api-key-expiry-policy-retrieve` with a project ID for its effective
policy. A nil maximum means no limit. `project-update` accepts
`:access-programs {:cyber ...}`; send `:external-key-id` changes separately.

```clojure
(admin/project-create client {:name "research"})
(admin/group-role-create client "group_..." {:role-id "role_..."})
(admin/group-user-retrieve client "group_..." "user_...")
(admin/update-project-text-watermarking client "proj_..."
                                        {:enabled-model-ids ["gpt-5"]
                                         :source :project-override})
(admin-projects/user-list client "proj_..." {:limit 20})
```
