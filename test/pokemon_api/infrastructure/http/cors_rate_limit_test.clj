(ns pokemon-api.infrastructure.http.cors-rate-limit-test
  (:require [clojure.test :refer [deftest is]]
            [pokemon-api.infrastructure.http.app :as http]))

(deftest cors-and-login-limit
  (let [calls (atom 0)
        app (http/make-app
             [["/api/v1/auth/login"
               {:post (fn [_] (swap! calls inc) {:status 401 :body {:error "Invalid credentials"}})}]])
        request {:request-method :post :uri "/api/v1/auth/login" :remote-addr "127.0.0.1"
                 :headers {"origin" "http://localhost:5173"}}
        preflight (app (assoc request :request-method :options
                             :headers {"origin" "http://localhost:5173"
                                       "access-control-request-method" "POST"
                                       "access-control-request-headers" "authorization,content-type"}))]
    (is (= 200 (:status preflight)))
    (is (= "Authorization, Content-Type" (get-in preflight [:headers "Access-Control-Allow-Headers"])))
    (is (zero? @calls))
    (dotimes [_ 10] (is (= 401 (:status (app request)))))
    (let [response (app (assoc-in request [:headers "x-forwarded-for"] "different-ip"))]
      (is (= 429 (:status response)))
      (is (= "http://localhost:5173" (get-in response [:headers "Access-Control-Allow-Origin"])))
      (is (= "nosniff" (get-in response [:headers "X-Content-Type-Options"])))
      (is (<= 1 (Long/parseLong (get-in response [:headers "Retry-After"])) 60))
      (is (= 10 @calls)))
    (is (= 401 (:status (app (assoc request :remote-addr "127.0.0.2")))))))
