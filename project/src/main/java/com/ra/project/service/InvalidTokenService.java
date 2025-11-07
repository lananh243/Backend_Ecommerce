package com.ra.project.service;

public interface InvalidTokenService {
    boolean isInvalid(String token);
    void addInvalidToken(String token);
}
