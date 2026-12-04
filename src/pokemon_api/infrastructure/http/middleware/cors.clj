(ns pokemon-api.infrastructure.http.middleware.cors
  (:require [ring.middleware.cors :as cors]))

(defn wrap-cors [handler]
  (cors/wrap-cors handler
    :access-control-allow-origin [#".*"]
    :access-control-allow-methods [:get :post :put :patch :delete :options]
    :access-control-allow-headers ["Authorization" "Content-Type"]))
