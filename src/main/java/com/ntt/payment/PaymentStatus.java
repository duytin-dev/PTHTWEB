package com.ntt.payment;

public final class PaymentStatus {

    /** Khớp PostgreSQL smallint + transaction_status_check (không dùng 0). */
    public static final short PENDING = 1;

    public static final short SUCCESS = 2;
    public static final short FAILED = 3;

    public static final String PROVIDER_MOMO = "MOMO";
    public static final String CURRENCY_VND = "VND";

    public static String labelFor(short status) {
        return switch (status) {
            case SUCCESS -> "SUCCESS";
            case FAILED -> "FAILED";
            case PENDING -> "PENDING";
            default -> "UNKNOWN";
        };
    }

    private PaymentStatus() {}
}
