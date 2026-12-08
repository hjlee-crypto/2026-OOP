package com.team.cinema.movie.dto;

import java.util.List;

/** 검색 화면의 선택지(장르·등급·정렬). code는 서버로 보낼 값, label은 화면 표시용. */
public record OptionResponse(List<Option> genres, List<Option> ratings, List<Option> sorts) {
    public record Option(String code, String label) {}
}
