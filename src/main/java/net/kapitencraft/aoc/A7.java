package net.kapitencraft.aoc;

import net.kapitencraft.util.StringReader;
import net.kapitencraft.util.Vec2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class A7 {

    static void main() throws IOException {
        String[] lines = Files.readAllLines(Path.of("assets/input7.txt")).toArray(String[]::new);

        Map<String, PositionGetter> getterMap = new HashMap<>();

        for (String line : lines) {
            StringReader reader = new StringReader(line);
            String name = reader.readUntil(' ');
            reader.skip(4); //skip ' is '

            if (reader.peek() == 'a') {
                reader.skip(3);
                Vec2 pos = readPosition(reader);
                getterMap.put(name, new AbsolutePosition(pos));
            } else if (reader.peek() == 'b') {
                reader.skip(8);
                String n1 = reader.readUntil(' ');
                reader.skip(5);
                String n2 = reader.readUntil(' ');
                getterMap.put(name, new BetweenPosition(n1, n2));
            } else {
                Vec2 diff = readPosition(reader);
                reader.skip(6);
                String diffName = reader.readUntil(' ');
                getterMap.put(name, new RelativePosition(diff, diffName));
            }
        }

        Vec2 shovel = getterMap.get("SHOVEL").getPosition(getterMap);

        System.out.println(shovel);
    }

    private static Vec2 readPosition(StringReader reader) {
        String x = reader.readUntil(',');
        reader.skip();
        String y = reader.readUntil(' ');
        return new Vec2(Integer.parseInt(x), Integer.parseInt(y));
    }

    private interface PositionGetter {
        Vec2 getPosition(Map<String, PositionGetter> references);
    }

    private record AbsolutePosition(Vec2 pos) implements PositionGetter {

        @Override
        public Vec2 getPosition(Map<String, PositionGetter> references) {
            return pos;
        }
    }

    private record RelativePosition(Vec2 diff, String name) implements PositionGetter {

        @Override
        public Vec2 getPosition(Map<String, PositionGetter> references) {
            return references.get(name).getPosition(references).add(diff);
        }
    }

    private record BetweenPosition(String n1, String n2) implements PositionGetter {
        @Override
        public Vec2 getPosition(Map<String, PositionGetter> references) {
            Vec2 pos1 = references.get(n1).getPosition(references);
            Vec2 pos2 = references.get(n2).getPosition(references);
            return pos2.subtract(pos1).div(2).add(pos1);
        }
    }
}
