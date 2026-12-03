(ns pokemon-api.infrastructure.providers.poke-api-gateway-test
  (:require [clojure.test :refer [deftest is]]
            [org.httpkit.client :as http]
            [pokemon-api.domain.gateways.pokeapi-gateway :as gateway]
            [pokemon-api.infrastructure.providers.poke-api-gateway :as provider]))

(deftest maps-pokeapi-response
  (with-redefs [http/get (fn [url options]
                          (is (= "https://pokeapi.co/api/v2/pokemon/pikachu" url))
                          (is (= 5000 (:timeout options)))
                          (delay {:status 200 :body "{\"name\":\"pikachu\",\"types\":[{\"type\":{\"name\":\"electric\"}}]}"}))]
    (is (= {:name "pikachu" :types ["electric"]}
           (gateway/find-pokemon-by-name (provider/->PokeApiGateway) " Pikachu ")))))

(deftest handles-upstream-failures
  (doseq [[response expected] [[{:status 404} :pokemon/does-not-exist]
                               [{:status 503} :pokeapi/unavailable]
                               [{:error (Exception. "timeout")} :pokeapi/unavailable]
                               [{:status 200 :body "invalid"} :pokeapi/invalid-response]
                               [{:status 200 :body "{}"} :pokeapi/invalid-response]]]
    (with-redefs [http/get (fn [& _] (delay response))]
      (is (= expected
             (try (gateway/find-pokemon-by-name (provider/->PokeApiGateway) "pikachu")
                  (catch clojure.lang.ExceptionInfo e (:type (ex-data e)))))))))
