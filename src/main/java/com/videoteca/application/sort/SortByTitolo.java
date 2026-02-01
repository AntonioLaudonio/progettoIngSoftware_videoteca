package com.videoteca.application.sort;

import com.videoteca.domain.Film;

public class SortByTitolo implements SortStrategy {
    @Override
    public int compare(Film a, Film b) {
        String ta = a.getTitolo() == null ? "" : a.getTitolo().toLowerCase();
        String tb = b.getTitolo() == null ? "" : b.getTitolo().toLowerCase();
        return ta.compareTo(tb);
    }
}
