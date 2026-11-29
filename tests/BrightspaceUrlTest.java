import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

public class BrightspaceUrlTest {

    public static void main(String[] args) throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            PRODID:-//Desire2Learn//Brightspace//EN
            BEGIN:VEVENT
            UID:1@brightspace
            DTSTAMP:20261101T120000Z
            SUMMARY:Physics Lab
            DTSTART:20261112T235900
            END:VEVENT
            END:VCALENDAR
            """;

        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/calendar.ics", exchange -> {
            byte[] body = ics.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();

        int port = server.getAddress().getPort();
        String url = "http://localhost:" + port + "/calendar.ics";

        List<Assignment> imported = BrightspaceImport.loadFromUrl(url);

        check("downloads and imports the event", imported.size() == 1);
        check("reads the name from the downloaded calendar", imported.get(0).getName().equals("Physics Lab"));
        check("reads the due date from the downloaded calendar", imported.get(0).getDueDate().equals(LocalDate.of(2026, 11, 12)));

        server.stop(0);
    }

    static void check(String label, boolean passed) {
        IO.println((passed ? "PASS" : "FAIL") + ": " + label);
    }
}
