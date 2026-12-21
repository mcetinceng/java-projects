import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

public class Base64Encoder {
    // function to convert decimal to 8-bit binary
    static StringBuilder decToBinary(int n) {
        int[] binaryNum = new int[8];

        int i = 0;
        while (n > 0) {
            binaryNum[i] = n % 2;
            n = n / 2;
            i++;
        }
        StringBuilder res = new StringBuilder(8);
        for (int j = i - 1; j >= 0; j--) {
            res.append(binaryNum[j]);
        }
        if (res.length() < 8) {
            int add = 8 - res.length();
            StringBuilder zeros = new StringBuilder(add);
            for (int a = 0; a < add; a++) {
                zeros.append("0");
            }
            res.insert(0, zeros);
        }
        return res;
    }

    static StringBuilder encode(StringBuilder x) {
        final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        if (x.length() % 6 != 0) {
            int padZeros = 6 - (x.length() % 6);
            StringBuilder zeros = new StringBuilder(padZeros);
            for (int c = 0; c < padZeros; c++) {
                zeros.append("0");
            }
            x.append(zeros);
        }

        ArrayList<String> arr = new ArrayList<>();
        for (int d = 0; d < x.length(); d++) {
            if ((d + 1) % 6 == 0) {
                StringBuilder sub = new StringBuilder(x.subSequence(d - 5, d + 1));
                arr.add(String.valueOf(sub));
            }
        }

        ArrayList<Character> ca = new ArrayList<>();
        for (int e = 0; e < arr.size(); e++) {
            char[] charArr = arr.get(e).toCharArray();
            int k = 0;
            int total = 0;
            for (int f = charArr.length - 1; f >= 0; f--) {
                if (charArr[f] == '1') {
                    total += (int) Math.pow(2, k);
                }
                k++;
            }
            ca.add(ALPHABET.charAt(total));
        }

        StringBuilder lastS = new StringBuilder();
        for (int g = 0; g < ca.size(); g++) {
            lastS.append(ca.get(g));
        }

        if (x.length() % 24 != 0) {
            int equalS = (24 - (x.length() % 24)) / 6;
            for (int h = 0; h < equalS; h++) {
                lastS.append("=");
            }
        }

        return lastS;
    }

    public static void main(String[] args) {
        StringBuilder full = new StringBuilder();
        Scanner s = new Scanner(System.in);
        System.out.print("Enter text to encode: ");
        String s1 = s.nextLine();
        s.close();

        byte[] bytes = s1.getBytes(StandardCharsets.UTF_8);
        for (int b = 0; b < bytes.length; b++) {
            full.append(decToBinary(bytes[b] & 0xFF));
        }
        System.out.println(encode(full));
    }
}