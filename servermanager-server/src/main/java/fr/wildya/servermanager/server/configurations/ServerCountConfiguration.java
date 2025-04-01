package fr.wildya.servermanager.server.configurations;

import jakarta.annotation.Nonnull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class ServerCountConfiguration {

    /**
     * In this format :
     * {serverName:count,serverName2:count2}
     */
    @Value("#{${idle.server.count}}")
    private String serverCountMapString;

    @Nonnull
    public Map<String, Integer> getServerCountMap() {
        String parsingResult = serverCountMapString;
        if (parsingResult.startsWith("{")) {
            parsingResult = parsingResult.substring(1);
        }
        if (parsingResult.endsWith("}")) {
            parsingResult = parsingResult.substring(0, parsingResult.length() - 1);
        }
        // First parse each entries
        return Arrays.stream(parsingResult.trim().split(","))
                // then parse name and count
                .map(serverWithCount -> serverWithCount.trim().split(":"))
                // then collect
                .collect(Collectors.toUnmodifiableMap(serverWithCount -> serverWithCount[0].trim(), serverWithCount -> Integer.parseInt(serverWithCount[1].trim())));
    }
}
