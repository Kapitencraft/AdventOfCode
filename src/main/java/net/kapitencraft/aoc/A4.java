package net.kapitencraft.aoc;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.stream.Stream;

public class A4 {

    public static void main(String[] args) throws FileNotFoundException {
        File file = new File("assets/input4.txt");

        Stream<String> content = new BufferedReader(new FileReader(file)).lines();
        //line x column
        char[][] field = content.map(String::toCharArray).toArray(char[][]::new);
        int totalRemoved = 0;
        int removable;
        do {
            removable = 0;
            for (int y = 0; y < field.length; y++) {
                char[] line = field[y];
                for (int x = 0; x < line.length; x++) {
                    if (field[y][x] != '@') continue;
                    int surround = 0;
                    for (int ry = -1; ry <= 1; ry++) {
                        for (int rx = -1; rx <= 1; rx++) {
                            if (rx == 0 && ry == 0) continue;
                            int ey = y + ry;
                            int ex = x + rx;
                            if (ey > -1 && ey < field.length && ex > -1 && ex < line.length && field[ey][ex] != '.') {
                                surround++;
                            }
                        }
                    }
                    if (surround < 4) {
                        field[y][x] = 'x';
                        removable++;
                    }
                }
            }
            //for (char[] chars : field) {
            //    for (char c : chars) {
            //        System.out.print(c);
            //    }
            //    System.out.println();
            //}
            System.out.println(removable);
            for (char[] line : field) {
                for (int x = 0; x < line.length; x++) {
                    if (line[x] == 'x')
                        line[x] = '.';
                }
            }
            totalRemoved += removable;
        } while (removable > 0);
        System.out.println(totalRemoved);
    }
}
