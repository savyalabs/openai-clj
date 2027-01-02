# Models And Response Lifecycle

```clojure
(openai/list-models client)
(openai/get-model client "gpt-5.2")
(openai/get-response client "resp_123")
(openai/list-input-items client "resp_123")
(openai/count-input-tokens client {:model "gpt-5.2" :input "Count me."})
(openai/compact client "resp_123" {:model "gpt-5.2"
                                    :image {:context-compression :enabled}})
(openai/cancel-response client "resp_123")
(openai/delete-response client "resp_123")
```

`list-models` accepts optional `:after`, `:limit`, and `:order` options.
`list-models-lazy` accepts the same options alongside `:max-items` and `:max-pages`.

Input token counting accepts `:access-programs {:cyber ...}` in stable and beta Responses.

### Response Maps

Output messages include text/refusal content. Text content includes
`:annotations` when the SDK returns URL, file, container-file, or file-path
citations, and `:logprobs` when requested and returned. Output item variants
currently normalized with explicit types:
`:message`, `:function-call`, `:reasoning`, `:web-search-call`,
`:file-search-call`, `:code-interpreter-call`, `:image-generation-call`,
`:mcp-call`, `:mcp-list-tools`, `:mcp-approval-request`,
`:custom-tool-call`, `:local-shell-call`, `:computer-call`, and `:unknown`.
Configuration-update items use `:type :configuration-update` and include their
`:id`; when reported, reasoning is mapped as `{:reasoning {:effort <keyword>}}`.
They also accept and return `:tools` updates with `:type :replace-tool` or
`:incremental-tool`; tool definitions and references remain kebab-case maps.
Web-search calls include `:results` when returned. Each result is a kebab-case
map with `:type :text` (`:snippet`, `:title`, `:url`) or `:type :image`
(`:caption`, image/source/thumbnail URLs, and image/thumbnail dimensions).

Stable and beta Responses accept video user-message content parts with a
hosted `:file-id` or client-side `:video-id`, `:execution :server|:client`,
and an optional `:prompt-cache-breakpoint` such as `{:ttl :12h}`. Beta
Responses additionally accepts persistent reasoning with
`:reasoning {:experimental {:persistent {:deadline :24h}}}`, `:clock` and
`:video-read` tools, and user-message content parts for `:input-audio` and
`:input-video`. Audio parts accept `:audio-url`, `:file-id`, or `:data`.
Function and custom tool outputs in stable and beta Responses also accept
vectors of `:input-audio` parts. Beta
response maps expose clock, video-read,
reasoning-deadline, and current-time reminder items as kebab-case maps with
keyword enum values.

Incomplete responses include `:incomplete-details`, for example
`{:reason :max-output-tokens}`.

## Errors

All failures throw `ex-info` keyed `:openai/error` in `ex-data`:

- Request-shaping errors (bad tool spec, missing key) throw before any network
  call, with an error keyword describing the problem.
- API failures carry `{:openai/error :api-error :status <http status>
  :error-type <kw>}` where `:error-type` is one of `:bad-request`,
  `:unauthorized`, `:permission-denied`, `:not-found`,
  `:unprocessable-entity`, `:rate-limit`, `:internal-server`, or
  `:unexpected-status`. Responses errors may also include
  `:misalignment`, with optional `:detailed-explanation`, `:error-type` (a
  kebab-case keyword), and `:steer` keys. The original SDK exception is
  preserved as `(ex-cause e)`.
- Network/IO failures carry `{:openai/error :io-error}`, original exception as
  cause.

Other SDK exceptions (e.g. `OpenAIInvalidDataException`) propagate unchanged.
