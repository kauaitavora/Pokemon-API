(ns pokemon-api.main.system
  (:require
   [pokemon-api.main.config :as config]
   [pokemon-api.infrastructure.database.postgres.postgresql-connection :as connection]
   [pokemon-api.infrastructure.database.postgres.honeysql-pokemon-repository :as postgres]
   [pokemon-api.application.use-cases.list-pokemons :as listing]
   [pokemon-api.application.use-cases.create-pokemon :as creation]
   [pokemon-api.application.use-cases.find-pokemon :as finding]
   [pokemon-api.application.use-cases.search-pokemon :as searching]
   [pokemon-api.application.use-cases.update-pokemon :as updating]
   [pokemon-api.application.use-cases.delete-pokemon :as deleting]
   [pokemon-api.application.use-cases.create-capture :as capture-creation]
   [pokemon-api.application.use-cases.add-pokemon-to-team :as team-addition]
   [pokemon-api.application.use-cases.list-trainer-team :as team-listing]
   [pokemon-api.infrastructure.http.routes.catalog-routes :as catalog-routes]
   [pokemon-api.infrastructure.http.routes.pokedex-routes :as pokedex-routes]
   [pokemon-api.infrastructure.gateways.poke-api-gateway :as pokeapi]
   [pokemon-api.application.use-cases.register-trainer :as registration]
   [pokemon-api.application.use-cases.login-trainer :as login]
   [pokemon-api.application.use-cases.release-pokemon :as release]
   [pokemon-api.infrastructure.http.routes.me-routes :as me-routes]
   [pokemon-api.infrastructure.providers.hash-provider :as hashing]
   [pokemon-api.infrastructure.http.routes.auth-routes :as auth-routes]
   [pokemon-api.infrastructure.http.app :as http]))

(defn make-app
  ([] (make-app (:JWT_SECRET (config/load-config))))
  ([secret]
   (let [datasource (connection/make-datasource)

         repository (postgres/->HoneySQLPokemonRepository datasource)

         gateway (pokeapi/->PokeApiGateway)

         hash-provider (hashing/->Argon2HashProvider)

         pokedex-routes (pokedex-routes/routes
                         (partial searching/search-pokemon gateway))

         catalog-routes (catalog-routes/routes
                         (partial listing/list-pokemon repository)
                         (partial creation/create-pokemon repository)
                         (partial finding/find-pokemon repository)
                         (partial updating/update-pokemon repository)
                         (partial deleting/delete-pokemon repository)
                         (partial capture-creation/create-capture repository gateway)
                         (partial team-addition/add-pokemon-to-team repository)
                         (partial team-listing/list-trainer-team repository))

         auth-routes (auth-routes/routes
                      (partial registration/register-trainer repository hash-provider)
                      (partial login/login-trainer
                               repository
                               hash-provider
                               secret))

         me-routes (me-routes/routes
                    secret
                    (partial capture-creation/create-capture repository gateway)
                    (partial release/release-pokemon repository))]

     (http/make-app
      (into [] (concat catalog-routes pokedex-routes auth-routes me-routes))))))
