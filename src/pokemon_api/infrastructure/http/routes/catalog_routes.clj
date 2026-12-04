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
      {200 {:description "Operação realizada com sucesso"
                       :body pokemon/pokemon-list-response-schema}}

      :handler
      (fn [request]
        (let [type-filter (get-in request [:parameters :query :type])]
          {:status 200
           :body (list-pokemons type-filter)}))}

     :post
     {:parameters {:body pokemon/create-pokemon-schema}

      :responses
      {201 {:description "Recurso criado com sucesso"
                       :body pokemon/pokemon-response-schema}}

      :handler
      (fn [request]
        (let [data (get-in request [:parameters :body])]
          {:status 201
           :body (create-pokemon data)}))}}]

   ["/api/v1/pokemons/:id"
    {:parameters {:path pokemon/pokemon-path-schema}

     :get
     {:responses {200 {:description "Pokémon encontrado"
                       :body [:maybe pokemon/pokemon-response-schema]}
                  400 {:description "ID inválido"
                       :body [:map [:error :string]]}}
      :handler
      (fn [request]
        (let [id (get-in request [:parameters :path :id])]
          {:status 200
           :body (find-pokemon id)}))}

     :put
     {:parameters {:body pokemon/update-pokemon-schema}
      :responses {200 {:description "Pokémon atualizado"
                       :body pokemon/pokemon-response-schema}
                  400 {:description "Dados de entrada inválidos"
                       :body [:map [:error :string]]}
                  404 {:description "Pokémon não encontrado"
                       :body [:map [:error :string]]}}

      :handler
      (fn [request]
        (let [id (get-in request [:parameters :path :id])
              data (get-in request [:parameters :body])]
          {:status 200
           :body (update-pokemon id data)}))}

     :delete
     {:responses {204 {:description "Pokémon removido"
                       :body :nil}
                  400 {:description "ID inválido"
                       :body [:map [:error :string]]}
                  404 {:description "Pokémon não encontrado"
                       :body [:map [:error :string]]}}
      :handler
      (fn [request]
        (let [id (get-in request [:parameters :path :id])]
          (delete-pokemon id)
          {:status 204}))}}]

   ["/api/v1/trainers/:id/captures"
    {:post
     {:parameters {:path trainer/trainer-path-schema
                   :body trainer/capture-input-schema}
      :responses {201 {:description "Recurso criado com sucesso"
                       :body trainer/capture-response-schema}
                  400 {:description "Dados de entrada inválidos"
                       :body [:map [:error :string]]}
                  404 {:description "Recurso não encontrado"
                       :body [:map [:error :string]]}
                  502 {:description "Falha ao consultar a PokéAPI"
                       :body [:map [:error :string]]}}
      :handler
      (fn [request]
        {:status 201
         :body (create-capture (get-in request [:parameters :path :id])
                               (get-in request [:parameters :body :pokemon-name]))})}}]

   ["/api/v1/captures/:id/team"
    {:put
     {:parameters {:path trainer/capture-path-schema}

      :responses {200 {:description "Operação realizada com sucesso"
                       :body trainer/capture-response-schema}
                  404 {:description "Recurso não encontrado"
                       :body [:map [:error :string]]}
                  409 {:description "Conflito com o estado atual do recurso"
                       :body [:map [:error :string]]}}
      :handler
      (fn [request]
        {:status 200
         :body (add-pokemon-to-team (get-in request [:parameters :path :id]))})}}]

   ["/api/v1/trainers/:id/team"
    {:get
     {:parameters {:path trainer/trainer-path-schema}

      :responses {200 {:description "Operação realizada com sucesso"
                       :body pokemon/pokemon-list-response-schema}}

      :handler
      (fn [request]
        {:status 200
         :body (list-trainer-team (get-in request [:parameters :path :id]))})}}]])
