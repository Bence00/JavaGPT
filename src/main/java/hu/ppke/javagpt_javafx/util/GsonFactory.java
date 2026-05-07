package hu.ppke.javagpt_javafx.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Közös Gson példányt gyárt a LocalDateTime TypeAdapterrel.
 * Azért szükséges, hogy minden osztály ugyanazt a konfigurációt használja.
 */
public class GsonFactory {

    private GsonFactory() {}

    /** Hálózati kommunikációhoz — egy sorban, tömör JSON. */
    public static Gson create() {
        return new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    /** Fájlba mentéshez — olvasható, formázott JSON. */
    public static Gson createPretty() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    private static class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            out.value(value.toString());
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            return LocalDateTime.parse(in.nextString());
        }
    }
}
