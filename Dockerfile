FROM cgr.dev/chainguard/maven:latest AS builder-base
FROM cgr.dev/chainguard/jre:latest AS runner-base

FROM builder-base AS builder

# needed for Github action
USER root
WORKDIR /work

COPY . .

RUN mvn -pl servermanager-server -am clean package -DskipTests

FROM runner-base AS runner
WORKDIR /app

COPY --from=builder /work/servermanager-server/target/*.jar servermanager-server.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "servermanager-server.jar"]