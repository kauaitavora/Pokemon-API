(ns pokemon-api.infrastructure.schemas.trainer-schema
  (:require [pokemon-api.domain.entities.trainer :as trainer]))

(def trainer-input-schema
  [:map
   [:name [:string {:min 1}]]])

(def trainer-response-schema
  (conj trainer-input-schema [:id :uuid]))

(def trainer-path-schema
  [:map [:id :uuid]])

(def capture-input-schema
  [:map [:pokemon-name [:and [:string {:min 1}] [:re "\\S"]]]])

(def capture-path-schema
  [:map [:id :uuid]])

(def capture-response-schema
  [:map [:id :uuid]])

(def registration-input-schema
  [:map {:closed true}
   [:name [:and [:string {:min 1 :max 100}] [:re "\\S"]]]
   [:email [:and [:string {:max 254}] [:re trainer/email-pattern]]]
   [:password [:string {:min 15 :max 128}]]])

(def registration-response-schema
  [:map
   [:id :uuid]
   [:name :string]
   [:email :string]])
