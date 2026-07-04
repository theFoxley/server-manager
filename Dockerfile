FROM cgr.dev/chainguard/maven:latest AS builder-base
FROM cgr.dev/chainguard/jre:latest AS runner-base

FROM builder-base AS builder

# needed for Github action
USER root
WORKDIR /work

COPY . .

# maven_settings secret provides ~/.m2/settings.xml with wildya-nexus credentials
RUN --mount=type=secret,id=maven_settings,target=/root/.m2/settings.xml \
    mvn -pl servermanager-server -am clean package -DskipTests --no-transfer-progress -B

FROM runner-base AS runner
WORKDIR /app

COPY --from=builder /work/servermanager-server/target/*.jar servermanager-server.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "servermanager-server.jar"]