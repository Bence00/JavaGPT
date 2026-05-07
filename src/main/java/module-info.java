module hu.ppke.javagpt_javafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires ollama4j;
    requires java.net.http;
    requires org.jsoup;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens hu.ppke.javagpt_javafx to javafx.fxml;
    exports hu.ppke.javagpt_javafx;

    opens hu.ppke.javagpt_javafx.model to com.google.gson;
    opens hu.ppke.javagpt_javafx.protocol to com.google.gson;
    opens hu.ppke.javagpt_javafx.repository to com.google.gson;

    exports hu.ppke.javagpt_javafx.model;
    exports hu.ppke.javagpt_javafx.server;
    exports hu.ppke.javagpt_javafx.client;
    exports hu.ppke.javagpt_javafx.protocol;
    exports hu.ppke.javagpt_javafx.repository;
    exports hu.ppke.javagpt_javafx.util;
}
