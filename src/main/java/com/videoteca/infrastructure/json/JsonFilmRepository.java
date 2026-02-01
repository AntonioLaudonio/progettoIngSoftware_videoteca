package com.videoteca.infrastructure.json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.videoteca.domain.Film;
import com.videoteca.ports.FilmRepository;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class JsonFilmRepository implements FilmRepository {

    private final Path filePath;
    private final ObjectMapper mapper;
    private final List<Film> films;

    public JsonFilmRepository(Path filePath) {
        this.filePath = filePath;
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        this.films = new ArrayList<>();
    }

    @Override
    public List<Film> findAll() {
        return new ArrayList<>(films); // copia difensiva
    }

    @Override
    public Film findById(String id) {
        for (int i = 0; i < films.size(); i++) {
            Film f = films.get(i);
            if (Objects.equals(f.getId(), id)) return f;
        }
        return null;
    }

    @Override
    public void add(Film film) {
        if (film.getId() == null || film.getId().isBlank())
            throw new IllegalArgumentException("id mancante");

        if (findById(film.getId()) != null)
            throw new IllegalArgumentException("id già esistente");

        films.add(film);
    }

    @Override
    public void update(Film film) {
        for (int i = 0; i < films.size(); i++) {
            if (Objects.equals(films.get(i).getId(), film.getId())) {
                films.set(i, film);
                return;
            }
        }
        throw new NoSuchElementException("Film non trovato: " + film.getId());
    }

    @Override
    public void remove(String id) {
        for (int i = 0; i < films.size(); i++) {
            if (Objects.equals(films.get(i).getId(), id)) {
                films.remove(i);
                return;
            }
        }
        throw new NoSuchElementException("Film non trovato: " + id);
    }

    @Override
    public void load() throws IOException {
        films.clear();
        if (Files.notExists(filePath)) return;

        List<Film> loaded = mapper.readValue(
                Files.newBufferedReader(filePath),
                new TypeReference<List<Film>>() {}
        );

        if (loaded != null) films.addAll(loaded);
    }

    @Override
    public void save() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) Files.createDirectories(parent);

        Path tmp = Paths.get(filePath.toString() + ".tmp");
        mapper.writeValue(tmp.toFile(), films);

        try {
            Files.move(tmp, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public void replaceAll(List<Film> newFilms) {
        films.clear();
        if (newFilms == null) return;
        films.addAll(newFilms);
    }

}
