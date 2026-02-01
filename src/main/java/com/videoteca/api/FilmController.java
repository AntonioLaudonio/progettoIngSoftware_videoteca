package com.videoteca.api;

import com.videoteca.application.VideotecaFacade;
import com.videoteca.application.sort.SortByAnno;
import com.videoteca.application.sort.SortByTitolo;
import com.videoteca.application.sort.SortByValutazione;
import com.videoteca.application.sort.SortStrategy;
import com.videoteca.domain.Film;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;

import java.nio.file.NoSuchFileException;
import java.util.List;
import java.util.NoSuchElementException;

public class FilmController {

    private final VideotecaFacade service;

    public FilmController(VideotecaFacade service) {
        this.service = service;
    }

    public void register(Javalin app) {

        // CORS per Angular
        app.before(new CorsBeforeHandler());
        app.options("/*", new OptionsHandler());

        // Error handling
        app.exception(IllegalArgumentException.class, new BadRequestExceptionHandler());
        app.exception(NoSuchElementException.class, new NotFoundExceptionHandler());
        app.exception(NoSuchFileException.class, new NotFoundFileExceptionHandler());
        app.exception(Exception.class, new GenericExceptionHandler());

        // Routes CRUD
        app.get("/api/films", new GetFilmsHandler(service));
        app.get("/api/films/{id}", new GetFilmByIdHandler(service));
        app.post("/api/films", new PostFilmHandler(service));
        app.put("/api/films/{id}", new PutFilmHandler(service));
        app.delete("/api/films/{id}", new DeleteFilmHandler(service));

        // Routes "file unico"
        app.post("/api/films/save", new SaveHandler(service));
        app.post("/api/films/load", new LoadHandler(service));

        // Routes "salvataggi multipli"
        app.get("/api/saves", new ListSavesHandler(service));
        app.post("/api/saves/{name}", new SaveAsHandler(service));
        app.post("/api/saves/{name}/load", new LoadFromHandler(service));
        app.delete("/api/saves/{name}", new DeleteSaveHandler(service));
    }

    private static class CorsBeforeHandler implements Handler {
        @Override
        public void handle(Context ctx) {
            ctx.header("Access-Control-Allow-Origin", "http://localhost:4200");
            ctx.header("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
            ctx.header("Access-Control-Allow-Headers", "Content-Type");
        }
    }

    private static class OptionsHandler implements Handler {
        @Override
        public void handle(Context ctx) {
            ctx.status(204);
        }
    }


    private static class BadRequestExceptionHandler implements io.javalin.http.ExceptionHandler<IllegalArgumentException> {
        @Override
        public void handle(IllegalArgumentException e, Context ctx) {
            ctx.status(HttpStatus.BAD_REQUEST).json(new ApiError("BAD_REQUEST", e.getMessage()));
        }
    }

    private static class NotFoundExceptionHandler implements io.javalin.http.ExceptionHandler<NoSuchElementException> {
        @Override
        public void handle(NoSuchElementException e, Context ctx) {
            ctx.status(HttpStatus.NOT_FOUND).json(new ApiError("NOT_FOUND", e.getMessage()));
        }
    }

    private static class NotFoundFileExceptionHandler implements io.javalin.http.ExceptionHandler<NoSuchFileException> {
        @Override
        public void handle(NoSuchFileException e, Context ctx) {
            ctx.status(HttpStatus.NOT_FOUND).json(new ApiError("NOT_FOUND", "File non trovato"));
        }
    }

    private static class GenericExceptionHandler implements io.javalin.http.ExceptionHandler<Exception> {
        @Override
        public void handle(Exception e, Context ctx) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).json(new ApiError("ERROR", "Errore interno"));
        }
    }


    private static class GetFilmsHandler implements Handler {
        private final VideotecaFacade service;

        public GetFilmsHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) {
            String q = ctx.queryParam("q");
            String sort = ctx.queryParam("sort");
            String dir = ctx.queryParam("dir");

            if (sort == null || sort.isBlank()) sort = "titolo";
            boolean desc = (dir != null && dir.equalsIgnoreCase("desc"));

            SortStrategy strategy;
            if (sort.equalsIgnoreCase("anno")) strategy = new SortByAnno();
            else if (sort.equalsIgnoreCase("valutazione")) strategy = new SortByValutazione();
            else strategy = new SortByTitolo();

            List<Film> result = service.listFilms(q, strategy, desc);
            ctx.json(result);
        }
    }

    private static class GetFilmByIdHandler implements Handler {
        private final VideotecaFacade service;

        public GetFilmByIdHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) {
            String id = ctx.pathParam("id");
            ctx.json(service.getFilm(id));
        }
    }

    private static class PostFilmHandler implements Handler {
        private final VideotecaFacade service;

        public PostFilmHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) {
            Film film = ctx.bodyAsClass(Film.class);
            Film created = service.addFilm(film);
            ctx.status(HttpStatus.CREATED).json(created);
        }
    }

    private static class PutFilmHandler implements Handler {
        private final VideotecaFacade service;

        public PutFilmHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) {
            String id = ctx.pathParam("id");
            Film film = ctx.bodyAsClass(Film.class);
            Film updated = service.updateFilm(id, film);
            ctx.json(updated);
        }
    }

    private static class DeleteFilmHandler implements Handler {
        private final VideotecaFacade service;

        public DeleteFilmHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) {
            String id = ctx.pathParam("id");
            service.deleteFilm(id);
            ctx.status(HttpStatus.NO_CONTENT);
        }
    }


    private static class SaveHandler implements Handler {
        private final VideotecaFacade service;

        public SaveHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) throws Exception {
            service.saveRepo();
            ctx.status(HttpStatus.OK).json(new ApiOk("OK", "Salvato su file principale"));
        }
    }

    private static class LoadHandler implements Handler {
        private final VideotecaFacade service;

        public LoadHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) throws Exception {
            service.loadRepo();
            ctx.status(HttpStatus.OK).json(new ApiOk("OK", "Caricato da file principale"));
        }
    }

    private static class ListSavesHandler implements Handler {
        private final VideotecaFacade service;

        public ListSavesHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) throws Exception {
            List<String> list = service.listSaves();
            ctx.status(HttpStatus.OK).json(list);
        }
    }

    private static class SaveAsHandler implements Handler {
        private final VideotecaFacade service;

        public SaveAsHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) throws Exception {
            String name = ctx.pathParam("name");
            service.saveAs(name);
            ctx.status(HttpStatus.OK).json(new ApiOk("OK", "Salvataggio creato: " + name));
        }
    }

    private static class LoadFromHandler implements Handler {
        private final VideotecaFacade service;

        public LoadFromHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) throws Exception {
            String name = ctx.pathParam("name");
            service.loadFrom(name);
            ctx.status(HttpStatus.OK).json(new ApiOk("OK", "Salvataggio caricato: " + name));
        }
    }

    private static class DeleteSaveHandler implements Handler {
        private final VideotecaFacade service;

        public DeleteSaveHandler(VideotecaFacade service) {
            this.service = service;
        }

        @Override
        public void handle(Context ctx) throws Exception {
            String name = ctx.pathParam("name");
            service.deleteSave(name);
            ctx.status(HttpStatus.OK).json(new ApiOk("OK", "Salvataggio eliminato: " + name));
        }
    }

    //DTO

    public static class ApiError {
        public String code;
        public String message;

        public ApiError() {}

        public ApiError(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    public static class ApiOk {
        public String code;
        public String message;

        public ApiOk() {}

        public ApiOk(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}
