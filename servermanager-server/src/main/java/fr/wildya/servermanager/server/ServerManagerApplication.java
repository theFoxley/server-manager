package fr.wildya.servermanager.server;

import jakarta.annotation.Nonnull;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(scanBasePackages = "fr.wildya.servermanager")
@ComponentScan(basePackages = "fr.wildya.servermanager")
@EntityScan(basePackages = "fr.wildya.servermanager")
public class ServerManagerApplication {

    public static void main(@Nonnull final String[] args) {
        SpringApplication.run(ServerManagerApplication.class, args);
    }

}
