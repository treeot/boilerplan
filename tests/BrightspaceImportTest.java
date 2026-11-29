import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class BrightspaceImportTest {

    public static void main(String[] args) throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            PRODID:-//Desire2Learn//Brightspace//EN
            BEGIN:VEVENT
            UID:1@brightspace
            DTSTAMP:20261101T120000Z
            SUMMARY:Math HW
            DTSTART:20261110T235900
            END:VEVENT
            BEGIN:VEVENT
            UID:2@brightspace
            DTSTAMP:20261101T120000Z
            SUMMARY:English Essay
            DTSTART;VALUE=DATE:20261120
            END:VEVENT
            END:VCALENDAR
            """;

        Path file = Files.createTempFile("brightspace", ".ics");
        Files.writeString(file, ics);

        List<Assignment> imported = BrightspaceImport.load(file.toString());

        check("imports both events", imported.size() == 2);
        check("reads the summary as the name", imported.get(0).getName().equals("Math HW"));
        check("reads a datetime due date", imported.get(0).getDueDate().equals(LocalDate.of(2026, 11, 10)));
        check("reads a date-only due date", imported.get(1).getDueDate().equals(LocalDate.of(2026, 11, 20)));
        check("imported assignments start not done", imported.get(0).isDone() == false);

        Files.deleteIfExists(file);
    }

    static void check(String label, boolean passed) {
        IO.println((passed ? "PASS" : "FAIL") + ": " + label);
    }
}
