package fr.wildya.servermanager.api.configurations;

import org.springframework.amqp.rabbit.annotation.RabbitListener;

public class AMQPListener {

    @RabbitListener(queues = "#{" + AMQPConfiguration.LAUNCHED_QUEUE_BEAN_NAME + ".name}")
    public void test() {

    }

}
