package com.carmarketplace.webhook.service;

public interface WebhookSignatureVerifier {
    void verify(String payload, String svixId, String svixTimestamp, String svixSignature);
}

