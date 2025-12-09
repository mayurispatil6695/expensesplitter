//package com.example.splitwise.service;
//
//import com.razorpay.Order;
//import com.razorpay.RazorpayClient;
//import org.json.JSONObject;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//@Service
//public class RazorpayService {
//
//    @Value("${razorpay.key}")
//    private String key;
//
//    @Value("${razorpay.secret}")
//    private String secret;
//
//    public Order createOrder(long amount) throws Exception {
//
//        RazorpayClient client = new RazorpayClient(key, secret);
//
//        JSONObject options = new JSONObject();
//        options.put("amount", amount * 100);  // ₹ to paise
//        options.put("currency", "INR");
//        options.put("payment_capture", 1);    // INTEGER FIX
//
//        return client.orders.create(options);
//    }
//}
