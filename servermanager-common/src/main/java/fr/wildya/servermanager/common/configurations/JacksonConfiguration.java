package fr.wildya.servermanager.common.configurations;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import fr.wildya.servermanager.common.ServerIdentity;

import java.io.IOException;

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

}
