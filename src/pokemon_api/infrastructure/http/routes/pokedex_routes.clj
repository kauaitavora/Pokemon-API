(ns pokemon-api.infrastructure.http.routes.pokedex-routes
  (:require [pokemon-api.infrastructure.http.schemas.pokemon-schema :as pokemon]))

(defn routes [search-pokemon]
  [["/api/v1/pokedex/search"

    {:get
     {:parameters {:query [:map [:name [:string {:min 1}]]]}
      :responses {200 {:description "Pokémon encontrado na PokéAPI"
                       :body pokemon/create-pokemon-schema}
                  400 {:description "Nome do Pokémon inválido"
                       :body [:map [:error :string]]}
                  404 {:description "Pokémon não encontrado"
                       :body [:map [:error :string]]}
                  502 {:description "Falha ao consultar a PokéAPI"
                       :body [:map [:error :string]]}}
      :handler
      (fn [request]
        {:status 200
         :body (search-pokemon (get-in request [:parameters :query :name]))})}}]])
