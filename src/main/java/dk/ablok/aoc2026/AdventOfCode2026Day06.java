package dk.ablok.aoc2026;

import dk.ablok.aoc.AocDay;
import dk.ablok.aoc.AocPuzzle;
import dk.ablok.aoc.exceptions.AocLoadException;
import dk.ablok.aoc.exceptions.AocSolveException;
import dk.ablok.aoc.io.AocInput;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Solution to the Advent of Code 2026 day 6 puzzle
 *
 * <p>
 * <a href="https://adventofcode.com">Advent of code</a> is an annual programming challenge created by
 * <a href="https://adventofcode.com/about">Eric Wastl</a>.
 * </p>
 *
 * @author Anders Birk Sørensen <a href="anders@ablok.dk">anders@ablok.dk</a>;
 */
@AocDay(year = 2026, day = 6)
public class AdventOfCode2026Day06 implements AocPuzzle {

    private static final Pattern LIGHTS_PATTERN = Pattern.compile("^(?<id>\\d+)-(?<connections>[\\d,]+)$");
    private static final Vector2D LIGHT_1_COORDINATES = new Vector2D(47, 30);
    private static final Vector2D LIGHT_2_COORDINATES = new Vector2D(29, 59);
    private static final Vector2D LIGHT_3_COORDINATES = new Vector2D(56, 35);
    private Set<Light> lights;

    @Override
    public void load() throws AocLoadException {
        var input = AocInput.of(this)
                .readInputAsList();

        // Parse ids and connection ids
        Map<Integer, List<Integer>> connectionMap = new HashMap<>();
        for (String line : input) {
            var matcher = LIGHTS_PATTERN.matcher(line);
            if (!matcher.find()) {
                throw new AocLoadException("Unknown pattern found: " + line);
            }

            var id = Integer.parseInt(matcher.group("id"));
            var connections = matcher.group("connections");
            connectionMap.put(id, Arrays.stream(connections.split(",")).map(Integer::parseInt).toList());
        }

        // Add connections to each light
        // Create lights if they don't already exist
        Map<Integer, Light> idMap = new HashMap<>();
        for (Map.Entry<Integer, List<Integer>> connectionsEntry : connectionMap.entrySet()) {
            for (Integer connectionId : connectionsEntry.getValue()) {
                var thisId = connectionsEntry.getKey();
                var thisLight = idMap.computeIfAbsent(thisId, Light::new);
                var otherLight = idMap.computeIfAbsent(connectionId, Light::new);
                thisLight.addConnection(otherLight);
            }
        }

        // Make all connections bidirectional
        for (Light light : idMap.values()) {
            for (Light other : light.getConnections()) {
                other.addConnection(light);
            }
        }

        this.lights = new HashSet<>(idMap.values());
    }

    @Override
    public String part1() throws AocSolveException {
        int maxDistanceToEdge = 0;
        Light lightWithMaxDistanceToEdge = null;

        for (Light light : lights) {
            var newDist = findShortestDistanceToEdge(light);

            if (newDist > maxDistanceToEdge) {
                maxDistanceToEdge = newDist;
                lightWithMaxDistanceToEdge = light;
            }
        }

        if (lightWithMaxDistanceToEdge == null) {
            throw new AocSolveException("No center light was found");
        }

        return Integer.toString(lightWithMaxDistanceToEdge.getId());
    }

    @Override
    public String part2() throws AocSolveException {
        // Fix ID 1,2,3 and 2026 relative to one corner
        fixId123And2026();

        var light1 = getLightById(1);
        var light2 = getLightById(2);
        var light3 = getLightById(3);
        var light2026 = getLightById(2026);

        // Iterate over all possible orientations
        for (int flip = 0; flip <= 1; flip++) {
            for (int rotate = 0; rotate < 4; rotate++) {
                // Find a vector that translates light 1 to the known coordinates
                var translation = LIGHT_1_COORDINATES.subtract(light1.getCoordinates());

                // Check if lights 2 and 3 also match using this translation vector
                if (light2.getCoordinates().add(translation).equals(LIGHT_2_COORDINATES)
                        && light3.getCoordinates().add(translation).equals(LIGHT_3_COORDINATES)) {
                    // If they match, return the coordinates for light 2026
                    var resultCoords = light2026.getCoordinates().add(translation);
                    return String.format("%d,%d", resultCoords.x(), resultCoords.y());
                }

                // Otherwise, rotate each light around the origin
                rotateLight(light1);
                rotateLight(light2);
                rotateLight(light3);
                rotateLight(light2026);
            }

            // If all four rotations fail, flip the x-axis
            flipLight(light1);
            flipLight(light2);
            flipLight(light3);
            flipLight(light2026);
        }

        throw new AocSolveException("No solution found!");
    }

    private void rotateLight(Light light) {
        light.setCoordinates(light.getCoordinates().rotate());
    }

    private void flipLight(Light light) {
        var oldCoords = light.getCoordinates();
        light.setCoordinates(new Vector2D(-oldCoords.x(), oldCoords.y()));
    }

    private void fixId123And2026() {
        // Find a corner and assign it as origin
        var origin = lights.stream()
                .filter(l -> l.getConnections().size() == 2)
                .findAny()
                .orElseThrow();
        origin.setCoordinates(new Vector2D(0, 0));

        // Move along the top edge until a corner is reached
        var next = origin.getConnections().stream()
                .findAny();
        int x = 1;
        while (next.isPresent()) {
            next.get().setCoordinates(new Vector2D(x, 0));
            next = next.get().getConnections().stream()
                    .filter(c -> c.getConnections().size() == 3)
                    .filter(c -> c.getCoordinates() == null)
                    .findFirst();
            x++;
        }

        // Repeat for the left edge
        next = origin.getConnections().stream()
                .filter(c -> c.getCoordinates() == null)
                .findAny();
        int y = 1;
        while (next.isPresent()) {
            next.get().setCoordinates(new Vector2D(0, y));
            next = next.get().getConnections().stream()
                    .filter(c -> c.getConnections().size() == 3)
                    .filter(c -> c.getCoordinates() == null)
                    .findFirst();
            y++;
        }

        // For each lights 1, 2, 3 and 2026, flood-fill outwards until the top and left edges have been reached
        // Use the x-coordinate from the first top-edge found
        // Use the y-coordinate from the first left-edge found
        var insideLights = Stream.of(getLightById(1), getLightById(2), getLightById(3), getLightById(2026))
                .collect(Collectors.toSet());
        for (Light toFix : insideLights) {
            Integer foundX = null;
            Integer foundY = null;

            Set<Light> foundLights = new HashSet<>();
            foundLights.add(toFix);
            while (foundX == null || foundY == null) {
                Set<Light> newLights = new HashSet<>();
                for (Light foundLight : foundLights) {
                    var coordinates = foundLight.getCoordinates();
                    if (foundX == null && coordinates != null && coordinates.y() == 0) {
                        foundX = coordinates.x();
                    }
                    if (foundY == null && coordinates != null && coordinates.x() == 0) {
                        foundY = coordinates.y();
                    }
                    newLights.addAll(foundLight.getConnections());
                }
                foundLights.addAll(newLights);
            }

            toFix.setCoordinates(new Vector2D(foundX, foundY));
        }
    }

    private Light getLightById(int id) {
        return lights.stream()
                .filter(l -> l.getId() == id)
                .findFirst()
                .orElseThrow();
    }

    private int findShortestDistanceToEdge(Light start) throws AocSolveException {
        Set<Light> found = new HashSet<>();
        found.add(start);

        int distance = 0;
        for (int i = 0; i < 21; i++) { // Sanity check
            distance++;

            Set<Light> newLights = new HashSet<>();
            for (Light light : found) {
                for (Light neighbor : light.getConnections()) {
                    if (neighbor.getConnections().size() == 3) {
                        return distance;
                    } else {
                        newLights.add(neighbor);
                    }
                }
            }
            found.addAll(newLights);
        }

        throw new AocSolveException("Fill algorithm should not run for this long");
    }

    static class Light {
        private final int id;
        private final Set<Light> connections = new HashSet<>();
        private Vector2D coordinates;

        public Light(int id) {
            this.id = id;
        }

        public void addConnection(Light connection) {
            connections.add(connection);
        }

        public int getId() {
            return id;
        }

        public Set<Light> getConnections() {
            return connections;
        }

        public Vector2D getCoordinates() {
            return coordinates;
        }

        public void setCoordinates(Vector2D coordinates) {
            this.coordinates = coordinates;
        }
    }

    record Vector2D(
            int x,
            int y
    ) {
        public Vector2D add(Vector2D d) {
            return new Vector2D(x + d.x, y + d.y);
        }

        public Vector2D subtract(Vector2D d) {
            return new Vector2D(x - d.x, y - d.y);
        }

        public Vector2D rotate() {
            return new Vector2D(-y, x);
        }
    }

}
