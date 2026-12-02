package dk.ablok.aoc2026;

import dk.ablok.aoc.AocDay;
import dk.ablok.aoc.AocPuzzle;
import dk.ablok.aoc.exceptions.AocLoadException;
import dk.ablok.aoc.exceptions.AocSolveException;
import dk.ablok.aoc.io.AocInput;

/**
 * Solution to the Advent of Code 2026 day 2 puzzle
 * <p>
 * For part 2 of this puzzle, the trick is to realize that the furthest the robot will ever get is by first consuming
 * all the r's, and then the other types of waypoints in reverse order they appear. This will give a distance of 6
 * for each waypoint minus 5 for the five times we run out of a type of waypoint. It's not even necessary to actually
 * construct the robot's program.
 * <p>
 * <a href="https://adventofcode.com">Advent of code</a> is an annual programming challenge created by
 * <a href="https://adventofcode.com/about">Eric Wastl</a>.
 * </p>
 *
 * @author Anders Birk Sørensen <a href="anders@ablok.dk">anders@ablok.dk</a>;
 */
@AocDay(year = 2026, day = 2)
public class AdventOfCode2026Day02 implements AocPuzzle {

    private String[] program;

    @Override
    public void load() throws AocLoadException {
        this.program = AocInput.of(this)
                .readFirstLine()
                .split("");
    }

    @Override
    public String part1() throws AocSolveException {
        String[] waypoints = {"r", "o", "y", "g", "b", "v"};
        int position = 0;

        for (String c : program) {
            do {
                position++;
            } while (!waypoints[position % waypoints.length].equals(c));
        }

        return Integer.toString(position);
    }

    @Override
    public String part2() throws AocSolveException {
        return Integer.toString(program.length * 6 - 5);
    }
}
