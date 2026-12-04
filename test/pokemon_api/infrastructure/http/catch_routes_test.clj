(ns pokemon-api.infrastructure.http.catch-routes-test
  (:require [clojure.test :refer [deftest is]]
            [jsonista.core :as json]
            [pokemon-api.infrastructure.http.app :as http]
            [pokemon-api.infrastructure.http.routes.me-routes :as me]
            [buddy.sign.jwt :as jwt]))

(deftest catch-uses-authenticated-trainer
  (let [secret "test-secret-with-at-least-32-bytes-long"
        trainer-id (random-uuid)
        capture-id (random-uuid)
        calls (atom [])
        app (http/make-app
             (me/routes secret
                        (fn [trainer name]
                          (swap! calls conj [trainer name])
                          {:id capture-id})
                        (fn [& _])))
        request (fn [token payload]
                  (app {:request-method :post
                        :uri "/api/v1/me/team/catch"
                        :headers {"content-type" "application/json"
                                  "authorization" token}
                        :body (java.io.ByteArrayInputStream.
                                (.getBytes (json/write-value-as-string payload) "UTF-8"))}))]
    (doseq [token [nil "Bearer invalid"
                  (str "Bearer " (jwt/sign {:sub (str trainer-id) :exp (+ (.getEpochSecond (java.time.Instant/now)) 900)} "a-different-secret-with-32-bytes-long" {:alg :hs256}))]]
      (is (= 401 (:status (request token {:pokemon-name "pikachu"})))))
    (is (empty? @calls))
    (let [token (str "Bearer " (jwt/sign {:sub (str trainer-id) :exp (+ (.getEpochSecond (java.time.Instant/now)) 900)} secret {:alg :hs256}))]
      (is (= 400 (:status (request token {}))))
      (is (empty? @calls))
      (let [response (request token {:pokemon-name "pikachu"
                                     :trainer-id (str (random-uuid))})]
        (is (= 201 (:status response)))
        (is (= {:id (str capture-id)}
               (json/read-value (slurp (:body response)) json/keyword-keys-object-mapper))))
    (is (= [[trainer-id "pikachu"]] @calls)))))
