package com.ntt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CheckoutResponse {

    private final String orderId;
    private final long amount;
    private final String payUrl;
    private final String deeplink;
}
