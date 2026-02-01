package com.videoteca.application.events;

import com.videoteca.domain.Film;

public class FilmEvent {
    private final FilmEventType type;
    private final Film film;

    public FilmEvent(FilmEventType type, Film film) {
        this.type = type;
        this.film = film;
    }

    public FilmEventType getType() { return type; }
    public Film getFilm() { return film; }
}
