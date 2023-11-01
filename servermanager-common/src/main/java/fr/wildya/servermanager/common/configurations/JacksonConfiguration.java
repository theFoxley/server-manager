package fr.wildya.servermanager.common.configurations;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import fr.wildya.servermanager.common.ServerIdentity;
import jakarta.annotation.Nonnull;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class JacksonConfiguration {

    @Bean
    @Nonnull
    public Jackson2ObjectMapperBuilderCustomizer jsonCustomizer() {
        return builder -> builder
                .serializationInclusion(JsonInclude.Include.NON_NULL)
                .serializers(new ServerIdentitySerializer())
                .deserializers(new ServerIdentityDeserializer()).build();
    }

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
        public ServerIdentity deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
            final String valueAsString = jsonParser.getValueAsString();
            return ServerIdentity.fromString(valueAsString);
        }
    }

}
