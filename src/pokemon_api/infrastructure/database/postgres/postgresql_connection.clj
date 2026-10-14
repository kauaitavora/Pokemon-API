(ns pokemon-api.infrastructure.database.postgres.postgresql-connection
  (:require [next.jdbc :as jdbc]))

(defn make-datasource []
  (jdbc/get-datasource
    {:dbtype "postgresql"
     :host "localhost"
     :port 5432
     :dbname "pokemon_api"
     :user (System/getenv "DB_USER")
     :password (System/getenv "DB_PASSWORD")}))
