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

    opens model to com.google.gson;
    opens protocol to com.google.gson;
    opens repository to com.google.gson;

    exports model;
    exports server;
    exports client;
    exports protocol;
    exports repository;
    exports util;
}
