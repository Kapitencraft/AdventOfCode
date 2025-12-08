package net.kapitencraft.aoc;

import net.kapitencraft.util.Pair;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class A6B {

    public static void main(String[] args) throws FileNotFoundException {
        File file = new File("assets/input6.txt");

        Stream<String> content = new BufferedReader(new FileReader(file)).lines();
        String[] problems = content.toArray(String[]::new);
        int width = Arrays.stream(problems).mapToInt(String::length).max().orElse(0);
        long total = 0;
        List<Pair<Integer, Integer>> columnData = new ArrayList<>();
        String operations = problems[problems.length - 1];
        {
            int i = 1;
            int idx = 0;
            while (i < operations.length()) {
                if (operations.charAt(i) != ' ') {
                    columnData.add(Pair.of(idx, i - idx - 1));
                    idx = i;
                }
                i++;
            }
            columnData.add(Pair.of(idx, width - idx));
        }
        System.out.println(columnData);
        for (Pair<Integer, Integer> columnDatum : columnData) {
            List<Integer> values = new ArrayList<>();
            for (int j = columnDatum.right() - 1; j >= 0; j--) {
                int entry = 0;
                for (int i = 0; i < problems.length - 1; i++) {
                    if (problems[i].length() > j + columnDatum.left()) {
                        char c = problems[i].charAt(j + columnDatum.left());
                        if (c != ' ') {
                            entry *= 10;
                            entry += c - 48;
                        }
                    }
                }
                values.add(entry);
            }
            LongStream stream = values.stream().mapToLong(Integer::longValue);
            long value = switch (problems[problems.length - 1].charAt(columnDatum.left())) {
                case '+' -> stream.sum();
                case '*' -> stream.reduce((left, right) -> left * right).orElse(0);
                default -> throw new IllegalArgumentException("unknown operator" + problems[problems.length - 1].charAt(columnDatum.left()));
            };
            total += value;
        }
        System.out.println(total);
    }
}
