(ns pokemon-api.domain.providers.hash-provider)

(defprotocol HashProvider
  (generateHash [this password])
  (compareHash [this password password-hash]))
