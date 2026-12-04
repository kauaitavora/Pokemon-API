(ns pokemon-api.infrastructure.http.schemas.trainer-schema)

(def trainer-path-schema
  [:map [:id :uuid]])

(def capture-input-schema
  [:map [:pokemon-name [:and [:string {:min 1}] [:re "\\S"]]]])

(def capture-path-schema
  [:map [:id :uuid]])

(def capture-response-schema
  [:map [:id :uuid]])

(def registration-input-schema
  [:map {:closed true}
   [:username [:and :string [:re "\\S"]]]
   [:password [:string {:min 1}]]])

(def registration-response-schema
  [:map
   [:id :uuid]
   [:username :string]])

(def login-input-schema registration-input-schema)
(def login-response-schema
  (conj registration-response-schema
        [:access_token :string]))
