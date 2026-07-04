package fr.wildya.servermanager.common.configurations;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import jakarta.annotation.Nonnull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.TimeoutException;

/**
 * Thin helpers around the raw amqp-client so that consumers (Spigot/Velocity plugins, servermanager-api)
 * don't each re-implement connect/declare/bind boilerplate.
 */
public final class AmqpSupport {

    private AmqpSupport() {
    }

    @Nonnull
    public static Connection connect(@Nonnull final String host) {
        final ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionFactory.setHost(host);
        try {
            return connectionFactory.newConnection();
        } catch (final IOException | TimeoutException e) {
            throw new UncheckedIOException("Failed to connect to RabbitMQ at " + host, new IOException(e));
        }
    }

    public static void declareExchange(@Nonnull final Channel channel, @Nonnull final ExchangeSpec spec) throws IOException {
        channel.exchangeDeclare(spec.name(), "fanout", spec.durable(), spec.autoDelete(), null);
    }

    public static void declareQueue(@Nonnull final Channel channel, @Nonnull final QueueSpec spec) throws IOException {
        channel.queueDeclare(spec.name(), spec.durable(), spec.exclusive(), spec.autoDelete(), null);
    }

    /**
     * Declares the given fanout exchange and an anonymous (server-named), exclusive queue bound to it.
     *
     * @return the generated queue name
     */
    @Nonnull
    public static String declareBoundAnonymousQueue(@Nonnull final Channel channel, @Nonnull final ExchangeSpec exchangeSpec) throws IOException {
        declareExchange(channel, exchangeSpec);
        final String queueName = channel.queueDeclare().getQueue();
        channel.queueBind(queueName, exchangeSpec.name(), "");
        return queueName;
    }
}
