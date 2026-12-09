package net.kapitencraft.aoc;

import net.kapitencraft.util.Pair;
import net.kapitencraft.util.StringReader;
import net.kapitencraft.util.Vec2;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class A7B {
    private static final String SEARCH_TARGET = "X";

    static void main() throws IOException, InterruptedException {
        String[] lines = Files.readAllLines(Path.of("assets/input7.txt")).toArray(String[]::new);

        Map<String, List<Pair<Integer, Operation>>> operations = new HashMap<>();
        Set<Integer> consumedOperations = new HashSet<>();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            StringReader reader = new StringReader(line);
            String name = reader.readUntil(' ');
            reader.skip(4); //skip ' is '

            if (reader.peek() == 'a') { //absolute
                reader.skip(3);
                addOp(operations, i, name, new Value(readPosition(reader)));
            } else {
                if (reader.peek() == 'b') { //in between
                    reader.skip(8);
                    String a = reader.readUntil(' ');
                    reader.skip(5);
                    String c = reader.readUntil(' ');
                    //name = (a + c) / 2
                    addOp(operations, i, name, new Div2(PointArithmetic.createAdd(new Reference(a), new Reference(c))));
                    //a = 2 * name - c
                    addOp(operations, i, a, PointArithmetic.createSubtraction(new Mul2(new Reference(name)), new Reference(c)));
                    //c = 2 * name - a
                    addOp(operations, i, c, PointArithmetic.createSubtraction(new Mul2(new Reference(name)), new Reference(a)));
                } else { //relative
                    Vec2 diff = readPosition(reader);
                    reader.skip(6);
                    String diffName = reader.readUntil(' ');
                    //name = diffName + diff
                    addOp(operations, i, name, PointArithmetic.createAdd(new Reference(diffName), new Value(diff)));
                    //diffName = name - diff
                    addOp(operations, i, diffName, PointArithmetic.createSubtraction(new Reference(name), new Value(diff)));
                }
            }
        }

        List<Pair<Integer, Operation>> targets = operations.get(SEARCH_TARGET);

        Pair<Integer, Operation> first = targets.getFirst();
        Operation target = first.right().copy();
        consumedOperations.add(first.left());
        targets.removeFirst();
        Map<String, Operation> immutableOperations = new HashMap<>();
        immutableOperations.put(SEARCH_TARGET, target);

        //remove
        for (Iterator<Map.Entry<String, List<Pair<Integer, Operation>>>> iterator = operations.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<String, List<Pair<Integer, Operation>>> entry = iterator.next();

            List<Pair<Integer, Operation>> value = entry.getValue();
            if (value.size() == 1 &&
                    ((!(value.getFirst().right() instanceof Value) &&
                    !(value.getFirst().right() instanceof Reference)) || consumedOperations.contains(value.getFirst().left()))) {
                iterator.remove();
                consumedOperations.add(value.getFirst().left());
            }
        }

        int inserts = 0;
        Set<String> notFound = new HashSet<>();
        System.out.println(target);
        while (!(target instanceof Value(Vec2 value))) {
            String value = target.findReference(notFound);
            if (value == null) {
                System.out.println("unable to complete system, missing references: " + notFound);
                return;
            }
            Operation operation = immutableOperations.get(value);

            if (operation == null) {
                List<Pair<Integer, Operation>> pairs = operations.get(value);
                for (Iterator<Pair<Integer, Operation>> iterator = pairs.iterator(); iterator.hasNext(); ) {
                    Pair<Integer, Operation> pair = iterator.next();
                    iterator.remove();
                    if (!consumedOperations.contains(pair.left())) {
                        operation = pair.right();
                        consumedOperations.add(pair.left());
                        immutableOperations.put(value, operation);
                        break;
                    }
                }
            }

            inserts++;
            System.out.printf("inserting %s = %s (%s)\n", value, operation, inserts);
            target = target.insert(value, operation.copy());

            System.out.println(target);
            //Thread.sleep(500);
        }
        System.out.println(value);
    }

    private static void addOp(Map<String, List<Pair<Integer, Operation>>> operations, int n, String name, Operation operation) {
        operations.computeIfAbsent(name, _ -> new ArrayList<>()).add(Pair.of(n, operation));
    }

    private static @Nullable Operation tryFindOperation(Map<String, List<Operation>> operations, String value, Map<String, Operation> immutableOperations) {
        Operation operation;
        List<Operation> targetOperations = operations.get(value);
        operation = (targetOperations == null || targetOperations.isEmpty()) ? null : targetOperations.getFirst();
        if (operation != null) {
            targetOperations.removeFirst();
            if (targetOperations.isEmpty())
                operations.remove(value);
        }
        immutableOperations.put(value, operation);
        return operation;
    }

    private static Vec2 readPosition(StringReader reader) {
        String x = reader.readUntil(',');
        reader.skip();
        String y = reader.readUntil(' ');
        return new Vec2(Integer.parseInt(x), Integer.parseInt(y));
    }

    private interface Operation {
        Operation insert(String key, Operation value);

        String findReference(Set<String> notFound);

        boolean hasReference(String name);

        /// @param solveTarget the variable to solve for
        /// @return a pair of 1. the operation to apply to the other side and 2. the operation that remains
        Pair<Operation, Operation> stepSolve(Operation left, String solveTarget);

        Operation copy();
    }

    private record Reference(String value) implements Operation {

        @Override
        public String findReference(Set<String> notFound) {
            return notFound.contains(value) ? null : value;
        }

        @Override
        public boolean hasReference(String name) {
            return name.equals(value);
        }

        @Override
        public Operation insert(String key, Operation value) {
            return key.equals(this.value) ? value : this;
        }

        @Override
        public String toString() {
            return value;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Reference(String value1) && value1.equals(this.value);
        }

        @Override
        public Pair<Operation, Operation> stepSolve(Operation left, String solveTarget) {
            return null;
        }

        @Override
        public Operation copy() {
            return this; //immutable, doesn't matter
        }
    }

    private static class PointArithmetic implements Operation {
        private final List<Operation> additions, subtractions;

        private PointArithmetic() {
            this.additions = new ArrayList<>();
            this.subtractions = new ArrayList<>();
        }

        private static PointArithmetic create(List<Operation> additions, List<Operation> subtractions) {
            PointArithmetic arithmetic = new PointArithmetic();
            arithmetic.additions.addAll(additions);
            arithmetic.subtractions.addAll(subtractions);
            return arithmetic;
        }

        private static PointArithmetic createSubtraction(Operation add, Operation sub) {
            PointArithmetic arithmetic = new PointArithmetic();
            arithmetic.additions.add(add);
            arithmetic.subtractions.add(sub);
            return arithmetic;
        }

        private static PointArithmetic createAdd(Operation add, Operation add2) {
            PointArithmetic arithmetic = new PointArithmetic();
            arithmetic.additions.add(add);
            arithmetic.additions.add(add2);
            return arithmetic;
        }

        @Override
        public Operation insert(String key, Operation value) {
            List<Vec2> addValues = new ArrayList<>();
            for (int i = 0; i < additions.size(); i++) {
                Operation addition = additions.get(i);
                Operation o = addition.insert(key, value);
                if (o instanceof PointArithmetic pA) {
                    additions.remove(i);
                    this.merge(pA.additions, pA.subtractions);
                    i = 0;
                } else if (o instanceof Value(Vec2 value1)) {
                    additions.remove(i--);
                    addValues.add(value1);
                } else
                    additions.set(i, o);
            }

            List<Vec2> subValues = new ArrayList<>();
            for (int i = 0; i < subtractions.size(); i++) {
                Operation subtraction = subtractions.get(i);
                Operation o = subtraction.insert(key, value);
                if (o instanceof PointArithmetic pA) {
                    subtractions.remove(i);
                    this.merge(pA.subtractions, pA.additions);
                    i = 0; //just restart if anything is merged
                } else if (o instanceof Value(Vec2 value1)) {
                    subtractions.remove(i--);
                    subValues.add(value1);
                } else
                    subtractions.set(i, o);
            }

            if (!subValues.isEmpty() || !addValues.isEmpty()) {
                Vec2 mergedValue = Vec2.sum(addValues).subtract(Vec2.sum(subValues));
                additions.add(new Value(mergedValue));
            }

            if (additions.isEmpty() && subtractions.size() == 1)
                return new Negate(this.subtractions.getFirst());
            if (subtractions.isEmpty() && additions.size() == 1)
                return this.additions.getFirst();
            return this;
        }

        private void merge(List<Operation> additions, List<Operation> subtractions) {
            for (Operation addition : additions) {
                if (this.subtractions.contains(addition)) {
                    this.subtractions.remove(addition);
                    continue;
                }
                this.additions.add(addition);
            }
            for (Operation subtraction : subtractions) {
                if (this.additions.contains(subtraction)) {
                    this.additions.remove(subtraction);
                    continue;
                }
                this.subtractions.add(subtraction);
            }
        }

        @Override
        public String findReference(Set<String> notFound) {
            for (Operation addition : this.additions) {
                String ref = addition.findReference(notFound);
                if (ref != null) {
                    return ref;
                }
            }
            for (Operation subtraction : this.subtractions) {
                String ref = subtraction.findReference(notFound);
                if (ref != null) {
                    return ref;
                }
            }
            return null;
        }

        @Override
        public boolean hasReference(String name) {
            return this.additions.stream().anyMatch(o -> o.hasReference(name)) ||
                    this.subtractions.stream().anyMatch(o -> o.hasReference(name));
        }

        @Override
        public Pair<Operation, Operation> stepSolve(Operation left, String solveTarget) {
            for (int i = 0; i < this.additions.size(); i++) {
                Operation operation = this.additions.get(i);
                if (operation.hasReference(solveTarget)) {
                    List<Operation> additions = new ArrayList<>();
                    for (int i1 = 0; i1 < this.additions.size(); i1++) {
                        if (i1 != i)
                            additions.add(this.additions.get(i1));
                    }
                    List<Operation> subtractions = this.subtractions;
                    subtractions.add(left);
                    // (a + b + c - d - e) = f
                    // b = (f + d + e - a - c)
                    return Pair.of(PointArithmetic.create(subtractions, additions), operation);
                }
            }

            for (int i = 0; i < this.subtractions.size(); i++) {
                Operation operation = this.subtractions.get(i);
                if (operation.hasReference(solveTarget)) {
                    List<Operation> additions = this.additions;
                    List<Operation> subtractions = new ArrayList<>();
                    for (int i1 = 0; i1 < this.subtractions.size(); i1++) {
                        if (i1 != i)
                            subtractions.add(this.subtractions.get(i1));
                    }
                    subtractions.add(left);
                    // (a + b + c - d - e) = f
                    // -d = (f + e - a - b - c)
                    //d = (-f - e + a + b + c)
                    return Pair.of(PointArithmetic.create(additions, subtractions), operation);
                }
            }

            return null;
        }

        @Override
        public Operation copy() {
            return PointArithmetic.create(
                    this.additions.stream().map(Operation::copy).toList(),
                    this.subtractions.stream().map(Operation::copy).toList()
            );
        }

        @Override
        public String toString() {
            String result = "(" + this.additions.stream().map(Operation::toString).collect(Collectors.joining(" + "));
            if (!this.subtractions.isEmpty()) {
                String subs = this.subtractions.stream().map(Operation::toString).collect(Collectors.joining(" - "));
                result += " - " + subs;
            }
            return result + ")";
        }

        public Operation apply(Function<Operation, Operation> mapper) {
            return PointArithmetic.create(
                    this.additions.stream().map(mapper).toList(),
                    this.subtractions.stream().map(mapper).toList()
            );
        }

        private Operation invert() {
            return PointArithmetic.create(
                    this.subtractions,
                    this.additions
            );
        }
    }

    private record Value(Vec2 value) implements Operation {

        @Override
        public Operation insert(String key, Operation value) {
            return this;
        }

        @Override
        public String toString() {
            return value.toShortString();
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Value(Vec2 value1) && value1.equals(value);
        }

        @Override
        public String findReference(Set<String> notFound) {
            return null;
        }

        @Override
        public boolean hasReference(String name) {
            return false;
        }

        @Override
        public Pair<Operation, Operation> stepSolve(Operation left, String solveTarget) {
            return null;
        }

        @Override
        public Operation copy() {
            return this;
        }
    }

    private static class Div2 implements Operation {
        private Operation operand;

        public Div2(Operation operand) {
            this.operand = operand;
        }

        @Override
        public Operation insert(String key, Operation value) {
            this.operand = this.operand.insert(key, value);
            if (this.operand instanceof Mul2 mul2)
                return mul2.operand; //cleanup /2 * 2 operation
            //if (this.operand instanceof PointArithmetic pA) {
            //    return pA.apply(Div2::new);
            //}
            return operand instanceof Value(Vec2 value1) ? new Value(value1.div(2)) : this;
        }

        @Override
        public String toString() {
            return operand + " / 2";
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Div2 div2 && div2.operand.equals(this.operand);
        }

        @Override
        public String findReference(Set<String> notFound) {
            return operand.findReference(notFound);
        }

        @Override
        public boolean hasReference(String name) {
            return operand.hasReference(name);
        }

        @Override
        public Pair<Operation, Operation> stepSolve(Operation left, String solveTarget) {
            return Pair.of(new Mul2(left), this.operand);
        }

        @Override
        public Operation copy() {
            return new Div2(this.operand.copy());
        }
    }

    private static class Negate implements Operation {
        Operation operand;

        public Negate(Operation operand) {
            this.operand = operand;
        }

        @Override
        public Operation insert(String key, Operation value) {
            operand = this.operand.insert(key, value);
            if (operand instanceof Negate negate)
                return negate.operand; //clean-up double negative
            if (operand instanceof PointArithmetic pA)
                return pA.invert();
            return operand instanceof Value(Vec2 value1) ? new Value(value1.flip()) : this;
        }

        @Override
        public String findReference(Set<String> notFound) {
            return operand.findReference(notFound);
        }

        @Override
        public boolean hasReference(String name) {
            return operand.hasReference(name);
        }

        @Override
        public Pair<Operation, Operation> stepSolve(Operation left, String solveTarget) {
            return Pair.of(new Negate(left), this.operand);
        }

        @Override
        public String toString() {
            return "-" + this.operand;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Negate negate && negate.operand.equals(this.operand);
        }

        @Override
        public Operation copy() {
            return new Negate(this.operand.copy());
        }
    }

    private static class Mul2 implements Operation {
        private Operation operand;

        public Mul2(Operation operand) {
            this.operand = operand;
        }

        @Override
        public Operation insert(String key, Operation value) {
            this.operand = operand.insert(key, value);

            if (operand instanceof Value(Vec2 value1)) {
                return new Value(value1.scale(2));
            }
            if (operand instanceof Div2 div2) {
                return div2.operand;
            }
            //if (operand instanceof PointArithmetic pA) {
            //    return pA.apply(Mul2::new);
            //}
            return this;
        }

        @Override
        public String findReference(Set<String> notFound) {
            return this.operand.findReference(notFound);
        }

        @Override
        public boolean hasReference(String name) {
            return this.operand.hasReference(name);
        }

        @Override
        public Pair<Operation, Operation> stepSolve(Operation left, String solveTarget) {
            return Pair.of(new Div2(left), this.operand);
        }

        @Override
        public String toString() {
            return operand + " * 2";
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Mul2 mul2 && mul2.operand.equals(this.operand);
        }

        @Override
        public Operation copy() {
            return new Mul2(this.operand.copy());
        }
    }
}
