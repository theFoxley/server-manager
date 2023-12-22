package fr.wildya.servermanager.api.configurations;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;

public class TestListener implements MessageListener {

    @Autowired
    MessageConverter messageConverter;

    @Override
    public void onMessage(Message message) {
        messageConverter.fromMessage(message);
    }
}
