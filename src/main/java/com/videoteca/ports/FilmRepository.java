package com.videoteca.ports;

import com.videoteca.domain.Film;
import java.io.IOException;
import java.util.List;

public interface FilmRepository {
    List<Film> findAll();

    // ritorna null se non trovato
    Film findById(String id);

    void add(Film film);
    void update(Film film);
    void remove(String id);

    void load() throws IOException;
    void save() throws IOException;

    //serve per caricare uno snapshot scelto
    void replaceAll(List<Film> films);
}
