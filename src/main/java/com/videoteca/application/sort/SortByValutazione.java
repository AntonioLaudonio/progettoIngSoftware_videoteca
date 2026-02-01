package com.videoteca.application.sort;

import com.videoteca.domain.Film;

public class SortByValutazione implements SortStrategy {
    @Override
    public int compare(Film a, Film b) {
        int va = (a.getValutazione() == null) ? 0 : a.getValutazione();
        int vb = (b.getValutazione() == null) ? 0 : b.getValutazione();
        return Integer.compare(va, vb);
    }
}
