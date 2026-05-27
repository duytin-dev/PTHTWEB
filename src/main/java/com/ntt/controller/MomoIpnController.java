package com.ntt.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ntt.service.PaymentService;

@RestController
@RequestMapping("/api/v1/payments/momo")
public class MomoIpnController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/ipn")
    public ResponseEntity<Map<String, Object>> ipn(@RequestBody Map<String, Object> payload) {
        paymentService.handleMomoIpn(payload);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("resultCode", 0);
        body.put("message", "Success");
        return ResponseEntity.ok(body);
    }
}
