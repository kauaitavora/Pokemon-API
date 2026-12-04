FROM clojure:temurin-21-lein-trixie AS build
WORKDIR /app
COPY project.clj ./
RUN lein deps
COPY src ./src
COPY resources ./resources
RUN lein uberjar

FROM eclipse-temurin:21-jre-jammy AS runtime
WORKDIR /app
COPY --from=build /app/target/uberjar/pokemon-api.jar ./app.jar
USER 10001:10001
EXPOSE 3000
ENTRYPOINT ["java", "-jar", "app.jar"]
