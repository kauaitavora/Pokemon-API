(ns pokemon-api.application.use-cases.add-pokemon-to-team-test
  (:require [clojure.test :refer [deftest is]]
            [pokemon-api.application.use-cases.add-pokemon-to-team :as use-case]
            [pokemon-api.domain.repositories.pokemon-repository :as repo]
            [pokemon-api.infrastructure.database.in-memory-pokemon-repository :as memory]))

(deftest only-six-captures-can-be-on-the-team
  (let [repository (memory/make-repository)
        trainer (:id (repo/register-trainer repository {:username "ash"}))
        other (:id (repo/register-trainer repository {:username "misty"}))
        pokemon (:id (repo/create-pokemon repository {:name "pikachu" :types ["electric"]}))
        captures (vec (repeatedly 7 #(repo/create-capture repository trainer pokemon)))]
    (doseq [capture (take 6 captures)]
      (is (= capture (use-case/add-pokemon-to-team repository (:id capture)))))
    (is (= 6 (count (repo/list-trainer-team repository trainer))))
    (is (= :team/full
           (try (use-case/add-pokemon-to-team repository (:id (last captures)))
                (catch clojure.lang.ExceptionInfo e (:type (ex-data e))))))
    (is (false? (:team (repo/find-capture-by-id repository (:id (last captures))))))
    (is (= 7 (count @(:captures repository))))
    (is (= (first captures) (use-case/add-pokemon-to-team repository (:id (first captures)))))
    (let [capture (repo/create-capture repository other pokemon)]
      (is (= capture (use-case/add-pokemon-to-team repository (:id capture)))))
    (is (= 1 (count (repo/list-trainer-team repository other))))))

(deftest missing-capture
  (is (= :capture/does-not-exist
         (try (use-case/add-pokemon-to-team (memory/make-repository) (random-uuid))
              (catch clojure.lang.ExceptionInfo e (:type (ex-data e)))))))
