(ns pokemon-api.infrastructure.providers.hash-provider
  (:require [buddy.hashers :as hashers]
            [pokemon-api.domain.providers.hash-provider :as hash-provider]))

(defrecord Argon2HashProvider []
  hash-provider/HashProvider

  (generateHash [_ password]
    (hashers/derive password {:alg :argon2id}))

  (compareHash [_ password password-hash]
    (boolean
     (and password-hash
          (:valid (hashers/verify password password-hash))))))
