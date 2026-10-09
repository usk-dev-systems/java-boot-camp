package com.example.shinsei.exception;

// 指定した ID のデータがないとき（404）
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
