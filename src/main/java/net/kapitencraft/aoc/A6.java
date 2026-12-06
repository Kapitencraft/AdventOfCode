package net.kapitencraft.aoc;

import net.kapitencraft.util.Vec2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class A6 {

    static void main() throws IOException {
        String[] lines = Files.readAllLines(Path.of("assets/input6.txt")).toArray(String[]::new);

        Entry[] values = new Entry[3000];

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
        System.out.println(totalCount);
        System.out.println(Arrays.toString(corners));

        int gridSize = (int) Math.sqrt(totalCount);

        GridEntry[][] grid = new GridEntry[gridSize][gridSize];

        grid[0][0] = new GridEntry(corners[0], new HashSet<>(values[corners[0]].connections));

        _fillRecursive(values, gridSize, grid, 1, 0);
        _fillRecursive(values, gridSize, grid, 0, 1);

        int value = grid[gridSize / 2][gridSize / 2].value;
        System.out.println(value);
    }

    private static void _fillRecursive(Entry[] values, int gridSize, GridEntry[][] grid, int x, int y) {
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
            insertValue(grid, x, y, value, neighbours, first);
        }  else {
            for (Integer i : available) {
                Entry value = values[i];
                if (value.connections.size() == neighbours.size()) {
                    insertValue(grid, x, y, value, neighbours, i);
                    break;
                }
            }
        }

        for (Vec2 neighbour : neighbours) {
            if (neighbour.x() >= x && neighbour.y() >= y)
                _fillRecursive(values, gridSize, grid, neighbour.x(), neighbour.y());
        }
    }

    private static void insertValue(GridEntry[][] grid, int x, int y, Entry value, List<Vec2> neighbours, Integer first) {
        Set<Integer> remainingNeighbours = new HashSet<>(value.connections);
        for (Vec2 neighbour : neighbours) {
            GridEntry entry = neighbour.pickInverted(grid);
            if (entry != null) {
                entry.neighbours.remove(first);
                remainingNeighbours.remove(entry.value);
            }
        }
        grid[x][y] = new GridEntry(first, remainingNeighbours);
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
}
