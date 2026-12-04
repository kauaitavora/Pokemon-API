(ns pokemon-api.infrastructure.http.routes.catalog-routes
  (:require
   [pokemon-api.infrastructure.http.schemas.pokemon-schema :as pokemon]
   [pokemon-api.infrastructure.http.schemas.trainer-schema :as trainer]))

(defn routes
  [list-pokemons create-pokemon find-pokemon
   update-pokemon delete-pokemon create-capture
   add-pokemon-to-team list-trainer-team]

  [["/api/v1/pokemons"
    {:get
     {:parameters
      {:query pokemon/pokemon-query-schema}

      :responses
      {200 {:body pokemon/pokemon-list-response-schema}}

      :handler
      (fn [request]
        (let [type-filter (get-in request [:parameters :query :type])]
          {:status 200
           :body (list-pokemons type-filter)}))}

     :post
     {:parameters {:body pokemon/create-pokemon-schema}

      :responses
      {201 {:body pokemon/pokemon-response-schema}}

      :handler
      (fn [request]
        (let [data (get-in request [:parameters :body])]
          {:status 201
           :body (create-pokemon data)}))}}]

   ["/api/v1/pokemons/:id"
    {:parameters {:path pokemon/pokemon-path-schema}

     :get
     {:handler
      (fn [request]
        (let [id (get-in request [:parameters :path :id])]
          {:status 200
           :body (find-pokemon id)}))}

     :put
     {:parameters {:body pokemon/update-pokemon-schema}

      :handler
      (fn [request]
        (let [id (get-in request [:parameters :path :id])
              data (get-in request [:parameters :body])]
          {:status 200
           :body (update-pokemon id data)}))}

     :delete
     {:handler
      (fn [request]
        (let [id (get-in request [:parameters :path :id])]
          (delete-pokemon id)
          {:status 204}))}}]

   ["/api/v1/trainers/:id/captures"
    {:post
     {:parameters {:path trainer/trainer-path-schema
                   :body trainer/capture-input-schema}
      :responses {201 {:body trainer/capture-response-schema}
                  400 {:body [:map [:error :string]]}
                  404 {:body [:map [:error :string]]}
                  502 {:body [:map [:error :string]]}}
      :handler
      (fn [request]
        {:status 201
         :body (create-capture (get-in request [:parameters :path :id])
                               (get-in request [:parameters :body :pokemon-name]))})}}]

   ["/api/v1/captures/:id/team"
    {:put
     {:parameters {:path trainer/capture-path-schema}

      :responses {200 {:body trainer/capture-response-schema}
                  404 {:body [:map [:error :string]]}
                  409 {:body [:map [:error :string]]}}
      :handler
      (fn [request]
        {:status 200
         :body (add-pokemon-to-team (get-in request [:parameters :path :id]))})}}]

   ["/api/v1/trainers/:id/team"
    {:get
     {:parameters {:path trainer/trainer-path-schema}

      :responses {200 {:body pokemon/pokemon-list-response-schema}}

      :handler
      (fn [request]
        {:status 200
         :body (list-trainer-team (get-in request [:parameters :path :id]))})}}]])
