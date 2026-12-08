package com.team.cinema.movie.exception;

/** 영화 선택 단계 예외의 상위 클래스. 좌석 파트와 같은 방식(RuntimeException)으로 맞췄다. */
public class MovieSelectionException extends RuntimeException {
    public MovieSelectionException(String message) { super(message); }
}
