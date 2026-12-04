(ns pokemon-api.main.config
  (:require [malli.core :as m]))

(def env-schema
  [:map
   [:JWT_SECRET [:string {:min 32}]]
   [:DB_USER [:string {:min 1}]]
   [:DB_PASSWORD [:string {:min 1}]]])

(defn load-config
  ([] (load-config (System/getenv)))
  ([environment]
   
   (let [config {:JWT_SECRET (get environment "JWT_SECRET")
                 :DB_USER (get environment "DB_USER")
                 :DB_PASSWORD (get environment "DB_PASSWORD")}]

     (when-not (m/validate env-schema config)
       (throw (ex-info "Invalid environment configuration."
                       {:type :config/invalid-environment})))

     config)))
