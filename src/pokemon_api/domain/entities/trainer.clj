(ns pokemon-api.domain.entities.trainer
  (:require [clojure.string :as str]))

(defrecord Trainer [id name])

(defn valid-trainer-input? [data]
  (and (map? data)
       (string? (:name data))
       (not (empty? (:name data)))))

(def email-pattern #"^[^\s@]+@[^\s@]+\.[^\s@]+$")

(defn valid-registration-input? [{:keys [name email password] :as data}]
  (and (map? data)
       (string? name) (<= 1 (count name) 100) (not (str/blank? name))
       (string? email) (<= (count email) 254) (boolean (re-matches email-pattern email))
       (string? password) (<= 15 (count password) 128)))
