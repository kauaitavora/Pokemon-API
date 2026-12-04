(ns pokemon-api.infrastructure.http.error-middleware-test
  (:require [clojure.test :refer [deftest is]]
            [jsonista.core :as json]
            [pokemon-api.infrastructure.http.app :as http]))

(defn request [app body]
  (let [response (app {:request-method :post :uri "/test"
                       :headers {"content-type" "application/json" "accept" "application/json"}
                       :body (java.io.ByteArrayInputStream. (.getBytes body "UTF-8"))})]
    (update response :body #(json/read-value (slurp %) json/keyword-keys-object-mapper))))

(defn app-with [handler options]
  (http/make-app [["/test" {:post (assoc options :handler handler)}]]))

(deftest domain-errors-are-handled-globally
  (doseq [[type status] [[:pokemon/invalid-data 400]
                        [:pokemon/invalid-filter 400]
                        [:trainer/invalid-data 400]
                        [:auth/invalid-credentials 401]
                        [:pokemon/does-not-exist 404]
                        [:trainer/does-not-exist 404]
                        [:capture/does-not-exist 404]
                        [:pokemon/already-exists 409]
                        [:trainer/username-already-exists 409]
                        [:team/full 409]
                        [:pokeapi/unavailable 502]
                        [:pokeapi/invalid-response 502]]]
    (let [app (app-with (fn [_] (throw (ex-info "Public message" {:type type :password "secret"}))) {})
          response (request app "{}")]
      (is (= status (:status response)))
      (is (= {:error "Public message"} (:body response))))))

(deftest unexpected-errors-hide-details
  (doseq [error [(Exception. "secret database details")
                (ex-info "secret" {:type :unknown :password "secret"})]]
    (let [response (request (app-with (fn [_] (throw error)) {}) "{}")]
      (is (= 500 (:status response)))
      (is (= {:error "Internal server error"} (:body response))))))

(deftest invalid-json-and-payloads-are-safe
  (let [app (app-with (fn [_] (throw (AssertionError. "Handler must not run")))
                     {:parameters {:body [:map [:password [:string {:min 15}]]]}})]
    (doseq [body ["{\"password\":\"secret\"}" "{\"password\":\"secret\""]]
      (let [response (request app body)]
        (is (= 400 (:status response)))
        (is (= {:error "Invalid request data"} (:body response)))))))

(deftest response-validation-does-not-leak-data
  (let [app (app-with (fn [_] {:status 200 :body {:password "secret"}})
                     {:responses {200 {:body [:map [:id :uuid]]}}})
        response (request app "{}")]
    (is (= 500 (:status response)))
    (is (= {:error "Internal server error"} (:body response)))))
