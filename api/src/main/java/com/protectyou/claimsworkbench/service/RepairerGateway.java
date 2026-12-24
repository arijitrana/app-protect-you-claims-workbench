package com.protectyou.claimsworkbench.service;

/** Delivers messages to repairers outside this system. */
public interface RepairerGateway {
    /**
     * @param messageId stays the same on every attempt, so the receiver can ignore duplicates
     * @throws RuntimeException if the message could not be delivered
     */
    void send(long messageId, String email, String messageText);
}
