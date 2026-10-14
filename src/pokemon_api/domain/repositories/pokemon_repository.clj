(ns pokemon-api.domain.repositories.pokemon-repository)

(defprotocol PokemonRepository
  (list-all-pokemons [this type-filters])
  (find-pokemon-by-id [this id])
  (create-pokemon [this pokemon])
  (delete-pokemon [this id])
  (update-pokemon [this id pokemon])
  (create-trainer [this trainer]))
