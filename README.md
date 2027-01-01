# Server Manager

Starts Minecraft game servers in Docker containers and keeps track of them.

Built for the Wildya network with Java 25, Spring Boot, RabbitMQ, Docker, Velocity and Spigot.

## Modules

- `servermanager-server`: the service and its REST API
- `servermanager-common`: shared models and messages
- `servermanager-api`: HTTP client
- `servermanager-spigot`: game server plugin
- `servermanager-velocity`: proxy plugin

## Build

```bash
mvn clean package
```

Needs private Wildya libraries, so it does not build outside the project.
