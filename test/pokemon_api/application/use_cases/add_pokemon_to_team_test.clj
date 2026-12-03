(ns pokemon-api.application.use-cases.add-pokemon-to-team-test
  (:require [clojure.test :refer [deftest is]]
            [pokemon-api.application.use-cases.add-pokemon-to-team :as use-case]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(deftest validates-team-membership
  (doseq [[size member? expected] [[5 false :added] [6 false :team/full]
                                  [7 false :team/full] [6 true :already-member]]]
    (let [id (random-uuid)
          trainer-id (random-uuid)
          writes (atom 0)
          repository (reify repo/PokemonRepository
                       (find-capture-by-id [_ _] {:id id :trainer-id trainer-id :team member?})
                       (list-trainer-team [_ trainer]
                         (is (= trainer-id trainer))
                         (vec (repeat size {:id (random-uuid)})))
                       (add-pokemon-to-team [_ capture-id]
                         (swap! writes inc)
                         {:id capture-id}))
          result (try (use-case/add-pokemon-to-team repository id)
                      (catch clojure.lang.ExceptionInfo error (:type (ex-data error))))]
      (is (= (if (= expected :team/full) :team/full {:id id}) result))
      (is (= (if (= expected :added) 1 0) @writes)))))

(deftest missing-capture
  (let [repository (reify repo/PokemonRepository
                     (find-capture-by-id [_ _] nil))]
    (is (= :capture/does-not-exist
           (try (use-case/add-pokemon-to-team repository (random-uuid))
                (catch clojure.lang.ExceptionInfo error (:type (ex-data error))))))))
