(ns pokemon-api.core
  (:require
   [org.httpkit.server :as server]
   [pokemon-api.main.system :as system])
  (:gen-class))

(defn -main [& args]
  (server/run-server (system/make-app) {:port 3000})
  (println "API running on port 3000"))

