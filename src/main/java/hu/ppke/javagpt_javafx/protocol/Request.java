package hu.ppke.javagpt_javafx.protocol;

/**
 * A kliens által küldött kérést reprezentálja.
 * Minden kérésnek van egy action mezője, a többi mező
 * az adott művelettől függően lehet null.
 * Statikus factory metódusokkal hozható létre — így egyértelmű melyik mezők kellenek.
 */
public class Request {

    private String action;
    private String username;
    private String password;
    private String chatId;
    private String title;
    private String content;

    private Request(String action) {
        this.action = action;
    }

    public static Request register(String username, String password) {
        Request r = new Request("REGISTER");
        r.username = username;
        r.password = password;
        return r;
    }

    public static Request login(String username, String password) {
        Request r = new Request("LOGIN");
        r.username = username;
        r.password = password;
        return r;
    }

    public static Request getChats() {
        return new Request("GET_CHATS");
    }

    public static Request createChat(String title) {
        Request r = new Request("CREATE_CHAT");
        r.title = title;
        return r;
    }

    public static Request deleteChat(String chatId) {
        Request r = new Request("DELETE_CHAT");
        r.chatId = chatId;
        return r;
    }

    public static Request sendMessage(String chatId, String content) {
        Request r = new Request("SEND_MESSAGE");
        r.chatId = chatId;
        r.content = content;
        return r;
    }

    public String getAction() { return action; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getChatId() { return chatId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
}
