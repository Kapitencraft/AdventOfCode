package net.kapitencraft.aoc;

import net.kapitencraft.util.StringReader;
import net.kapitencraft.util.Vec2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

public class A7B {

    static void main() throws IOException {
        String[] lines = Files.readAllLines(Path.of("assets/input7.txt")).toArray(String[]::new);

        Map<String, Node> nodes = new HashMap<>();

        for (String line : lines) {
            StringReader reader = new StringReader(line);
            String name = reader.readUntil(' ');
            reader.skip(4); //skip ' is '

            if (reader.peek() == 'a') { //absolute
                reader.skip(3);
                nodes.computeIfAbsent(name, Node::new).position = readPosition(reader);
            } else if (reader.peek() == 'b') { //in between
                reader.skip(8);
                String a = reader.readUntil(' ');
                reader.skip(5);
                String c = reader.readUntil(' ');
                PositionGetter acN = new BetweenPosition(a, c);
                nodes.computeIfAbsent(name, Node::new).edges.add(acN);
                nodes.get(name).edges.add(acN);
                PositionGetter ncA = new FromPosition(name, c);
                nodes.computeIfAbsent(a, Node::new).edges.add(ncA);
                nodes.get(a).edges.add(ncA);
                PositionGetter anC = new FromPosition(a, name);
                nodes.computeIfAbsent(c, Node::new).edges.add(anC);
                nodes.get(c).edges.add(anC);
            } else { //relative
                Vec2 diff = readPosition(reader);
                reader.skip(6);
                String diffName = reader.readUntil(' ');
                nodes.computeIfAbsent(name, Node::new).edges.add(new RelativePosition(diff, diffName));
                nodes.computeIfAbsent(diffName, Node::new).edges.add(new RelativePosition(diff.flip(), name));
            }
        }

        Vec2 pos = _calcNodeValue(nodes, "SHOVEL");

        System.out.println(pos);
    }

    private static Vec2 _calcNodeValue(Map<String, Node> nodes, String x) {
        Node node = nodes.get(x);
        if (node.visited || node.position != null) {
            return node.position;
        }
        node.visited = true;
        System.out.println("-> " + x);

        for (Iterator<PositionGetter> iterator = node.edges.iterator(); iterator.hasNext(); ) {
            PositionGetter edge = iterator.next();
            Vec2 pos = edge.getPosition(s -> _calcNodeValue(nodes, s));
            if (pos != null) {
                node.position = pos;
                return pos;
            } else {
                iterator.remove();
            }
        }

        node.visited = false;
        return null;
    }

    private static class Node {
        private final String name;
        private Vec2 position;
        private boolean visited = false;
        //ways to get to this value
        private final List<PositionGetter> edges = new ArrayList<>();

        private Node(String name) {
            this.name = name;
        }
    }

    private static Vec2 readPosition(StringReader reader) {
        String x = reader.readUntil(',');
        reader.skip();
        String y = reader.readUntil(' ');
        return new Vec2(Integer.parseInt(x), Integer.parseInt(y));
    }

    private interface PositionGetter {
        Vec2 getPosition(Function<String, Vec2> getter);
    }

    private record RelativePosition(Vec2 diff, String name) implements PositionGetter {

        @Override
        public Vec2 getPosition(Function<String, Vec2> getter) {
            Vec2 apply = getter.apply(name);
            return apply != null ? apply.add(diff) : null;
        }
    }

    private record BetweenPosition(String n1, String n2) implements PositionGetter {
        @Override
        public Vec2 getPosition(Function<String, Vec2> references) {
            Vec2 pos1 = references.apply(n1);
            Vec2 pos2 = references.apply(n2);
            return pos1 != null && pos2 != null ? pos2.subtract(pos1).div(2).add(pos1) : null;
        }
    }

    private record FromPosition(String middle, String n2) implements PositionGetter {

        @Override
        public Vec2 getPosition(Function<String, Vec2> references) {
            Vec2 n2 = references.apply(this.n2);
            Vec2 middle = references.apply(this.middle);
            return n2 != null && middle != null ? middle.add(middle.subtract(n2)) : null;
        }
    }
}
