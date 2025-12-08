package net.kapitencraft.aoc;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class A2 {

    public static void main(String[] args) throws IOException {
        File file = new File("assets/input2.txt");

        String content = new BufferedReader(new FileReader(file)).readLine();
        String[] split = content.split(",");
        long amount = 0;
        for (String s : split) {
            String[] range = s.split("-");
            long min = Long.parseLong(range[0]);
            long max = Long.parseLong(range[1]);
            for (long i = min; i <= max; i++) {
                if (isRepetitiveAnySize(i)) {
                    System.out.println(i);
                    amount += i;
                }
            }
        }
        System.out.println(amount);
    }

    private static List<Integer> getDividers(int v) {
        if (v == 1) return List.of();
        List<Integer> dividers = new ArrayList<>();
        if ((v & 1) == 0) dividers.add(2);
        for (int i = 3; i <= v; i++) {
            if (v % i == 0) dividers.add(i);
        }
        return dividers;
    }

    private static boolean isRepetitive(long i) {
        String s = String.valueOf(i);
        if ((s.length() & 1) != 0) return false;
        int section = s.length() / 2;
        for (int j = 0; j < section; j++) {
            for (int k = 1; k < section; k++) {
                if (s.charAt(j) != s.charAt(j + k * section)) return false;
            }
        }
        return true;
    }

    private static boolean isRepetitiveAnySize(long i) {
        String s = String.valueOf(i);
        List<Integer> sizes = getDividers(s.length());
        s: for (int size : sizes) {
            int section = s.length() / size;
            for (int j = 0; j < section; j++) {
                for (int k = 1; k < (s.length() / section); k++) {
                    if (s.charAt(j) != s.charAt(j + k * section)) continue s;
                }
            }
            return true;
        }
        return false;
    }
}
