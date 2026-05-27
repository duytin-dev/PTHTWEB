package com.ntt.utils;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

@Component
public class MomoSignatureUtil {

    public String signCreate(
            String accessKey,
            long amount,
            String extraData,
            String ipnUrl,
            String orderId,
            String orderInfo,
            String partnerCode,
            String redirectUrl,
            String requestId,
            String requestType,
            String secretKey) {
        String raw = "accessKey="
                + accessKey
                + "&amount="
                + amount
                + "&extraData="
                + extraData
                + "&ipnUrl="
                + ipnUrl
                + "&orderId="
                + orderId
                + "&orderInfo="
                + orderInfo
                + "&partnerCode="
                + partnerCode
                + "&redirectUrl="
                + redirectUrl
                + "&requestId="
                + requestId
                + "&requestType="
                + requestType;
        return hmacSha256Hex(raw, secretKey);
    }

    public String signIpn(Map<String, String> fields, String secretKey) {
        String raw = new TreeMap<>(fields).entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining("&"));
        return hmacSha256Hex(raw, secretKey);
    }

    public String signQuery(String accessKey, String orderId, String partnerCode, String requestId, String secretKey) {
        String raw = "accessKey=" + accessKey + "&orderId=" + orderId + "&partnerCode=" + partnerCode + "&requestId="
                + requestId;
        return hmacSha256Hex(raw, secretKey);
    }

    public boolean constantTimeEquals(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        byte[] a = expected.getBytes(StandardCharsets.UTF_8);
        byte[] b = actual.getBytes(StandardCharsets.UTF_8);
        if (a.length != b.length) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length; i++) {
            result |= a[i] ^ b[i];
        }
        return result == 0;
    }

    private static String hmacSha256Hex(String data, String secretKey) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Không thể ký HMAC MoMo", e);
        }
    }
}
