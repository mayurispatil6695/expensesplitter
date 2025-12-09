package com.example.splitwise.service;

import org.springframework.stereotype.Service;

@Service
public class WhatsAppService {
    public void sendWhatsApp(String toPhone, String message) {
        // Example: Use Twilio Programmable Messaging with from = "whatsapp:+...".
        // Or call your WhatsApp provider here.
        System.out.println("WhatsApp to " + toPhone + ": " + message);
        // Implement real call to provider in production.
    }
}
