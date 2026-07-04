package fr.wildya.servermanager.common.configurations;

import jakarta.annotation.Nonnull;

/**
 * Plain, dependency-free description of an AMQP queue.
 * Consumers translate this into whatever client type they use (Spring AMQP, raw amqp-client, ...).
 */
public record QueueSpec(@Nonnull String name, boolean durable, boolean exclusive, boolean autoDelete) {
}
