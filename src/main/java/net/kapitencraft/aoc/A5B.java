package net.kapitencraft.aoc;

import net.kapitencraft.util.StringReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class A5B {

    static void main() throws IOException {
        String line = Files.readAllLines(Path.of("assets/input5.txt")).toArray(String[]::new)[0];

        List<Operation> operations = new ArrayList<>();

        for (StringReader reader = new StringReader(line); reader.canRead();) {
            if (reader.read() == '[') {
                switch (reader.peek()) {
                    case '*' -> {
                        reader.skip();
                        operations.add(new MulOperation(Long.parseLong(parseNumber(reader))));
                    }
                    case '/' -> {
                        reader.skip();
                        operations.add(new DivOperation(Long.parseLong(parseNumber(reader))));
                    }
                    case 'o' -> operations.add(OctOperation.INSTANCE);
                    case 'b' -> operations.add(Div10Operation.INSTANCE);
                    default -> {
                        String num = parseNumber(reader);
                        if (reader.read() == '-') {
                            reader.skip();
                            operations.add(new SubstituteOperation(num, parseNumber(reader)));
                        } else {
                            operations.add(new AppendOperation(num));
                        }
                    }
                }
            }
        }

        Set<Long> values = new HashSet<>();

        ArrayDeque<Long> queue = new ArrayDeque<>();
        queue.add(0L);

        while (!queue.isEmpty()) {
            long val = queue.poll();
            for (Operation operation : operations) {
                long result = operation.apply(val);
                if (result >= 10000 || values.contains(result))
                    continue;
                values.add(result);
                queue.add(result);
            }
        }

        //_parseValuesRecursive(values, operations, 0);

        System.out.println(values.stream().mapToLong(Long::longValue).sum());
    }

    private static void _parseValuesRecursive(Set<Long> values, List<Operation> operations, long val) {
        for (int i = 0; i < operations.size(); i++) {
            long result = operations.get(i).apply(val);
            if (result >= 10000 || values.contains(result))
                continue;
            values.add(result);
            _parseValuesRecursive(values, operations, result);
        }
    }

    private static String parseNumber(StringReader reader) {
        int idx = reader.getCursor();
        while ('0' <= reader.peek() && reader.peek() <= '9') {
            reader.skip();
        }
        return reader.sectionFrom(idx);
    }

    private interface Operation {

        long apply(long in);
    }

    private record SubstituteOperation(String digitsIn, String digitsOut) implements Operation {

        @Override
        public long apply(long in) {
            String v = String.valueOf(in).replaceAll(digitsIn, digitsOut);
            return Long.parseLong(v);
        }
    }

    private record AppendOperation(String numIn) implements Operation {

        @Override
        public long apply(long in) {
            return Long.parseLong(in + numIn);
        }
    }

    private record MulOperation(long val) implements Operation {
        @Override
        public long apply(long in) {
            return in * val;
        }
    }

    private record DivOperation(long val) implements Operation {

        @Override
        public long apply(long in) {
            return in / val;
        }
    }

    private record OctOperation() implements Operation {
        public static final Operation INSTANCE = new OctOperation();

        @Override
        public long apply(long in) {
            return Long.parseLong(Long.toOctalString(in));
        }
    }

    private record Div10Operation() implements Operation {

        public static final Operation INSTANCE = new Div10Operation();

        @Override
        public long apply(long in) {
            return in / 10;
        }
    }
}
