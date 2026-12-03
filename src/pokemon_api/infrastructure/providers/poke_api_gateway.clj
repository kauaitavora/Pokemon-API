(ns pokemon-api.infrastructure.providers.poke-api-gateway
  (:require
   [clojure.string :as str]
   [org.httpkit.client :as http]
   [jsonista.core :as json]
   [pokemon-api.domain.entities.pokemon :as pokemon]
   [pokemon-api.domain.gateways.pokeapi-gateway :as gateway]))

(defrecord PokeApiGateway []
  gateway/PokeApiGateway

  (find-pokemon-by-name [_ pokemon-name]
    (let [name (str/lower-case (str/trim pokemon-name))
          {:keys [status body error]}
          @(http/get (str "https://pokeapi.co/api/v2/pokemon/"
                          (java.net.URLEncoder/encode name "UTF-8"))
                     {:timeout 5000})]
      (when error
        (throw (ex-info "Could not reach PokeAPI" {:type :pokeapi/unavailable} error)))

      (when (= 404 status)
        (throw (ex-info "Pokemon does not exist" {:type :pokemon/does-not-exist})))

      (when-not (= 200 status)
        (throw (ex-info "PokeAPI request failed" {:type :pokeapi/unavailable})))

      (try
        (let [data (json/read-value body json/keyword-keys-object-mapper)
              result {:name (:name data)
                      :types (mapv #(get-in % [:type :name]) (:types data))}]
          (when-not (pokemon/valid-pokemon-input? result)
            (throw (ex-info "Invalid Pokemon data" {})))
          result)

        (catch Exception error
          (throw (ex-info "Invalid PokeAPI response" {:type :pokeapi/invalid-response} error)))))))
