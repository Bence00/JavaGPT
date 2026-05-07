package hu.ppke.javagpt_javafx.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Egy teljes csevegést (chat session) reprezentál.
 * Tartalmaz egy egyedi UUID azonosítót, egy címet,
 * és az időrendben tárolt üzenetek listáját.
 */
public class Chat {

    private String id;
    private String title;
    private List<Message> messages;

    /** GSON deserializáláshoz szükséges. */
    private Chat() { this(""); }

    /**
     * Új chatet hoz létre automatikusan generált UUID-val.
     *
     * @param title a chat neve, amit a felhasználó lát a listában
     */
    public Chat(String title) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.messages = new ArrayList<>();
    }

    /**
     * Hozzáad egy üzenetet a chat végéhez.
     *
     * @param message az új üzenet
     */
    public void addMessage(Message message) {
        messages.add(message);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    /**
     * Az üzenetlista csak olvasható nézetét adja vissza,
     * hogy kívülről ne lehessen közvetlenül módosítani.
     *
     * @return az üzenetek módosíthatatlan listája
     */
    public List<Message> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    @Override
    public String toString() {
        return "Chat{id='" + id + "', title='" + title + "', messages=" + messages.size() + "}";
    }
}
