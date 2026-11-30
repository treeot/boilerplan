import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        IO.println("Welcome to BoilerPlan, an assignment tracker.");

        Planner planner = new Planner();

        // Load saved assignments so they carry over between runs
        if (Files.exists(Path.of("assignments.csv"))) {
            for (Assignment a : Storage.load("assignments.csv")) {
                planner.add(a);
            }
        }

        boolean running = true;
        while (running) {
            IO.println("\nWhat would you like to do?");
            IO.println("  1. Add an assignment");
            IO.println("  2. Mark an assignment done / not done");
            IO.println("  3. Edit an assignment");
            IO.println("  4. Delete an assignment");
            IO.println("  5. Show all assignments");
            IO.println("  6. Show unfinished only");
            IO.println("  7. Import from Brightspace");
            IO.println("  8. Save and quit");
            String choice = IO.readln("Choose 1-8: ");

            switch (choice.trim()) {
                case "1" -> addAssignment(planner);
                case "2" -> toggleDone(planner);
                case "3" -> editAssignment(planner);
                case "4" -> deleteAssignment(planner);
                case "5" -> showAssignments(planner, false);
                case "6" -> showAssignments(planner, true);
                case "7" -> importFromBrightspace(planner);
                case "8" -> running = false;
                default -> IO.println("Please enter a number from 1 to 8.");
            }
        }

        Storage.save(planner.getAssignments(), "assignments.csv");
        CalendarExport.save(planner.getAssignments(), "my-assignments.ics");
        IO.println("\nSaved to assignments.csv and exported to my-assignments.ics. Bye!");
    }

    static void addAssignment(Planner planner) {
        String name = IO.readln("Name: ");
        if (name.isBlank()) {
            IO.println("Cancelled.");
            return;
        }
        String date = IO.readln("Due date (YYYY-MM-DD): ");
        try {
            Assignment assignment = new Assignment(name, LocalDate.parse(date.trim()));
            // Skip it if we already have one with the same name and date
            if (planner.contains(assignment)) {
                IO.println("You already have that assignment.");
                return;
            }
            planner.add(assignment);
            IO.println("Added " + name + ".");
        } catch (DateTimeParseException e) {
            // A bad date would crash LocalDate.parse, so catch it and skip the add
            IO.println("That date isn't in YYYY-MM-DD form, so nothing was added.");
        }
    }

    static void toggleDone(Planner planner) {
        List<Assignment> sorted = planner.getSortedByDueDate();
        if (sorted.isEmpty()) {
            IO.println("No assignments yet.");
            return;
        }
        showAssignments(planner, false);
        int index = chooseIndex(planner, sorted, IO.readln("Number to flip: "));
        if (index < 0) {
            IO.println("That isn't a valid number from the list.");
            return;
        }
        Assignment a = planner.getAssignments().get(index);
        if (a.isDone()) {
            a.markNotDone();
            IO.println("Marked not done.");
        } else {
            a.markDone();
            IO.println("Marked done.");
        }
    }

    static void editAssignment(Planner planner) {
        List<Assignment> sorted = planner.getSortedByDueDate();
        if (sorted.isEmpty()) {
            IO.println("No assignments yet.");
            return;
        }
        showAssignments(planner, false);
        int index = chooseIndex(planner, sorted, IO.readln("Number to edit: "));
        if (index < 0) {
            IO.println("That isn't a valid number from the list.");
            return;
        }
        Assignment a = planner.getAssignments().get(index);

        String newName = IO.readln("New name (press enter to keep \"" + a.getName() + "\"): ");
        if (!newName.isBlank()) {
            a.setName(newName);
        }

        String newDate = IO.readln("New due date (press enter to keep " + a.getDueDate() + "): ");
        if (!newDate.isBlank()) {
            try {
                a.setDueDate(LocalDate.parse(newDate.trim()));
            } catch (DateTimeParseException e) {
                IO.println("That date isn't in YYYY-MM-DD form, so the date was left unchanged.");
            }
        }
        IO.println("Updated.");
    }

    static void deleteAssignment(Planner planner) {
        List<Assignment> sorted = planner.getSortedByDueDate();
        if (sorted.isEmpty()) {
            IO.println("No assignments yet.");
            return;
        }
        showAssignments(planner, false);
        int index = chooseIndex(planner, sorted, IO.readln("Number to delete: "));
        if (index < 0) {
            IO.println("That isn't a valid number from the list.");
            return;
        }
        String name = planner.getAssignments().get(index).getName();
        String confirm = IO.readln("Delete \"" + name + "\"? (y/n): ");
        if (!confirm.trim().equalsIgnoreCase("y")) {
            IO.println("Kept it.");
            return;
        }
        planner.remove(index);
        IO.println("Deleted " + name + ".");
    }

    static void importFromBrightspace(Planner planner) {
        String url = IO.readln("Paste a Brightspace calendar link (or press enter for a local brightspace.ics): ");
        try {
            List<Assignment> imported;
            if (!url.isBlank()) {
                imported = BrightspaceImport.loadFromUrl(url.trim());
            } else if (Files.exists(Path.of("brightspace.ics"))) {
                imported = BrightspaceImport.load("brightspace.ics");
            } else {
                IO.println("No link given and no brightspace.ics found.");
                return;
            }
            int added = 0;
            for (Assignment a : imported) {
                // Skip ones we already have so re-importing doesn't make duplicates
                if (!planner.contains(a)) {
                    planner.add(a);
                    added++;
                }
            }
            IO.println("Imported " + added + " new assignments (skipped " + (imported.size() - added) + " already on the list).");
        } catch (Exception e) {
            // A bad link or no internet throws, so catch it instead of crashing the app
            IO.println("Couldn't import from Brightspace (" + e.getMessage() + ").");
        }
    }

    static void showAssignments(Planner planner, boolean unfinishedOnly) {
        List<Assignment> sorted = planner.getSortedByDueDate();
        if (sorted.isEmpty()) {
            IO.println("No assignments yet.");
            return;
        }
        IO.println("\nYour assignments, soonest first:");
        for (int i = 0; i < sorted.size(); i++) {
            Assignment a = sorted.get(i);
            if (unfinishedOnly && a.isDone()) {
                continue;
            }
            // Keep the number tied to the full list so picking by number still works after filtering
            String line = (i + 1) + ". " + a;
            if (!a.isDone()) {
                line += "  " + dueLabel(a.getDueDate());
            }
            IO.println(line);
        }
    }

    // A short "how far away is this" label for an unfinished assignment
    static String dueLabel(LocalDate dueDate) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
        if (days < 0) {
            return "[OVERDUE - " + (-days) + " days ago]";
        } else if (days == 0) {
            return "[due today]";
        } else {
            return "[in " + days + " days]";
        }
    }

    // Turn the number the user typed into the matching spot in the planner's own list
    static int chooseIndex(Planner planner, List<Assignment> sorted, String input) {
        try {
            int number = Integer.parseInt(input.trim());
            if (number < 1 || number > sorted.size()) {
                return -1;
            }
            Assignment chosen = sorted.get(number - 1);
            return planner.getAssignments().indexOf(chosen);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
