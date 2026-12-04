(ns pokemon-api.infrastructure.database.postgres.postgresql-connection
  (:require [next.jdbc :as jdbc]))

(defn make-datasource []
  (jdbc/get-datasource
    {:dbtype "postgresql"
     :host (or (System/getenv "DB_HOST") "localhost")
     :port 5432
     :dbname (or (System/getenv "DB_NAME") "pokemon_api")
     :sslmode (or (System/getenv "DB_SSLMODE") "disable")
     :user (System/getenv "DB_USER")
     :password (System/getenv "DB_PASSWORD")}))
