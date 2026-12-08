package com.team.cinema.movie.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** 영화 파트 예외를 {"message": "..."} 형태로 응답한다. (좌석 파트 GlobalExceptionHandler와 같은 형식) */
@RestControllerAdvice
public class MovieExceptionHandler {

    @ExceptionHandler({MovieNotFoundException.class, NoSearchResultException.class})
    public ResponseEntity<Map<String, String>> notFound(MovieSelectionException e) {
        return body(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler({PastScreeningException.class, AgeRestrictionException.class})
    public ResponseEntity<Map<String, String>> badRequest(MovieSelectionException e) {
        return body(HttpStatus.BAD_REQUEST, e);
    }

    private ResponseEntity<Map<String, String>> body(HttpStatus s, RuntimeException e) {
        return ResponseEntity.status(s).body(Map.of("message", e.getMessage()));
    }
}
