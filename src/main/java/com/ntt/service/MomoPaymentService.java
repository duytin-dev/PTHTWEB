package com.ntt.service;

import java.util.Map;

import com.ntt.service.impl.MomoPaymentServiceImpl.MomoCreateResult;
import com.ntt.service.impl.MomoPaymentServiceImpl.MomoQueryResult;

public interface MomoPaymentService {

    MomoCreateResult createPayment(
            String orderId,
            String requestId,
            long amount,
            String orderInfo,
            String extraData);

    boolean verifyIpnSignature(Map<String, String> ipnFields, String signature);

    MomoQueryResult queryPayment(String orderId, String requestId);
}
