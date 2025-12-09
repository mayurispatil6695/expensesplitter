package com.example.splitwise.controller;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:3000")

public class PaymentController {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    // 1. Create Razorpay Order
    @PostMapping("/create-order")
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> data) throws Exception {
        int amount = (int) data.get("amount");  // front-end sends rupees
        amount = amount * 100; // convert to paise

        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount);
        orderRequest.put("currency", "INR");
        orderRequest.put("payment_capture", 1);

        Order order = client.orders.create(orderRequest);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.get("id"));
        response.put("amount", amount);
        response.put("currency", "INR");
        response.put("key", keyId);

        return response;
    }

    // 2. Verify Payment After Success
    @PostMapping("/verify")
    public String verifyPayment(@RequestBody Map<String, String> data) {
        String paymentId = data.get("razorpay_payment_id");
        String orderId = data.get("razorpay_order_id");

        // TODO: Call your SettlementService and mark settlement done
        return "Payment Verified";
    }
}
