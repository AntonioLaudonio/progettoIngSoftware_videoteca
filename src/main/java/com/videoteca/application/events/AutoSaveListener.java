package com.videoteca.application.events;

import com.videoteca.ports.FilmRepository;

import java.io.IOException;

public class AutoSaveListener implements FilmListener {

    private final FilmRepository repo;

    public AutoSaveListener(FilmRepository repo) {
        this.repo = repo;
    }

    @Override
    public void onChanged(FilmEvent event) {
        try {
            repo.save();
            System.out.println("[AUTOSAVE] Salvato dopo evento " + event.getType());
        } catch (IOException e) {
            System.err.println("[AUTOSAVE] Errore nel salvataggio: " + e.getMessage());
        }
    }
}
