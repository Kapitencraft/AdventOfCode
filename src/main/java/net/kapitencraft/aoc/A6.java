package net.kapitencraft.aoc;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class A6 {

    public static void main(String[] args) throws FileNotFoundException {
        File file = new File("assets/input6.txt");

        Stream<String> content = new BufferedReader(new FileReader(file)).lines();
        String[][] problems = content.map(s -> s.split("\\s+")).toArray(String[][]::new);
        long total = 0;
        for (int x = 0; x < problems[0].length; x++) {
            List<String> problem = new ArrayList<>();

            for (int y = 0; y < problems.length - 1; y++) {
                problem.add(problems[y][x]);
            }
            LongStream stream = problem.stream().mapToLong(Long::parseLong);
            long value = switch (problems[problems.length - 1][x]) {
                case "+" -> stream.sum();
                case "*" -> stream.reduce((left, right) -> left * right).orElse(0);
                default -> throw new IllegalArgumentException("unknown operator" + problems[problems.length - 1][x]);
            };
            System.out.println(value);
            total += value;
        }
        System.out.println(total);
    }
}
