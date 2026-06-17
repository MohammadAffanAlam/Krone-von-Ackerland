package edu.kit.kastel.logic.gameboardlogic;

import java.util.ArrayList;
import java.util.List;

/**
 * An enum for storing the horizontal and vertical shifts for every adjacent cell.
 * @author uurce
 */
public enum AdjacentCellDirections {
    /**
     * The enum value for the adjacent cell above.
     */
    TOP(0, -1),
    /**
     * The enum value for the adjacent cell above and to the right.
     */
    TOP_RIGHT(1, -1),
    /**
     * The enum value for the adjacent cell to the right.
     */
    RIGHT(1, 0),
    /**
     * The enum value for the adjacent cell below and to the right.
     */
    BOTTOM_RIGHT(1, 1),
    /**
     * The enum value for the adjacent cell below.
     */
    BOTTOM(0, 1),
    /**
     * The enum value for the adjacent cell below and to the left.
     */
    BOTTOM_LEFT(-1, 1),
    /**
     * The enum value for the adjacent cell left.
     */
    LEFT(-1, 0),
    /**
     * The enum value for the adjacent cell above and to the left.
     */
    TOP_LEFT(-1, -1);

    private static final int GRID_SIZE = 7;
    private final int horizontalShift;
    private final int verticalShift;
    AdjacentCellDirections(int horizontalShift, int verticalShift) {
        this.horizontalShift = horizontalShift;
        this.verticalShift = verticalShift;
    }

    /**
     * Returns the horizontal shift of an adjacent cell direction.
     * @return The horizontal shift of an adjacent cell direction.
     */
    public int getHorizontalShift() {
        return horizontalShift;
    }

    /**
     * Returns the vertical shift of an adjacent cell direction.
     * @return The vertical shift of an adjacent cell direction.
     */
    public int getVerticalShift() {
        return verticalShift;
    }

    /**
     * Gets adjacent cells around a specific cell.
     * @param cell The cell from which to return the adjacent cells.
     * @param onlyCardinalDirections A boolean value for whether to return only the
     *                               4 cardinal directions around a cell or all 8 adjacent cells.
     * @return A list of adjacent cells around the cell.
     */
    public static List<int[]> getAdjacentCells(int[] cell, boolean onlyCardinalDirections)  {
        List<int[]> adjacentCells = new ArrayList<>();

        for (AdjacentCellDirections direction : values()) {
            if (onlyCardinalDirections && (Math.abs(direction.horizontalShift) + Math.abs(direction.verticalShift) > 1)) {
                continue;
            }
            int[] newCell = {cell[0] + direction.verticalShift, cell[1] + direction.horizontalShift};

            if (0 <= newCell[0] && newCell[0] < GRID_SIZE && 0 <= newCell[1] && newCell[1] < GRID_SIZE) {
                adjacentCells.add(newCell);
            }
        }

        return adjacentCells;
    }

}
