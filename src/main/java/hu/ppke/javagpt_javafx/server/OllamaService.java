package hu.ppke.javagpt_javafx.server;

import io.github.ollama4j.OllamaAPI;
import io.github.ollama4j.models.chat.OllamaChatMessage;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatRequestBuilder;
import io.github.ollama4j.models.chat.OllamaChatResult;
import hu.ppke.javagpt_javafx.model.Message;
import hu.ppke.javagpt_javafx.model.Role;

import java.util.ArrayList;
import java.util.List;

/**
 * Az Ollama LLM modellel való kommunikációért felelős osztály.
 * Az Ollama4j könyvtárat használja a prompt elküldéséhez és a válasz fogadásához.
 */
public class OllamaService {

    private static final String MODEL = "qwen2.5:7b-instruct";
    private static final String HOST = "http://localhost:11434";

    private final OllamaAPI api;

    public OllamaService() {
        this.api = new OllamaAPI(HOST);
        this.api.setRequestTimeoutSeconds(120);
    }

    /**
     * Elküldi a chat előzményeket és az új promptot az Ollama modellnek,
     * majd visszaadja a modell válaszát.
     *
     * @param history az eddigi üzenetek listája (kontextusnak)
     * @param prompt  az új felhasználói üzenet
     * @return a modell szöveges válasza
     * @throws Exception ha az Ollama nem elérhető vagy hiba történt
     */
    public String chat(List<Message> history, String prompt) throws Exception {
        List<OllamaChatMessage> messages = new ArrayList<>();

        // előzmények átkonvertálása Ollama4j formátumba
        for (Message msg : history) {
            OllamaChatMessageRole ollamaRole = msg.getRole() == Role.USER
                    ? OllamaChatMessageRole.USER
                    : OllamaChatMessageRole.ASSISTANT;
            messages.add(new OllamaChatMessage(ollamaRole, msg.getContent()));
        }

        // az új prompt hozzáadása
        messages.add(new OllamaChatMessage(OllamaChatMessageRole.USER, prompt));

        OllamaChatRequest request = OllamaChatRequestBuilder.getInstance(MODEL)
                .withMessages(messages)
                .build();

        OllamaChatResult result = api.chat(request);
        List<OllamaChatMessage> responseHistory = result.getChatHistory();
        return responseHistory.get(responseHistory.size() - 1).getContent();
    }
}
