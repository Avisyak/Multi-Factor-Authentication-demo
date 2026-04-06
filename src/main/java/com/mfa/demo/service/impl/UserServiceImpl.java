package com.mfa.demo.service.impl;

import com.mfa.demo.dto.response.UserProfileResponse;
import com.mfa.demo.entity.User;
import com.mfa.demo.exception.UserNotFoundException;
import com.mfa.demo.repository.UserRepository;
import com.mfa.demo.service.UserService;
import com.mfa.demo.util.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper     userMapper;

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String username) {
        return userMapper.toProfileResponse(findByUsername(username));
    }
}
