package edu.kit.kastel.logic.gameboardlogic;

/**
 * Class that handles the logic for a game piece on the board (such as the farmer king).
 * @author uurce
 */
public class GamePiece {
    private static final String SHOW_STATE_DISPLAY_TEMPLATE = "%s's %s";
    private static final String FARMER_KING_ROLE = "Farmer King";
    private final String teamName;
    private final String role;
    private boolean pieceMoved;

    /**
     * Creates a new game piece with a given role and team name.
     * @param role The role for the game piece.
     * @param teamName The team name for the game piece.
     */
    public GamePiece(String role, String teamName) {
        this.role = role;
        this.teamName = teamName;
        pieceMoved = false;
    }

    /**
     * Creates a new farmer king object for a given team.
     * @param teamName The team name for the farmer king.
     */
    public GamePiece(String teamName) {
        this(FARMER_KING_ROLE, teamName);
    }

    /**
     * Returns the team name of the game piece.
     * @return The team name of the game piece.
     */
    public String getTeamName() {
        return teamName;
    }

    /**
     * Returns the role of the game piece.
     * @return The hole of the game piece.
     */
    public String getRole() {
        return role;
    }

    /**
     * Checks if the game piece has been moved this turn.
     * @return True if the game piece has been moved this turn, false otherwise.
     */
    public boolean hasPieceMoved() {
        return pieceMoved;
    }

    /**
     * Sets whether the game piece has moved or not this turn.
     * @param pieceMoved The value to set for whether the game piece has been moved.
     */
    public void setPieceMoved(boolean pieceMoved) {
        this.pieceMoved = pieceMoved;
    }

    /**
     * Checks whether the game piece is a unit.
     * @return True if the game piece is a unit, false if not.
     */
    public boolean isUnit() {
        return false;
    }

    /**
     * Returns a display of the game piece's state as seen in the show command.
     * @return A string display of the game piece's name and role (if it is a farmer king).
     */
    public String showState() {
        return SHOW_STATE_DISPLAY_TEMPLATE.formatted(teamName, FARMER_KING_ROLE);
    }

    /**
     * Returns the display as seen when getting targeted by a duel.
     * @return The role of the game piece (if it is a farmer king).
     */
    public String getDuelTargetDisplay() {
        return toString();
    }

    @Override
    public String toString() {
        return role;
    }
}
