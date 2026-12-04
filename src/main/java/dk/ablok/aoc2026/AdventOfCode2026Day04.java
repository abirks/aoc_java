package dk.ablok.aoc2026;

import dk.ablok.aoc.AocDay;
import dk.ablok.aoc.AocPuzzle;
import dk.ablok.aoc.exceptions.AocLoadException;
import dk.ablok.aoc.exceptions.AocSolveException;
import dk.ablok.aoc.io.AocInput;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Solution to the Advent of Code 2026 day 4 puzzle
 *
 * <p>
 * <a href="https://adventofcode.com">Advent of code</a> is an annual programming challenge created by
 * <a href="https://adventofcode.com/about">Eric Wastl</a>.
 * </p>
 *
 * @author Anders Birk Sørensen <a href="anders@ablok.dk">anders@ablok.dk</a>;
 */
@AocDay(year = 2026, day = 4)
public class AdventOfCode2026Day04 implements AocPuzzle {

    private List<String> barcodes;

    @Override
    public void load() throws AocLoadException {
        this.barcodes = AocInput.of(this)
                .readInputAsList();
    }

    @Override
    public String part1() throws AocSolveException {
        int total = barcodes.stream()
                .mapToInt(this::findMinimalLength)
                .sum();
        return Integer.toString(total);
    }

    @Override
    public String part2() throws AocSolveException {
        var longBarcode = String.join("", barcodes);
        return Integer.toString(findMinimalLength(longBarcode));
    }

    private int findMinimalLength(String barcode) {
        lengthLoop:
        for (int l = 1; l <= barcode.length(); l++) {
            // Split the barcode into segments of length l
            var segments = splitByLength(barcode, l);

            // Compare the n'th digit of each segment
            for (int n = 0; n < l; n++) {
                int finalN = n;
                long charsAtPosition = segments.stream()
                        .map(s -> s.charAt(finalN))
                        .filter(c -> c != '?')
                        .distinct()
                        .count();

                if (charsAtPosition > 1) {
                    // If there are two different characters in the same position, l is too short
                    continue lengthLoop;
                }
            }

            // If all digits match at this length, we have found the minimal pattern length
            return l;
        }

        // If there is no shorter pattern, the barcode length is the shortest possible pattern length
        return barcode.length();
    }

    private List<String> splitByLength(String barcode, int l) {
        List<String> output = new ArrayList<>();

        for (int p = 0; p < barcode.length(); p += l) {
            if (p + l <= barcode.length()) {
                output.add(barcode.substring(p, p + l));
            } else {
                // Pad the last segment with question marks
                var toPad = barcode.substring(p);
                if (!toPad.isEmpty()) {
                    output.add(toPad + "?".repeat(l - toPad.length()));
                }
            }
        }

        return output;
    }
}
