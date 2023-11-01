package fr.wildya.servermanager.server;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.test.context.SpringRabbitTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;

@SpringRabbitTest
@SpringBootTest
public class MyRabbitTests {

    @Autowired
    private RabbitTemplate template;

    @Test
    void test() {

    }

    @Configuration
    public static class Config {

    }

}
