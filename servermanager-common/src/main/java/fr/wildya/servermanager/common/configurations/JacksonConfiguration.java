package fr.wildya.servermanager.common.configurations;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.game.server.GameServerProperties;
import fr.wildya.servermanager.common.game.server.GameServerProperty;
import lombok.extern.java.Log;

import java.io.IOException;
import java.util.Optional;

public class JacksonConfiguration {

    public static class ServerIdentitySerializer extends StdSerializer<ServerIdentity> {

        public ServerIdentitySerializer() {
            super(ServerIdentity.class);
        }

        @Override
        public void serialize(ServerIdentity serverIdentity, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
            jsonGenerator.writeString(serverIdentity.getServerId());
        }
    }

    public static class ServerIdentityDeserializer extends StdDeserializer<ServerIdentity> {

        public ServerIdentityDeserializer() {
            super(ServerIdentity.class);
        }

        @Override
        public ServerIdentity deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            final String valueAsString = jsonParser.getValueAsString();
            return ServerIdentity.fromString(valueAsString);
        }
    }

    public static class GameServerChangedEventSerializer<T> extends StdSerializer<GameServerChangedEvent<T>> {

        public GameServerChangedEventSerializer() {
            super((Class<GameServerChangedEvent<T>>) (Object) GameServerChangedEvent.class);
        }

        @Override
        public void serialize(GameServerChangedEvent<T> gameServerChangedEvent, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
            jsonGenerator.writeStartObject();

            jsonGenerator.writeObjectField("serverIdentity", gameServerChangedEvent.serverIdentity());
            jsonGenerator.writeStringField("property", gameServerChangedEvent.property().getReferenceName());
            jsonGenerator.writeObjectField("value", gameServerChangedEvent.value());

            jsonGenerator.writeEndObject();
        }
    }

    @Log
    public static class GameServerChangedEventDeserializer<T> extends StdDeserializer<GameServerChangedEvent<?>> {

        public GameServerChangedEventDeserializer() {
            super(GameServerChangedEvent.class);
        }

        @Override
        public GameServerChangedEvent<?> deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
            final JsonNode jsonNode = jsonParser.getCodec().readTree(jsonParser);

            final ServerIdentity serverIdentity = jsonParser.getCodec().treeToValue(jsonNode.get("serverIdentity"), ServerIdentity.class);
            final String propertyReferenceName = jsonNode.get("property").asText();
            final GameServerProperty<T> foundGameServerProperty = (GameServerProperty<T>) GameServerProperties.getServerPropertyList()
                    .stream()
                    .filter(gameServerProperty -> gameServerProperty.getReferenceName().equals(propertyReferenceName))
                    .findAny()
                    .orElse(null);

            if (foundGameServerProperty == null) {
                GameServerChangedEventDeserializer.log.warning("Unknown property reference name : " + propertyReferenceName);
                // Return a default changed event value
                return null;
            }

            final T value = jsonParser.getCodec().treeToValue(jsonNode.get("value"), foundGameServerProperty.getPropertyClass());

            return new GameServerChangedEvent<>(serverIdentity, foundGameServerProperty, value);
        }
    }

}
