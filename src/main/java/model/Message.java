package model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Egyetlen üzenetet reprezental egy chaten belül.
 * Tartalmazza az üzenet egyedi azonosítóját, a küldő szerepkörét,
 * a szöveges tartalmat és a küldés időpontját.
 */
public class Message {

    private String id;
    private Role role;
    private String content;
    private LocalDateTime timestamp;

    /** GSON deserializáláshoz szükséges. */
    private Message() { this(Role.USER, ""); }

    /**
     * Új üzenetet hoz létre automatikusan generált UUID-val és aktuális időbélyeggel.
     *
     * @param role    az üzenet küldőjének szerepköre (USER vagy ASSISTANT)
     * @param content az üzenet szöveges tartalma
     */
    public Message(Role role, String content) {
        this.id = UUID.randomUUID().toString();
        this.role = role;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() { return id; }
    public Role getRole() { return role; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "[" + role + "] " + content;
    }
}
