package com.ntt.service;

import com.ntt.dto.response.ChatJoinResponse;
import com.ntt.dto.response.FirebaseTokenResponse;
import com.ntt.pojo.User;

public interface FirebaseChatService {

    ChatJoinResponse joinCourseRoom(User user, Long courseId);

    FirebaseTokenResponse createFirebaseToken(User user);
}
