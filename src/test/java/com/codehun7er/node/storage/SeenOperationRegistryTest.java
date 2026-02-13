package com.codehun7er.node.storage;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class SeenOperationRegistryTest {
    @Test
    void shouldRegisterOperationOnlyOnceAndCleanupByTtl() throws InterruptedException {
        SeenOperationRegistry seenOperationRegistry = new SeenOperationRegistry(Duration.ofMillis(30));

        assertThat(seenOperationRegistry.registerIfAbsent("operation-1")).isTrue();
        assertThat(seenOperationRegistry.registerIfAbsent("operation-1")).isFalse();
        assertThat(seenOperationRegistry.size()).isEqualTo(1);

        Thread.sleep(40);
        seenOperationRegistry.cleanupExpiredOperationIds();

        assertThat(seenOperationRegistry.size()).isEqualTo(0);
    }
}
