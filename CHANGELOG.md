# Changelog

## [Unreleased]

## [1.11.0] - 2027-01-01

### Added

- Add model listing pagination options and access programs to input token counting.
- Add organization and project API key expiry policy retrieval and project access programs.
- Add cost model-family filters, grouping and list amounts; expose project audit updates.
- Support agent session input items, persistent reasoning and additional turn errors.
- Support Live output gain and video usage, plus async action webhooks and Live app data.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.13.0.

## [1.10.1] - 2026-12-29

### Changed

- Bump jsonista to 1.1.1.

## [1.10.0] - 2026-12-23

### Added

- Support organization usage API-source filters and costs model-family results.
- Support image edit encrypted state input and returned encrypted edit state.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.12.1.

## [1.9.1] - 2026-12-21

### Changed

- Bump jsonista to 1.1.0.

## [1.9.0] - 2026-12-18

### Added

- Support replace and incremental tool updates in stable and beta Responses configuration-update items.
- Support Live session speech eagerness and Responses delegation input-audio inclusion.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.10.0.

## [1.8.0] - 2026-12-17

### Added

- Support saved beta Agent environments on agent create and update, inline session agents, and agent and session maps.
- Support audio parts in stable and beta Responses function and custom tool outputs.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.8.0.
- Beta `session-create` no longer requires `:environment` or `:agent-id`/`:agent`; openai-java 5.8.0 allows an
  empty create so a saved agent environment can supply them.

## [1.7.0] - 2026-12-16

### Added

- Add beta Agent Session outcome commands, outcome events, and outcome-evaluation retrieve and list operations.
- Add stable Responses video inputs with prompt cache breakpoints.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.7.0.

## [1.6.0] - 2026-12-16

### Added

- Add organization webhook create, retrieve, update, list, delete, secret rotation, test, and event-type operations.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.6.0.

## [1.5.0] - 2026-12-15

### Added

- Support web-search content types, image settings, and text/image search results in stable and beta Responses.
- Return beta Agent session budget-consumed-percentage events.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.5.0.

## [1.4.0] - 2026-12-14

### Added

- Support organization and project text-watermarking retrieval and updates.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.4.0.

## [1.3.0] - 2026-12-14

### Added

- Add standard-client `:on-retry` and `:on-call-finished` callbacks for retry waits and final call outcomes.

### Changed

- Track openai-java and openai-java-bedrock 5.3.0.

## [1.2.0] - 2026-12-12

### Added

- Support beta Agent session expiration policies with `:expires-after` on session create and update requests.
- Return session expiration policies in beta Agent session maps and support `:agent.session.expired` stream events.

### Changed

- Track openai-java and openai-java-bedrock 5.2.0.

## [1.1.0] - 2026-12-11

### Added

- Support beta Responses persistent reasoning, clock and video-read tools, and audio and hosted/client video inputs.
- Return image model IDs in image response maps.
- GPT-6.3 Astra and the Healthcare model IDs work in Responses and Chat Completions (model IDs are plain strings).

### Changed

- Track openai-java and openai-java-bedrock 5.1.0.

## [1.0.1] - 2026-12-09

### Changed

- Track openai-java and openai-java-bedrock 5.0.1 (bug fixes only; no public API change).

## [1.0.0] - 2026-12-06

This is the first stable release. From 1.0.0 on, breaking changes (including
removals forced by upstream SDK major versions) bump the major version, new SDK
surface bumps the minor version, and fixes bump the patch version. The library
version is independent of the openai-java version.

### BREAKING

- Remove the `openai.videos` and `openai.evals` namespaces. openai-java 5
  removed the Videos and Evals APIs. The Evals API shut down on 2026-11-30, and
  Videos has no replacement.
- `openai.beta.responses/delete-response` returns `{:id ... :deleted ...}`
  instead of `nil`.
- Fine-tuning grader run `:token-usage` is a map of token counts when the API
  returns an object. It stays a number when the API returns a number.

### Added

- Support `:moderation` on image edits.
- Support `:access-programs {:cyber ...}` when creating and updating beta agent
  sessions, and in session output.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 5.0.0.

## [0.57.0] - 2026-12-05

### Added

- Support organization profile, API-key settings, and service-tier settings.
- Support completion-window usage reporting across all organization usage APIs.
- Support custom-endpoint external-storage providers in configurations and audit logs.
- Support Responses storage routing in stable and beta APIs.
- Support beta Agents history stores, memory stores, and memory-store notes.
- Support beta Agent history and memory tools.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.119.0.

## [0.56.0] - 2026-12-04

### Added

- Support project API key spend limits when creating service accounts and
  service-account API keys, updating project API keys, and reading API keys.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.117.0.

## [0.55.0] - 2026-12-02

### Added

- Support organization and project health alert-rule CRUD/list operations and
  health alert retrieval.
- Support health alert triggered and resolved webhook events.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.116.0.

## [0.54.0] - 2026-11-26

### Added

- Support organization and project spend-limit notification channels.
- Support Agent Session update `:vault-ids`.
- Support Responses compact and conversation-create safety identifiers, plus
  compacted response safety identifiers and service tiers in stable and beta APIs.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.114.0.

## [0.53.0] - 2026-11-25

### Added

- Wrap SDK Chat Completions tool-running, custom-request, and vector-store
  polling helpers.
- Support Agent Session budget-reached events and budget-exceeded turn errors.

### Changed

- Agent Session `:spend-control` is typed again.
- Track `com.openai/openai-java` and `openai-java-bedrock` 4.113.0.

## [0.52.0] - 2026-11-22

### Added

- Support Live media session wake policies and idle timeouts.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.111.0.

## [0.51.0] - 2026-11-18

### Added

- Support Responses background options in stable and beta APIs.
- Support MCP tools in Live Responses delegation.

### Removed

- **Breaking:** Remove Agent Session `:spend-control`, which was removed from
  openai-java. It is now handled as an unknown additional body property, like
  other unsupported session keys.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.109.0.

## [0.50.0] - 2026-11-16

### Added

- Return automation pause reasons as kebab-case keywords.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.106.0.

## [0.49.0] - 2026-11-14

### Added

- `openai.beta.agents.automations` (beta): `create`, `retrieve`, `update`, `list`,
  `delete`, `pause`, `resume`, and `invocation-create`, `invocation-retrieve`,
  `invocation-list`.
- Support Agent Session prompt-cache and obfuscation options, MCP approval
  actions and input results, and function-tool `:async` values.
- Support OCI external keys, image-edit SVG options, response input
  transformations, Live safety identifiers, and Live transport webhooks.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.105.0. Versions
  4.102.0 through 4.104.0 were skipped because they were never published to
  Maven Central.

## [0.48.0] - 2026-11-05

### Added

- Support image animation and SVG options and SVG usage in Images.
- Support Responses image context compression, image-generation tool animation
  and SVG options, and SVG usage in stable and beta Responses.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.101.0.

### Fixed

- `compact` always threw `model is required` because it never set a model. It now
  takes `:model` in opts and reports a missing-key error without one.

## [0.47.0] - 2026-11-04

### Added

- Add project service-tier settings retrieval and updates, including keyword
  default and enabled-tier maps.
- Preserve stable and beta Responses cache-write token details by TTL, and
  accept the `:12h` prompt-cache option TTL.
- Preserve the `gpt-6-rosalind` Responses model name.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.99.0.

## [0.46.0] - 2026-11-03

### Added

- Add organization workload-identity-provider and per-provider federation-rule
  create, retrieve, update, delete, and list wrappers.
- Pass Live Responses delegation configuration, including shell container
  settings, through to the SDK.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.98.0.

## [0.45.1] - 2026-11-01

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.96.0. Upstream only added a `generate` option to Responses WebSocket `response.create` events; this library has no Responses WebSocket client-event surface to extend.

## [0.45.0] - 2026-10-31

### Added

- Add organization external-key create, retrieve, list, delete, and validation
  wrappers with AWS, Azure, and GCP request variants.
- Support Agent compaction, experimental time awareness, session review and
  metadata filters, and image edit markup overlays.
- Pass Responses configuration-update text formats and response `:tool-usage`
  through, stable and beta.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.95.0.

## [0.44.1] - 2026-10-27

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.94.0. No public API change upstream.

## [0.44.0] - 2026-10-26

### Added

- Support prompt-cache breakpoint TTLs in Chat and stable/beta Responses input
  content, plus Live delegation acknowledgement delays.
- Preserve beta Agent automations tools and the `gpt-6.1-terra` model name.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.93.0.

## [0.43.0] - 2026-10-25

### Added

- Add custom voice-consent create, retrieve, list, update, and delete wrappers,
  plus custom-voice deletion.
- Restore prompt-based custom voice creation and image `:safety-identifier`
  request and response support.
- Add project regional-processing fields, including `:residency`.
- Preserve Responses error `:param` and `:type` fields.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.91.0.
- Preserve Decisions request maps across the SDK's role-specific input-message
  union change and add 4.91 tool-history input variants.

## [0.42.0] - 2026-10-13

### Added

- Add organization Decisions usage reporting and project API key expiry updates.
- Support the Live `:shida` voice through the existing generic session maps.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.81.0.
- Continue normalizing OCI external-storage providers after their SDK response
  types moved to the shared provider class.

## [0.41.0] - 2026-10-09

### Added

- Add beta Agent vault updates and metadata filters for vault and credential
  listings.
- Support Agent session spend controls and environment expired/suspended
  stream and webhook events.
- Support OCI external storage providers in create parameters, configuration
  maps, and `external-storage-registered` audit-log output.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.80.0.

## [0.40.0] - 2026-10-09

### Added

- Add beta Agents environment creation and paginated listing, including hosted
  environment configuration, vault IDs, and idempotency keys.
- Support `agent.environment.ready` and `agent.environment.failed` webhook
  event types and unwrapped payloads.

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.79.0.

## [0.39.1] - 2026-10-08

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.78.1.

### Removed

- `openai.audio/create-voice` no longer accepts `{:type :prompt ...}`. The SDK
  removed prompt-based custom voice creation in 4.78.1, so that form now throws
  `:invalid-voice-variant`. Audio-sample creation is unchanged.

## [0.39.0] - 2026-10-06

### Changed

- Bump `com.openai/openai-java` and `openai-java-bedrock` to 4.78.0, covering
  upstream 4.77.0 and 4.78.0.

### Added

- Add Decisions creation with idiomatic request and response maps.
- Add Agent Session turn item listing with eager pagination.
- Add admin usage `:api-source` grouping and usage result fields, plus costs
  `:user-id`.
- Add streaming Chat Completion delta audio conversion.
- Preserve `:review-target` in misalignment error maps.
- Add MCP, Code Interpreter, and image generation tool-search output tools.

## [0.38.0] - 2026-10-04

### Changed

- Track `com.openai/openai-java` and `openai-java-bedrock` 4.76.0. The SDK
  deprecates older model and image-size constants; wrapper passthrough is
  unchanged.

### Added

- Add `openai.audio/create-voice` for audio-sample and prompt voice creation.
- Add agent session webhook event types and unwrapped event conversion.
- Add `:input-cache-write-12h-tokens` to completions usage results.

## [0.37.0] - 2026-10-03

### Changed

- Bump `com.openai/openai-java` and `openai-java-bedrock` to 4.75.1.

### Added

- Add GCP external storage provider support for create params, configuration
  maps, and `external-storage-registered` audit-log output.
- Add `:original` image detail for Chat Completions content parts.

## [0.36.0] - 2026-09-30

### Changed

- Bump `com.openai/openai-java` and `openai-java-bedrock` to 4.73.0.

### Added

- Add `openai.beta.agents.sessions.traces/list` for session trace retrieval,
  including keyword `:order` and normalized trace/OTLP response maps.
- Add `openai.realtime/create-translation-client-secret` using the SDK's
  Realtime Translation client-secret service.
- Preserve external-storage provider `:handler` data in create params,
  configuration maps, and `external-storage-registered` audit-log entries.
- Cover hosted agent environment `:container-size` through the generic SDK
  conversion path.
- Respect SDK `has_more` pagination termination for Agent item, turn, and
  environment-template lists.

## [0.35.0] - 2026-09-29

### Changed

- Bump `com.openai/openai-java` and `openai-java-bedrock` to 4.72.0.

### Added

- Cover beta Agents computer-use tools, environments, templates, session input,
  session/output items, and required-action shapes through the existing generic
  SDK conversion paths, including hosted desktop settings and blocked domains.
- Accept the `gpt-6.1-sol` model name through existing string model fields.

## [0.34.1] - 2026-09-29

### Changed

- Bump `com.openai/openai-java` and `openai-java-bedrock` to 4.71.0. No new
  API surface; upstream changes are retry-delay capping, error-response
  cleanup, and realtime/translation transport fixes.

## [0.34.0] - 2026-09-28

### Changed

- Bump `com.openai/openai-java` and `openai-java-bedrock` to 4.70.0.

### Added

- Add `:access-programs {:cyber ...}` request and response support to stable
  and beta Responses APIs.
- Add `:metadata` support to beta Agent vault credential creation, update, and
  response maps.
- Preserve optional `:headers` on Video API creation errors.

## [0.33.4] - 2026-09-24

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.69.2.

## [0.33.3] - 2026-09-24

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.69.1.

## [0.33.2] - 2026-09-23

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.69.0.

## [0.33.1] - 2026-09-22

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.68.0.

## [0.33.0] - 2026-09-22

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.67.0.

### Added

- Support the `agent.session.environment.reset` session stream event through
  the existing `openai.beta.agents.sessions.events/stream` mapping, including
  its event ID, environment ID, reset count, and nullable turn ID.

## [0.32.0] - 2026-09-21

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.66.1.

### Added

- Add organization external-storage configuration create, retrieve, list,
  delete, and validate operations to `openai.admin`.
- Add `openai.safety/case-retrieve` for retrieving safety cases.
- Support environment-variable vault credentials through the existing
  `openai.beta.agents.vaults.credentials` wrappers.
- Make the new `safety.warning_issued` and `safety.deactivation_issued`
  webhook events, including incoming-call SIP media security, available through
  the existing generic `openai.webhooks/unwrap` mapping.

## [0.31.0] - 2026-09-18

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.65.0.
  - New agent session model/reasoning/service-tier settings on session update (wrap via existing passthrough).
  - New prompt-cache `prewarm` boolean option (explicitly wrapped).
  - Webhook endpoint CRUD operations, secret rotation, endpoint testing, and event-type listing.
  - Managed Responses WebSocket connections (transport variant, deliberately not wrapped - see Scope Exclusions).

## [0.30.0] - 2026-09-17

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.64.0.

### Added

- Add the Responses API `response.compaction.compacting` stream event.
  - `openai.core/stream` now normalizes `ResponseCompactionCompactingEvent` to
    `{:type :compaction-compacting :item-id ... :output-index ... :sequence-number ...}`.
  - `openai.beta.responses/stream` similarly normalizes the beta variant
    `BetaResponseCompactionCompactingEvent`, including its optional `:agent` field.


## [0.29.2] - 2026-09-16

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.63.3.
  Build/CI-only upstream diff - no API surface changed. Full suite
  verified green with no code changes required.

## [0.29.1] - 2026-09-14

### Changed

- Bump `com.openai/openai-java` (and `openai-java-bedrock`) to 4.63.2.
  No API surface changed upstream - this release is internal test
  hardening and a CI action bump only; full suite verified green with no
  code changes required.

## [0.29.0] - 2026-09-13

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.63.1
  (4.63.1 itself is a test-timeout fix only; the new surface below landed in
  4.63.0).

### Added

- Add the beta Agents API: a full Clojure wrap of openai-java's new
  multi-agent orchestration platform.
  - `openai.beta.agents`: Agent create/retrieve/update/delete/list.
  - `openai.beta.agents.sessions`: session create (blocking and streaming),
    retrieve, update, delete, list.
  - `openai.beta.agents.sessions.turns` / `.items`: session turn and item
    retrieval/listing.
  - `openai.beta.agents.sessions.events` / `.artifacts`: session event
    creation/streaming, and artifact retrieve/list/delete/content-download.
  - `openai.beta.agents.sessions.subagents` (and nested `.items`, `.turns`,
    `.turns.items`): subagents spawned within a session and their own
    turns/items.
  - `openai.beta.agents.environments` (and nested `.files`, `.templates`):
    sandboxed execution environments, hosted files, and reusable templates.
  - `openai.beta.agents.vaults` (and nested `.credentials`): credential
    vaults for agent tool authentication (static bearer and MCP OAuth).
  - The SDK's `forks`/`sideband` agent-session services expose no operations
    in 4.63.1, matching the existing Live API convention of documenting a
    zero-operation service rather than wrapping nothing.

### Audit

- Root-caused a shared bug across several pagination test fixtures: every
  `*ListPage.hasNextPage()` in this SDK release checks only whether the
  current page's items are non-empty, not the `hasMore` field. A fixture
  that terminates via `hasMore=false` on an otherwise non-empty page loops
  forever under `impl/all-pages`'s `AutoPager`. Fixed at the fixture level
  (terminate with a genuinely empty page) rather than by teaching the shared
  `impl/all-pages` helper about `hasMore`, since a hasMore-aware rewrite of
  that helper regressed an already-correct sibling test.

## [0.28.0] - 2026-09-10

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.62.0.

### Added

- Add the `openai.live` namespace for WebRTC Live session creation, acceptance,
  hangup, referral, rejection, forking, and recording download.
- Make the new `live.transport.incoming` webhook event available through the
  existing `openai.webhooks/unwrap` function.

## [0.27.0] - 2026-09-09

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.61.0.

### Added

- Add `:expires-at` to `project-api-key->map` and the nested API key returned
  by service-account creation.
- Add `:expires-in-seconds` to `->service-account-create-params`.

## [0.26.0] - 2026-09-09

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.60.0.

### Added

- Add `:comparison-response-id` request support and
  `:prompt-cache-diagnostics` response mapping to Responses and beta Responses.
- Add `:expires-in-seconds` request support and `:expires-at` response mapping
  for project service-account API keys.

## [0.25.0] - 2026-09-04

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.58.0.

## [0.24.0] - 2026-09-03

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.57.0.
- Add `:misalignment` to Responses, beta Responses, and video creation error
  maps.
- Map Responses configuration-update items with optional reasoning effort.
- Support the `gpt-6-astra` model name through the existing string model fields.

### Added

- Add `openai.safety/retrieve` for retrieving safety alerts.
- Document the `safety_alert.created` and `safety_org_alert.created` webhook
  event types.

## [0.23.0] - 2026-09-02

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.56.0.
- Add `:line-items` to `usage-costs` options.
- Add `:max-messages` incomplete-detail reason mapping.

### Breaking

- Remove `:compute-units` from both the Responses and Completions usage maps.
  It was present only in 0.22.0 because openai-java 4.55.0 briefly added it
  and 4.56.0 removed it again.

## [0.22.0] - 2026-08-31

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.55.0.
- Expose the new `:compute-units` key in Responses and Completions usage maps.

## [0.21.0] - 2026-08-31

### Changed

- Bump `com.openai/openai-java` and the optional Bedrock transport to 4.54.0.

### Fixed

- Unwrap optional Responses function-call output `:call-id` values when mapping
  SDK response items back to Clojure maps.

### Added

- Add `openai.realtime/create-call` for creating SIP Realtime calls.

## [0.20.0] - 2026-08-30

### Changed

- Breaking: explicitly empty `:allowed-tools` and `:allowed-domains` lists now
  throw `:openai/error :empty-allow-list` in both stable and beta Responses
  namespaces. Callers that pass an empty list must omit the key to keep the
  existing unrestricted behavior, or provide at least one allowed value.

### Fixed

- `parse-structured-output` now enforces `minItems` and `maxItems` for array
  schemas.
- String `minLength` and `maxLength` constraints now count Unicode code points,
  so astral characters such as emoji count as one character.

## [0.19.1] - 2026-08-30

### Fixed

- Correct the README's tracked SDK version, which said openai-java 4.51.0 while
  the library depends on 4.52.0, and point the release link at the matching tag.

## [0.19.0] - 2026-08-26

### Added

- Lossless response capture: `create-response` and `get-response` accept
  `:lossless? true` to add the complete parsed SDK response under
  `:openai/raw` alongside the existing curated top-level map. Additive —
  the default curated shape is unchanged.
- Advanced client configuration: `client` accepts `:admin-api-key`,
  `:headers`, `:proxy`, `:executor`, `:stream-handler-executor`,
  `:log-level`, and `:workload-identity`, layered on the existing
  `:api-key`/`:organization`/`:project`/`:base-url`/`:timeout-ms`/
  `:max-retries`/`:azure-service-version` options.
- Optional blocking Amazon Bedrock transport in `openai.bedrock`
  (require it explicitly to add the `:bedrock` alias): `client` builds a
  Bedrock-backed `OpenAIClient` from `:endpoint` (`:mantle` or `:runtime`),
  `:aws-region`, and the standard AWS credential options, or a zero-argument
  Clojure function/`Supplier` token provider.
- Realtime reliability: `connect` gains `:auto-reconnect?` with exponential
  backoff and jitter (`:reconnect-base-delay-ms`, `:reconnect-max-delay-ms`,
  `:reconnect-jitter`, `:reconnect-max-attempts`,
  `:reconnect-max-duration-ms`) and idle detection (`:heartbeat-interval-ms`,
  `:idle-timeout-ms`), which emits a `:connection.idle-timeout` event when no
  activity is observed within the configured window.
- Lazy pagination siblings — `list-models-lazy`, `list-chat-completions-lazy`,
  `list-input-items-lazy` (and other list operations) — return a lazy
  sequence honoring optional `:max-items` and `:max-pages`, alongside the
  existing eager `list-*` functions that follow every page automatically.
- Local wire-level protocol fixtures for testing request/response shapes
  without live API calls.
- `examples/` cookbook: batch processing, realtime, and tool-calling
  production workflow walkthroughs.

## [0.18.2] - 2026-08-17

### Changed

- Bump `com.openai/openai-java` to 4.52.0. New Responses streaming events
  (shell-call command/output events) and image-generation partial-image fields
  are surfaced through the generic stream-event normalization. No wrapper API
  change; the release adds no new operations (Bedrock runtime support ships in a
  separate `openai-java-bedrock` module that this wrapper does not include).

## [0.18.1] - 2026-08-17

### Fixed

- Realtime `dispatch!` blocks instead of silently discarding audio and
  response-delta events when the bounded queue is full.
- `parse-structured-output` validates the common JSON Schema constraints it
  documents (minimum/maximum, minLength/maxLength, nested properties and items).

## [0.18.0] - 2026-08-14

### Added
- `openai.beta.responses` wraps the beta Responses API: create, streaming
  create, retrieve, streaming retrieve, cancel, delete, compact, input-item
  listing, and input-token count. The create request takes beta flags,
  multi-agent settings, tools, text configuration, conversation, moderation,
  and multimodal message content.
- Stable Responses requests take `:prompt`, `:context-management`, and
  `:prompt-cache-retention`. Stable and beta response maps carry `:prompt` and
  `:prompt-cache-retention` when the response holds them.
- Both input unions accept every item variant the SDK defines, so an output
  item returned by a response can be sent back as input on the next turn. This
  is what a multi-turn tool conversation needs when the caller holds the
  history instead of passing `:previous-response-id`.

## [0.17.0] - 2026-08-14

### Changed
- Upgraded `com.openai/openai-java` to 4.51.0.
- The `:error` value of an MCP call output item is a map that describes the failure, in
  place of a string. The map carries `:type` and the fields of the reported variant: a
  protocol error, a tool execution error, or an HTTP error.
- OpenAI recognizes the `ultrafast` service tier, the
  `tenant_workload_identity_access_token_issued` audit-log event type, and the
  `gpt-5.6-cyber`, `gpt-daybreak-blue-latest`, `gpt-daybreak-red-latest`, `gpt-5.5-pro`,
  and `gpt-5.5-2026-04-23` model identifiers. Service tiers, audit-log event types, and
  model identifiers pass through as given, so a call site sets them with no change.

### Deprecated
- OpenAI deprecated the Sora video endpoints that `openai.videos` wraps.

## [0.16.0] - 2026-08-13

### Fixed
- `list-input-items` now accepts an options map, so `:after`, `:include`,
  `:limit`, and `:order` reach the API. The one-argument form is unchanged.

### Changed
- Video maps return `:model`, `:size`, and `:seconds` as keywords. Each is an
  enum in the SDK, and image maps already return the equivalent fields as
  keywords. Code that compares these three fields against a string must compare
  against a keyword instead.

### Added
- The test matrix covers Clojure 1.10, 1.11, and 1.12.

## [0.15.2] - 2026-08-13

### Changed
- Docstrings and prose documentation rewritten in Simplified Technical English.
  No behavior change.

## [0.15.1] - 2026-08-03
### Fixed
- Reading a stored function-call-output item no longer leaks the Java union
  wrapper into `:output`. A string output previously came back as
  `"Output{string=sunny}"` instead of `"sunny"`, which broke feeding the item
  straight back into a follow-up request. Content-list outputs are now returned
  as structured data instead of a stringified wrapper.

## [0.15.0] - 2026-08-03
### Added
- Added optional `:name` and `:namespace` support for function-call-output
  request and response maps.

### Changed
- Upgraded `com.openai/openai-java` to 4.50.0.
- `gpt-5.5` is usable through the existing model string passthrough and needed
  no library change.

## [0.14.0] - 2026-07-31
### Added
- Added the Content Provenance Checks API via `openai.content-provenance-checks/create`.
- Added transcription multi-language support via `:languages`.

### Changed
- Upgraded `com.openai/openai-java` to 4.48.0.
- The `:fast` service tier is now accepted.

## [0.13.0] - 2026-07-23
### Added
- Added organization and project spend-limit retrieve, update, and delete wrappers.
- Added service-account API key creation for projects.

### Changed
- Upgraded `com.openai/openai-java` to 4.45.0.

## [0.12.2] - 2026-07-22
### Documentation
- Restated coverage as idiomatic parity with the Java SDK: every non-deprecated operation is wrapped. Clarified that async clients, raw-response accessors, and per-call `RequestOptions` are non-endpoint variants, not coverage gaps.

## [0.12.1] - 2026-07-21
### Documentation
- Documented OpenAI-compatible provider support: `:base-url` targets Azure,
  Groq, DeepSeek, Mistral, xAI, Together, Fireworks, and local servers.
- Reframed the intro to reflect OpenAI plus OpenAI-compatible providers.
- Corrected the stale install coordinates in the README.

## [0.12.0] - 2026-07-21
### Added
- `openai.chatkit`: wraps the beta ChatKit API (session create/cancel, thread
  retrieve/list/delete, thread-item listing).
- The deprecated Assistants API is intentionally excluded.

## [0.11.0] - 2026-07-21
### Added
- Added the `:owner-project-access` filter to `api-key-list`.

## [0.10.0] - 2026-07-21
### Changed
- Upgraded `com.openai/openai-java` to 4.43.0 and added `:owner-project-access`
  to project API key maps.

## [0.9.0] - 2026-07-16
### Added
- Added the `openai.realtime` namespace with Realtime WebSocket sessions,
  client-secret, session, transcription, and translation helpers, and SIP call
  control.
- Expanded Responses tool coverage with image generation, computer,
  shell/local shell, apply patch, custom, tool search, and MCP approval tools,
  plus their call-output input items.
- Added lossless conversion for all Responses output-item variants.
- Added normalization for the full Responses streaming-event surface.
- Added a structured-output helper that parses `json_schema` response text and
  validates it against the requested schema.

## [0.8.0] - 2026-07-11
### Changed
- **BREAKING (admin):** Admin API functions now take positional resource IDs
  (project, group, user, role, …) followed by an optional kebab-case opts map,
  replacing the single params map used in 0.7.0.
- Reimplemented the Admin API and curated every service response converter as
  hand-written, type-hinted interop returning present-only kebab-case maps;
  removed the runtime-reflection admin engine and generic JSON-dump conversion
  (retained only for webhook event unwrapping).
- Strengthened no-network unit-test coverage across the service namespaces.

## [0.7.0] - 2026-07-11
### Added
- Added stable images, audio, moderations, legacy completions, vector stores,
  uploads, containers, conversations, fine-tuning, evals, skills, videos,
  webhooks, and organization/project admin APIs.
- Added stored Chat Completions CRUD and model deletion.

### Changed
- Upgraded `com.openai/openai-java` from 4.41.0 to 4.42.0.
- Added GPT-5.6-sol reasoning mode, prompt-cache options, programmatic tool
  calling, and cache-write token usage.

## [0.6.0] - 2026-07-10
### Added
- Added Chat Completions API compatibility support, including create and streaming helpers.

## [0.5.2] - 2026-07-09
### Changed
- Reorganized the README into a cljdoc article tree under `doc/` (Tools, Streaming, Embeddings/Files/Batches, Azure, Responses & Errors, Migrating). Documentation content is unchanged; no API changes.

All notable changes to this project are documented here. Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/); this project adheres to [Semantic Versioning](https://semver.org/).

## [0.5.1] - 2026-07-09
### Fixed
- POM now includes the project description, homepage URL, and full SCM connection metadata, so Clojars shows a description/homepage and cljdoc has complete source-link data.
