package server;

import com.google.gson.Gson;
import util.GsonFactory;
import util.PasswordUtil;
import model.Chat;
import model.Message;
import model.Role;
import protocol.Request;
import protocol.Response;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Egy csatlakozott kliens kezeléséért felelős osztály.
 * Minden klienspéldányhoz egy új szálban fut.
 * JSON alapú protokollon kommunikál a klienssel.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final UserService userService;
    private final OllamaService ollamaService;
    private final Gson gson;

    private String loggedInUser = null; // az aktuálisan bejelentkezett user

    /**
     * @param socket        a kliens socketje
     * @param userService   a közös üzleti logika réteg
     * @param ollamaService az LLM kommunikációs réteg
     */
    public ClientHandler(Socket socket, UserService userService, OllamaService ollamaService) {
        this.socket = socket;
        this.userService = userService;
        this.ollamaService = ollamaService;
        this.gson = GsonFactory.create();
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    Request request = gson.fromJson(line, Request.class);
                    Response response = handle(request);
                    out.println(gson.toJson(response));
                } catch (Exception e) {
                    out.println(gson.toJson(Response.error("Hibás kérés.")));
                }
            }
        } catch (IOException e) {
            System.out.println("Kliens lecsatlakozott: " + socket.getInetAddress());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    /**
     * Feldolgozza a beérkező kérést és visszaad egy választ.
     *
     * @param request a kliens kérése
     * @return a szerver válasza
     */
    private Response handle(Request request) {
        try {
            if (request.getAction() == null) return Response.error("Hiányzó action mező.");
            switch (request.getAction()) {
                case "REGISTER":
                    return handleRegister(request);
                case "LOGIN":
                    return handleLogin(request);
                case "GET_CHATS":
                    return handleGetChats();
                case "CREATE_CHAT":
                    return handleCreateChat(request);
                case "DELETE_CHAT":
                    return handleDeleteChat(request);
                case "SEND_MESSAGE":
                    return handleSendMessage(request);
                default:
                    return Response.error("Ismeretlen művelet: " + request.getAction());
            }
        } catch (IllegalArgumentException e) {
            return Response.error(e.getMessage());
        } catch (IOException e) {
            return Response.error("Szerver hiba, próbáld újra.");
        }
    }

    private Response handleRegister(Request request) throws IOException {
        if (request.getUsername() == null || request.getPassword() == null) {
            return Response.error("Felhasználónév és jelszó kötelező.");
        }
        userService.register(request.getUsername(), PasswordUtil.hash(request.getPassword()));
        return Response.ok(null);
    }

    private Response handleLogin(Request request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return Response.error("Felhasználónév és jelszó kötelező.");
        }
        userService.login(request.getUsername(), PasswordUtil.hash(request.getPassword()));
        loggedInUser = request.getUsername();
        return Response.ok(null);
    }

    private Response handleGetChats() {
        if (loggedInUser == null) return Response.error("Nem vagy bejelentkezve.");
        List<Chat> chats = userService.getChats(loggedInUser);
        return Response.ok(chats);
    }

    private Response handleCreateChat(Request request) throws IOException {
        if (loggedInUser == null) return Response.error("Nem vagy bejelentkezve.");
        if (request.getTitle() == null) return Response.error("Cím kötelező.");
        Chat chat = userService.createChat(loggedInUser, request.getTitle());
        return Response.ok(chat);
    }

    private Response handleDeleteChat(Request request) throws IOException {
        if (loggedInUser == null) return Response.error("Nem vagy bejelentkezve.");
        if (request.getChatId() == null) return Response.error("chatId kötelező.");
        userService.deleteChat(loggedInUser, request.getChatId());
        return Response.ok(null);
    }

    private Response handleSendMessage(Request request) throws IOException {
        if (loggedInUser == null) return Response.error("Nem vagy bejelentkezve.");
        if (request.getChatId() == null) return Response.error("chatId kötelező.");
        if (request.getContent() == null) return Response.error("Üzenet tartalma kötelező.");

        // előzmények lekérése a mentés ELŐTT, hogy ne szerepeljen kétszer a prompt
        try {
            List<model.Chat> chats = userService.getChats(loggedInUser);
            model.Chat chat = chats.stream()
                    .filter(c -> c.getId().equals(request.getChatId()))
                    .findFirst()
                    .orElseThrow();

            List<Message> historyBeforePrompt = new ArrayList<>(chat.getMessages());

            // Ollama hívás először — csak sikeres válasz esetén mentünk
            String aiResponse = ollamaService.chat(historyBeforePrompt, request.getContent());

            // felhasználó üzenetének mentése
            Message userMessage = new Message(Role.USER, request.getContent());
            userService.addMessage(loggedInUser, request.getChatId(), userMessage);

            // modell válaszának mentése
            Message assistantMessage = new Message(Role.ASSISTANT, aiResponse);
            userService.addMessage(loggedInUser, request.getChatId(), assistantMessage);

            return Response.ok(aiResponse);
        } catch (Exception e) {
            return Response.error("Modell hiba: " + e.getMessage());
        }
    }
}
