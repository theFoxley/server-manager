package fr.wildya.servermanager.server.configurations;

import jakarta.annotation.Nonnull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.Map;

@Configuration
public class ServerCountConfiguration {

    @Value("#{${idle.server.count}}")
    private Map<String, Integer> serverCountMap;

    @Nonnull
    public Map<String, Integer> getServerCountMap() {
        return Collections.unmodifiableMap(serverCountMap);
    }
}
