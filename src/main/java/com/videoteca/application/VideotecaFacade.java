package com.videoteca.application;

import com.videoteca.application.events.FilmListener;
import com.videoteca.application.sort.SortStrategy;
import com.videoteca.domain.Film;

import java.io.IOException;
import java.util.List;

public class VideotecaFacade {

    private final FilmService filmService;
    private final SaveService saveService;

    public VideotecaFacade(FilmService filmService, SaveService saveService) {
        this.filmService = filmService;
        this.saveService = saveService;
    }

    //Observer (delegato a FilmService)
    public void addListener(FilmListener listener) { filmService.addListener(listener); }
    public void removeListener(FilmListener listener) { filmService.removeListener(listener); }

    //CRUD + query
    public List<Film> listFilms(String query) {
        return filmService.list(query);
    }

    public List<Film> listFilms(String query, SortStrategy strategy, boolean desc) {
        List<Film> base = filmService.list(query);
        if (strategy == null) return base;
        return filmService.sort(base, strategy, desc);
    }

    public Film getFilm(String id) { return filmService.get(id); }
    public Film addFilm(Film film) { return filmService.add(film); }
    public Film updateFilm(String id, Film film) { return filmService.update(id, film); }
    public void deleteFilm(String id) { filmService.delete(id); }

    public void loadRepo() throws IOException { filmService.load(); }
    public void saveRepo() throws IOException { filmService.save(); }

    public List<String> listSaves() throws IOException { return saveService.listSaves(); }
    public void saveAs(String name) throws IOException { saveService.saveAs(name); }
    public void loadFrom(String name) throws IOException { saveService.loadFrom(name); }
    public void deleteSave(String name) throws IOException { saveService.delete(name); }
}
