package com.videoteca.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.videoteca.domain.Film;
import com.videoteca.ports.FilmRepository;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SaveService {

    private final FilmRepository repo;
    private final Path savesDir;
    private final ObjectMapper mapper;

    public SaveService(FilmRepository repo, Path savesDir) {
        this.repo = repo;
        this.savesDir = savesDir;
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    private String safeName(String name) {
        if (name == null) return "";
        return name.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private Path fileOf(String name) {
        String n = safeName(name);
        if (n.isBlank()) throw new IllegalArgumentException("Nome salvataggio mancante");
        return savesDir.resolve(n + ".json");
    }

    public List<String> listSaves() throws IOException {
        List<String> result = new ArrayList<>();

        if (Files.notExists(savesDir)) return result;

        DirectoryStream<Path> dirStream = Files.newDirectoryStream(savesDir);
        try {
            for (Path p : dirStream) {
                String filename = p.getFileName().toString();
                if (filename.endsWith(".json")) {
                    String name = filename.substring(0, filename.length() - 5); // togli ".json"
                    result.add(name);
                }
            }
        } finally {
            dirStream.close();
        }

        Collections.sort(result);
        return result;
    }

    public void saveAs(String name) throws IOException {
        Files.createDirectories(savesDir);

        Path file = fileOf(name);
        Path tmp = Paths.get(file.toString() + ".tmp");

        List<Film> snapshot = repo.findAll();
        mapper.writeValue(tmp.toFile(), snapshot);

        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public void loadFrom(String name) throws IOException {
        Path file = fileOf(name);
        if (Files.notExists(file)) throw new NoSuchFileException(file.toString());

        List<Film> loaded = mapper.readValue(
                Files.newBufferedReader(file),
                new TypeReference<List<Film>>() {}
        );

        repo.replaceAll(loaded);
    }

    public void delete(String name) throws IOException {
        Path file = fileOf(name);
        if (Files.notExists(file)) throw new NoSuchFileException(file.toString());
        Files.delete(file);
    }
}
