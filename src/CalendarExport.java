import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CalendarExport {

    public static void save(List<Assignment> assignments, String path) throws IOException {
        DateTimeFormatter dateFormat = DateTimeFormatter.BASIC_ISO_DATE;
        // Calendars want a timestamp in UTC, so get the current time in UTC and format it as a string
        String stamp = ZonedDateTime.now(ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'"));

        StringBuilder out = new StringBuilder();
        out.append("BEGIN:VCALENDAR\n");
        out.append("VERSION:2.0\n");
        out.append("PRODID:-//BoilerPlan//EN\n");
        for (Assignment a : assignments) {
            out.append("BEGIN:VEVENT\n");
            // Each event needs a unique id, so use the name and date
            out.append("UID:").append(a.getName().replace(" ", "-")).append("-").append(a.getDueDate()).append("@boilerplan\n");
            out.append("DTSTAMP:").append(stamp).append("\n");
            out.append("SUMMARY:").append(a.getName()).append("\n");
            out.append("DTSTART;VALUE=DATE:").append(a.getDueDate().format(dateFormat)).append("\n");
            out.append("END:VEVENT\n");
        }
        out.append("END:VCALENDAR\n");

        Files.writeString(Path.of(path), out.toString());
    }
}
