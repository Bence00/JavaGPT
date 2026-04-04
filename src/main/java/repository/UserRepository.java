package repository;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import model.User;
import util.GsonFactory;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * A felhasználók perzisztens tárolásáért felelős osztály.
 * Az adatokat JSON formátumban menti egy fájlba, és onnan tölti vissza.
 * Ha a fájl nem létezik, üres listát ad vissza. (null object pattern)
 */
public class UserRepository {

    private final String filePath;
    private final Gson gson;

    /**
     * @param filePath a JSON fájl elérési útja (pl. "users.json")
     */
    public UserRepository(String filePath) {
        this.filePath = filePath;
        this.gson = GsonFactory.createPretty();
    }

    /**
     * Elmenti az összes felhasználót JSON fájlba.
     *
     * @param users a mentendő felhasználók listája
     * @throws IOException ha a fájl nem írható
     */
    public void save(List<User> users) throws IOException {
        try (Writer writer = new FileWriter(filePath)) {
            gson.toJson(users, writer);
        }
    }

    /**
     * Visszatölti a felhasználókat a JSON fájlból.
     * Ha a fájl nem létezik, üres listát ad vissza.
     *
     * @return a betöltött felhasználók listája, vagy üres lista
     * @throws IOException ha a fájl létezik de nem olvasható
     */
    public List<User> load() throws IOException {
        File file = new File(filePath);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<User>>() {}.getType();
            List<User> users = gson.fromJson(reader, listType);
            return users != null ? users : new ArrayList<>();
        }
    }

}
