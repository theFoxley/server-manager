package fr.wildya.servermanager.common.configurations;

import fr.wildya.servermanager.common.ServerIdentity;
import fr.wildya.servermanager.common.events.GameServerChangedEvent;
import fr.wildya.servermanager.common.game.server.GameServerProperties;
import fr.wildya.servermanager.common.game.server.GameServerProperty;
import lombok.extern.java.Log;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.ser.std.StdSerializer;

public class JacksonConfiguration {

    public static class ServerIdentitySerializer extends StdSerializer<ServerIdentity> {

        public ServerIdentitySerializer() {
            super(ServerIdentity.class);
        }

        @Override
        public void serialize(ServerIdentity serverIdentity, JsonGenerator jsonGenerator, SerializationContext ctxt) throws JacksonException {
            jsonGenerator.writeString(serverIdentity.getServerId());
        }
    }

    public static class ServerIdentityDeserializer extends StdDeserializer<ServerIdentity> {

        public ServerIdentityDeserializer() {
            super(ServerIdentity.class);
        }

        @Override
        public ServerIdentity deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
            final String valueAsString = p.getValueAsString();
            return ServerIdentity.fromString(valueAsString);
        }
    }

    public static class GameServerChangedEventSerializer<T> extends StdSerializer<GameServerChangedEvent<T>> {

        public GameServerChangedEventSerializer() {
            super((Class<GameServerChangedEvent<T>>) (Object) GameServerChangedEvent.class);
        }

        @Override
        public void serialize(GameServerChangedEvent<T> value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
            gen.writeStartObject();

            gen.writePOJOProperty("serverIdentity", value.serverIdentity());
            gen.writeStringProperty("property", value.property().getReferenceName());
            gen.writePOJOProperty("value", value.value());

            gen.writeEndObject();
        }
    }

    @Log
    public static class GameServerChangedEventDeserializer<T> extends StdDeserializer<GameServerChangedEvent<?>> {

        public GameServerChangedEventDeserializer() {
            super(GameServerChangedEvent.class);
        }

        @Override
        public GameServerChangedEvent<?> deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) {
            final JsonNode jsonNode = deserializationContext.readTree(jsonParser);

            final ServerIdentity serverIdentity = deserializationContext.readTreeAsValue(jsonNode.get("serverIdentity"), ServerIdentity.class);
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

            final T value = deserializationContext.readTreeAsValue(jsonNode.get("value"), foundGameServerProperty.getPropertyClass());

            return new GameServerChangedEvent<>(serverIdentity, foundGameServerProperty, value);
        }
    }

}
