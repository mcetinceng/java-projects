# GPA Calculator

A Java utility that reads courses, ECTS credits, and weighted exam scores from a text file, converts numeric averages into letter grades (`A1–F3`), and computes the weighted GPA.

## Input Format
Each non-empty line follows:
```text
CourseCode,ECTS,Score1/Weight1,Score2/Weight2,...
```

## How to Compile and Run

```bash
javac GPACalculator.java
java GPACalculator input.txt