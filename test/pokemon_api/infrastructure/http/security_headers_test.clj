(ns pokemon-api.infrastructure.http.security-headers-test
  (:require [clojure.test :refer [deftest is]]
            [pokemon-api.infrastructure.http.app :as http]))

(deftest headers-cover-api-errors-and-swagger
  (let [app (http/make-app
             [["/ok" {:get (fn [_] {:status 200 :headers {"X-Test" "preserved"} :body "ok"})}]
              ["/error" {:get (fn [_] (throw (Exception. "internal")))}]])]
    (doseq [[uri status] [["/ok" 200] ["/error" 500] ["/missing" 404]
                          ["/api/docs/index.html" 200] ["/api/docs/swagger-initializer.js" 200]]]
      (let [response (app {:request-method :get :uri uri :scheme :http})]
        (is (= status (:status response)))
        (is (= "nosniff" (get-in response [:headers "X-Content-Type-Options"])))
        (is (= "SAMEORIGIN" (get-in response [:headers "X-Frame-Options"])))
        (is (= "no-referrer" (get-in response [:headers "Referrer-Policy"])))
        (is (nil? (get-in response [:headers "Strict-Transport-Security"])))))
    (let [response (app {:request-method :get :uri "/ok" :scheme :https})]
      (is (= "preserved" (get-in response [:headers "X-Test"])))
      (is (nil? (get-in response [:headers "Strict-Transport-Security"]))))))
