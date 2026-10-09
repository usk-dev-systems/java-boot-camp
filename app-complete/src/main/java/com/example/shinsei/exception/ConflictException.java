package com.example.shinsei.exception;

// 重複している・使われている・状態が合わないなど、ほかのデータと矛盾するとき（409）
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
