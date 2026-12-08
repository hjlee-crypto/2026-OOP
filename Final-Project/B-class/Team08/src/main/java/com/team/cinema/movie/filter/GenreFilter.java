package com.team.cinema.movie.filter;

import com.team.cinema.movie.domain.Genre;
import com.team.cinema.movie.domain.Movie;

public class GenreFilter implements MovieFilter {
    private final Genre genre;

    public GenreFilter(Genre genre) { this.genre = genre; }

    @Override
    public boolean matches(Movie movie) {
        return movie.getGenre() == genre;
    }
}
