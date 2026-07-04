package fr.wildya.servermanager.api;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.commands.HostGameCommand;
import fr.wildya.servermanager.common.configurations.JacksonConfiguration;
import fr.wildya.servermanager.common.game.server.GameServer;
import jakarta.annotation.Nonnull;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Plain JDK {@link HttpClient} facade to the servermanager-server REST API, used in place of Spring's WebClient
 * so that plugins consuming this module don't need Spring on their classpath.
 */
public class ServerManagerHttpClient {

    @Nonnull
    private final HttpClient httpClient;

    @Nonnull
    private final String baseUrl;

    @Nonnull
    private final JsonMapper objectMapper;

    public ServerManagerHttpClient(@Nonnull final String baseUrl) {
        this(baseUrl, defaultObjectMapper());
    }

    public ServerManagerHttpClient(@Nonnull final String baseUrl, @Nonnull final JsonMapper objectMapper) {
        this.baseUrl = Objects.requireNonNull(baseUrl);
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.httpClient = HttpClient.newHttpClient();
    }

    @Nonnull
    public CompletableFuture<List<GameServer>> listServers() {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + "/servers")).GET().build())
                .thenApply(body -> List.of(objectMapper.readValue(body, GameServer[].class)));
    }

    @Nonnull
    public CompletableFuture<GameServer> getServer(@Nonnull final ServerIdentity serverIdentity) {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + "/servers/" + serverIdentity)).GET().build())
                .thenApply(body -> objectMapper.readValue(body, GameServer.class));
    }

    @Nonnull
    public CompletableFuture<ServerIdentity> hostGame(@Nonnull final HostGameCommand command) {
        final byte[] requestBody = objectMapper.writeValueAsBytes(command);
        final HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/servers"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(requestBody))
                .build();

        return send(request).thenApply(body -> objectMapper.readValue(body, ServerIdentity.class));
    }

    @Nonnull
    private CompletableFuture<byte[]> send(@Nonnull final HttpRequest request) {
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray())
                .thenApply(HttpResponse::body);
    }

    @Nonnull
    private static JsonMapper defaultObjectMapper() {
        final SimpleModule module = new SimpleModule();
        module.addSerializer(new JacksonConfiguration.ServerIdentitySerializer());
        module.addDeserializer(ServerIdentity.class, new JacksonConfiguration.ServerIdentityDeserializer());

        return JsonMapper.builder()
                .addModule(module)
                .build();
    }
}
