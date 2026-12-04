(ns pokemon-api.infrastructure.http.auth-routes-test
  (:require [clojure.test :refer [deftest is]]
            [buddy.hashers :as hashers]
            [jsonista.core :as json]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]
            [pokemon-api.application.use-cases.register-trainer :as registration]
            [pokemon-api.domain.providers.hash-provider :as hashing]
            [pokemon-api.infrastructure.providers.hash-provider :as provider]
            [pokemon-api.infrastructure.http.app :as http]
            [pokemon-api.infrastructure.http.routes.auth-routes :as auth]))

(def valid-data {:username " ash " :password "x"})

(defn test-registration []
  (let [saved (atom {})
        repository (reify repo/PokemonRepository
                     (register-trainer [_ trainer]
                       (when (contains? @saved (:username trainer))
                         (throw (ex-info "Duplicate" {:type :trainer/username-already-exists})))
                       (let [trainer (assoc trainer :id (random-uuid))]
                         (swap! saved assoc (:username trainer) trainer)
                         trainer)))
        app (http/make-app
             (auth/routes (partial registration/register-trainer repository (provider/->Argon2HashProvider))
                          (constantly nil)))]
    {:saved saved
     :request (fn [data]
                (let [response (app {:request-method :post :uri "/api/v1/auth/register"
                                     :headers {"content-type" "application/json" "accept" "application/json"}
                                     :body (java.io.ByteArrayInputStream.
                                            (.getBytes (json/write-value-as-string data) "UTF-8"))})]
                  (update response :body #(json/read-value (slurp %) json/keyword-keys-object-mapper))))}))

(deftest registers-with-a-password-hash
  (let [{:keys [saved request]} (test-registration)
        response (request valid-data)
        stored (get @saved "ash")]
    (is (= 201 (:status response)))
    (is (= "ash" (:username stored)))
    (is (= #{:id :username} (set (keys (:body response)))))
    (is (not (contains? stored :password)))
    (is (clojure.string/starts-with? (:password-hash stored) "argon2id$"))
    (is (hashers/check (:password valid-data) (:password-hash stored)))
    (is (not (hashers/check "wrong-password" (:password-hash stored))))
    (is (= 409 (:status (request (assoc valid-data :username "ash")))))))

(deftest rejects-invalid-input-without-exposing-passwords
  (doseq [data [(dissoc valid-data :password)
                (dissoc valid-data :username)
                (assoc valid-data :password "")
                (assoc valid-data :password 123)
                (assoc valid-data :username "   ")
                (assoc valid-data :username 123)]]
    (let [{:keys [request saved]} (test-registration)
          response (request data)]
      (is (= 400 (:status response)))
      (is (= {:error "Invalid request data"} (:body response)))
      (is (empty? @saved)))))

(deftest password-hashes-have-random-salts
  (is (not= (hashing/generateHash (provider/->Argon2HashProvider) (:password valid-data))
            (hashing/generateHash (provider/->Argon2HashProvider) (:password valid-data)))))

(deftest invalid-use-case-input-does-not-get-hashed
  (is (= :trainer/invalid-data
         (try (registration/register-trainer nil
                (reify hashing/HashProvider
                  (generateHash [_ _] (throw (AssertionError. "Unexpected hashing"))))
                (assoc valid-data :password ""))
              (catch clojure.lang.ExceptionInfo e (:type (ex-data e)))))))

(deftest accepts-passwords-without-complexity-or-length-rules
  (doseq [password ["1" (apply str (repeat 129 "a"))]]
    (let [{:keys [request]} (test-registration)]
      (is (= 201 (:status (request {:username "ash" :password password})))))))
