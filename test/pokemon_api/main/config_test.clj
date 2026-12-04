(ns pokemon-api.main.config-test
  (:require [clojure.test :refer [deftest is]]
            [pokemon-api.main.config :as config]
            [pokemon-api.infrastructure.database.postgres.postgresql-connection :as connection]
            [pokemon-api.core :as core]
            [org.httpkit.server :as server]))

(def valid-env
  {"JWT_SECRET" "test-secret-with-at-least-32-bytes-long"
   "DB_USER" "pokemon"
   "DB_PASSWORD" "test-password"})

(deftest validates-environment
  (is (= "pokemon" (:DB_USER (config/load-config valid-env))))
  (doseq [key (keys valid-env)
          value [nil ""]]
    (is (thrown? clojure.lang.ExceptionInfo
                 (config/load-config (assoc valid-env key value)))))
  (is (thrown? clojure.lang.ExceptionInfo
               (config/load-config (assoc valid-env "JWT_SECRET" "short")))))

(deftest invalid-environment-stops-startup-without-leaking-values
  (let [invalid-env (assoc valid-env "JWT_SECRET" "secret-too-short")]
    (with-redefs [config/load-config (partial config/load-config invalid-env)
                  connection/make-datasource (fn [] (throw (AssertionError. "Database must not start")))
                  server/run-server (fn [& _] (throw (AssertionError. "Server must not start")))]
      (let [error (try (core/-main) (catch clojure.lang.ExceptionInfo e e))]
        (is (= {:type :config/invalid-environment} (ex-data error)))
        (is (not (.contains (str error) "secret-too-short")))
        (is (not (.contains (str error) "test-password")))))))
