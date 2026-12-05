package dk.ablok.aoc2026;

import dk.ablok.aoc.AocDay;
import dk.ablok.aoc.AocPuzzle;
import dk.ablok.aoc.exceptions.AocLoadException;
import dk.ablok.aoc.exceptions.AocSolveException;
import dk.ablok.aoc.io.AocInput;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Solution to the Advent of Code 2026 day 5 puzzle
 *
 * <p>
 * <a href="https://adventofcode.com">Advent of code</a> is an annual programming challenge created by
 * <a href="https://adventofcode.com/about">Eric Wastl</a>.
 * </p>
 *
 * @author Anders Birk Sørensen <a href="anders@ablok.dk">anders@ablok.dk</a>;
 */
@AocDay(year = 2026, day = 5)
public class AdventOfCode2026Day05 implements AocPuzzle {

    private static final Pattern appendPattern = Pattern.compile("^\\[(?<v>\\d+)\\]$");
    private static final Pattern multiplyPattern = Pattern.compile("^\\[\\*(?<v>\\d+)\\]$");
    private static final Pattern dividePattern = Pattern.compile("^\\[/(?<v>\\d+)\\]$");
    private static final Pattern replacePattern = Pattern.compile("^\\[(?<v1>\\d+)->(?<v2>\\d+)]$");
    private static final Pattern octPattern = Pattern.compile("^\\[oct\\]$");
    private static final Pattern bkspPattern = Pattern.compile("^\\[bksp\\]$");

    private final Set<Function<Integer, Integer>> buttons = new HashSet<>();

    @Override
    public void load() throws AocLoadException {
        var input = AocInput.of(this).readSpaceSeparatedList();
        parseButtons(input);
    }

    @Override
    public String part1() throws AocSolveException {
        Set<Integer> reachedNumbers = new HashSet<>();

        reachedNumbers.add(0); // No buttons pressed

        for (Function<Integer, Integer> button1 : buttons) {
            reachedNumbers.add(button1.apply(0)); // One button pressed

            for (Function<Integer, Integer> button2 : buttons) {
                reachedNumbers.add(button1.andThen(button2).apply(0)); // Two buttons pressed

                for (Function<Integer, Integer> button3 : buttons) {
                    reachedNumbers.add(button1.andThen(button2).andThen(button3).apply(0)); // Three buttons pushed
                }
            }
        }

        return Integer.toString(reachedNumbers.stream()
                .mapToInt(Integer::intValue)
                .sum());
    }

    @Override
    public String part2() throws AocSolveException {
        Set<Integer> reachedNumbers = new HashSet<>();

        reachedNumbers.add(0); // Reached by not pressing any buttons

        Set<Integer> newNumbers;
        do {
            newNumbers = new HashSet<>();
            for (Integer reachedNumber : reachedNumbers) {
                for (Function<Integer, Integer> button : buttons) {
                    newNumbers.add(button.apply(reachedNumber));
                }
            }
        } while (reachedNumbers.addAll(newNumbers));

        return Integer.toString(reachedNumbers.stream()
                .mapToInt(Integer::intValue)
                .sum());
    }

    private void parseButtons(List<String> input) throws AocLoadException {
        for (String button : input) {
            var appendMatcher = appendPattern.matcher(button);
            if (appendMatcher.find()) {
                buttons.add(new AppendButton(Integer.parseInt(appendMatcher.group("v"))));
                continue;
            }

            var multiplyMatcher = multiplyPattern.matcher(button);
            if (multiplyMatcher.find()) {
                buttons.add(new MultiplyButton(Integer.parseInt(multiplyMatcher.group("v"))));
                continue;
            }

            var divideMatcher = dividePattern.matcher(button);
            if (divideMatcher.find()) {
                buttons.add(new DivideButton(Integer.parseInt(divideMatcher.group("v"))));
                continue;
            }

            var replaceMatcher = replacePattern.matcher(button);
            if (replaceMatcher.find()) {
                buttons.add(new ReplaceButton(
                        Integer.parseInt(replaceMatcher.group("v1")),
                        Integer.parseInt(replaceMatcher.group("v2"))));
                continue;
            }

            var octMatcher = octPattern.matcher(button);
            if (octMatcher.find()) {
                buttons.add(new OctButton());
                continue;
            }

            var bkspMatcher = bkspPattern.matcher(button);
            if (bkspMatcher.find()) {
                buttons.add(new BkspButton());
                continue;
            }

            throw new AocLoadException("Unknown input: " + button);
        }
    }

    private record AppendButton(int value) implements Function<Integer, Integer> {

        @Override
        public Integer apply(Integer input) {
            var result = (input == 0 ? "" : Integer.toString(input)) + value; // String concatenation
            return result.length() <= 4
                    ? Integer.parseInt(result)
                    : input;
        }
    }

    private record MultiplyButton(int value) implements Function<Integer, Integer> {

        @Override
        public Integer apply(Integer input) {
            var result = Integer.toString(input * value);
            return result.length() <= 4
                    ? Integer.parseInt(result)
                    : input;
        }
    }

    private record DivideButton(int value) implements Function<Integer, Integer> {

        @Override
        public Integer apply(Integer input) {
            return input / value; // No length-limiting necessary
        }
    }

    private record ReplaceButton(int value1, int value2) implements Function<Integer, Integer> {

        @Override
        public Integer apply(Integer input) {
            var result = Integer.toString(input).replace(Integer.toString(value1), Integer.toString(value2));
            return result.length() <= 4
                    ? Integer.parseInt(result)
                    : input;
        }
    }

    private record OctButton() implements Function<Integer, Integer> {

        @Override
        public Integer apply(Integer input) {
            var result = Integer.toOctalString(input);
            return result.length() <= 4
                    ? Integer.parseInt(result)
                    : input;
        }
    }

    private record BkspButton() implements Function<Integer, Integer> {

        @Override
        public Integer apply(Integer input) {
            if (input < 10) {
                return 0; // Single-digits always become 0
            }

            var inputString = Integer.toString(input);
            return Integer.parseInt(inputString.substring(0, inputString.length() - 1)); // No length-limiting necessary
        }
    }
}
