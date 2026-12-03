package net.kapitencraft.aoc;

import net.kapitencraft.util.Vec2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class A3B {

    static void main() throws IOException {
        char[][] lines = Files.readAllLines(Path.of("assets/input3.txt")).stream().map(String::toCharArray).toArray(char[][]::new);

        int xSize = lines[0].length;
        int ySize = lines.length;

        List<Vec2> trees = new ArrayList<>();

        for (int y = 0; y < ySize; y++) {
            char[] line = lines[y];
            for (int x = 0; x < xSize; x++) {
                if (line[x] == '#')
                    trees.add(new Vec2(x, y));
            }
        }
        System.out.println(trees);

        int count = 0;
        for (int i = 0; i < trees.size(); i++) {
            for (int p = i + 1; p < trees.size(); p++) {
                Vec2 pos1 = trees.get(i);
                Vec2 pos2 = trees.get(p);
                Vec2 diff = pos2.subtract(pos1);
                if (diff.x() <= 0) continue;
                Vec2 normal = diff.rotateClockwise();

                Vec2 pos3 = pos1.add(normal);
                Vec2 pos4 = pos2.add(normal);
                if (pos3.onField(xSize, ySize) && pos4.inBounds(xSize, ySize) &&
                        pos3.pick(lines) == '#' && pos4.pick(lines) == '#'
                ) {
                    count++;
                }
            }
        }
        System.out.println(count);
    }
}
