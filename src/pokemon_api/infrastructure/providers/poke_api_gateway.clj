(ns pokemon-api.infrastructure.providers.poke-api-gateway
  (:require
   [org.httpkit.client :as hhtp]
   [jsonista.core :as json]))


(defrecord PokeApiGateway []
  (fetch-pokemon [this pokemon-name] ))
