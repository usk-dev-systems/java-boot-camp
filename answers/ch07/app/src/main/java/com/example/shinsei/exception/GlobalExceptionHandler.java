package com.example.shinsei.exception;

import com.example.shinsei.dto.ErrorResponse;
import com.example.shinsei.dto.FieldErrorResponse;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// Controller から投げられた例外を、03-api.md のエラーの形（ErrorResponse）に変えて返す
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // @Valid の入力チェックに違反したとき（400）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        List<FieldErrorResponse> fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorResponse(error.getField(), error.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest().body(new ErrorResponse(400, "入力内容に誤りがあります", fieldErrors));
    }

    @ExceptionHandler(InputValidationException.class)
    public ResponseEntity<ErrorResponse> handleInputValidation(InputValidationException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse(400, "入力内容に誤りがあります",
                List.of(new FieldErrorResponse(e.getField(), e.getMessage()))));
    }

    // JSON の形がおかしい、日付の形式が違う、など（400）
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> handleUnreadable(Exception e) {
        log.debug("リクエストを読み取れませんでした: {}", e.getMessage());
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, "リクエストの形式が正しくありません"));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(404, e.getMessage()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ConflictException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(409, e.getMessage()));
    }

    // Service で権限がないと判断したとき（403）。URL 単位の制限は SecurityConfig が先に 403 を返す
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorResponse.of(403, e.getMessage()));
    }

    /*
     * 存在しないパス（まだ作っていない API など）への 404。
     * 画面は「ErrorResponse の形かどうか」で「データがない」と「まだ実装されていない」を見分けるので、
     * ここでは ErrorResponse の形（fieldErrors を持つ形）にしない。下の handleUnexpected に巻き込まれて 500 になるのも防ぐ。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("status", 404, "error", "Not Found"));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ErrorResponse.of(405, "この URL では " + e.getMethod() + " は使えません"));
    }

    /*
     * ここまでで扱わなかった例外。
     * Spring MVC 自身が投げる例外（Content-Type の誤り、必須のパラメーターがない、など）は、
     * 例外が持っているステータスコード（415・400 など）をそのまま返す。500 にしてしまうと、原因を調べられないため。
     * それ以外は想定外のエラー（500）。原因はログにだけ出し、画面には詳しい内容を返さない。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        if (e instanceof org.springframework.web.ErrorResponse springError) {
            int status = springError.getStatusCode().value();
            log.debug("リクエストを処理できませんでした（{}）: {}", status, e.getMessage());
            return ResponseEntity.status(status).body(ErrorResponse.of(status, messageFor(status)));
        }
        log.error("想定外のエラーが発生しました", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ErrorResponse.of(500, "システムエラーが発生しました"));
    }

    private static String messageFor(int status) {
        return switch (status) {
            case 400 -> "リクエストの形式が正しくありません";
            case 415 -> "Content-Type に application/json を指定してください";
            default -> "リクエストを処理できませんでした";
        };
    }
}
