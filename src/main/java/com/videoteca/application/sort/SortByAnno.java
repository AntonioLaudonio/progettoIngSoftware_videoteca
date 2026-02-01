package com.videoteca.application.sort;

import com.videoteca.domain.Film;

public class SortByAnno implements SortStrategy {
    @Override
    public int compare(Film a, Film b) {
        return Integer.compare(a.getAnnoUscita(), b.getAnnoUscita());
    }
}
