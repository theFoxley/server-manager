package fr.wildya.servermanager.server;

import jakarta.annotation.Nonnull;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(scanBasePackages = ServerManagerApplication.BASE_PACKAGE)
@ComponentScan(basePackages = ServerManagerApplication.BASE_PACKAGE)
@EntityScan(basePackages = ServerManagerApplication.BASE_PACKAGE)
@EnableDiscoveryClient
public class ServerManagerApplication {
    @Nonnull
    public static final String BASE_PACKAGE = "fr.wildya.servermanager";

    public static void main(@Nonnull final String[] args) {
        SpringApplication.run(ServerManagerApplication.class, args);
    }

}
