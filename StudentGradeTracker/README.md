# CodeAlpha_StudentGradeTracker

Console-based Java program to track student marks (CodeAlpha Java Internship - Task 1).

## Features
- Store students and their marks using `ArrayList<Student>`
- Input validation (marks must be between 0 and 100, no crash on bad input)
- Per-student average, plus class average, highest and lowest score
- Formatted summary report

## Files
- `Student.java` - data model (name, list of marks, average/highest/lowest)
- `Main.java` - menu, input handling, calculations, report

## Run
```bash
javac Student.java Main.java
java Main
```

## Edge cases tested
- Empty list (report shows "No student data available.")
- Single student
- Marks of exactly 0 and 100
- Invalid input (text, negative, >100, empty name)
