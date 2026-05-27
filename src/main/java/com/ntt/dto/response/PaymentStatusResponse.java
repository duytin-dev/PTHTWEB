package com.ntt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PaymentStatusResponse {

    private final String orderId;
    private final short status;
    private final String statusLabel;
    private final Long courseId;
    private final boolean enrolled;
}
