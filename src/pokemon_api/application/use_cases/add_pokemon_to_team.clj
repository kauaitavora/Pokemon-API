(ns pokemon-api.application.use-cases.add-pokemon-to-team
  (:require [pokemon-api.domain.repositories.pokemon-repository :as repo]))

(defn add-pokemon-to-team [repository capture-id]
  (let [capture (repo/find-capture-by-id repository capture-id)]

    (when-not capture
      (throw (ex-info "Capture does not exist"
                      {:type :capture/does-not-exist :id capture-id})))

    (if (:team capture)
      {:id capture-id}

      (let [trainer-id (:trainer-id capture)
            team (repo/list-trainer-team repository trainer-id)]
        (when (>= (count team) 6)
          (throw (ex-info "A trainer's team can contain only 6 captures"
                          {:type :team/full :trainer-id trainer-id})))

        (repo/add-pokemon-to-team repository capture-id)))))
