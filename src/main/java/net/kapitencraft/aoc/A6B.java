package net.kapitencraft.aoc;

import net.kapitencraft.util.Vec2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class A6B {
    private static final int SIZE = 3000;
    private static final int TARGET_NUMBER = 2026;

    static void main() throws IOException {
        String[] lines = Files.readAllLines(Path.of("assets/input6.txt")).toArray(String[]::new);

        Entry[] values = new Entry[SIZE];

        for (String line : lines) {
            int endIndex = line.indexOf('-');
            int value = Integer.parseInt(line.substring(0, endIndex));

            Entry entry;
            if (values[value] == null)
                entry = values[value] = new Entry();
            else
                entry = values[value];

            for (String connection : line.substring(endIndex + 1).split(",")) {
                int connectTarget = Integer.parseInt(connection);
                entry.connections.add(connectTarget);

                Entry connect;
                if (values[connectTarget] == null) {
                    connect = values[connectTarget] = new Entry();
                } else
                    connect = values[connectTarget];

                connect.connections.add(value);
            }
        }
        int totalCount = 0;
        int cIdx = 0; //corner index
        int[] corners = new int[4];
        for (int i = 0; i < values.length; i++) {
            Entry value = values[i];
            if (value != null) {
                //System.out.println(i + ": " + value.connections);
                if (value.connections.size() == 2)
                    corners[cIdx++] = i;
                totalCount++;
            }
        }

        int gridSize = (int) Math.sqrt(totalCount);

        GridEntry[][] grid = new GridEntry[gridSize][gridSize];

        grid[0][0] = new GridEntry(corners[0], new HashSet<>(values[corners[0]].connections));

        Vec2[] foundPositions = new Vec2[4];

        if (corners[0] < 4) {
            foundPositions[corners[0] - 1] = new Vec2(0, 0);
        } else if (corners[0] == TARGET_NUMBER)
            foundPositions[3] = new Vec2(0, 0);


        _fillRecursive(values, gridSize, grid, 1, 0, foundPositions);
        _fillRecursive(values, gridSize, grid, 0, 1, foundPositions);

        //printGrid(grid);

        System.out.println(Arrays.deepToString(foundPositions));

        Vec2[] diffWorld = {
                foundPositions[2].subtract(foundPositions[1]),
                foundPositions[2].subtract(foundPositions[0]),
                foundPositions[1].subtract(foundPositions[0])
        };
        System.out.println(Arrays.deepToString(diffWorld));

        Vec2[] actualPositions = {
                new Vec2(47, 30),
                new Vec2(29, 59),
                new Vec2(56, 35)
        };

        //Vec2[] actualPositions = {
        //        new Vec2(11, 20),
        //        new Vec2(10, 22),
        //        new Vec2(12, 22)
        //};

        Vec2[] diff = {
                actualPositions[2].subtract(actualPositions[1]),
                actualPositions[2].subtract(actualPositions[0]),
                actualPositions[1].subtract(actualPositions[0])
        };
        System.out.println(Arrays.deepToString(diff));

        System.out.println(foundPositions[3]);
        Vec2 targetOffset = foundPositions[3].subtract(foundPositions[0]).rotateClockwise().add(actualPositions[0]);
        System.out.println(targetOffset);
    }

    private static void _fillRecursive(Entry[] values, int gridSize, GridEntry[][] grid, int x, int y, Vec2[] foundPositions) {
        if (x >= gridSize || y >= gridSize || grid[x][y] != null)
            return;

        List<Vec2> neighbours = findNeighbours(gridSize, x, y);

        List<Integer> available = null;
        for (Vec2 neighbour : neighbours) {
            GridEntry entry = neighbour.pickInverted(grid);
            if (entry != null) {
                if (available == null)
                    available = new ArrayList<>(entry.neighbours);
                else {
                    available.retainAll(entry.neighbours);
                }
            }
        }
        if (available.size() == 1) {
            Integer first = available.getFirst();
            Entry value = values[first];
            insertValue(grid, x, y, value, neighbours, first, foundPositions);
        } else {
            for (Integer i : available) {
                Entry value = values[i];
                if (value.connections.size() == neighbours.size()) {
                    insertValue(grid, x, y, value, neighbours, i, foundPositions);
                    break;
                }
            }
        }

        for (Vec2 neighbour : neighbours) {
            if (neighbour.x() >= x && neighbour.y() >= y)
                _fillRecursive(values, gridSize, grid, neighbour.x(), neighbour.y(), foundPositions);
        }
    }

    private static void insertValue(GridEntry[][] grid, int x, int y, Entry value, List<Vec2> neighbours, Integer insertValue, Vec2[] foundPositions) {
        Set<Integer> remainingNeighbours = new HashSet<>(value.connections);
        for (Vec2 neighbour : neighbours) {
            GridEntry entry = neighbour.pickInverted(grid);
            if (entry != null) {
                entry.neighbours.remove(insertValue);
                remainingNeighbours.remove(entry.value);
            }
        }
        if (insertValue < 4)
            foundPositions[insertValue - 1] = new Vec2(x, y);
        if (insertValue == TARGET_NUMBER)
            foundPositions[3] = new Vec2(x, y);
        grid[x][y] = new GridEntry(insertValue, remainingNeighbours);
    }

    private static List<Vec2> findNeighbours(int gridSize, int x, int y) {
        List<Vec2> offsets = new ArrayList<>();
        if (x - 1 >= 0)
            offsets.add(new Vec2(x - 1, y));
        if (x + 1 < gridSize)
            offsets.add(new Vec2(x + 1, y));
        if (y - 1 >= 0)
            offsets.add(new Vec2(x, y - 1));
        if (y + 1 < gridSize)
            offsets.add(new Vec2(x, y + 1));
        return offsets;
    }

    static class Entry {
        private final List<Integer> connections = new ArrayList<>();
    }

    static class GridEntry {
        private final int value;
        private final Set<Integer> neighbours;

        GridEntry(int value, Set<Integer> neighbours) {
            this.value = value;
            this.neighbours = neighbours;
        }
    }

    private static void printGrid(GridEntry[][] grid) {
        String[] values = new String[grid.length]; //it's a square
        for (int x = 0; x < grid.length; x++) {
            GridEntry[] column = grid[x];
            for (int y = 0; y < grid.length; y++) {
                if (values[y] != null) {
                    values[y] += "-" + column[y].value;
                } else {
                    values[y] = String.valueOf(column[y].value);
                }
            }
        }
        for (String value : values) {
            System.out.println(value);
        }
    }
}
