(ns pokemon-api.infrastructure.security.password
  (:require [buddy.hashers :as hashers]))

(defn hash-password [password]
  (hashers/derive password {:alg :argon2id}))
