import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Planner {
    private List<Assignment> assignments = new ArrayList<>();

    public void add(Assignment assignment) {
        assignments.add(assignment);
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public void markDone(int index) {
        assignments.get(index).markDone();
    }

    public void remove(int index) {
        assignments.remove(index);
    }

    // Two assignments count as the same if the name and due date match
    public boolean contains(Assignment assignment) {
        for (Assignment a : assignments) {
            if (a.getName().equals(assignment.getName()) && a.getDueDate().equals(assignment.getDueDate())) {
                return true;
            }
        }
        return false;
    }

    public List<Assignment> getSortedByDueDate() {
        // Sorting changes the list, so copy it to keep the original order
        List<Assignment> sorted = new ArrayList<>(assignments);
        sorted.sort(Comparator.comparing(Assignment::getDueDate));
        return sorted;
    }
}
