package com.ntt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ChatJoinResponse {

    private final Long courseId;
    private final String roomPath;
}
