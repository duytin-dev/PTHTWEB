package com.ntt.service;

import java.util.Map;

import com.ntt.dto.response.CheckoutResponse;
import com.ntt.dto.response.PaymentStatusResponse;
import com.ntt.pojo.User;

public interface PaymentService {

    CheckoutResponse checkout(User student, Long courseId);

    void handleMomoIpn(Map<String, Object> payload);

    PaymentStatusResponse getPaymentStatus(User student, String orderId);
}
