(ns pokemon-api.infrastructure.http.pokedex-routes-test
  (:require [clojure.test :refer [deftest is]]
            [jsonista.core :as json]
            [pokemon-api.application.use-cases.search-pokemon :as searching]
            [pokemon-api.domain.gateways.pokeapi-gateway :as pokeapi]
            [pokemon-api.infrastructure.http.app :as http]
            [pokemon-api.infrastructure.http.routes.pokedex-routes :as pokedex]))

(deftest search-pokemon-through-http
  (let [calls (atom [])
        gateway (reify pokeapi/PokeApiGateway
                  (find-pokemon-by-name [_ name]
                    (swap! calls conj name)
                    (case name
                      "missing" (throw (ex-info "Pokemon does not exist" {:type :pokemon/does-not-exist}))
                      "unavailable" (throw (ex-info "Could not reach PokeAPI" {:type :pokeapi/unavailable}))
                      "invalid" (throw (ex-info "Invalid PokeAPI response" {:type :pokeapi/invalid-response}))
                      {:name "pikachu" :types ["electric"]})))
        app (http/make-app (pokedex/routes (partial searching/search-pokemon gateway)))
        request (fn [query]
                  (app {:request-method :get
                        :uri "/api/v1/pokedex/search"
                        :query-string query
                        :headers {"accept" "application/json"}}))]
    (doseq [query [nil "name=" "name=%20%20"]]
      (is (= 400 (:status (request query)))))
    (is (empty? @calls))
    (let [response (request "name=pikachu")]
      (is (= 200 (:status response)))
      (is (= {:name "pikachu" :types ["electric"]}
             (json/read-value (slurp (:body response)) json/keyword-keys-object-mapper))))
    (is (= ["pikachu"] @calls))
    (doseq [[name status] [["missing" 404] ["unavailable" 502] ["invalid" 502]]]
      (is (= status (:status (request (str "name=" name))))))))
