package fr.wildya.servermanager.common.configurations;

import jakarta.annotation.Nonnull;

/**
 * Plain, dependency-free description of an AMQP fanout exchange.
 * Consumers translate this into whatever client type they use (Spring AMQP, raw amqp-client, ...).
 */
public record ExchangeSpec(@Nonnull String name, boolean durable, boolean autoDelete) {
}
