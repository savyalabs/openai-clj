(ns openai.beta.responses-test
  (:require [clojure.test :refer [deftest is]]
            [openai.impl :as impl]
            [openai.beta.responses :as responses])
  (:import (com.openai.core JsonValue)
           (com.openai.models.beta.responses BetaCompactedResponse
                                             BetaResponseCompactionCompactingEvent
                                             BetaResponse
                                             BetaResponse$AccessPrograms
                                             BetaResponse$AccessPrograms$Cyber
                                             BetaResponse$PromptCacheDiagnostics$CacheMiss
                                             BetaResponse$PromptCacheDiagnostics$CacheMiss$Reason
                                             BetaResponse$ToolUsage
                                             BetaResponse$ToolUsage$ImageGen
                                             BetaResponse$ToolUsage$WebSearch
                                             BetaResponseStatus
                                             BetaResponseStreamEvent
                                             BetaResponseOutputItemAddedEvent
                                             BetaResponseOutputItemDoneEvent
                                             BetaResponseTextDeltaEvent
                                             BetaResponseUsage
                                             BetaResponseUsage$InputTokensDetails
                                             BetaResponseUsage$InputTokensDetails$CacheWriteTokensDetails
                                             BetaResponseUsage$OutputTokensDetails
                                             BetaResponseFunctionToolCall
                                             BetaResponseInputItem
                                             BetaResponseOutputItem
                                             BetaResponseOutputItem$AgentMessage
                                             BetaResponseOutputMessage
                                             BetaResponseOutputText
                                             BetaToolChoiceOptions
                                             ResponseCreateParams
                                             ResponseCreateParams$AccessPrograms$Cyber
                                             ResponseCreateParams$Beta)
           (com.openai.models.beta.responses.inputtokens InputTokenCountResponse)))

(defn- empty-usage []
  (-> (BetaResponseUsage/builder)
      (.inputTokens 10)
      (.inputTokensDetails
       (-> (BetaResponseUsage$InputTokensDetails/builder)
           (.cacheWriteTokens 0)
           (.cachedTokens 0)
           (.build)))
      (.outputTokens 20)
      (.outputTokensDetails
       (-> (BetaResponseUsage$OutputTokensDetails/builder)
           (.reasoningTokens 0)
           (.build)))
      (.totalTokens 30)
      (.build)))

(defn- ex-data-for [f]
  (try
    (f)
    nil
    (catch clojure.lang.ExceptionInfo e
      (ex-data e))))

(defn- beta-response
  ([] (beta-response []))
  ([items]
  (let [^java.util.Optional empty (java.util.Optional/empty)]
    (-> (BetaResponse/builder)
        (.id "resp_beta")
        (.createdAt 1234.5)
        (.error empty)
        (.incompleteDetails empty)
        (.instructions empty)
        (.metadata empty)
        (.model "gpt-beta")
        (.object_ (JsonValue/from "response"))
        (.output items)
        (.parallelToolCalls false)
        (.temperature empty)
        (.toolChoice BetaToolChoiceOptions/AUTO)
        (.tools [])
        (.topP empty)
        (.background empty)
        (.completedAt empty)
        (.conversation empty)
        (.maxOutputTokens empty)
        (.maxToolCalls empty)
        (.previousResponseId empty)
        (.prompt empty)
        (.promptCacheKey empty)
        (.promptCacheRetention empty)
        (.reasoning empty)
        (.safetyIdentifier empty)
        (.serviceTier empty)
        (.status BetaResponseStatus/COMPLETED)
        (.truncation empty)
        (.usage (empty-usage))
        (.build)))))

(defn- json->output-item [m]
  (impl/sdk-input-object m BetaResponseOutputItem))

(deftest maps-beta-web-search-results-from-sdk-json
  (let [item (json->output-item
              {:type :web-search-call
               :id "web_1"
               :status :completed
               :results [{:type :text :snippet "SDK guide" :title "Guide" :url "https://example.test/guide"}
                         {:type :image :caption "Logo" :image-url "https://example.test/image.png"
                          :source-website-url "https://example.test" :thumbnail-url "https://example.test/thumb.png"
                          :image-height 800 :image-width 1200 :thumbnail-height 80 :thumbnail-width 120}]})
        mapped (#'responses/beta-response->map (beta-response [item]))]
    (is (= :web-search-call (get-in mapped [:output 0 :type])))
    (is (= {:type :text :snippet "SDK guide" :title "Guide" :url "https://example.test/guide"}
           (get-in mapped [:output 0 :results 0])))
    (is (= {:type :image :caption "Logo" :image-url "https://example.test/image.png"
            :source-website-url "https://example.test" :thumbnail-url "https://example.test/thumb.png"
            :image-height 800 :image-width 1200 :thumbnail-height 80 :thumbnail-width 120}
           (get-in mapped [:output 0 :results 1])))))

(deftest translates-beta-media-input-and-new-tools
  (let [p (#'responses/->params
           {:model "gpt-6.3-astra"
            :input [{:role :user
                     :content [{:type :input-audio
                                :audio-url "https://example.test/voice.wav"
                                :format {:type :audio-wav}
                                :prompt-cache-breakpoint {:ttl :30m}}
                               {:type :input-video
                                :file-id "file_video"
                                :execution :server
                                :prompt-cache-breakpoint {:ttl :12h}}
                               {:type :input-video
                                :video-id "video_client"
                                :execution :client
                                :prompt-cache-breakpoint {:ttl :30m}}]}]
            :reasoning {:experimental {:persistent {:deadline :24h}}}
            :tools [{:type :clock}
                    {:type :video-read :execution :client}]})
        input (impl/opt-get (.input p))
        message (-> input .asMediaInputItemList first .asUserMessage)
        content (impl/opt-get (.content message))
        tools (impl/opt-get (.tools p))]
    (is (= "gpt-6.3-astra" (.asString (impl/opt-get (.model p)))))
    (is (.isInputAudioUrl (first content)))
    (is (= "https://example.test/voice.wav"
           (-> content first .asInputAudioUrl .audioUrl impl/opt-get)))
    (is (= "audio_wav"
           (-> content first .asInputAudioUrl .format impl/opt-get
               .asEncodedAudioFormatParam .type impl/opt-get .asString)))
    (is (= "30m"
           (-> content first .asInputAudioUrl .promptCacheBreakpoint impl/opt-get
               .ttl impl/opt-get .asString)))
    (is (.isHostedVideoReference (second content)))
    (is (= "file_video" (-> content second .asHostedVideoReference .fileId impl/opt-get)))
    (is (= "12h" (-> content second .asHostedVideoReference .promptCacheBreakpoint impl/opt-get
                     .ttl impl/opt-get .asString)))
    (is (.isClientVideoReference (nth content 2)))
    (is (= "video_client" (-> content (nth 2) .asClientVideoReference .videoId impl/opt-get)))
    (is (= "30m" (-> content (nth 2) .asClientVideoReference .promptCacheBreakpoint impl/opt-get
                     .ttl impl/opt-get .asString)))
    (is (= "24h"
           (-> p .reasoning impl/opt-get .experimental impl/opt-get .persistent impl/opt-get
               .deadline impl/opt-get .asString)))
    (is (.isClock (first tools)))
    (is (.isVideoRead (second tools)))
    (is (= "client" (-> tools second .asVideoRead .execution impl/opt-get .asString)))))

(deftest maps-beta-returned-video-input-with-cache-breakpoint
  (let [item (impl/sdk-input-object
              {:type :message
               :role :user
               :content [{:type :input-video
                          :file-id "file_video"
                          :execution :server
                          :prompt-cache-breakpoint {:ttl :12h}}]}
              BetaResponseInputItem)
        mapped (#'responses/normalize-value (impl/sdk-object->clj item))]
    (is (= {:type :input-video
            :file-id "file_video"
            :execution :server
            :prompt-cache-breakpoint {:ttl :12h}}
           (first (:content mapped))))))

(deftest maps-new-beta-response-items-from-sdk-json
  (let [items [(json->output-item {:type :clock-call
                                   :id "clock_1"
                                   :call-id "call_clock"})
               (json->output-item {:type :clock-call-output
                                   :id "clock_out_1"
                                   :call-id "call_clock"
                                   :output "2026-12-11T12:00:00Z"})
               (json->output-item {:type :video-read-call
                                   :id "video_1"
                                   :call-id "call_video"
                                   :execution :client
                                   :modalities [:video]
                                   :start-seconds 1.5
                                   :end-seconds 3.5
                                   :status :completed
                                   :video-id "video_client"})
               (json->output-item {:type :reasoning-deadline
                                   :id "deadline_1"
                                   :deadline "2026-12-11T12:00:00Z"
                                   :reason :time-limit})
               (json->output-item {:type :current-time-reminder
                                   :id "time_1"
                                   :current-time "2026-12-11T12:00:00Z"})]
        mapped (#'responses/beta-response->map (beta-response items))]
    (is (= {:type :clock-call :id "clock_1" :call-id "call_clock"}
           (select-keys (first (:output mapped)) [:type :id :call-id])))
    (is (= {:type :clock-call-output :id "clock_out_1" :call-id "call_clock"
            :output "2026-12-11T12:00:00Z"}
           (select-keys (second (:output mapped)) [:type :id :call-id :output])))
    (is (= {:type :video-read-call :id "video_1" :call-id "call_video"
            :execution :client :modalities [:video] :start-seconds 1.5
            :end-seconds 3.5 :status :completed :video-id "video_client"}
           (select-keys (nth (:output mapped) 2)
                        [:type :id :call-id :execution :modalities :start-seconds
                         :end-seconds :status :video-id])))
    (is (= {:type :reasoning-deadline :id "deadline_1"
            :deadline "2026-12-11T12:00:00Z" :reason :time-limit}
           (select-keys (nth (:output mapped) 3) [:type :id :deadline :reason])))
    (is (= {:type :current-time-reminder :id "time_1"
            :current-time "2026-12-11T12:00:00Z"}
           (select-keys (nth (:output mapped) 4) [:type :id :current-time])))))

(deftest translates-beta-create-params
  (let [p (#'responses/->params
           {:model "gpt-beta"
            :input "hello"
            :betas [:responses-multi-agent-v1]
            :multi-agent {:enabled true :max-concurrent-subagents 3}})]
    (is (instance? com.openai.models.beta.responses.ResponseCreateParams p))
    (is (= "gpt-beta" (.asString (impl/opt-get (.model p)))))
    (is (= "hello" (.asText (impl/opt-get (.input p)))))
    (is (= ["responses_multi_agent_v1"]
           (mapv #(.asString ^ResponseCreateParams$Beta %) (impl/opt-get (.betas p)))))
    (let [multi-agent (impl/opt-get (.multiAgent p))]
      (is (true? (impl/opt-get (.enabled multi-agent))))
      (is (= 3 (impl/opt-get (.maxConcurrentSubagents multi-agent)))))
    (let [^ResponseCreateParams p (#'responses/->params
                                   {:model "gpt-beta"
                                    :input [{:role :user :content "hello"}]})
          input (impl/opt-get (.input p))]
      (is (.isBetaResponse input))
      (is (= 1 (count (.asBetaResponse input)))))))

(deftest translates-beta-response-create-image-options
  (let [p (#'responses/->params {:model "gpt-beta"
                                 :input "hello"
                                 :image {:context-compression :enabled}})]
    (is (= "enabled"
           (-> p .image impl/opt-get .contextCompression impl/opt-get .asString)))))

(deftest translates-beta-response-create-background-options
  (let [p (#'responses/->params {:model "gpt-beta"
                                 :input "hello"
                                 :background-options {:completion-window :8h
                                                      :continuation-id "resp_123"}})]
    (is (= "8h"
           (-> p .backgroundOptions impl/opt-get .completionWindow impl/opt-get .asString)))
    (is (= "resp_123"
           (-> p .backgroundOptions impl/opt-get .continuationId impl/opt-get)))))

(deftest translates-beta-response-storage-routing
  (let [p (#'responses/->params {:model "gpt-beta" :input "hello"
                                 :storage-routing {:routing-key "eu-primary"}})]
    (is (= "eu-primary" (-> p .storageRouting impl/opt-get .routingKey impl/opt-get)))))

(deftest beta-responses-input-prompt-cache-breakpoint-ttl
  (let [p (#'responses/->params
           {:model "gpt-beta"
            :input [{:role :user
                     :content [{:type :text :text "text"
                                :prompt-cache-breakpoint {:ttl :30m}}
                               {:type :image :image-url "https://example.test/image.png" :detail :auto
                                :prompt-cache-breakpoint {:ttl :12h}}
                               {:type :file :file-id "file_123"
                                :prompt-cache-breakpoint {:ttl :30m}}]}]})
        content (-> p .input impl/opt-get .asBetaResponse first .asMessage .content impl/opt-get)]
    (is (= "30m" (-> content first .asInputText .promptCacheBreakpoint impl/opt-get .ttl impl/opt-get .asString)))
    (is (= "12h" (-> content second .asInputImage .promptCacheBreakpoint impl/opt-get .ttl impl/opt-get .asString)))
    (is (= "30m" (-> content (nth 2) .asInputFile .promptCacheBreakpoint impl/opt-get .ttl impl/opt-get .asString)))))

(deftest translates-beta-create-request-surface
  (let [p (#'responses/->params
           {:model "gpt-beta"
            :input [{:role :user
                     :content [{:type :text :text "look"}
                               {:type :image :image-url "https://example.test/cat.png"
                                :detail :high}
                               {:type :file :filename "notes.txt"
                                :file-data "data:text/plain;base64,AAAA"}]}]
            :tools [{:type :function
                     :name "get_weather"
                     :parameters {:type "object"}}
                    {:type :programmatic-tool-calling}]
            :json-schema {:name "answer"
                          :schema {:type "object"}}
            :verbosity :low
            :conversation "conv_beta"
            :moderation {:model "omni-moderation-latest"}
            :prompt {:id "pmpt_beta"
                     :version "3"
                     :variables {:city "Denver"}}
            :context-management [{:type :compaction
                                  :compact-threshold 2000}]
            :prompt-cache-retention "24h"
            :prompt-cache-options {:mode :standard
                                   :ttl :12h
                                   :comparison-response-id "resp_123"
                                   :prewarm true}})
        prompt (impl/opt-get (.prompt p))
        variables (impl/opt-get (.variables prompt))
        context (first (impl/opt-get (.contextManagement p)))
        input (impl/opt-get (.input p))
        message (.asMessage (first (.asBetaResponse input)))
        content (impl/opt-get (.content message))
        tools (impl/opt-get (.tools p))]
    (is (= "get_weather" (impl/opt-get (.name (.asFunction (first tools))))))
    (is (.isProgrammaticToolCalling (second tools)))
    (is (= "low" (.asString (impl/opt-get (.verbosity (impl/opt-get (.text p)))))))
    (is (= "conv_beta" (.asId (impl/opt-get (.conversation p)))))
    (is (= "omni-moderation-latest" (impl/opt-get (.model (impl/opt-get (.moderation p))))))
    (is (= "pmpt_beta" (impl/opt-get (.id prompt))))
    (is (= "3" (impl/opt-get (.version prompt))))
    (is (= "Denver"
           (.asStringOrThrow (get (._allProperties variables) "city"))))
    (is (= "compaction" (impl/opt-get (.type context))))
    (is (= 2000 (impl/opt-get (.compactThreshold context))))
    (is (= "24h" (.asString (impl/opt-get (.promptCacheRetention p)))))
    (is (= "12h" (-> p .promptCacheOptions impl/opt-get .ttl impl/opt-get .asString)))
    (is (= "resp_123"
           (-> p .promptCacheOptions impl/opt-get .comparisonResponseId impl/opt-get)))
    (is (true? (-> p .promptCacheOptions impl/opt-get .prewarm impl/opt-get)))
    (is (= "look" (impl/opt-get (.text (.asInputText (first content))))))
    (is (= "https://example.test/cat.png"
           (impl/opt-get (.imageUrl (.asInputImage (second content))))))
    (is (= "notes.txt"
           (impl/opt-get (.filename (.asInputFile (nth content 2))))))))

(deftest translates-beta-agent-tool-output-inputs
  (let [p (#'responses/->params
           {:model "gpt-beta"
            :input [{:type :computer-call-output
                     :call-id "call_computer"
                     :output {:image-url "data:image/png;base64,abc"}
                     :acknowledged-safety-checks [{:id "safe_1"}]}
                    {:type :local-shell-call-output
                     :id "shell_1"
                     :output "ok"
                     :status :completed}
                    {:type :shell-call-output
                     :call-id "call_shell"
                     :output [{:stdout "ok" :stderr "" :exit-code 0}]}
                    {:type :apply-patch-call-output
                     :call-id "call_patch"
                     :status :completed
                     :output "done"}
                    {:type :custom-tool-call-output
                     :call-id "call_custom"
                     :output {:ok true}}
                    {:type :tool-search-output
                     :call-id "call_search"
                     :execution :client
                     :status :completed
                     :tools [{:type :custom :name "lint"}]}
                    {:type :mcp-approval-response
                     :approval-request-id "approval_1"
                     :approve true
                     :reason "trusted"}]})
        xs (.asBetaResponse (impl/opt-get (.input p)))
        computer (.asComputerCallOutput (nth xs 0))
        local-shell (.asLocalShellCallOutput (nth xs 1))
        shell (.asShellCallOutput (nth xs 2))
        patch (.asApplyPatchCallOutput (nth xs 3))
        custom (.asCustomToolCallOutput (nth xs 4))
        search (.asToolSearchOutput (nth xs 5))
        approval (.asMcpApprovalResponse (nth xs 6))]
    (is (= "data:image/png;base64,abc" (impl/opt-get (.imageUrl (impl/opt-get (.output computer))))))
    (is (= "safe_1" (-> computer .acknowledgedSafetyChecks impl/opt-get first .id impl/opt-get)))
    (is (= "ok" (impl/opt-get (.output local-shell))))
    (is (= 0 (-> shell .output impl/opt-get first .outcome impl/opt-get .asExit .exitCode impl/opt-get)))
    (is (= "done" (impl/opt-get (.output patch))))
    (is (= "{\"ok\":true}" (.asString (impl/opt-get (.output custom)))))
    (is (.isCustom (first (impl/opt-get (.tools search)))))
    (is (true? (impl/opt-get (.approve approval))))
    (is (= "trusted" (impl/opt-get (.reason approval))))))

(deftest translates-beta-audio-tool-output-inputs
  (let [audio {:type :input-audio
               :file-id "file_audio"
               :format {:type "wav" :sample-rate 24000}
               :prompt-cache-breakpoint {:ttl :12h}}
        p (#'responses/->params
           {:model "gpt-beta"
            :input [{:type :function-call-output :call-id "call_function" :output [audio]}
                    {:type :custom-tool-call-output :call-id "call_custom" :output [audio]}]})
        items (.asBetaResponse (impl/opt-get (.input p)))
        function-part (-> items first .asFunctionCallOutput .output impl/opt-get .asBetaResponseFunctionCallOutputItemList first)
        custom-part (-> items second .asCustomToolCallOutput .output impl/opt-get .asContentList first)]
    (doseq [part [function-part custom-part]]
      (is (.isInputAudio part))
      (is (= "file_audio" (-> part .asInputAudio .fileId impl/opt-get)))
      (is (= "wav" (-> part .asInputAudio .format impl/opt-get .type impl/opt-get)))
      (is (= 24000 (-> part .asInputAudio .format impl/opt-get .sampleRate impl/opt-get)))
      (is (= "12h" (-> part .asInputAudio .promptCacheBreakpoint impl/opt-get .ttl impl/opt-get .asString))))))

(deftest maps-beta-sdk-deserialized-audio-tool-output
  (let [item (impl/sdk-input-object
              {:type :function-call-output
               :id "item_audio"
               :call-id "call_audio"
               :status :completed
               :output [{:type :input-audio
                         :file-id "file_audio"
                         :format {:type "wav" :sample-rate 24000}
                         :prompt-cache-breakpoint {:ttl :12h}}]}
              com.openai.models.beta.responses.BetaResponseOutputItem)
        mapped (-> (beta-response [item]) (#'responses/beta-response->map) :output first :output first)]
    (is (= {:type :input-audio
            :file-id "file_audio"
            :format {:type :wav :sample-rate 24000}
            :prompt-cache-breakpoint {:ttl :12h}}
           mapped))))

(deftest builds-beta-tool-search-output-new-tool-variants
  (let [item (#'responses/->input-item
              {:type :tool-search-output
               :tools [{:type :mcp :server-label "docs"}
                       {:type :code-interpreter :container "auto"}
                       {:type :image-generation :model "gpt-image-1"}]})
        tools (impl/opt-get (.tools (.asToolSearchOutput item)))]
    (is (= true (.isMcp (first tools))))
    (is (= "docs" (impl/opt-get (.serverLabel (.asMcp (first tools))))))
    (is (= true (.isCodeInterpreter (second tools))))
    (is (= "auto" (.asString (impl/opt-get (.container (.asCodeInterpreter (second tools)))))))
    (is (= true (.isImageGeneration (nth tools 2))))
    (is (= "gpt-image-1"
           (.asString (impl/opt-get (.model (.asImageGeneration (nth tools 2)))))))))

(deftest builds-beta-tool-search-output-image-generation-animation-options
  (let [item (#'responses/->input-item
              {:type :tool-search-output
               :tools [{:type :image-generation
                        :complexity :low
                        :frame-count 6
                        :frame-duration-ms 120
                        :svg {:model "gpt-image-2.6"
                              :reasoning {:effort :low}}}]})
        tool (-> item .asToolSearchOutput .tools impl/opt-get first .asImageGeneration)]
    (is (= "low" (-> tool .complexity impl/opt-get .asString)))
    (is (= 6 (impl/opt-get (.frameCount tool))))
    (is (= 120 (impl/opt-get (.frameDurationMs tool))))
    (is (= "gpt-image-2.6" (-> tool .svg impl/opt-get .model impl/opt-get)))
    (is (= "low" (-> tool .svg impl/opt-get .reasoning impl/opt-get .effort impl/opt-get .asString)))))

(deftest builds-beta-tool-search-output-function-tool
  (let [item (#'responses/->input-item
              {:type :tool-search-output :tools [{:type :function :name "get_weather"}]})
        tool (first (impl/opt-get (.tools (.asToolSearchOutput item))))]
    (is (= true (.isFunction tool)))
    (is (= "get_weather" (impl/opt-get (.name (.asFunction tool)))))))

(deftest accepts-all-beta-response-input-item-variants
  (doseq [[type item? item]
          [[:additional-tools #(.isAdditionalTools %) {:type :additional-tools :tools []}]
           [:agent-message #(.isAgentMessage %) {:type :agent-message :author "planner" :recipient "user" :content "note"}]
           [:apply-patch-call #(.isApplyPatchCall %) {:type :apply-patch-call :call-id "c" :operation {:type :update-file :path "p" :diff "d"} :status :completed}]
           [:apply-patch-call-output #(.isApplyPatchCallOutput %) {:type :apply-patch-call-output :call-id "c" :status :completed :output "ok"}]
           [:beta-easy-input-message #(.isBetaEasyInputMessage %) {:type :beta-easy-input-message :role :user :content "x"}]
           [:beta-response-output-message #(.isBetaResponseOutputMessage %) {:type :beta-response-output-message :id "m" :role :assistant :status :completed :content "x"}]
           [:code-interpreter-call #(.isCodeInterpreterCall %) {:type :code-interpreter-call :id "c" :code "x" :container-id "ct" :status :completed :outputs []}]
           [:compaction #(.isCompaction %) {:type :compaction :id "c"}]
           [:compaction-trigger #(.isCompactionTrigger %) {:type :compaction-trigger}]
           [:computer-call #(.isComputerCall %) {:type :computer-call :id "c" :call-id "cc" :pending-safety-checks [] :status :completed}]
           [:computer-call-output #(.isComputerCallOutput %) {:type :computer-call-output :call-id "cc" :output {:image-url "data:image/png;base64,x"}}]
           [:custom-tool-call #(.isCustomToolCall %) {:type :custom-tool-call :id "c" :call-id "cc" :name "n" :input "x"}]
           [:custom-tool-call-output #(.isCustomToolCallOutput %) {:type :custom-tool-call-output :call-id "cc" :output "x"}]
           [:file-search-call #(.isFileSearchCall %) {:type :file-search-call :id "f" :queries ["q"] :status :completed :results []}]
           [:function-call #(.isFunctionCall %) {:type :function-call :id "f" :call-id "c" :name "n" :arguments "{}"}]
           [:function-call-output #(.isFunctionCallOutput %) {:type :function-call-output :call-id "c" :output "x"}]
           [:image-generation-call #(.isImageGenerationCall %) {:type :image-generation-call :id "i" :status :completed :result "x"}]
           [:item-reference #(.isItemReference %) {:type :item-reference :id "i"}]
           [:local-shell-call #(.isLocalShellCall %) {:type :local-shell-call :id "l" :call-id "c" :action {:type :exec :command ["pwd"] :env {}} :status :completed}]
           [:local-shell-call-output #(.isLocalShellCallOutput %) {:type :local-shell-call-output :id "l" :output "x" :status :completed}]
           [:mcp-approval-request #(.isMcpApprovalRequest %) {:type :mcp-approval-request :id "a" :arguments "{}" :name "n" :server-label "s"}]
           [:mcp-approval-response #(.isMcpApprovalResponse %) {:type :mcp-approval-response :approval-request-id "a" :approve true}]
           [:mcp-call #(.isMcpCall %) {:type :mcp-call :id "m" :arguments "{}" :name "n" :server-label "s" :status :completed}]
           [:mcp-list-tools #(.isMcpListTools %) {:type :mcp-list-tools :id "m" :server-label "s" :tools []}]
           [:message #(.isMessage %) {:type :message :role :user :content [{:type :text :text "x"}]}]
           [:multi-agent-call #(.isMultiAgentCall %) {:type :multi-agent-call :action :spawn-agent :call-id "c" :arguments {:x 1}}]
           [:multi-agent-call-output #(.isMultiAgentCallOutput %) {:type :multi-agent-call-output :action :spawn-agent :call-id "c" :output "ok"}]
           [:program #(.isProgram %) {:type :program :id "p" :call-id "c" :code "x" :fingerprint "f"}]
           [:program-output #(.isProgramOutput %) {:type :program-output :id "p" :call-id "c" :result "x" :status :completed}]
           [:reasoning #(.isReasoning %) {:type :reasoning :id "r" :summary []}]
           [:shell-call #(.isShellCall %) {:type :shell-call :id "s" :call-id "c" :action :exec :environment :local :status :completed}]
           [:shell-call-output #(.isShellCallOutput %) {:type :shell-call-output :id "s" :call-id "c" :output [{:stdout "x" :stderr "" :exit-code 0}] :status :completed}]
           [:tool-search-call #(.isToolSearchCall %) {:type :tool-search-call :id "t" :call-id "c" :arguments {} :execution :client :status :completed}]
           [:tool-search-output #(.isToolSearchOutput %) {:type :tool-search-output :id "t" :call-id "c" :tools [] :execution :client :status :completed}]
           [:web-search-call #(.isWebSearchCall %) {:type :web-search-call :id "w" :action {:type :search :query "q" :queries ["q"] :sources []} :status :completed}]]]
    (is (item? (#'responses/->input-item item)) (str type))))

(deftest translates-beta-additional-input-variants
  (let [p (#'responses/->params
           {:model "gpt-beta"
            :input [{:type :agent-message :author "planner" :recipient "user" :content "agent note"}
                    {:type :beta-easy-input-message :role :user :content "easy note"}
                    {:type :beta-response-output-message :id "msg_1"
                     :role :assistant :status :completed :content "output note"}
                    {:type :multi-agent-call
                     :action :spawn-agent
                     :call-id "call_1"
                     :arguments {:task "research"}}
                    {:type :multi-agent-call-output
                     :action :spawn-agent
                     :call-id "call_1"
                     :output "done"}]})
        xs (.asBetaResponse (impl/opt-get (.input p)))]
    (is (.isAgentMessage (nth xs 0)))
    (is (.isBetaEasyInputMessage (nth xs 1)))
    (is (.isBetaResponseOutputMessage (nth xs 2)))
    (is (.isMultiAgentCall (nth xs 3)))
    (is (.isMultiAgentCallOutput (nth xs 4)))))

(deftest translates-beta-tools
  (let [p (#'responses/->params
           {:model "gpt-beta"
            :input "hi"
            :tools [{:type :function :name "weather"}
                    {:type :web-search
                     :search-content-types [:text :image]
                     :image-settings {:caption true :max-results 3}}
                    {:type :file-search :vector-store-ids ["vs_1"]}
                    {:type :mcp :server-label "docs"}
                    {:type :code-interpreter}
                    {:type :programmatic-tool-calling}
                    {:type :image-generation :quality :high}
                    {:type :computer}
                    {:type :local-shell}
                    {:type :shell :environment :local}
                    {:type :apply-patch}
                    {:type :custom :name "lint" :format :text}
                    {:type :tool-search :parameters {:query "lint"}}]})
        tools (impl/opt-get (.tools p))
        web-search (.asWebSearch (nth tools 1))
        image-settings (impl/opt-get (.imageSettings web-search))]
    (is (.isFunction (nth tools 0)))
    (is (.isWebSearch (nth tools 1)))
    (is (= ["text" "image"]
           (mapv #(.asString %) (impl/opt-get (.searchContentTypes web-search)))))
    (is (true? (impl/opt-get (.caption image-settings))))
    (is (= 3 (impl/opt-get (.maxResults image-settings))))
    (is (= ["vs_1"] (vec (impl/opt-get (.vectorStoreIds (.asFileSearch (nth tools 2)))))))
    (is (.isMcp (nth tools 3)))
    (is (.isCodeInterpreter (nth tools 4)))
    (is (.isProgrammaticToolCalling (nth tools 5)))
    (is (.isImageGeneration (nth tools 6)))
    (is (.isComputer (nth tools 7)))
    (is (.isLocalShell (nth tools 8)))
    (is (.isShell (nth tools 9)))
    (is (.isApplyPatch (nth tools 10)))
    (is (.isCustom (nth tools 11)))
    (is (.isToolSearch (nth tools 12)))))

(deftest translates-beta-image-generation-tool-animation-options
  (let [p (#'responses/->params
           {:model "gpt-beta"
            :input "hi"
            :tools [{:type :image-generation
                     :complexity :high
                     :frame-count 12
                     :frame-duration-ms 80
                     :svg {:model "gpt-image-2.6"
                           :reasoning {:effort :medium}}}]})
        tool (-> p .tools impl/opt-get first .asImageGeneration)]
    (is (= "high" (-> tool .complexity impl/opt-get .asString)))
    (is (= 12 (impl/opt-get (.frameCount tool))))
    (is (= 80 (impl/opt-get (.frameDurationMs tool))))
    (is (= "gpt-image-2.6" (-> tool .svg impl/opt-get .model impl/opt-get)))
    (is (= "medium" (-> tool .svg impl/opt-get .reasoning impl/opt-get .effort impl/opt-get .asString)))))

(deftest rejects-explicitly-empty-beta-web-search-domain-allow-list
  (is (= {:openai/error :empty-allow-list :option :allowed-domains}
         (ex-data-for #( #'responses/->params
                        {:model "gpt-beta"
                         :input "hi"
                         :tools [{:type :web-search
                                  :allowed-domains []}]})))))

(deftest rejects-explicitly-empty-beta-mcp-allow-list
  (is (= {:openai/error :empty-allow-list :option :allowed-tools}
         (ex-data-for #( #'responses/->params
                        {:model "gpt-beta"
                         :input "hi"
                         :tools [{:type :mcp
                                  :server-label "docs"
                                  :allowed-tools []}]})))))

(deftest translates-beta-tool-choice
  (let [function-choice (impl/opt-get
                         (.toolChoice (#'responses/->params
                                       {:model "gpt-beta"
                                        :input "hi"
                                        :tool-choice {:type :function :name "weather"}})))
        programmatic-choice (impl/opt-get
                             (.toolChoice (#'responses/->params
                                           {:model "gpt-beta"
                                            :input "hi"
                                            :tool-choice {:type :programmatic-tool-calling}})))]
    (is (= "weather" (impl/opt-get (.name (.asBetaToolChoiceFunction function-choice)))))
    (is (.isBetaSpecificProgrammaticToolCallingParam programmatic-choice))))

(deftest translates-beta-operation-params
  (let [retrieve (#'responses/->retrieve-params "resp_1" {:include [:reasoning-encrypted-content]
                                                            :include-obfuscation true
                                                            :starting-after 2})
        cancel (#'responses/->cancel-params "resp_1")
        delete (#'responses/->delete-params "resp_1")
        compact (#'responses/->compact-params {:model "gpt-beta"
                                               :previous-response-id "resp_1"})
        items (#'responses/->input-item-list-params "resp_1" {:after "item_1"
                                                               :limit 5
                                                               :order :desc})]
    (is (= "resp_1" (impl/opt-get (.responseId retrieve))))
    (is (true? (impl/opt-get (.includeObfuscation retrieve))))
    (is (= 2 (impl/opt-get (.startingAfter retrieve))))
    (is (= "resp_1" (impl/opt-get (.responseId cancel))))
    (is (= "resp_1" (impl/opt-get (.responseId delete))))
    (is (= "resp_1" (impl/opt-get (.previousResponseId compact))))
    (is (= "item_1" (impl/opt-get (.after items))))
    (is (= 5 (impl/opt-get (.limit items))))
    (is (= "desc" (.asString (impl/opt-get (.order items)))))))

(deftest translates-persistent-reasoning-in-beta-operation-builders
  (let [reasoning {:experimental {:persistent {:deadline :24h}}}
        compact (#'responses/->compact-params {:model "gpt-beta" :reasoning reasoning})
        count (#'responses/->input-token-count-params {:model "gpt-beta"
                                                        :input "count me"
                                                        :reasoning reasoning})]
    (is (= "24h"
           (-> compact .reasoning impl/opt-get .experimental impl/opt-get .persistent impl/opt-get
               .deadline impl/opt-get .asString)))
    (is (= "24h"
           (-> count .reasoning impl/opt-get .experimental impl/opt-get .persistent impl/opt-get
               .deadline impl/opt-get .asString)))))

(deftest translates-beta-compact-image-options
  (let [compact (#'responses/->compact-params
                 {:model "gpt-beta"
                  :previous-response-id "resp_1"
                  :image {:context-compression :disabled}})]
    (is (= "disabled"
           (-> compact .image impl/opt-get .contextCompression impl/opt-get .asString)))))

(deftest translates-beta-compact-safety-identifier
  (let [compact (#'responses/->compact-params
                 {:model "gpt-beta" :previous-response-id "resp_1"
                  :safety-identifier "user_123"})]
    (is (= "user_123" (impl/opt-get (.safetyIdentifier compact))))))

(deftest maps-beta-responses
  (is (= {:id "resp_beta"
          :model "gpt-beta"
          :output []
          :text ""
          :created-at 1234.5
          :status :completed
          :usage {:input-tokens 10
                  :input-tokens-details {:cache-write-tokens 0 :cached-tokens 0}
                  :output-tokens 20
                  :output-tokens-details {:reasoning-tokens 0}
                  :total-tokens 30}}
         (#'responses/beta-response->map (beta-response)))))

(deftest maps-beta-response-usage-cache-write-tokens-details
  (let [usage (-> (BetaResponseUsage/builder)
                  (.inputTokens 10)
                  (.inputTokensDetails
                   (-> (BetaResponseUsage$InputTokensDetails/builder)
                       (.cacheWriteTokens 0)
                       (.cachedTokens 0)
                       (.cacheWriteTokensDetails
                        (-> (BetaResponseUsage$InputTokensDetails$CacheWriteTokensDetails/builder)
                            (.ttl12hTokens 3)
                            (.ttl30mTokens 7)
                            (.build)))
                       (.build)))
                  (.outputTokens 20)
                  (.outputTokensDetails
                   (-> (BetaResponseUsage$OutputTokensDetails/builder) (.reasoningTokens 0) (.build)))
                  (.totalTokens 30)
                  (.build))]
    (is (= {:ttl-12h-tokens 3 :ttl-30m-tokens 7}
           (get-in (#'responses/beta-response->map
                    (-> (beta-response) .toBuilder (.usage usage) (.build)))
                   [:usage :input-tokens-details :cache-write-tokens-details])))))

(deftest maps-beta-response-prompt-fields
  (let [prompt (-> (com.openai.models.beta.responses.BetaResponsePrompt/builder)
                   (.id "pmpt_beta")
                   (.version "4")
                   (.build))
        response (-> (beta-response)
                     .toBuilder
                     (.prompt (java.util.Optional/of prompt))
                     (.promptCacheRetention
                      (java.util.Optional/of
                       (com.openai.models.beta.responses.BetaResponse$PromptCacheRetention/of
                        "24h")))
                     (.build))
        m (#'responses/beta-response->map response)]
    (is (= "pmpt_beta" (get-in m [:prompt :id])))
    (is (= "4" (get-in m [:prompt :version])))
    (is (= "24h" (:prompt-cache-retention m)))))

(deftest maps-beta-response-image-options
  (let [image (-> (com.openai.models.beta.responses.BetaResponse$Image/builder)
                  (.contextCompression
                   (com.openai.models.beta.responses.BetaResponse$Image$ContextCompression/of "enabled"))
                  (.build))]
    (is (= {:context-compression :enabled}
           (:image (#'responses/beta-response->map
                    (-> (beta-response) .toBuilder (.image image) (.build))))))))

(deftest translates-beta-response-access-programs
  (let [p (#'responses/->params
           {:model "gpt-beta" :input "hello"
            :access-programs {:cyber :daybreak-blue}})
        response (-> (beta-response)
                     .toBuilder
                     (.accessPrograms
                      (-> (BetaResponse$AccessPrograms/builder)
                          (.cyber (BetaResponse$AccessPrograms$Cyber/of "daybreak_red"))
                          (.build)))
                     (.build))]
    (is (= "daybreak_blue"
           (.asString ^ResponseCreateParams$AccessPrograms$Cyber
                      (impl/opt-get (.cyber (impl/opt-get (.accessPrograms p)))))))
    (is (= {:cyber :daybreak-red}
           (:access-programs (#'responses/beta-response->map response))))))

(deftest maps-beta-response-prompt-cache-diagnostics
  (let [cache-miss (-> (BetaResponse$PromptCacheDiagnostics$CacheMiss/builder)
                       (.cacheMissedTokens 120)
                       (.reason BetaResponse$PromptCacheDiagnostics$CacheMiss$Reason/MODEL_CHANGED)
                       (.comparisonReusableTokens 80)
                       (.build))
        cache-miss-response (-> (beta-response)
                                .toBuilder
                                (.promptCacheDiagnostics cache-miss)
                                (.build))
        cache-hit-response (-> (beta-response)
                               .toBuilder
                               (.promptCacheDiagnosticsCacheHit)
                               (.build))]
    (is (= {:type :cache-miss
            :cache-missed-tokens 120
            :reason :model-changed
            :comparison-reusable-tokens 80}
           (:prompt-cache-diagnostics
            (#'responses/beta-response->map cache-miss-response))))
    (is (= {:type :cache-hit}
           (:prompt-cache-diagnostics
            (#'responses/beta-response->map cache-hit-response))))))

(deftest beta-response-configuration-update-text-format-round-trips
  (let [text (-> (com.openai.models.beta.responses.BetaResponseConfigurationUpdateItem$Text/builder)
                 (.formatText)
                 (.build))
        item (-> (com.openai.models.beta.responses.BetaResponseConfigurationUpdateItem/builder)
                 (.id "cfg_beta_text")
                 (.text text)
                 (.build))
        mapped (#'responses/normalize-response-item (impl/sdk-object->clj item))
        rebuilt (#'responses/->input-item mapped)]
    (is (= {:type :configuration-update
            :id "cfg_beta_text"
            :text {:format {:type :text}}}
           mapped))
    (is (.isConfigurationUpdate rebuilt))
    (is (.isText (impl/opt-get (-> rebuilt .asConfigurationUpdate .text impl/opt-get .format))))))

(deftest beta-response-configuration-update-tools-round-trip
  (let [item-map {:type :configuration-update
                  :id "cfg_beta_tools"
                  :tools {:type :incremental-tool
                          :add [{:definition {:type :function :name "weather"}}]
                          :remove [{:type :custom :name "lint"}]}}
        item (impl/sdk-input-object item-map BetaResponseOutputItem)
        mapped (#'responses/normalize-response-item (impl/sdk-object->clj item))
        rebuilt (#'responses/->input-item mapped)
        update (-> rebuilt .asConfigurationUpdate .tools impl/opt-get)]
    (is (= item-map mapped))
    (is (.isIncrementalTool update))
    (is (= "weather" (-> update .asIncrementalTool .addOrThrow first .asDefinition
                           .definitionOrThrow .asFunction .nameOrThrow)))
    (is (= "lint" (-> update .asIncrementalTool .removeOrThrow first .asCustom
                        .nameOrThrow)))))

(deftest beta-response-tool-usage-converts
  (let [tool-usage (-> (BetaResponse$ToolUsage/builder)
                       (.imageGen (-> (BetaResponse$ToolUsage$ImageGen/builder)
                                      (.inputTokens 55)
                                      (.inputTokensDetails
                                       (-> (com.openai.models.beta.responses.BetaResponse$ToolUsage$ImageGen$InputTokensDetails/builder)
                                           (.imageTokens 7)
                                           (.textTokens 8)
                                           (.build)))
                                      (.outputTokens 66)
                                      (.totalTokens 77)
                                      (.build)))
                       (.webSearch (-> (BetaResponse$ToolUsage$WebSearch/builder)
                                       (.numRequests 88)
                                       (.build)))
                       (.build))
        mapped (#'responses/beta-response->map
                (-> (beta-response) .toBuilder (.toolUsage tool-usage) (.build)))]
    (is (= 55 (get-in mapped [:tool-usage :image-gen :input-tokens])))
    (is (= 66 (get-in mapped [:tool-usage :image-gen :output-tokens])))
    (is (= 88 (get-in mapped [:tool-usage :web-search :num-requests])))))

(deftest maps-beta-image-generation-svg-usage
  (let [svg-usage (-> (com.openai.models.beta.responses.BetaResponseOutputItem$ImageGenerationCall$SvgUsage/builder)
                      (.model "gpt-image-2.6")
                      (.inputTokens 11)
                      (.outputTokens 22)
                      (.reasoningTokens 3)
                      (.totalTokens 33)
                      (.build))
        item (BetaResponseOutputItem/ofImageGenerationCall
              (-> (com.openai.models.beta.responses.BetaResponseOutputItem$ImageGenerationCall/builder)
                  (.id "img_svg")
                  (.result "svg")
                  (.status (com.openai.models.beta.responses.BetaResponseOutputItem$ImageGenerationCall$Status/of
                            "completed"))
                  (.svgUsage svg-usage)
                  (.build)))]
    (is (= {:model "gpt-image-2.6"
            :input-tokens 11
            :output-tokens 22
            :reasoning-tokens 3
            :total-tokens 33}
           (-> (#'responses/beta-response->map (beta-response [item]))
               :output first :svg-usage)))))

(deftest round-trips-beta-output-function-call-as-input
  (let [item (BetaResponseOutputItem/ofFunctionCall
              (-> (BetaResponseFunctionToolCall/builder)
                  (.id "fc_beta")
                  (.callId "call_beta")
                  (.name "weather")
                  (.arguments "{\"city\":\"Denver\"}")
                  (.build)))
        m (-> (beta-response [item])
              (#'responses/beta-response->map)
              :output
              first)
        rebuilt (#'responses/->input-item m)]
    (is (.isFunctionCall rebuilt))
    (is (= "call_beta" (impl/opt-get (.callId (.asFunctionCall rebuilt)))))
    (is (= "{\"city\":\"Denver\"}"
           (impl/opt-get (.arguments (.asFunctionCall rebuilt)))))))

(deftest round-trips-beta-output-message-as-input
  (let [item (BetaResponseOutputItem/ofMessage
              (-> (BetaResponseOutputMessage/builder)
                  (.id "msg_beta")
                  (.role (JsonValue/from "assistant"))
                  (.status (com.openai.models.beta.responses.BetaResponseOutputMessage$Status/of "completed"))
                  (.addContent
                   (-> (BetaResponseOutputText/builder)
                       (.text "hello")
                       (.annotations [])
                       (.build)))
                  (.build)))
        m (-> (beta-response [item])
              (#'responses/beta-response->map)
              :output
              first)
        rebuilt (#'responses/->input-item m)]
    (is (.isBetaResponseOutputMessage rebuilt))
    (is (= "msg_beta" (impl/opt-get (.id (.asBetaResponseOutputMessage rebuilt)))))))

(deftest round-trips-beta-agent-output-as-input
  (let [item (BetaResponseOutputItem/ofAgentMessage
              (-> (BetaResponseOutputItem$AgentMessage/builder)
                  (.id "agent_msg")
                  (.author "planner")
                  (.recipient "user")
                  (.addTextContent "hello")
                  (.build)))
        m (-> (beta-response [item])
              (#'responses/beta-response->map)
              :output
              first)
        rebuilt (#'responses/->input-item m)]
    (is (.isAgentMessage rebuilt))
    (is (= "agent_msg" (impl/opt-get (.id (.asAgentMessage rebuilt)))))))

(deftest maps-beta-compacted-response
  (let [r (-> (BetaCompactedResponse/builder)
              (.id "resp_compact")
              (.createdAt 1234)
              (.object_ (JsonValue/from "response.compaction"))
              (.output [])
              (.usage (empty-usage))
              (.build))]
    (is (= {:id "resp_compact" :output [] :text ""
            :usage {:input-tokens 10
                    :input-tokens-details {:cache-write-tokens 0 :cached-tokens 0}
                    :output-tokens 20
                    :output-tokens-details {:reasoning-tokens 0}
                    :total-tokens 30}
            :created-at 1234}
           (#'responses/beta-compacted-response->map r)))))

(deftest maps-beta-compacted-response-image-options
  (let [image (-> (com.openai.models.beta.responses.BetaCompactedResponse$Image/builder)
                  (.contextCompression
                   (com.openai.models.beta.responses.BetaCompactedResponse$Image$ContextCompression/of "disabled"))
                  (.build))
        r (-> (BetaCompactedResponse/builder)
              (.id "resp_compact")
              (.createdAt 1234)
              (.object_ (JsonValue/from "response.compaction"))
              (.output [])
              (.usage (empty-usage))
              (.image image)
              (.build))]
    (is (= {:context-compression :disabled}
           (:image (#'responses/beta-compacted-response->map r))))))

(deftest maps-beta-compacted-response-safety-identifier-and-service-tier
  (let [r (-> (BetaCompactedResponse/builder)
              (.id "resp_compact")
              (.createdAt 1234)
              (.object_ (JsonValue/from "response.compaction"))
              (.output [])
              (.usage (empty-usage))
              (.safetyIdentifier "user_123")
              (.serviceTier "flex")
              (.build))]
    (is (= "user_123" (:safety-identifier (#'responses/beta-compacted-response->map r))))
    (is (= :flex (:service-tier (#'responses/beta-compacted-response->map r))))))

(deftest maps-beta-token-count-response
  (let [r (-> (InputTokenCountResponse/builder)
              (.inputTokens 42)
              (.object_ (JsonValue/from "response.input_tokens"))
              (.build))]
    (is (= {:input-tokens 42} (#'responses/input-token-count-response->map r)))))

(deftest maps-beta-stream-events
  (let [event (BetaResponseStreamEvent/ofResponseOutputTextDelta
               (-> (BetaResponseTextDeltaEvent/builder)
                   (.contentIndex 0)
                   (.delta "Hel")
                   (.itemId "msg_1")
                   (.logprobs [])
                   (.outputIndex 0)
                   (.sequenceNumber 1)
                   (.build)))]
    (is (= {:type :output-text-delta
            :delta "Hel"
            :item-id "msg_1"
            :output-index 0}
           (#'responses/event->map event)))))

(deftest maps-beta-stream-configuration-update-output-item-events
  (let [item-map {:type :configuration-update
                  :id "cfg_beta_event"
                  :tools {:type :incremental-tool
                          :add [{:definition {:type :function :name "weather"}}]}}
        item (impl/sdk-input-object item-map BetaResponseOutputItem)
        events [(BetaResponseStreamEvent/ofResponseOutputItemAdded
                 (-> (BetaResponseOutputItemAddedEvent/builder)
                     (.item item) (.outputIndex 3) (.sequenceNumber 11) (.build)))
                (BetaResponseStreamEvent/ofResponseOutputItemDone
                 (-> (BetaResponseOutputItemDoneEvent/builder)
                     (.item item) (.outputIndex 3) (.sequenceNumber 12) (.build)))]]
    (doseq [event events]
      (is (= item-map
             (:item (#'responses/event->map event)))))))


(deftest maps-beta-stream-compaction-compacting-event
  (let [event (BetaResponseStreamEvent/ofResponseCompactionCompacting
               (-> (BetaResponseCompactionCompactingEvent/builder)
                   (.itemId "item_1")
                   (.outputIndex 0)
                   (.sequenceNumber 1)
                   (.build)))]
    (is (= {:type :compaction-compacting
            :item-id "item_1"
            :output-index 0
            :sequence-number 1}
           (#'responses/event->map event)))))

(deftest translates-beta-input-token-count-access-programs
  (let [p (#'responses/->input-token-count-params
           {:model "gpt-6.2-cyber" :access-programs {:cyber :daybreak-red}})]
    (is (= "daybreak_red"
           (-> p .accessPrograms .get .cyber .get .asString)))))
