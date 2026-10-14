(ns pokemon-api.infrastructure.http.handlers.catalog-handlers
  (:require [jsonista.core :as json]))


(defn find-pokemon-by-id-helper [request]
  (let [id-text (get-in request [:path-params :id])
        id (parse-uuid id-text)]
    (when-not id
      (throw
        (ex-info "Invalid Pokémon ID"
                 {:type :pokemon/invalid-id})))
    id))

(defn make-handlers 
  [list-pokemons create-pokemon 
   find-pokemon update-pokemon 
   delete-pokemon create-trainer]

  {:list-pokemons
   (fn [request]
     (let [type-filter (get-in request [:query-params "type"])
           pokemons (list-pokemons type-filter)]
       {:status 200
        :headers {"Content-Type" "application/json"}
        :body (json/write-value-as-string pokemons)}))

   :create-pokemon
   (fn [request]
     (let [payload (json/read-value
                    (:body request)
                    json/keyword-keys-object-mapper)
           created-pokemon (create-pokemon payload)]
       {:status 201
        :headers {"Content-Type" "application/json"}
        :body (json/write-value-as-string created-pokemon)}))

   :find-pokemon
   (fn [request]
     (let [id (find-pokemon-by-id-helper request)
           pokemon (find-pokemon id)]
       {:status 200 
        :headers {"Content-Type" "application/json"}
        :body (json/write-value-as-string pokemon)}))

   :update-pokemon
   (fn [request]
     (let [id (find-pokemon-by-id-helper request)
           payload (json/read-value
                    (:body request)
                     json/keyword-keys-object-mapper)
           pokemon (update-pokemon id payload)]
        {:status 200
         :headers {"Content-Type" "application/json"}
         :body (json/write-value-as-string pokemon)}))
     
   :delete-pokemon
   (fn [request]
     (let [id (find-pokemon-by-id-helper request)]
       (delete-pokemon id)
       {:status 204}))
    
   :create-trainer
   (fn [request]
    (let [payload (json/read-value
                  (:body request)
                  json/keyword-keys-object-mapper)
          trainer (create-trainer payload)]
      
      {:status 201
       :headers {"Content-Type" "application/json"}
       :body (json/write-value-as-string trainer)}))
  }
)
