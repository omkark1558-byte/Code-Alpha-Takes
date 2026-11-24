import java.util.ArrayList;
import java.util.List;

public class Student {
    private final String name;
    private final List<Double> marks = new ArrayList<>();

    public Student(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Double> getMarks() {
        return marks;
    }

    public void addMark(double mark) {
        marks.add(mark);
    }

    public double getAverage() {
        if (marks.isEmpty()) return 0.0;
        double sum = 0;
        for (double m : marks) sum += m;
        return sum / marks.size();
    }

    public double getHighest() {
        double max = Double.NEGATIVE_INFINITY;
        for (double m : marks) if (m > max) max = m;
        return max;
    }

    public double getLowest() {
        double min = Double.POSITIVE_INFINITY;
        for (double m : marks) if (m < min) min = m;
        return min;
    }
}
