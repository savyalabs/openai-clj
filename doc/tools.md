# Function Tools

```clojure
(def weather-tool
  {:type :function
   :name "get_weather"
   :description "Get current weather for a location"
   :strict true
   :parameters {:type "object"
                :properties {:location {:type "string"}}
                :required ["location"]}})

(def first-response
  (openai/create-response
   client
   {:model "gpt-5.2"
    :input "What is the weather in Denver?"
    :tools [weather-tool]
    :tool-choice :auto}))

(def call
  (->> (:output first-response)
       (filter #(= :function-call (:type %)))
       first))

(openai/create-response
 client
 {:model "gpt-5.2"
  :previous-response-id (:id first-response)
  :input [{:type :function-call-output
           :call-id (:call-id call)
           :output {:temperature_f 72 :conditions "sunny"}}]})
```

`:name` and `:namespace` are optional on a function-call-output. Use them to
label the output, for example when you route tools from more than one source:

```clojure
{:type :function-call-output
 :call-id (:call-id call)
 :name (:name call)
 :namespace "weather"
 :output {:temperature_f 72 :conditions "sunny"}}
```

Function and custom tool outputs may instead be vectors of content parts. Audio
parts use `:type :input-audio` and accept `:file-id` or `:audio-url`, plus an
optional `:format` and `:prompt-cache-breakpoint`:

```clojure
{:type :function-call-output
 :call-id (:call-id call)
 :output [{:type :input-audio
           :file-id "file_..."
           :format {:type "wav" :sample-rate 24000}
           :prompt-cache-breakpoint {:ttl :12h}}]}
```

### Built-In Tools

```clojure
{:tools [{:type :web-search
          :search-context-size :low
          :search-content-types [:text :image]
          :image-settings {:caption true
                           :max-results 5}
          :user-location {:city "Denver"
                          :country "US"
                          :region "CO"
                          :timezone "America/Denver"}
          :allowed-domains ["example.com"]}
         {:type :file-search
          :vector-store-ids ["vs_123"]
          :max-num-results 5
          :filters {:type "eq" :key "kind" :value "docs"}
          :ranking-options {:ranker "auto" :score-threshold 0.5}}
         {:type :file-search
          :vector-store-ids ["vs_123"]
          ;; compound filters compose comparisons with :and/:or and may nest
          :filters {:type :and
                    :filters [{:type :eq :key "kind" :value "docs"}
                              {:type :or
                               :filters [{:type :gte :key "year" :value 2024}
                                         {:type :eq :key "team" :value "core"}]}]}}
         {:type :code-interpreter}
         {:type :code-interpreter :container "cntr_123"}
         {:type :mcp
          :server-label "docs"
          :server-url "https://mcp.example.test"
          :allowed-tools ["search"]
          :require-approval :never
          :headers {"X-Trace" "1"}}]}
```

Tool choice accepts `:auto`, `:required`, `:none`, or
`{:type :function :name "get_weather"}`.
