package com.videoteca.application.sort;

import com.videoteca.domain.Film;

public interface SortStrategy {
    int compare(Film a, Film b);
}
