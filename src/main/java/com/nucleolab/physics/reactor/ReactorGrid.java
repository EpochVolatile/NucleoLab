package com.nucleolab.physics.reactor;

import java.util.Arrays;
import java.util.List;

import static com.nucleolab.physics.reactor.ReactorCellType.*;

public record ReactorGrid(int size, List<ReactorCellType> cells) {
    public ReactorGrid {
        if (size < 3 || size > 5 || cells.size() != size * size) throw new IllegalArgumentException("Expected 3–5 square cells");
        cells = List.copyOf(cells);
    }

    public ReactorCellType cell(int x, int z) {
        return x < 0 || z < 0 || x >= size || z >= size ? EMPTY : cells.get(z * size + x);
    }

    public int count(ReactorCellType type) {
        int count = 0;
        for (var cell : cells) if (cell == type) count++;
        return count;
    }

    /** Readable, front-to-back rows shared with the in-game construction diagram. */
    public static ReactorGrid rows(String... rows) {
        int n = rows.length;
        if (Arrays.stream(rows).anyMatch(row -> row.length() != n)) throw new IllegalArgumentException("Not square");
        return new ReactorGrid(n, String.join("", rows).chars().mapToObj(c -> switch (c) {
            case '.' -> EMPTY;
            case '~' -> WATER_COOLANT;
            case 'G' -> GRAPHITE_MODERATOR;
            case 'F' -> LEU_FUEL_ROD;
            case 'C' -> CONTROL_ROD;
            case '#' -> REFLECTOR;
            default -> throw new IllegalArgumentException("Unknown cell " + (char)c);
        }).toList());
    }
}
