import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class CalendarExportTest {

    public static void main(String[] args) throws Exception {
        Planner planner = new Planner();
        planner.add(new Assignment("Math HW", LocalDate.of(2026, 11, 10)));
        planner.add(new Assignment("English Essay", LocalDate.of(2026, 11, 20)));

        Path file = Files.createTempFile("export", ".ics");
        CalendarExport.save(planner.getAssignments(), file.toString());

        // Check if the file is valid by having the importer read it back.
        List<Assignment> reloaded = BrightspaceImport.load(file.toString());

        check("exports every assignment", reloaded.size() == 2);
        check("keeps the name", reloaded.get(0).getName().equals("Math HW"));
        check("keeps the due date", reloaded.get(0).getDueDate().equals(LocalDate.of(2026, 11, 10)));
        check("keeps the second assignment", reloaded.get(1).getName().equals("English Essay"));

        Files.deleteIfExists(file);
    }

    static void check(String label, boolean passed) {
        IO.println((passed ? "PASS" : "FAIL") + ": " + label);
    }
}
