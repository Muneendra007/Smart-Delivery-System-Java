package com.sds.service;

public class NotificationService {

    public void sendNotification(int customerId, String message) {
        System.out.println("\n[NOTIFICATION - Customer ID: " + customerId + "]");
        System.out.println("Message: " + message);
        System.out.println("----------------------------------------\n");

        // Future scope: integrate with Email, SMS, or WhatsApp APIs
    }
}
