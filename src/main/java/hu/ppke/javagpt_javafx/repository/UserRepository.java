package hu.ppke.javagpt_javafx.repository;

import com.google.gson.Gson;
import hu.ppke.javagpt_javafx.model.User;
import hu.ppke.javagpt_javafx.util.GsonFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * A felhasználók perzisztens tárolásáért felelős osztály.
 * Minden felhasználó saját JSON fájlba kerül a megadott könyvtárban
 * (pl. data/users/alice.json), így egy mentés nem érinti a többi usert.
 */
public class UserRepository {

    private final File directory;
    private final Gson gson;

    /**
     * @param directoryPath a könyvtár ahol a felhasználói fájlok tárolódnak (pl. "data/users")
     */
    public UserRepository(String directoryPath) {
        this.directory = new File(directoryPath);
        this.directory.mkdirs();
        this.gson = GsonFactory.createPretty();
    }

    /**
     * Elmenti egyetlen felhasználó adatait a saját fájljába.
     *
     * @param user a mentendő felhasználó
     * @throws IOException ha a fájl nem írható
     */
    public void save(User user) throws IOException {
        File file = fileFor(user.getUsername());
        try (Writer writer = new FileWriter(file)) {
            gson.toJson(user, writer);
        }
    }

    /**
     * Visszatölti az összes felhasználót a könyvtárból.
     * Minden .json fájl egy-egy felhasználónak felel meg.
     *
     * @return a betöltött felhasználók listája, vagy üres lista
     * @throws IOException ha valamelyik fájl nem olvasható
     */
    public List<User> loadAll() throws IOException {
        List<User> users = new ArrayList<>();
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return users;

        for (File file : files) {
            try (Reader reader = new FileReader(file)) {
                User user = gson.fromJson(reader, User.class);
                if (user != null) users.add(user);
            }
        }
        return users;
    }

    /**
     * Törli a felhasználó fájlját a lemezről.
     *
     * @param username a törlendő felhasználó neve
     */
    public void delete(String username) {
        fileFor(username).delete();
    }

    private File fileFor(String username) {
        return new File(directory, username + ".json");
    }
}
