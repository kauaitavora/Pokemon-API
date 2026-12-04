(ns pokemon-api.infrastructure.http.openapi-test
  (:require [clojure.test :refer [deftest is]]
            [clojure.string :as str]
            [jsonista.core :as json]
            [pokemon-api.infrastructure.database.postgres.postgresql-connection :as connection]
            [pokemon-api.main.system :as system]))

(deftest every-operation-documents-its-responses
  (let [app (with-redefs [connection/make-datasource (constantly nil)]
              (system/make-app "test-secret-with-at-least-32-bytes-long"))
        response (app {:request-method :get :uri "/api/openapi.json"
                       :headers {"accept" "application/json"}})
        document (json/read-value (slurp (:body response)))
        operations (for [[path item] (get document "paths")
                         [method operation] item
                         :when (contains? #{"get" "post" "put" "patch" "delete" "options" "head"} method)]
                     [path method operation])]
    (is (= 200 (:status response)))
    (is (= 12 (count operations)))
    (doseq [[path method operation] operations]
      (is (seq (get operation "responses")) (str method " " path))
      (doseq [[status result] (get operation "responses")]
        (is (and (string? (get result "description"))
                 (not (str/blank? (get result "description"))))
            (str method " " path " " status))))))
