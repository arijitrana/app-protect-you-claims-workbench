package com.protectyou.claimsworkbench.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimulatedRepairerGatewayTest {
    @Test
    void messageIsDelivered() {
        assertThatCode(() -> new SimulatedRepairerGateway(false).send(1, "garage@example.com", "Hello"))
                .doesNotThrowAnyException();
    }

    @Test
    void failureCanBeSimulated() {
        assertThatThrownBy(() -> new SimulatedRepairerGateway(true).send(1, "garage@example.com", "Hello"))
                .isInstanceOf(IllegalStateException.class);
    }
}
