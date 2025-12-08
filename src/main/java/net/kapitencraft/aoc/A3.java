package net.kapitencraft.aoc;

import net.kapitencraft.util.Pair;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

public class A3 {

    public static void main(String[] args) throws IOException {
        File file = new File("assets/input3.txt");

        Stream<String> content = new BufferedReader(new FileReader(file)).lines();
        List<String> split = content.toList();
        int v = 0;
        for (String s : split) {
            int length = s.length();
            Pair<Integer, Integer> p = getNumber(0, length - 1, s);
            v += p.right() * 10 + getNumber(p.left() + 1, length, s).right();
        }
        System.out.println(v);
    }

    private static Pair<Integer, Integer> getNumber(int min, int max, String s) {
        int c = s.charAt(min);
        int idx = min;
        for (int i = min + 1; i < max; i++) {
            if (c < s.charAt(i)) {
                c = s.charAt(i);
                idx = i;
            }
        }
        return Pair.of(idx, c - 48);
    }
}
