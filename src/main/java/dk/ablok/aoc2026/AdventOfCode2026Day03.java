package dk.ablok.aoc2026;

import dk.ablok.aoc.AocDay;
import dk.ablok.aoc.AocPuzzle;
import dk.ablok.aoc.exceptions.AocLoadException;
import dk.ablok.aoc.exceptions.AocSolveException;
import dk.ablok.aoc.io.AocInput;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Solution to the Advent of Code 2026 day 3 puzzle
 *
 * <p>
 * <a href="https://adventofcode.com">Advent of code</a> is an annual programming challenge created by
 * <a href="https://adventofcode.com/about">Eric Wastl</a>.
 * </p>
 *
 * @author Anders Birk Sørensen <a href="anders@ablok.dk">anders@ablok.dk</a>;
 */
@AocDay(year = 2026, day = 3)
public class AdventOfCode2026Day03 implements AocPuzzle {

    private char[][] map;

    @Override
    public void load() throws AocLoadException {
        this.map = AocInput.of(this)
                .read2dArray();
    }

    @Override
    public String part1() throws AocSolveException {
        return Integer.toString(countSquares(true));
    }

    @Override
    public String part2() throws AocSolveException {
        return Integer.toString(countSquares(false));
    }

    private int countSquares(boolean oriented) {
        Map<Integer, Set<Vector2D>> memo = new HashMap<>();
        int squares = 0;

        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                var position = new Vector2D(x, y);

                if (isWall(position)) {
                    var edges = generateEdges(position, oriented, memo);

                    for (Vector2D edge : edges) {
                        if (squareIsValid(position, edge)) {
                            squares++;
                        }
                    }
                }
            }
        }

        return squares;
    }

    private Set<Vector2D> generateEdges(Vector2D position, boolean oriented, Map<Integer, Set<Vector2D>> memo) {
        int nx = Math.max(map[position.y()].length - position.x() - 1, map.length - position.y() - 1);
        int ny = oriented ? 0 : nx;

        if (memo.containsKey(nx)) {
            return memo.get(nx);
        }

        Set<Vector2D> edges = new HashSet<>();

        for (int dx = 1; dx <= nx; dx++) {
            for (int dy = 0; dy <= ny; dy++) {
                edges.add(new Vector2D(dx, dy));
            }
        }

        memo.put(nx, edges);
        return edges;
    }

    private boolean squareIsValid(Vector2D position, Vector2D vector) {
        try {
            position = position.add(vector);
            if (!isWall(position)) return false;

            vector = vector.rotate();
            position = position.add(vector);
            if (!isWall(position)) return false;

            vector = vector.rotate();
            position = position.add(vector);
            if (!isWall(position)) return false;

            return true;

        } catch (IndexOutOfBoundsException e) {
            return false;
        }
    }

    private boolean isWall(Vector2D position) throws IndexOutOfBoundsException {
        return map[position.y][position.x] == '#';
    }

    record Vector2D(
            int x,
            int y
    ) {
        public Vector2D rotate() {
            return new Vector2D(-y, x);
        }

        public Vector2D add(Vector2D d) {
            return new Vector2D(x + d.x, y + d.y);
        }
    }
}
