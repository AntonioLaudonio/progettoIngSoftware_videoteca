package com.videoteca;

import com.videoteca.api.FilmController;
import com.videoteca.application.FilmService;
import com.videoteca.application.SaveService;
import com.videoteca.application.VideotecaFacade;
import com.videoteca.application.events.AutoSaveListener;
import com.videoteca.application.events.LoggingListener;
import com.videoteca.infrastructure.json.JsonFilmRepository;
import io.javalin.Javalin;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {

        // Repository JSON (persistenza "principale")
        Path mainFile = Paths.get("data", "videoteca.json");
        JsonFilmRepository repo = new JsonFilmRepository(mainFile);

        // Services
        FilmService filmService = new FilmService(repo);

        Path savesDir = Paths.get("data", "saves");
        SaveService saveService = new SaveService(repo, savesDir);

        // Facade
        VideotecaFacade facade = new VideotecaFacade(filmService, saveService);

        // Carica dati all'avvio (dal file principale)
        facade.loadRepo();

        // Observer: log + autosave (salva sul file principale)
        facade.addListener(new LoggingListener());
        facade.addListener(new AutoSaveListener(repo));

        // Avvio server
        Javalin app = Javalin.create();
        app.start(8080);

        // REST Controller (ora prende SOLO la Facade)
        FilmController controller = new FilmController(facade);
        controller.register(app);

        System.out.println("Backend avviato su http://localhost:8080");
        System.out.println("File principale: " + mainFile);
        System.out.println("Cartella salvataggi: " + savesDir);
    }
}
