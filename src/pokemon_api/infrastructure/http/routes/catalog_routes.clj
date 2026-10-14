(ns pokemon-api.infrastructure.http.routes.catalog-routes
  (:require
   [pokemon-api.domain.entities.pokemon :as pokemon]
   [pokemon-api.infrastructure.schemas.trainer-schema :as trainer]))

(defn routes [handlers]
  [["/api/v1/pokemons"
    {:get
     {:summary "List Pokemon"
      :parameters
      {:query [:map
               [:type {:optional true} pokemon/pokemon-type-schema]]}
      :responses
      {200 {:description "Matching Pokémon"
            :body [:vector pokemon/pokemon-schema]}}
      :handler (:list-pokemons handlers)}

     :post
     {:summary "Create a Pokemon"
      :parameters
      {:body pokemon/pokemon-input-schema}
      :responses
      {201 {:description "Created Pokémon"
            :body pokemon/pokemon-schema}}
      :handler (:create-pokemon handlers)}}]

   ["/api/v1/pokemons/:id"
    {:parameters
     {:path [:map [:id :uuid]]}

     :get
     {:summary "Find a Pokemon by ID"
      :responses
      {200 {:description "Requested Pokémon"
            :body pokemon/pokemon-schema}}
      :handler (:find-pokemon handlers)}

     :put
     {:summary "Replace a Pokemon's details"
      :parameters
      {:body pokemon/pokemon-input-schema}
      :responses
      {200 {:description "Updated Pokemon"
            :body pokemon/pokemon-schema}}
      :handler (:update-pokemon handlers)}

     :delete
     {:summary "Delete a Pokemon"
      :responses
      {204 {:description "Pokemon deleted"}}
      :handler (:delete-pokemon handlers)}}]
   
   ["/api/v1/trainers"
    {:post
     {:summary "Create a trainer"
      :parameters {:body trainer/trainer-input-schema}
      :responses
      {201 {:description "Created trainer"
            :body trainer/trainer-schema}}
      :handler (:create-trainer handlers)}}] 
])
