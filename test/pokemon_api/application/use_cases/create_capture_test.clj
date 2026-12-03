(ns pokemon-api.application.use-cases.create-capture-test
  (:require [clojure.test :refer [deftest is]]
            [pokemon-api.application.use-cases.create-capture :as capture]
            [pokemon-api.domain.gateways.pokeapi-gateway :as gateway]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]
            [pokemon-api.infrastructure.database.in-memory-pokemon-repository :as memory]))

(deftest repeated-captures-share-catalog-entry
  (let [state (atom {})
        catalog (memory/->InMemoryPokemonRepository state)
        captures (atom [])
        trainer (random-uuid)
        repository (reify repo/PokemonRepository
                     (find-or-create-pokemon [_ data] (repo/find-or-create-pokemon catalog data))
                     (create-capture [_ trainer-id pokemon-id]
                       (let [capture {:id (random-uuid) :trainer-id trainer-id :pokemon-id pokemon-id}]
                         (swap! captures conj capture)
                         capture)))
        provider (reify gateway/PokeApiGateway
                   (find-pokemon-by-name [_ _] {:name "pikachu" :types ["electric"]}))
        first-capture (capture/create-capture repository provider trainer "pikachu")
        second-capture (capture/create-capture repository provider trainer "pikachu")]
    (is (= 1 (count @state)))
    (is (= 2 (count @captures)))
    (is (not= (:id first-capture) (:id second-capture)))
    (is (= (:pokemon-id first-capture) (:pokemon-id second-capture)))))

(deftest gateway-failure-does-not-write
  (let [repository (reify repo/PokemonRepository
                     (find-or-create-pokemon [_ _] (throw (AssertionError. "Unexpected write"))))
        provider (reify gateway/PokeApiGateway
                   (find-pokemon-by-name [_ _]
                     (throw (ex-info "Missing" {:type :pokemon/does-not-exist}))))]
    (is (= :pokemon/does-not-exist
           (try (capture/create-capture repository provider (random-uuid) "missing")
                (catch clojure.lang.ExceptionInfo e (:type (ex-data e))))))))
