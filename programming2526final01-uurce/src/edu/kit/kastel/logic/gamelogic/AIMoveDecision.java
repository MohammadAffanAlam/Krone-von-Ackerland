package edu.kit.kastel.logic.gamelogic;

import edu.kit.kastel.logic.gameboardlogic.AdjacentCellDirections;

/**
 * An enum storing all possible AI decisions in regard to moving a unit.
 * @author uurce
 */
public enum AIMoveDecision {
    /**
     * The enum value for moving a unit up (contains the direction of the adjacent cell to move to).
     */
    MOVE_UP(AdjacentCellDirections.TOP),
    /**
     * The enum value for moving a unit right (contains the direction of the adjacent cell to move to).
     */
    MOVE_RIGHT(AdjacentCellDirections.RIGHT),
    /**
     * The enum value for moving a unit down (contains the direction of the adjacent cell to move to).
     */
    MOVE_DOWN(AdjacentCellDirections.BOTTOM),
    /**
     * The enum value for moving a unit left (contains the direction of the adjacent cell to move to).
     */
    MOVE_LEFT(AdjacentCellDirections.LEFT),
    /**
     * The enum value for blockading a unit.
     */
    BLOCKADE,
    /**
     * The enum value for doing an en place movement with a unit.
     */
    EN_PLACE_MOVE;

    private final AdjacentCellDirections movementDirection;

    AIMoveDecision(AdjacentCellDirections movementDirection) {
        this.movementDirection = movementDirection;
    }

    AIMoveDecision() {
        this(null);
    }

    /**
     * Returns the horizontal movement for a unit if moving up, right, down, or left.
     * @return The int value of the horizontal shift (0 if there is no horizontal shift,
     *     1 if it is the cell to the right, and -1 if it is the cell to the left).
     */
    public int getHorizontalMovement() {
        return movementDirection.getHorizontalShift();
    }

    /**
     * Returns the vertical movement for a unit if moving up, right, down, or left.
     * @return The int value of the vertical shift (0 if there is no vertical shift,
     *     -1 if it is the cell above, and 1 if it is the cell below).
     */
    public int getVerticalMovement() {
        return movementDirection.getVerticalShift();
    }
}
