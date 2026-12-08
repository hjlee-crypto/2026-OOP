package com.team.cinema.movie.repository;

import com.team.cinema.movie.domain.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 시연용 샘플 영화·상영관·회차 데이터. 바꾸려면 여기만 고치면 된다. */
public final class SampleData {
    private SampleData() {}

    public static void fill(MovieRepository repo) {
        Movie m1 = new Movie("M001", "어느 봄날의 편지", Genre.ROMANCE, AgeRating.ALL,
                LocalDate.of(2026, 10, 30), 8.7, 112, "오래된 편지 한 통으로 다시 만난 두 사람의 이야기.");
        Movie m2 = new Movie("M002", "궤도 이탈", Genre.SF, AgeRating.TWELVE,
                LocalDate.of(2026, 11, 12), 9.1, 148, "고장 난 우주정거장에서 귀환을 시도하는 승무원들.");
        Movie m3 = new Movie("M003", "숲속 친구들의 대모험", Genre.ANIMATION, AgeRating.ALL,
                LocalDate.of(2026, 11, 5), 8.2, 95, "사라진 숲의 샘을 찾아 떠나는 동물 친구들.");
        Movie m4 = new Movie("M004", "검은 복도", Genre.HORROR, AgeRating.ADULT,
                LocalDate.of(2026, 11, 1), 7.4, 104, "폐교에 갇힌 다섯 명이 겪는 하룻밤.");
        Movie m5 = new Movie("M005", "추격자들", Genre.ACTION, AgeRating.FIFTEEN,
                LocalDate.of(2026, 10, 22), 8.0, 121, "도난당한 증거를 쫓는 형사와 기자의 공조.");
        List.of(m1, m2, m3, m4, m5).forEach(repo::addMovie);

        // 상영관 (결제 파트 TheaterType 5종과 1:1)
        Theater hall1 = new NormalTheater("1관");
        Theater hall2 = new ReclinerTheater("2관");
        Theater hall3 = new DolbyAtmosTheater("3관");
        Theater hall4 = new FourDxTheater("4DX관", false);
        Theater hall5 = new FourDxTheater("4DX 3D관", true);

        LocalDateTime today = LocalDate.now().atStartOfDay();
        List<LocalDateTime> times = List.of(
                today.plusHours(8).plusMinutes(30),   // 조조
                today.plusHours(14), today.plusHours(19),
                today.plusDays(1).plusHours(13));
        long id = 1;
        for (Object[] plan : new Object[][]{
                {m1, hall2}, {m2, hall3}, {m3, hall5}, {m4, hall1}, {m5, hall4}}) {
            for (LocalDateTime start : times) {
                repo.addScreening(new Screening(id++, (Movie) plan[0], (Theater) plan[1], start));
            }
        }
        // 시연용: 항상 "이미 지난 회차"가 하나 있도록 현재 시각 2시간 전 회차 (번호 0)
        repo.addScreening(new Screening(0L, m1, hall1,
                LocalDateTime.now().withSecond(0).withNano(0).minusHours(2)));
    }
}
