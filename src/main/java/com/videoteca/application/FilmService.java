package com.videoteca.application;

import com.videoteca.application.events.*;
import com.videoteca.application.sort.SortStrategy;
import com.videoteca.domain.Film;
import com.videoteca.ports.FilmRepository;

import java.io.IOException;
import java.time.Year;
import java.util.*;

public class FilmService {

    private final FilmRepository repo;
    private final List<FilmListener> listeners;

    public FilmService(FilmRepository repo) {
        this.repo = repo;
        this.listeners = new ArrayList<>();
    }

    // Observer API
    public void addListener(FilmListener listener) { listeners.add(listener); }
    public void removeListener(FilmListener listener) { listeners.remove(listener); }

    private void notifyListeners(FilmEvent event) {
        for (int i = 0; i < listeners.size(); i++) {
            listeners.get(i).onChanged(event);
        }
    }

    // Persistenza
    public void load() throws IOException { repo.load(); }
    public void save() throws IOException { repo.save(); }

    // Lista + ricerca
    public List<Film> list(String query) {
        List<Film> all = repo.findAll();
        if (query == null || query.isBlank()) return all;

        String q = query.trim().toLowerCase();
        List<Film> result = new ArrayList<>();

        for (int i = 0; i < all.size(); i++) {
            Film f = all.get(i);
            String t = (f.getTitolo() == null) ? "" : f.getTitolo().toLowerCase();
            String r = (f.getRegista() == null) ? "" : f.getRegista().toLowerCase();
            if (t.contains(q) || r.contains(q)) result.add(f);
        }
        return result;
    }

    public Film get(String id) {
        Film f = repo.findById(id);
        if (f == null) throw new NoSuchElementException("Film non trovato");
        return f;
    }

    // Ordinamento (Strategy + sort)
    public List<Film> sort(List<Film> list, SortStrategy strategy, boolean desc) {
        List<Film> copy = new ArrayList<>(list);

        // selection sort
        for (int i = 0; i < copy.size(); i++) {
            int bestIndex = i;
            for (int j = i + 1; j < copy.size(); j++) {
                Film a = copy.get(bestIndex);
                Film b = copy.get(j);

                int cmp = strategy.compare(a, b);
                if (desc) cmp = -cmp;

                if (cmp > 0) { // b "prima" di a
                    bestIndex = j;
                }
            }
            if (bestIndex != i) {
                Film tmp = copy.get(i);
                copy.set(i, copy.get(bestIndex));
                copy.set(bestIndex, tmp);
            }
        }

        return copy;
    }

    // CRUD (Facade)
    public Film add(Film film) {
        validate(film);

        if (film.getId() == null || film.getId().isBlank()) {
            film.setId(UUID.randomUUID().toString());
        }

        repo.add(film);
        notifyListeners(new FilmEvent(FilmEventType.ADDED, film));
        return film;
    }

    public Film update(String id, Film film) {
        validate(film);
        get(id); // assicura esistenza

        film.setId(id);
        repo.update(film);
        notifyListeners(new FilmEvent(FilmEventType.UPDATED, film));
        return film;
    }

    public void delete(String id) {
        Film existing = get(id);
        repo.remove(id);
        notifyListeners(new FilmEvent(FilmEventType.DELETED, existing));
    }

    private void validate(Film f) {
        if (f == null) throw new IllegalArgumentException("Film mancante");
        if (f.getTitolo() == null || f.getTitolo().isBlank())
            throw new IllegalArgumentException("Titolo obbligatorio");

        int currentYear = Year.now().getValue();
        if (f.getAnnoUscita() < 1888 || f.getAnnoUscita() > currentYear + 1)
            throw new IllegalArgumentException("Anno non valido");

        if (f.getValutazione() != null && (f.getValutazione() < 1 || f.getValutazione() > 5))
            throw new IllegalArgumentException("Valutazione deve essere 1..5");

        if (f.getGenere() == null) throw new IllegalArgumentException("Genere obbligatorio");
        if (f.getStatoVisione() == null) throw new IllegalArgumentException("Stato visione obbligatorio");
    }
}
