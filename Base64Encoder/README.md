# Base64 Encoder

A from-scratch Base64 encoder implemented in Java without using `java.util.Base64`. It converts UTF-8 input bytes into 8-bit binary sequences, splits them into 6-bit groups, maps each group to the Base64 alphabet, and appends `=` padding as needed.

## How to Compile and Run

```bash
javac Base64Encoder.java
java Base64Encoder