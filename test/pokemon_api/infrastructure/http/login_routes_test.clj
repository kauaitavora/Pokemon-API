(ns pokemon-api.infrastructure.http.login-routes-test
  (:require [clojure.test :refer [deftest is]]
            [jsonista.core :as json]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]
            [pokemon-api.infrastructure.database.postgres.honeysql-pokemon-repository :as postgres]
            [pokemon-api.infrastructure.database.postgres.postgresql-connection :as connection]
            [pokemon-api.domain.providers.hash-provider :as hashing]
            [pokemon-api.infrastructure.providers.hash-provider :as provider]
            [pokemon-api.infrastructure.http.middleware.authentication :as authentication]
            [pokemon-api.main.system :as system]))

(def stored-hash (delay (hashing/generateHash (provider/->Argon2HashProvider) "pikachu")))
(def trainer-id (random-uuid))

(defn request-login [data]
  (let [repository (reify repo/PokemonRepository
                     (find-trainer-by-username [_ username]
                       (case username
                         "ash" {:id trainer-id :username "ash" :password-hash @stored-hash}
                         "legacy" {:id trainer-id :username "legacy" :password-hash nil}
                         nil)))
        app (with-redefs [connection/make-datasource (constantly nil)
                          postgres/->HoneySQLPokemonRepository (constantly repository)]
              (system/make-app "test-secret-with-at-least-32-bytes-long"))
        response (app {:request-method :post :uri "/api/v1/auth/login"
                       :headers {"content-type" "application/json" "accept" "application/json"}
                       :body (java.io.ByteArrayInputStream.
                              (.getBytes (json/write-value-as-string data) "UTF-8"))})]
    (update response :body #(json/read-value (slurp %) json/keyword-keys-object-mapper))))

(deftest login-through-system
  (let [response (request-login {:username " ash " :password "pikachu"})]
    (is (= 200 (:status response)))
    (is (= {:id (str trainer-id) :username "ash"}
           (select-keys (:body response) [:id :username])))
    (is (= {:trainer-id trainer-id}
           (authentication/verify-token "test-secret-with-at-least-32-bytes-long"
                             (get-in response [:body :access_token]))))
    (is (= #{:id :username :access_token}
           (set (keys (:body response)))))
    (is (nil? (get-in response [:headers "Set-Cookie"])))))

(deftest invalid-credentials-have-the-same-response
  (doseq [credentials [{:username "ash" :password "wrong"}
                       {:username "unknown" :password "pikachu"}
                       {:username "legacy" :password "pikachu"}
                       {:username "Ash" :password "pikachu"}
                       {:username "ash" :password " pikachu "}]]
    (let [response (request-login credentials)]
      (is (= 401 (:status response)))
      (is (= {:error "Invalid username or password"} (:body response))))))

(deftest login-validates-payloads
  (doseq [data [{} {:username "ash"} {:password "pikachu"}
                {:username " " :password "pikachu"}
                {:username "ash" :password ""}
                {:username "ash" :password 123}]]
    (let [response (request-login data)]
      (is (= 400 (:status response)))
      (is (= {:error "Invalid request data"} (:body response))))))

