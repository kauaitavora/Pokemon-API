(defproject pokemon-api "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "https://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]
                 ; http server
                 [http-kit "2.8.1"]
                 ; routing
                 [metosin/reitit "0.11.0-rc1"]
                 ; ring middleware
                 [ring/ring-defaults "0.7.0"]
                 [ring/ring-headers "0.4.0"]
                 [ring-cors "0.1.13"]
                 [io.staticweb/rate-limit "1.1.0"]
                 ;; json
                 [metosin/jsonista "0.3.13"]
                 ;; schema / validation
                 [metosin/malli "0.19.1"]
                 ;; openapi / swagger ui
                 [fi.metosin/reitit-openapi "0.11.0-rc1"]
                 ;; password hashing
                 [buddy/buddy-hashers "2.0.167"]
                 [buddy/buddy-sign "3.6.1-359"]
                 ;; database
                 [com.github.seancorfield/next.jdbc "1.3.1093"]
                 [org.postgresql/postgresql "42.7.14"]
                 [com.github.seancorfield/honeysql "2.7.1479"]]


  :main ^:skip-aot pokemon-api.core
  :target-path "target/%s"
  :uberjar-name "pokemon-api.jar"
  :profiles {:uberjar {:aot [pokemon-api.core]
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
