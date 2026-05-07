package hu.ppke.javagpt_javafx.server;

import hu.ppke.javagpt_javafx.model.Chat;
import hu.ppke.javagpt_javafx.model.Message;
import hu.ppke.javagpt_javafx.model.User;
import hu.ppke.javagpt_javafx.repository.UserRepository;

import java.io.IOException;
import java.util.List;

/**
 * A felhasználókhoz kapcsolódó üzleti logikát tartalmazza.
 * Kezeli a regisztrációt, bejelentkezést és a chat műveleteket.
 * Több szálból is hívható — a kritikus műveletek synchronized-dal védettek
 * a race condition ellen.
 */
public class UserService {

    private final UserRepository repository;
    private List<User> users;

    /**
     * @param repository a perzisztencia réteg
     * @throws IOException ha a felhasználók betöltése sikertelen
     */
    public UserService(UserRepository repository) throws IOException {
        this.repository = repository;
        this.users = repository.loadAll();
    }

    /**
     * Regisztrál egy új felhasználót.
     * Ha a felhasználónév már foglalt, hibát dob.
     *
     * @param username a kívánt felhasználónév
     * @param passwordHash a jelszó hash-elt értéke
     * @throws IllegalArgumentException ha a felhasználónév már foglalt
     * @throws IOException ha a mentés sikertelen
     */
    public synchronized void register(String username, String passwordHash)
            throws IOException {
        boolean exists = users.stream()
                .anyMatch(u -> u.getUsername().equals(username));

        if (exists) {
            throw new IllegalArgumentException("A felhasználónév már foglalt: " + username);
        }

        User newUser = new User(username, passwordHash);
        users.add(newUser);
        repository.save(newUser);
    }

    /**
     * Ellenőrzi a bejelentkezési adatokat.
     *
     * @param username a felhasználónév
     * @param passwordHash a jelszó hash-elt értéke
     * @return a felhasználó objektum ha sikeres
     * @throws IllegalArgumentException ha hibás az azonosító vagy a jelszó
     */
    public synchronized User login(String username, String passwordHash) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username)
                        && u.getPasswordHash().equals(passwordHash))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Hibás felhasználónév vagy jelszó."));
    }

    /**
     * Létrehoz egy új chatet a felhasználónak.
     *
     * @param username a felhasználó neve
     * @param title az új chat címe
     * @return a létrehozott chat
     * @throws IOException ha a mentés sikertelen
     */
    public synchronized Chat createChat(String username, String title) throws IOException {
        User user = findUser(username);
        Chat chat = new Chat(title);
        user.addChat(chat);
        repository.save(user);
        return chat;
    }

    /**
     * Törli a megadott chatet a felhasználótól.
     *
     * @param username a felhasználó neve
     * @param chatId a törlendő chat UUID-ja
     * @throws IOException ha a mentés sikertelen
     * @throws IllegalArgumentException ha a chat nem található
     */
    public synchronized void deleteChat(String username, String chatId) throws IOException {
        User user = findUser(username);
        boolean removed = user.removeChat(chatId);
        if (!removed) {
            throw new IllegalArgumentException("Chat nem található: " + chatId);
        }
        repository.save(user);
    }

    /**
     * Hozzáad egy üzenetet a megadott chathez.
     *
     * @param username a felhasználó neve
     * @param chatId a chat UUID-ja
     * @param message az új üzenet
     * @throws IOException ha a mentés sikertelen
     * @throws IllegalArgumentException ha a chat nem található
     */
    public synchronized void addMessage(String username, String chatId, Message message)
            throws IOException {
        User user = findUser(username);
        Chat chat = user.findChat(chatId);
        if (chat == null) {
            throw new IllegalArgumentException("Chat nem található: " + chatId);
        }
        chat.addMessage(message);
        repository.save(user);
    }

    /**
     * Visszaadja a felhasználó chat listáját.
     *
     * @param username a felhasználó neve
     * @return a chatек listája
     */
    public synchronized List<Chat> getChats(String username) {
        return findUser(username).getChats();
    }

    /**
     * Megkeres egy felhasználót felhasználónév alapján.
     *
     * @param username a keresett felhasználónév
     * @return a felhasználó objektum
     * @throws IllegalArgumentException ha nem találja
     */
    private User findUser(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Felhasználó nem található: " + username));
    }
}
