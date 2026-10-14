(ns pokemon-api.infrastructure.schemas.trainer-schema
  (:require [malli.core :as m]))

(def trainer-input-schema
  [:map [:name [:string {:min 1}]]])

(def trainer-schema
  (conj trainer-input-schema [:id :uuid]))

(defn valid-trainer-input? [data]
  (m/validate trainer-input-schema data))
