package dk.ablok.aoc2026;

import dk.ablok.aoc.AocDay;
import dk.ablok.aoc.AocPuzzle;
import dk.ablok.aoc.exceptions.AocLoadException;
import dk.ablok.aoc.exceptions.AocSolveException;
import dk.ablok.aoc.io.AocInput;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Solution to the Advent of Code 2026 day 1 puzzle
 *
 * <p>
 * <a href="https://adventofcode.com">Advent of code</a> is an annual programming challenge created by
 * <a href="https://adventofcode.com/about">Eric Wastl</a>.
 * </p>
 *
 * @author Anders Birk Sørensen <a href="anders@ablok.dk">anders@ablok.dk</a>;
 */
@AocDay(year = 2026, day = 1)
public class AdventOfCode2026Day01 implements AocPuzzle {

    private List<Integer> input;

    @Override
    public void load() throws AocLoadException {
        this.input = AocInput.of(this)
                .readNewlineSeparatedIntegerList();
    }

    @Override
    public String part1() throws AocSolveException {
        var frequencyMap = input.stream()
                .collect(Collectors.groupingBy(Integer::intValue, Collectors.counting()));

        var mostCommon = frequencyMap.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        return Integer.toString(mostCommon.get(0) * mostCommon.get(1) * mostCommon.get(2));
    }

    @Override
    public String part2() throws AocSolveException {
        var frequencyMap = input.stream()
                .collect(Collectors.groupingBy(Integer::intValue, Collectors.counting()));

        var mostCommon = frequencyMap.entrySet().stream()
                .sorted(Comparator.comparingLong(Map.Entry::getValue))
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        return Integer.toString(mostCommon.get(0) * mostCommon.get(1) * mostCommon.get(2));
    }
}
