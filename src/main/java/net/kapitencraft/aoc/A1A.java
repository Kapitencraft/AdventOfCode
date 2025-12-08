package net.kapitencraft.aoc;

import java.io.*;
import java.util.*;
import java.util.stream.Stream;

public class A1A {
    public static void main(String[] args) throws FileNotFoundException {
        File file = new File("assets/input1.txt");

        Stream<String> content = new BufferedReader(new FileReader(file)).lines();
        List<String> split = content.toList();
        int position = 50;
        int i = 0;
        for (String s : split) {
            switch (s.charAt(0)) {
                case 'L' -> position -= Integer.parseInt(s.substring(1));
                case 'R' -> position += Integer.parseInt(s.substring(1));
            }
            while (position > 99)
                position -= 100;
            while (position < 0)
                position += 100;
            if (position == 0) i++;
        }
        System.out.println(i);
    }
}