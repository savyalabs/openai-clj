(ns openai.moderations
  "Clojure wrapper for the OpenAI Moderations API."
  (:require [openai.impl :as impl])
  (:import (com.openai.client OpenAIClient)
           (com.openai.core JsonValue)
           (com.openai.models.moderations Moderation Moderation$Categories
                                             Moderation$CategoryAppliedInputTypes
                                             Moderation$CategoryScores
                                             ModerationCreateParams
                                             ModerationCreateParams$Builder
                                             ModerationCreateResponse
                                             ModerationImageUrlInput
                                             ModerationImageUrlInput$Builder
                                             ModerationImageUrlInput$ImageUrl
                                             ModerationImageUrlInput$ImageUrl$Builder
                                             ModerationMultiModalInput
                                             ModerationTextInput
                                             ModerationTextInput$Builder)
           (com.openai.services.blocking ModerationService)))

(set! *warn-on-reflection* true)

(defn- ->multimodal-part ^ModerationMultiModalInput [{:keys [type text image-url]}]
  (case type
    :text (let [^ModerationTextInput$Builder b (ModerationTextInput/builder)]
            (.text b ^String text) (.type b (JsonValue/from "text"))
            (ModerationMultiModalInput/ofText (.build b)))
    :image-url
    (let [url (if (map? image-url) (:url image-url) image-url)
          ^ModerationImageUrlInput$ImageUrl$Builder ub (ModerationImageUrlInput$ImageUrl/builder)
          ^ModerationImageUrlInput$Builder b (ModerationImageUrlInput/builder)]
      (.url ub ^String url) (.imageUrl b (.build ub))
      (.type b (JsonValue/from "image_url"))
      (ModerationMultiModalInput/ofImageUrl (.build b)))
    (throw (ex-info "Unsupported moderation input part"
                    {:openai/error :unsupported-input-part :type type}))))

(defn- ->create-params ^ModerationCreateParams [{:keys [input model]}]
  (when (nil? input) (impl/missing-key! :input))
  (let [^ModerationCreateParams$Builder b (ModerationCreateParams/builder)]
    (cond
      (string? input) (.input b ^String input)
      (and (vector? input) (every? string? input)) (.inputOfStrings b input)
      (vector? input) (.inputOfModerationMultiModalArray b (mapv ->multimodal-part input))
      :else (throw (ex-info "Unsupported moderation input"
                            {:openai/error :unsupported-input :input input})))
    (when model (.model b ^String model))
    (.build b)))

(defn- categories->map [^Moderation$Categories c]
  (cond-> {:harassment (impl/opt-get (.harassment c))
           :harassment-threatening (impl/opt-get (.harassmentThreatening c))
           :hate (impl/opt-get (.hate c)) :hate-threatening (impl/opt-get (.hateThreatening c))
           :self-harm (impl/opt-get (.selfHarm c)) :self-harm-instructions (impl/opt-get (.selfHarmInstructions c))
           :self-harm-intent (impl/opt-get (.selfHarmIntent c)) :sexual (impl/opt-get (.sexual c))
           :sexual-minors (impl/opt-get (.sexualMinors c)) :violence (impl/opt-get (.violence c))
           :violence-graphic (impl/opt-get (.violenceGraphic c))}
    (.isPresent (.illicit c)) (assoc :illicit (impl/opt-get (.illicit c)))
    (.isPresent (.illicitViolent c)) (assoc :illicit-violent (impl/opt-get (.illicitViolent c)))))

(defn- scores->map [^Moderation$CategoryScores s]
  {:harassment (impl/opt-get (.harassment s)) :harassment-threatening (impl/opt-get (.harassmentThreatening s))
   :hate (impl/opt-get (.hate s)) :hate-threatening (impl/opt-get (.hateThreatening s))
   :illicit (impl/opt-get (.illicit s)) :illicit-violent (impl/opt-get (.illicitViolent s))
   :self-harm (impl/opt-get (.selfHarm s)) :self-harm-instructions (impl/opt-get (.selfHarmInstructions s))
   :self-harm-intent (impl/opt-get (.selfHarmIntent s)) :sexual (impl/opt-get (.sexual s))
   :sexual-minors (impl/opt-get (.sexualMinors s)) :violence (impl/opt-get (.violence s))
   :violence-graphic (impl/opt-get (.violenceGraphic s))})

(defn- applied-types->map [^Moderation$CategoryAppliedInputTypes a]
  (let [convert #(mapv impl/->keyword %)]
    {:harassment (convert (impl/opt-get (.harassment a)))
     :harassment-threatening (convert (impl/opt-get (.harassmentThreatening a)))
     :hate (convert (impl/opt-get (.hate a))) :hate-threatening (convert (impl/opt-get (.hateThreatening a)))
     :illicit (convert (impl/opt-get (.illicit a))) :illicit-violent (convert (impl/opt-get (.illicitViolent a)))
     :self-harm (convert (impl/opt-get (.selfHarm a)))
     :self-harm-instructions (convert (impl/opt-get (.selfHarmInstructions a)))
     :self-harm-intent (convert (impl/opt-get (.selfHarmIntent a)))
     :sexual (convert (impl/opt-get (.sexual a))) :sexual-minors (convert (impl/opt-get (.sexualMinors a)))
     :violence (convert (impl/opt-get (.violence a))) :violence-graphic (convert (impl/opt-get (.violenceGraphic a)))}))

(defn- moderation->map [^Moderation m]
  {:flagged (impl/opt-get (.flagged m)) :categories (categories->map (impl/opt-get (.categories m)))
   :category-scores (scores->map (impl/opt-get (.categoryScores m)))
   :category-applied-input-types (applied-types->map (impl/opt-get (.categoryAppliedInputTypes m)))})

(defn- response->map [^ModerationCreateResponse response]
  {:id (impl/opt-get (.id response)) :model (impl/opt-get (.model response))
   :results (mapv moderation->map (impl/opt-get (.results response)))})

(defn create [^OpenAIClient client req]
  (impl/with-api-errors
    (let [^ModerationService svc (.moderations client)]
      (response->map (.create svc (->create-params req))))))
