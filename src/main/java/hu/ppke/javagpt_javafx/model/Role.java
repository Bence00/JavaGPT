package hu.ppke.javagpt_javafx.model;

/**
 * Az üzenet küldőjének szerepköre.
 * USER: a bejelentkezett felhasználó üzenete.
 * ASSISTANT: az LLM modell válasza.
 */
public enum Role {
    USER,
    ASSISTANT,
    ERROR
}
