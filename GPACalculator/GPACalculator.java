import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

class InvalidGradeException extends Exception {
    public InvalidGradeException(String invalid) {
        super(invalid);
    }
}

class Lecture {
    private String lecName;
    private double grade;
    private double letterGrade;
    private String letG;
    private boolean pass;
    private int ects;

    public Lecture(String lecName, double grade, int ects) throws InvalidGradeException {
        this.lecName = lecName;
        this.ects = ects;
        setLetterGrade(grade);
    }

    public void setLetterGrade(double grade) throws InvalidGradeException {
        this.grade = grade;
        this.pass = true;

        if (grade >= 95 && grade <= 100) { letterGrade = 4.00; letG = "A1"; }
        else if (grade >= 90 && grade < 95) { letterGrade = 3.75; letG = "A2"; }
        else if (grade >= 85 && grade < 90) { letterGrade = 3.50; letG = "A3"; }
        else if (grade >= 80 && grade < 85) { letterGrade = 3.25; letG = "B1"; }
        else if (grade >= 75 && grade < 80) { letterGrade = 3.00; letG = "B2"; }
        else if (grade >= 70 && grade < 75) { letterGrade = 2.75; letG = "B3"; }
        else if (grade >= 65 && grade < 70) { letterGrade = 2.50; letG = "C1"; }
        else if (grade >= 60 && grade < 65) { letterGrade = 2.25; letG = "C2"; }
        else if (grade >= 55 && grade < 60) { letterGrade = 2.00; letG = "C3"; }
        else if (grade >= 50 && grade < 55) { letterGrade = 1.75; letG = "D"; }
        else if (grade < 50 && grade >= 0) { letterGrade = 0.00; letG = "F3"; this.pass = false; }
        else { throw new InvalidGradeException("Invalid grade input, try again!"); }
    }

    public double getLetterGrade() {
        return letterGrade;
    }

    public int getEcts() {
        return ects;
    }

    public boolean isPassed() {
        return pass;
    }

    @Override
    public String toString() {
        return String.format(Locale.ENGLISH, "%-10s | Score: %6.2f | Grade Point: %.2f | Letter: %s",
                lecName, grade, letterGrade, letG);
    }
}

public class GPACalculator {
    public static void main(String[] args) {
        String filePath = args.length > 0 ? args[0] : "input.txt";
        File file = new File(filePath);
        if (!file.exists() && args.length == 0) {
            file = new File("src/input.txt");
        }

        List<Lecture> lectureList = new ArrayList<>();

        try (Scanner scan = new Scanner(file, "UTF-8")) {
            while (scan.hasNextLine()) {
                String line = scan.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] row = line.split(",");
                if (row.length < 3) {
                    throw new InvalidGradeException("Invalid row format: " + line);
                }

                double total = 0;
                double percentageTotal = 0;
                for (int i = 2; i < row.length; i++) {
                    String[] gradePercentage = row[i].trim().split("/");
                    if (gradePercentage.length != 2) {
                        throw new InvalidGradeException("Invalid grade/weight format: " + row[i]);
                    }
                    double grade = Double.parseDouble(gradePercentage[0].trim());
                    double percentage = Double.parseDouble(gradePercentage[1].trim());
                    total += grade * percentage;
                    percentageTotal += percentage;
                }

                if (percentageTotal <= 0) {
                    throw new InvalidGradeException("Total weight must be greater than 0 for: " + row[0]);
                }

                int ects = Integer.parseInt(row[1].trim());
                double avg = total / percentageTotal;
                Lecture currentLec = new Lecture(row[0].trim(), avg, ects);
                lectureList.add(currentLec);
            }

            System.out.println(calculateGPA(lectureList));
            for (Lecture lec : lectureList) {
                System.out.println(lec.toString());
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error: Input file not found. Make sure input.txt is in the working directory or pass a file path as an argument.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static String calculateGPA(List<Lecture> lectureList) {
        double total = 0;
        double totalEcts = 0;
        for (Lecture lec : lectureList) {
            total += lec.getLetterGrade() * lec.getEcts();
            totalEcts += lec.getEcts();
        }
        double gpa = totalEcts > 0 ? (total / totalEcts) : 0.0;
        return String.format(Locale.ENGLISH, "GPA: %.2f", gpa);
    }
}