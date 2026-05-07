package hu.ppke.javagpt_javafx.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Egy regisztrált felhasználót reprezentál.
 * A jelszó soha nem kerül plain text formában tárolásra —
 * csak a hash értéke van eltárolva.
 */
public class User {

    private String username;
    private String passwordHash;
    private List<Chat> chats;

    /** GSON deserializáláshoz szükséges. */
    private User() { this("", ""); }

    /**
     * Új felhasználót hoz létre.
     *
     * @param username     egyedi felhasználónév
     * @param passwordHash a jelszó hash-elt értéke (soha ne adj ide plain text jelszót!)
     */
    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.chats = new ArrayList<>();
    }

    /**
     * Hozzáad egy új chatet a felhasználóhoz.
     *
     * @param chat az új chat session
     */
    public void addChat(Chat chat) {
        chats.add(chat);
    }

    /**
     * Törli a megadott id-jű chatet a felhasználótól.
     *
     * @param chatId a törölni kívánt chat UUID-ja
     * @return true, ha sikerült törölni; false, ha nem találta
     */
    public boolean removeChat(String chatId) {
        return chats.removeIf(c -> c.getId().equals(chatId));
    }

    /**
     * Megkeresi a megadott id-jű chatet.
     *
     * @param chatId a keresett chat UUID-ja
     * @return a chat, vagy null ha nem találja
     */
    public Chat findChat(String chatId) {
        return chats.stream()
                .filter(c -> c.getId().equals(chatId))
                .findFirst()
                .orElse(null);
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public List<Chat> getChats() {
        return Collections.unmodifiableList(chats);
    }

    @Override
    public String toString() {
        return "User{username='" + username + "', chats=" + chats.size() + "}";
    }
}
