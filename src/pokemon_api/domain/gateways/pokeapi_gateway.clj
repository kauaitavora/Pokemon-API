(ns pokemon-api.domain.gateways.pokeapi-gateway)

(defprotocol PokeApiGateway
  (find-pokemon-by-name [this pokemon-name]))
