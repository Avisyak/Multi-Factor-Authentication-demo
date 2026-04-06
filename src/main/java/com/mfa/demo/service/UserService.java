package com.mfa.demo.service;

import com.mfa.demo.dto.response.UserProfileResponse;
import com.mfa.demo.entity.User;

public interface UserService {

    User findByUsername(String username);

    UserProfileResponse getProfile(String username);
}
