package org.hnit.cardemo.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<Result<Void>> business(ApiException ex) {
        return ResponseEntity.status(ex.code).body(Result.error(ex.code, ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Result<Void>> conflict() {
        return ResponseEntity.status(409).body(Result.error(409, "记录重复或已被关联，请核对后重试"));
    }
}
