(ns pokemon-api.domain.entities.trainer
  (:require [clojure.string :as str]))

(defrecord Trainer [id name])

(defn valid-credentials? [data]
  (and (map? data)
       (string? (:username data))
       (not (str/blank? (:username data)))
       (string? (:password data))
       (not (empty? (:password data)))))
