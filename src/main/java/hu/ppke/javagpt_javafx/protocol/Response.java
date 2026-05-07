package hu.ppke.javagpt_javafx.protocol;

/**
 * A szerver által küldött választ reprezentálja.
 * Mindig tartalmaz egy státuszt (OK vagy ERROR),
 * és opcionálisan adatot vagy hibaüzenetet.
 */
public class Response {

    public static final String OK = "OK";
    public static final String ERROR = "ERROR";

    private String status;
    private String message;
    private Object data;

    private Response() {}

    //factory method pattern
    /**
     * Sikeres választ hoz létre, opcionális adattal.
     *
     * @param data a visszaküldött adat (lehet null)
     */
    public static Response ok(Object data) {
        Response r = new Response();
        r.status = OK;
        r.data = data;
        return r;
    }

    /**
     * Hibás választ hoz létre hibaüzenettel.
     *
     * @param message a hibaüzenet
     */
    public static Response error(String message) {
        Response r = new Response();
        r.status = ERROR;
        r.message = message;
        return r;
    }

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public Object getData() { return data; }
    public boolean isOk() { return OK.equals(status); }
}
