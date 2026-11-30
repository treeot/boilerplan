import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Component;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.util.CompatibilityHints;

public class BrightspaceImport {

    // Brightspace files can be messy so let iCal4j be less strict
    static {
        CompatibilityHints.setHintEnabled(CompatibilityHints.KEY_RELAXED_PARSING, true);
        CompatibilityHints.setHintEnabled(CompatibilityHints.KEY_RELAXED_VALIDATION, true);
    }

    public static List<Assignment> load(String path) throws Exception {
        try (InputStream in = new FileInputStream(path)) {
            return parse(in);
        }
    }

    public static List<Assignment> loadFromUrl(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        // Wrap the text in a stream since iCal4j reads from a stream, not a string
        try (InputStream in = new ByteArrayInputStream(response.body().getBytes(StandardCharsets.UTF_8))) {
            return parse(in);
        }
    }

    private static List<Assignment> parse(InputStream in) throws Exception {
        List<Assignment> assignments = new ArrayList<>();
        Calendar calendar = new CalendarBuilder().build(in);
        for (Component component : calendar.getComponents(Component.VEVENT)) {
            VEvent event = (VEvent) component;
            String name = event.getSummary().getValue();
            String start = event.getStartDate().getValue();
            // The timestamp may have a time in it, so just grab the first 8 chars which is the date
            LocalDate dueDate = LocalDate.parse(start.substring(0, 8), DateTimeFormatter.BASIC_ISO_DATE);
            assignments.add(new Assignment(name, dueDate));
        }
        return assignments;
    }
}
