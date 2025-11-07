package com.ra.project.service.impl;

import com.ra.project.entity.InvalidToken;
import com.ra.project.repository.InvalidTokenRepository;
import com.ra.project.service.InvalidTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InvalidTokenServiceImpl implements InvalidTokenService {
    @Autowired
    private InvalidTokenRepository invalidTokenRepository;

    @Override
    public boolean isInvalid(String token) {
        return invalidTokenRepository.existsByToken(token);
    }

    @Override
    public void addInvalidToken(String token) {
        if (!isInvalid(token)) {
            InvalidToken invalidToken = new InvalidToken();
            invalidTokenRepository.save(invalidToken);
        }

    }
}
