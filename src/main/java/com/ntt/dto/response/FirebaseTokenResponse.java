package com.ntt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FirebaseTokenResponse {

    private final String firebaseToken;
    private final String firebaseUid;
}
