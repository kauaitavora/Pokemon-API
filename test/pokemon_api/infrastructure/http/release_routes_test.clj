(ns pokemon-api.infrastructure.http.release-routes-test
  (:require [clojure.test :refer [deftest is]]
            [jsonista.core :as json]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]
            [pokemon-api.infrastructure.database.postgres.honeysql-pokemon-repository :as postgres]
            [pokemon-api.infrastructure.database.postgres.postgresql-connection :as connection]
            [buddy.sign.jwt :as jwt]
            [pokemon-api.main.system :as system]))

(def secret "test-secret-with-at-least-32-bytes-long")

(deftest release-requires-an-authenticated-owner
  (let [owner (random-uuid)
        other (random-uuid)
        capture-id (random-uuid)
        captures (atom {capture-id owner})
        repository (reify repo/PokemonRepository
                     (delete-capture [_ trainer-id id]
                       (if (= trainer-id (get @captures id))
                         (do (swap! captures dissoc id) {:id id})
                         (throw (ex-info "Capture does not exist" {:type :capture/does-not-exist})))))
        app (with-redefs [connection/make-datasource (constantly nil)
                          postgres/->HoneySQLPokemonRepository (constantly repository)]
              (system/make-app secret))
        request (fn [authorization]
                  (app {:request-method :delete :uri (str "/api/v1/me/team/" capture-id)
                        :headers (cond-> {"accept" "application/json"}
                                   authorization (assoc "authorization" authorization))}))
        claims {:sub (str owner) :exp (+ 900 (.getEpochSecond (java.time.Instant/now)))}
        bad-tokens [(jwt/sign claims "a-different-secret-that-is-long-enough" {:alg :hs256})
                    (jwt/sign (assoc claims :exp 1) secret {:alg :hs256})
                    (jwt/sign (dissoc claims :exp) secret {:alg :hs256})
                    (jwt/sign (assoc claims :sub "bad-id") secret {:alg :hs256})
                    (jwt/sign (assoc claims :exp "invalid") secret {:alg :hs256})
                    (jwt/sign (dissoc claims :sub) secret {:alg :hs256})
                    (jwt/sign claims secret {:alg :hs512})]]
    (doseq [header (concat [nil "Basic invalid" "Bearer invalid"] (map #(str "Bearer " %) bad-tokens))]
      (let [response (request header)]
        (is (= 401 (:status response)))
        (is (= "Bearer" (get-in response [:headers "WWW-Authenticate"])))
        (is (= {capture-id owner} @captures))))
    (is (= 404 (:status (request (str "Bearer " (jwt/sign {:sub (str other) :exp (+ (.getEpochSecond (java.time.Instant/now)) 900)} secret {:alg :hs256}))))))
    (is (= {capture-id owner} @captures))
    (let [response (request (str "Bearer " (jwt/sign {:sub (str owner) :exp (+ (.getEpochSecond (java.time.Instant/now)) 900)} secret {:alg :hs256})))]
      (is (= 204 (:status response)))
      (is (nil? (:body response)))
      (is (empty? @captures)))
    (is (= 404 (:status (request (str "Bearer " (jwt/sign {:sub (str owner) :exp (+ (.getEpochSecond (java.time.Instant/now)) 900)} secret {:alg :hs256}))))))))
