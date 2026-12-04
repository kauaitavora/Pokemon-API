(ns pokemon-api.infrastructure.http.team-routes-test
  (:require [jsonista.core :as json]
            [clojure.test :refer [deftest is]]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]
            [pokemon-api.infrastructure.database.postgres.honeysql-pokemon-repository :as postgres]
            [pokemon-api.infrastructure.database.postgres.postgresql-connection :as connection]
            [pokemon-api.domain.gateways.pokeapi-gateway :as gateway]
            [pokemon-api.infrastructure.gateways.poke-api-gateway :as provider]
            [buddy.sign.jwt :as jwt]
            [pokemon-api.main.system :as system]))

(deftest team-routes-through-system
  (let [trainer-id (random-uuid)
        pokemon-id (random-uuid)
        capture-id (random-uuid)
        full-trainer-id (random-uuid)
        full-team-id (random-uuid)
        missing-id (random-uuid)
        calls (atom [])
        repository (reify repo/PokemonRepository
                     (find-or-create-pokemon [_ data]
                       (is (= {:name "pikachu" :types ["electric"]} data))
                       (assoc data :id pokemon-id))
                     (create-capture [_ trainer pokemon]
                       (swap! calls conj [:capture trainer pokemon])
                       {:id capture-id})
                     (find-capture-by-id [_ capture]
                       (when-not (= capture missing-id)
                         {:id capture :team false
                          :trainer-id (if (= capture full-team-id) full-trainer-id trainer-id)}))
                     (add-pokemon-to-team [_ capture]
                       (swap! calls conj [:add capture])
                       {:id capture})
                     (list-trainer-team [_ trainer]
                       (swap! calls conj [:list trainer])
                       (vec (repeat (if (= trainer full-trainer-id) 6 1)
                                    {:id pokemon-id :name "Pikachu" :types ["electric"]}))))
        app (with-redefs [connection/make-datasource (constantly nil)
                          postgres/->HoneySQLPokemonRepository (constantly repository)
                          provider/->PokeApiGateway
                          (constantly (reify gateway/PokeApiGateway
                                        (find-pokemon-by-name [_ name]
                                          (is (= "pikachu" name))
                                          {:name name :types ["electric"]})))]
              (system/make-app "test-secret-with-at-least-32-bytes-long"))
        request (fn [method uri]
                  (update (app {:request-method method :uri uri}) :body
                          #(json/read-value (slurp %) json/keyword-keys-object-mapper)))]
    (is (= 201 (:status (app {:request-method :post
                             :uri "/api/v1/me/team/catch"
                             :headers {"content-type" "application/json"
                                       "authorization" (str "Bearer " (jwt/sign {:sub (str trainer-id) :exp (+ (.getEpochSecond (java.time.Instant/now)) 900)} "test-secret-with-at-least-32-bytes-long" {:alg :hs256}))}
                             :body (java.io.ByteArrayInputStream.
                                    (.getBytes "{\"pokemon-name\":\"pikachu\"}" "UTF-8"))}))))
    (is (= 201 (:status (app {:request-method :post
                             :uri (str "/api/v1/trainers/" full-trainer-id "/captures")
                             :headers {"content-type" "application/json"}
                             :body (java.io.ByteArrayInputStream.
                                    (.getBytes "{\"pokemon-name\":\"pikachu\"}" "UTF-8"))}))))
    (is (= {:status 200 :body {:id (str capture-id)}}
           (select-keys (request :put (str "/api/v1/captures/" capture-id "/team")) [:status :body])))
    (let [response (request :get (str "/api/v1/trainers/" trainer-id "/team"))]
      (is (= 200 (:status response)))
      (is (= [{:id (str pokemon-id) :name "Pikachu" :types ["electric"]}] (:body response))))
    (is (= [[:capture trainer-id pokemon-id] [:capture full-trainer-id pokemon-id]
            [:list trainer-id] [:add capture-id] [:list trainer-id]] @calls))
    (is (= 404 (:status (request :put (str "/api/v1/captures/" missing-id "/team")))))
    (let [response (request :put (str "/api/v1/captures/" full-team-id "/team"))]
      (is (= 409 (:status response)))
      (is (= {:error "A trainer's team can contain only 6 captures"} (:body response))))
    (is (= 400 (:status (request :put "/api/v1/captures/invalid/team"))))
    (is (= 400 (:status (request :get "/api/v1/trainers/invalid/team"))))))
