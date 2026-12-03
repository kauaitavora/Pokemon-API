(ns pokemon-api.infrastructure.http.auth-routes-test
  (:require [clojure.test :refer [deftest is]]
            [buddy.hashers :as hashers]
            [jsonista.core :as json]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]
            [pokemon-api.application.use-cases.register-trainer :as registration]
            [pokemon-api.infrastructure.security.password :as password]
            [pokemon-api.infrastructure.http.app :as http]
            [pokemon-api.infrastructure.http.routes.auth-routes :as auth]))

(def valid-data {:name " Ash " :email "ASH@example.com" :password "a-long-test-password"})

(defn test-registration []
  (let [saved (atom {})
        repository (reify repo/PokemonRepository
                     (register-trainer [_ trainer]
                       (when (contains? @saved (:email trainer))
                         (throw (ex-info "Duplicate" {:type :trainer/email-already-exists})))
                       (let [trainer (assoc trainer :id (random-uuid))]
                         (swap! saved assoc (:email trainer) trainer)
                         trainer)))
        app (http/make-app
             (auth/routes (partial registration/register-trainer repository password/hash-password)))]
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
        stored (get @saved "ash@example.com")]
    (is (= 201 (:status response)))
    (is (= "Ash" (:name stored)))
    (is (= #{:id :name :email} (set (keys (:body response)))))
    (is (not (contains? stored :password)))
    (is (clojure.string/starts-with? (:password-hash stored) "argon2id$"))
    (is (hashers/check (:password valid-data) (:password-hash stored)))
    (is (not (hashers/check "wrong-password" (:password-hash stored))))
    (is (= 409 (:status (request (assoc valid-data :email "ash@example.com")))))))

(deftest rejects-invalid-input-without-exposing-passwords
  (doseq [data [(dissoc valid-data :password)
                (assoc valid-data :password "short-secret")
                (assoc valid-data :password (apply str (repeat 129 "x")))
                (assoc valid-data :email "bad email@example.com")
                (assoc valid-data :name "   ")]]
    (let [{:keys [request saved]} (test-registration)
          response (request data)]
      (is (= 400 (:status response)))
      (is (= {:error "Invalid registration data"} (:body response)))
      (is (empty? @saved)))))

(deftest password-hashes-have-random-salts
  (is (not= (password/hash-password (:password valid-data))
            (password/hash-password (:password valid-data)))))

(deftest invalid-use-case-input-does-not-get-hashed
  (is (= :trainer/invalid-data
         (try (registration/register-trainer nil
                (fn [_] (throw (AssertionError. "Unexpected hashing")))
                (assoc valid-data :password "short"))
              (catch clojure.lang.ExceptionInfo e (:type (ex-data e)))))))
