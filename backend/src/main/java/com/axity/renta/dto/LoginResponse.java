package com.axity.renta.dto;

public record LoginResponse(String token, String tokenType, long expiresInMs, String employeeName) {
}
