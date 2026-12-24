package com.protectyou.claimsworkbench.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Stands in for the real repairer system. Set app.repairer.simulate-failure to see the retries. */
@Slf4j
@Component
public class SimulatedRepairerGateway implements RepairerGateway {
    private final boolean simulateFailure;

    public SimulatedRepairerGateway(@Value("${app.repairer.simulate-failure}") boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    @Override
    public void send(long messageId, String email, String messageText) {
        if (simulateFailure) {
            throw new IllegalStateException("Repairer system is not available");
        }
        log.info("Repairer message {} delivered (simulated)", messageId);
    }
}
