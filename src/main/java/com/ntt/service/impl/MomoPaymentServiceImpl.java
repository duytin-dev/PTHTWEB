package com.ntt.service.impl;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.ntt.configs.MomoConfigs.MomoProperties;
import com.ntt.service.MomoPaymentService;
import com.ntt.utils.MomoSignatureUtil;

@Service
public class MomoPaymentServiceImpl implements MomoPaymentService {

    private static final String CREATE_PATH = "/v2/gateway/api/create";
    private static final String QUERY_PATH = "/v2/gateway/api/query";

    @Autowired
    private MomoProperties momoProperties;

    @Autowired
    private MomoSignatureUtil signatureUtil;

    @Autowired
    private RestTemplate momoRestTemplate;

    @Override
    public MomoCreateResult createPayment(
            String orderId, String requestId, long amount, String orderInfo, String extraData) {
        String safeExtra = extraData == null ? "" : extraData;
        String signature = signatureUtil.signCreate(
                momoProperties.accessKey(),
                amount,
                safeExtra,
                momoProperties.ipnUrl(),
                orderId,
                orderInfo,
                momoProperties.partnerCode(),
                momoProperties.redirectUrl(),
                requestId,
                "captureWallet",
                momoProperties.secretKey());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("partnerCode", momoProperties.partnerCode());
        body.put("requestType", "captureWallet");
        body.put("ipnUrl", momoProperties.ipnUrl());
        body.put("redirectUrl", momoProperties.redirectUrl());
        body.put("orderId", orderId);
        body.put("amount", amount);
        body.put("orderInfo", orderInfo);
        body.put("requestId", requestId);
        body.put("extraData", safeExtra);
        body.put("lang", "vi");
        body.put("signature", signature);

        JsonNode json = post(CREATE_PATH, body);
        int resultCode = json.path("resultCode").asInt(-1);
        if (resultCode != 0) {
            String message = json.path("message").asText("MoMo tạo thanh toán thất bại");
            throw new IllegalStateException(message + " (resultCode=" + resultCode + ")");
        }
        String payUrl = json.path("payUrl").asText("");
        String deeplink = json.path("deeplink").asText("");
        return new MomoCreateResult(payUrl.isEmpty() ? null : payUrl, deeplink.isEmpty() ? null : deeplink, resultCode);
    }

    @Override
    public boolean verifyIpnSignature(Map<String, String> ipnFields, String signature) {
        if (signature == null || signature.isBlank()) {
            return false;
        }
        Map<String, String> signFields = new LinkedHashMap<>();
        signFields.put("accessKey", momoProperties.accessKey());
        signFields.put("amount", ipnFields.get("amount"));
        signFields.put("extraData", nullToEmpty(ipnFields.get("extraData")));
        signFields.put("message", nullToEmpty(ipnFields.get("message")));
        signFields.put("orderId", ipnFields.get("orderId"));
        signFields.put("orderInfo", nullToEmpty(ipnFields.get("orderInfo")));
        signFields.put("orderType", nullToEmpty(ipnFields.get("orderType")));
        signFields.put("partnerCode", ipnFields.get("partnerCode"));
        signFields.put("payType", nullToEmpty(ipnFields.get("payType")));
        signFields.put("requestId", ipnFields.get("requestId"));
        signFields.put("responseTime", ipnFields.get("responseTime"));
        signFields.put("resultCode", ipnFields.get("resultCode"));
        signFields.put("transId", ipnFields.get("transId"));

        String expected = signatureUtil.signIpn(signFields, momoProperties.secretKey());
        return signatureUtil.constantTimeEquals(expected, signature);
    }

    @Override
    public MomoQueryResult queryPayment(String orderId, String requestId) {
        String signature = signatureUtil.signQuery(
                momoProperties.accessKey(),
                orderId,
                momoProperties.partnerCode(),
                requestId,
                momoProperties.secretKey());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("partnerCode", momoProperties.partnerCode());
        body.put("requestId", requestId);
        body.put("orderId", orderId);
        body.put("lang", "vi");
        body.put("signature", signature);

        JsonNode json = post(QUERY_PATH, body);
        return new MomoQueryResult(json.path("resultCode").asInt(-1), json.path("message").asText(""));
    }

    private JsonNode post(String path, Map<String, Object> body) {
        String url = trimTrailingSlash(momoProperties.endpoint()) + path;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<JsonNode> response =
                momoRestTemplate.postForEntity(url, new HttpEntity<>(body, headers), JsonNode.class);
        JsonNode json = response.getBody();
        if (json == null) {
            throw new IllegalStateException("MoMo không trả về body");
        }
        return json;
    }

    private static String trimTrailingSlash(String endpoint) {
        if (endpoint == null) {
            return "";
        }
        return endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public record MomoCreateResult(String payUrl, String deeplink, int resultCode) {}

    public record MomoQueryResult(int resultCode, String message) {}
}
