(ns pokemon-api.infrastructure.http.workflow-test
  (:require [clojure.test :refer [deftest is]]
            [jsonista.core :as json]
            [pokemon-api.domain.gateways.pokeapi-gateway :as gateway]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]
            [pokemon-api.infrastructure.database.in-memory-pokemon-repository :as memory]
            [pokemon-api.infrastructure.database.postgres.honeysql-pokemon-repository :as postgres]
            [pokemon-api.infrastructure.database.postgres.postgresql-connection :as connection]
            [pokemon-api.infrastructure.gateways.poke-api-gateway :as pokeapi]
            [pokemon-api.main.system :as system]))

(defn request [app method uri body token]
  (let [response (app {:request-method method :uri uri :remote-addr "127.0.0.1"
                       :headers (cond-> {"accept" "application/json" "content-type" "application/json"}
                                  token (assoc "authorization" (str "Bearer " token)))
                       :body (when body (java.io.ByteArrayInputStream.
                                         (.getBytes (json/write-value-as-string body) "UTF-8")))})]
    (update response :body #(when % (json/read-value (slurp %) json/keyword-keys-object-mapper)))))

(deftest register-login-catch-and-list
  (let [repository (memory/make-repository)
        fake-gateway (reify gateway/PokeApiGateway
                       (find-pokemon-by-name [_ name]
                         (if (= "pikachu" name)
                           {:name "pikachu" :types ["electric"]}
                           (throw (ex-info "Pokemon does not exist" {:type :pokemon/does-not-exist})))))
        app (with-redefs [connection/make-datasource (constantly nil)
                          postgres/->HoneySQLPokemonRepository (constantly repository)
                          pokeapi/->PokeApiGateway (constantly fake-gateway)]
              (system/make-app "test-secret-with-at-least-32-bytes-long"))
        credentials {:username "ash" :password "pikachu"}
        register (request app :post "/api/v1/auth/register" credentials nil)
        trainer-id (get-in register [:body :id])
        login (request app :post "/api/v1/auth/login" credentials nil)
        token (get-in login [:body :access_token])]
    (is (= 201 (:status register)))
    (is (= #{:id :username} (set (keys (:body register)))))
    (is (= 200 (:status login)))
    (is (= #{:id :username :access_token} (set (keys (:body login)))))
    (is (= trainer-id (get-in login [:body :id])))
    (is (= 409 (:status (request app :post "/api/v1/auth/register" credentials nil))))
    (is (= 401 (:status (request app :post "/api/v1/auth/login" (assoc credentials :password "wrong") nil))))
    (is (= [] (:body (request app :get "/api/v1/pokemons" nil nil))))
    (is (= 401 (:status (request app :post "/api/v1/me/team/catch" {:pokemon-name "pikachu"} nil))))
    (is (= 400 (:status (request app :post "/api/v1/me/team/catch" {} token))))
    (is (= 404 (:status (request app :post "/api/v1/me/team/catch" {:pokemon-name "missing"} token))))
    (is (empty? @(:captures repository)))
    (let [caught (request app :post "/api/v1/me/team/catch" {:pokemon-name "pikachu"} token)
          capture-id (get-in caught [:body :id])
          stored (repo/find-capture-by-id repository (parse-uuid capture-id))
          listed (request app :get "/api/v1/pokemons" nil nil)
          team-url (str "/api/v1/trainers/" trainer-id "/team")]
      (is (= 201 (:status caught)))
      (is (= (parse-uuid trainer-id) (:trainer-id stored)))
      (is (false? (:team stored)))
      (is (= 200 (:status listed)))
      (is (= [{:id (str (:pokemon-id stored)) :name "pikachu" :types ["electric"]}]
             (:body listed)))
      (is (= [] (:body (request app :get team-url nil nil))))
      (is (= 200 (:status (request app :put (str "/api/v1/captures/" capture-id "/team") nil nil))))
      (is (= (:body listed) (:body (request app :get team-url nil nil)))))))
