package com.videoteca.application.events;

public class LoggingListener implements FilmListener {
    @Override public void onChanged(FilmEvent event) {
        System.out.println("[EVENT] " + event.getType() + " -> " + event.getFilm().getTitolo());
    }
}
