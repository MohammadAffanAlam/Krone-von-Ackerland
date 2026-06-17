package edu.kit.kastel.logic.gamelogic;

import edu.kit.kastel.logic.GameLogicException;
import edu.kit.kastel.logic.gameboardlogic.GameBoard;
import edu.kit.kastel.logic.gameboardlogic.GamePiece;
import edu.kit.kastel.logic.gameboardlogic.Unit;

/**
 * The class handling the main turn logic for the game.
 * @author uurce
 */
public class Game {
    private static final String CARD_IN_HAND_DISPLAY = "[%d] %s";
    private static final String NO_UNIT_SELECTED_DISPLAY = "<no unit>";
    private static final String STATE_DISPLAY_INDENT = "  ";
    private static final String STATE_DISPLAY_PADDING = " ";
    private static final String HEALTH_DISPLAY = "/8000 LP";
    private static final String DECK_COUNT_DISPLAY = "DC: %d/40";
    private static final String BOARD_COUNT_DISPLAY = "BC: %d/5";
    private static final String UNIT_NO_LONGER_BLOCKS_TEXT = "%s no longer blocks." + System.lineSeparator();
    private static final String UNIT_REVEALED_TEXT = "%s was flipped on %s!" + System.lineSeparator();
    private static final String UNIT_BLOCKADING_TEXT = "%s (%s) blocks!" + System.lineSeparator();
    private static final String DUEL_START_TEXT = "%s attacks %s on %s!" + System.lineSeparator();
    private static final String DAMAGE_TAKEN_TEXT = "%s takes %d damage!" + System.lineSeparator();
    private static final String UNIT_ELIMINATED_TEXT = "%s was eliminated!" + System.lineSeparator();
    private static final String PIECE_MOVES_TEXT = "%s moves to %s." + System.lineSeparator();
    private static final String TEAM_LOST_TEXT = "%s's life points dropped to 0!" + System.lineSeparator();
    private static final String VICTORY_TEXT = "%s wins!" + System.lineSeparator();
    private static final String MERGE_ATTEMPT_TEXT =  "%s and %s on %s join forces!" + System.lineSeparator();
    private static final String SUCCESSFUL_MERGE_TEXT = "Success!" + System.lineSeparator();
    private static final String UNSUCCESSFUL_MERGE_TEXT = "Union failed. %s was eliminated." + System.lineSeparator();
    private static final String UNIT_PLACED_TEXT = "%s places %s on %s." + System.lineSeparator();
    private static final String NEW_TURN_TEXT = "It is %s's turn!" + System.lineSeparator();
    private static final String EMPTY_DECK_TEXT = "%s has no cards left in the deck!" + System.lineSeparator();
    private static final String NO_SELECTED_CELL_ERROR = "ERROR: No cell was selected for the command.";
    private static final String NO_SELECTED_PIECE_ERROR = "ERROR: No game piece was selected for the command.";
    private static final String INVALID_MOVEMENT_ERROR = "ERROR: The game piece cannot be moved to the inputted field.";
    private static final String INVALID_PLACEMENT_ERROR = "ERROR: The game piece cannot be placed on the inputted field.";
    private static final String FARMER_KING_ATTACKING_ERROR = "ERROR: The Farmer King cannot duel an enemy unit/Farmer King.";
    private static final String UNIT_ALREADY_REVEALED_ERROR = "ERROR: The Unit is already flipped/revealed.";
    private static final String PIECE_ALREADY_MOVED_ERROR = "ERROR: The piece has already moved this turn.";
    private static final String FARMER_KING_SELECTED_ERROR = "ERROR: A unit must be selected for this action.";
    private static final String ENEMY_PIECE_SELECTED_ERROR = "ERROR: The piece selected is not from team %s.";
    private static final String UNIT_MOVING_TO_ALLY_FARMER_KING_ERROR = "ERROR: A unit cannot move to the same field as its farmer king.";
    private static final String UNIT_PLACED_ON_FARMER_KING_ERROR = "ERROR: A unit cannot be placed on a farmer king.";
    private static final String UNIT_PLACED_ON_ENEMY_ERROR = "ERROR: A unit cannot be placed on an enemy unit.";
    private static final int STATE_DISPLAY_LENGTH = 29;
    private static final char FIRST_COLUMN_CHARACTER = 'A';
    private static final int MAX_BOARD_COUNT = 5;
    private static final int LAST_ROW_INDEX = 7;
    private final Player userPlayer;
    private final Player aiPlayer;
    private final boolean outputModeIsNotCompact;
    private final GameBoard gameBoard;
    private int[] selectedCell;
    private boolean gameOver = false;
    /**
     * Creates a new game instance.
     * @param userPlayer The player object to be controlled by the user.
     * @param aiPlayer The player object to be controlled by the AI.
     * @param outputModeIsNotCompact A boolean value for whether the verbosity is compact or not. (False if compact)
     * @param symbolSet The String containing the symbol set to be used for the display of the game board.
     */
    public Game(Player userPlayer, Player aiPlayer, boolean outputModeIsNotCompact, String symbolSet) {
        gameBoard = new GameBoard(userPlayer.getPlayerName(), aiPlayer.getPlayerName(), symbolSet);
        this.userPlayer = userPlayer;
        this.aiPlayer = aiPlayer;
        this.outputModeIsNotCompact = outputModeIsNotCompact;
    }
    /**
     * Selects a specific cell.
     * @param cell The cell to be selected.
     * @return A string output detailing the events of the turn.
     */
    public String selectCell(int[] cell) {
        selectedCell = cell.clone();
        try {
            return this + System.lineSeparator() + showSelectedCell(userPlayer.getPlayerName());
        } catch (GameLogicException ignored) { // Unreachable exception, as a check is made beforehand.
        }
        return null;
    }
    /**
     * Places a new unit on the selected cell.
     * @param newUnit The unit object to place on the selected cell.
     * @param playerName The name of the player who is placing the new unit.
     * @return A string output detailing the events of the turn.
     * @throws GameLogicException Throws a game logic exception if the placement of the unit is invalid.
     */
    public String placeNewUnit(Unit newUnit, String playerName) throws GameLogicException {
        if (selectedCell == null) {
            throw new GameLogicException(NO_SELECTED_CELL_ERROR);
        }
        if (playerName.equals(userPlayer.getPlayerName())
                && (Math.abs(selectedCell[0] - gameBoard.getUserFarmerKingCell()[0]) > 1
                || Math.abs(selectedCell[1] - gameBoard.getUserFarmerKingCell()[1]) > 1)) {
            throw new GameLogicException(INVALID_PLACEMENT_ERROR);
        }
        String output = UNIT_PLACED_TEXT.formatted(newUnit.getTeamName(), newUnit, cellToCoordinate(selectedCell));
        GamePiece selectedPiece = gameBoard.getPiece(selectedCell);
        if (selectedPiece == null) {
            gameBoard.placePiece(selectedCell, newUnit);
        } else if (!selectedPiece.isUnit()) {
            throw new GameLogicException(UNIT_PLACED_ON_FARMER_KING_ERROR);
        } else if (selectedPiece.isUnit() && selectedPiece.getTeamName().equals(newUnit.getTeamName())) {
            output += MERGE_ATTEMPT_TEXT.formatted(newUnit, selectedPiece, cellToCoordinate(selectedCell));
            if (gameBoard.mergeUnit(selectedCell, newUnit)) {
                output += SUCCESSFUL_MERGE_TEXT;
            } else {
                output += UNSUCCESSFUL_MERGE_TEXT.formatted(newUnit);
            }
        } else {
            throw new GameLogicException(UNIT_PLACED_ON_ENEMY_ERROR);
        }

        if ((getPlayerByName(playerName) == userPlayer && gameBoard.getUserBoardUnits().size() > MAX_BOARD_COUNT)
                || (getPlayerByName(playerName) == aiPlayer && gameBoard.getAIBoardUnitCells().size() > MAX_BOARD_COUNT)) {
            output += UNIT_ELIMINATED_TEXT.formatted(gameBoard.getPiece(selectedCell));
            gameBoard.removePiece(selectedCell);
        }

        return output;
    }
    /**
     * Moves a selected game piece to an inputted cell.
     * @param newCell The new cell to move the selected game piece to.
     * @param playerName The name of the player who is moving the piece.
     * @return A string output detailing the events of the turn.
     * @throws GameLogicException Throws a game logic exception if the piece movement is invalid.
     */
    public String movePiece(int[] newCell, String playerName) throws GameLogicException {
        if (selectedCell == null || gameBoard.getPiece(selectedCell) == null) {
            throw new GameLogicException(NO_SELECTED_PIECE_ERROR);
        }
        GamePiece pieceToBeMoved = gameBoard.getPiece(selectedCell);
        if (Math.abs(selectedCell[0] - newCell[0]) + Math.abs(selectedCell[1] - newCell[1]) > 1) {
            throw new GameLogicException(INVALID_MOVEMENT_ERROR);
        }
        if (pieceToBeMoved.hasPieceMoved()) {
            throw new GameLogicException(PIECE_ALREADY_MOVED_ERROR);
        }
        String output = "";
        if (pieceToBeMoved.isUnit() && ((Unit) pieceToBeMoved).isBlockading()) {
            output += UNIT_NO_LONGER_BLOCKS_TEXT.formatted(pieceToBeMoved);
            ((Unit) pieceToBeMoved).setBlockading(false);
        }
        GamePiece pieceAtLocation = gameBoard.getPiece(newCell);
        if (pieceAtLocation == null || pieceToBeMoved == pieceAtLocation) {
            gameBoard.removePiece(selectedCell);
            gameBoard.placePiece(newCell, pieceToBeMoved);
            pieceToBeMoved.setPieceMoved(true);
            selectCell(newCell);
            output += PIECE_MOVES_TEXT.formatted(pieceToBeMoved, cellToCoordinate(newCell));
        } else if (pieceAtLocation.getTeamName().equals(pieceToBeMoved.getTeamName())) {
            if (pieceToBeMoved.isUnit() && pieceAtLocation.isUnit()) {
                gameBoard.removePiece(selectedCell);
                pieceToBeMoved.setPieceMoved(true);
                output += PIECE_MOVES_TEXT.formatted(pieceToBeMoved, cellToCoordinate(newCell));
                output += MERGE_ATTEMPT_TEXT.formatted(pieceToBeMoved, pieceAtLocation, cellToCoordinate(newCell));
                selectCell(newCell);
                if (gameBoard.mergeUnit(newCell, (Unit) pieceToBeMoved)) {
                    output += SUCCESSFUL_MERGE_TEXT;
                } else {
                    output += UNSUCCESSFUL_MERGE_TEXT.formatted(pieceAtLocation);
                }
                return output + this + System.lineSeparator() + showSelectedCell(playerName);
            } else if (!pieceToBeMoved.isUnit() && pieceAtLocation.isUnit()) {
                pieceToBeMoved.setPieceMoved(true);
                gameBoard.removePiece(selectedCell);
                gameBoard.placePiece(newCell, pieceToBeMoved);
                selectCell(newCell);
                output += PIECE_MOVES_TEXT.formatted(pieceToBeMoved, cellToCoordinate(newCell));
            } else {
                throw new GameLogicException(UNIT_MOVING_TO_ALLY_FARMER_KING_ERROR);
            }
        } else {
            if (pieceToBeMoved.isUnit()) {
                pieceToBeMoved.setPieceMoved(true);
                output += duel((Unit) pieceToBeMoved, newCell);
            } else {
                throw new GameLogicException(FARMER_KING_ATTACKING_ERROR);
            }
        }
        return output + this + System.lineSeparator() + showSelectedCell(playerName);
    }
    /**
     * Simulates a duel between a given unit and the enemy at a specific cell.
     * @param duelist The unit who is initiating the duel at the enemy cell.
     * @param enemyCell The cell which holds the enemy that is to be duelled.
     * @return A string output detailing the events of the duel.
     */
    private String duel(Unit duelist, int[] enemyCell) {
        GamePiece enemy = gameBoard.getPiece(enemyCell);
        String output = DUEL_START_TEXT.formatted(duelist.getStatsDisplay(), enemy.getDuelTargetDisplay(), cellToCoordinate(enemyCell));
        if (duelist.reveal()) {
            output += UNIT_REVEALED_TEXT.formatted(duelist.getStatsDisplay(), cellToCoordinate(selectedCell));
        }
        if (!enemy.isUnit()) {
            output += DAMAGE_TAKEN_TEXT.formatted(enemy.getTeamName(), duelist.getAttackStat());
            getPlayerByName(enemy.getTeamName()).reduceHealth(duelist.getAttackStat());
        } else {
            Unit enemyUnit = (Unit) enemy;
            if (enemyUnit.reveal()) {
                output += UNIT_REVEALED_TEXT.formatted(enemyUnit.getStatsDisplay(), cellToCoordinate(enemyCell));
            }
            if (enemyUnit.isBlockading()) {
                if (duelist.getAttackStat() > enemyUnit.getDefenseStat()) {
                    gameBoard.removePiece(selectedCell);
                    gameBoard.removePiece(enemyCell);
                    gameBoard.placePiece(enemyCell, duelist);
                    selectCell(enemyCell);
                    output += UNIT_ELIMINATED_TEXT.formatted(enemyUnit);
                    output += PIECE_MOVES_TEXT.formatted(duelist, cellToCoordinate(enemyCell));
                } else {
                    int damage = enemyUnit.getDefenseStat() - duelist.getAttackStat();
                    output +=  DAMAGE_TAKEN_TEXT.formatted(duelist.getTeamName(), damage);
                    getPlayerByName(duelist.getTeamName()).reduceHealth(damage);
                }
            } else {
                gameBoard.removePiece(selectedCell);
                int damage = duelist.getAttackStat() - enemyUnit.getAttackStat();
                if (damage > 0) {
                    gameBoard.removePiece(enemyCell);
                    gameBoard.placePiece(enemyCell, duelist);
                    selectCell(enemyCell);
                    output += UNIT_ELIMINATED_TEXT.formatted(enemyUnit) + DAMAGE_TAKEN_TEXT.formatted(enemyUnit.getTeamName(), damage);
                    output += PIECE_MOVES_TEXT.formatted(duelist, cellToCoordinate(enemyCell));
                    getPlayerByName(enemyUnit.getTeamName()).reduceHealth(damage);
                } else if (damage < 0) {
                    output += UNIT_ELIMINATED_TEXT.formatted(duelist) + DAMAGE_TAKEN_TEXT.formatted(duelist.getTeamName(), -damage);
                    getPlayerByName(duelist.getTeamName()).reduceHealth(-damage);
                } else {
                    gameBoard.removePiece(enemyCell);
                    output += UNIT_ELIMINATED_TEXT.formatted(duelist) + UNIT_ELIMINATED_TEXT.formatted(enemyUnit);
                }
            }
        }
        if (userPlayer.getHealth() <= 0) {
            output += TEAM_LOST_TEXT.formatted(userPlayer.getPlayerName()) + VICTORY_TEXT.formatted(aiPlayer.getPlayerName());
            gameOver = true;
        } else if (aiPlayer.getHealth() <= 0) {
            output += TEAM_LOST_TEXT.formatted(aiPlayer.getPlayerName()) + VICTORY_TEXT.formatted(userPlayer.getPlayerName());
            gameOver = true;
        }
        return output;
    }
    /**
     * Blockades the selected unit.
     * @param playerName The name of the player who is setting the blockade.
     * @return A string output detailing the events of the turn.
     * @throws GameLogicException Throws an exception if no unit from the player's team was selected,
     *     or if the unit had already moved or was already blockading.
     */
    public String blockadeUnit(String playerName) throws GameLogicException {
        validityCheck(playerName);
        GamePiece selectedPiece = gameBoard.getPiece(selectedCell);
        Unit selectedUnit = (Unit) selectedPiece;
        selectedUnit.setBlockading(true);
        selectedUnit.setPieceMoved(true);
        return UNIT_BLOCKADING_TEXT.formatted(selectedUnit, cellToCoordinate(selectedCell)) + this
                + System.lineSeparator() + showSelectedCell(playerName);
    }
    /**
     * Flips to reveal the selected unit.
     * @param playerName The name of the player who is flipping the unit.
     * @return A string output detailing the events of the turn.
     * @throws GameLogicException Throws an exception if no unit from the player's team was selected, or if the unit had already moved.
     */
    public String flipUnit(String playerName) throws GameLogicException {
        validityCheck(playerName);
        GamePiece selectedPiece = gameBoard.getPiece(selectedCell);
        Unit selectedUnit = (Unit) selectedPiece;
        if (!selectedUnit.reveal()) {
            throw new GameLogicException(UNIT_ALREADY_REVEALED_ERROR);
        }
        return UNIT_REVEALED_TEXT.formatted(selectedUnit.getStatsDisplay(), cellToCoordinate(selectedCell)) + this
                + System.lineSeparator() + showSelectedCell(playerName);
    }
    /**
     * Displays information from the selected cell.
     * @param playerName The name of the player who is attempting to show information on the selected cell.
     * @return A string output of the selected cell.
     * @throws GameLogicException Throws an exception if no cell was selected.
     */
    public String showSelectedCell(String playerName) throws GameLogicException {
        if (selectedCell == null) {
            throw new GameLogicException(NO_SELECTED_CELL_ERROR);
        }
        GamePiece selectedPiece = gameBoard.getPiece(selectedCell);
        if (gameBoard.getPiece(selectedCell) == null) {
            return NO_UNIT_SELECTED_DISPLAY;
        }
        if (selectedPiece.isUnit() && !selectedPiece.getTeamName().equals(playerName) && ((Unit) selectedPiece).isHidden()) {
            return ((Unit) selectedPiece).showStateHidden();
        }
        return selectedPiece.showState();
    }
    /**
     * Outputs all of the cards in the user's player object's hand.
     * @return A string output of all the cards in the user's hand.
     * @throws GameLogicException Throws an exception if there was an error in getting unit from hand.
     */
    public String showUserPlayerHand() throws GameLogicException {
        String output = "";
        for (int i = 0; i < userPlayer.getHandSize(); i++) {
            output += CARD_IN_HAND_DISPLAY.formatted(i + 1, userPlayer.getUnitFromHand(i).getStatsDisplay()) + System.lineSeparator();
        }
        return output.substring(0, output.length() - 1);
    }
    /**
     * Outputs the state of the game, including health, board count, and deck count of both players.
     * @return A string output of the state of the game.
     */
    public String stateGame() {
        String output = "";
        output += padGameState(userPlayer.getPlayerName(), aiPlayer.getPlayerName()) + System.lineSeparator();
        output += padGameState(userPlayer.getHealth() + HEALTH_DISPLAY, aiPlayer.getHealth() + HEALTH_DISPLAY) + System.lineSeparator();
        String userDeckCountDisplay = DECK_COUNT_DISPLAY.formatted(userPlayer.getDeckCount());
        String aiDeckCountDisplay = DECK_COUNT_DISPLAY.formatted(aiPlayer.getDeckCount());
        output += padGameState(userDeckCountDisplay, aiDeckCountDisplay) + System.lineSeparator();
        String userBoardCountDisplay = BOARD_COUNT_DISPLAY.formatted(gameBoard.getUserBoardUnits().size());
        String aiBoardCountDisplay = BOARD_COUNT_DISPLAY.formatted(gameBoard.getAIBoardUnitCells().size());
        output += padGameState(userBoardCountDisplay, aiBoardCountDisplay) + System.lineSeparator() + this;
        if (selectedCell != null) {
            try {
                output += System.lineSeparator() + showSelectedCell(userPlayer.getPlayerName());
            } catch (GameLogicException ignored) { // Unreachable exception, as a check is made beforehand for a null selected cell.
            }
        }
        return output;
    }
    private String padGameState(String userState, String aiState) {
        return STATE_DISPLAY_INDENT + userState
                + STATE_DISPLAY_PADDING.repeat(STATE_DISPLAY_LENGTH - userState.length() - aiState.length()) + aiState;
    }
    private Player getPlayerByName(String name) {
        if (aiPlayer.getPlayerName().equals(name)) {
            return aiPlayer;
        }
        return userPlayer;
    }
    private void validityCheck(String playerName) throws GameLogicException {
        if (selectedCell == null || gameBoard.getPiece(selectedCell) == null) {
            throw new GameLogicException(NO_SELECTED_PIECE_ERROR);
        } else if (!gameBoard.getPiece(selectedCell).getTeamName().equals(playerName)) {
            throw new GameLogicException(ENEMY_PIECE_SELECTED_ERROR.formatted(playerName));
        } else if (!gameBoard.getPiece(selectedCell).isUnit()) {
            throw new GameLogicException(FARMER_KING_SELECTED_ERROR);
        } else if (gameBoard.getPiece(selectedCell).hasPieceMoved()) {
            throw new GameLogicException(PIECE_ALREADY_MOVED_ERROR);
        }
    }

    private String cellToCoordinate(int[] cell) {
        return (char) (FIRST_COLUMN_CHARACTER + cell[1]) + (Integer.toString(LAST_ROW_INDEX - cell[0]));
    }
    /**
     * Checks if the game in this instance is over.
     * @return True if the game is over, false if not.
     */
    public boolean isGameOver() {
        return gameOver;
    }
    /**
     * Returns the board of the game instance.
     * @return The game board associated with the current game.
     */
    public GameBoard getGameBoard() {
        return gameBoard;
    }
    /**
     * Starts the player's turn, drawing a new card and resetting all their pieces on the board.
     * @param playerName The name of the player whose turn is to begin.
     * @return A string output detailing the start of the new turn.
     */
    public String startPlayerTurn(String playerName) {
        String output = NEW_TURN_TEXT.formatted(playerName);
        selectedCell = null;
        gameBoard.resetPieces(playerName);
        if (getPlayerByName(playerName).addCardToHand()) {
            if (playerName.equals(userPlayer.getPlayerName())) {
                return output + EMPTY_DECK_TEXT.formatted(userPlayer.getPlayerName()) + VICTORY_TEXT.formatted(aiPlayer.getPlayerName());
            }
            return output + EMPTY_DECK_TEXT.formatted(aiPlayer.getPlayerName()) + VICTORY_TEXT.formatted(userPlayer.getPlayerName());
        }
        getPlayerByName(playerName).setPlacedUnitInTurn(false);
        return output;
    }
    /**
     * Displays the board of the game.
     * @return The current state of the board of the game instance.
     */
    @Override
    public String toString() {
        if (selectedCell != null) {
            return gameBoard.toString(selectedCell, outputModeIsNotCompact);
        }
        return gameBoard.toString(outputModeIsNotCompact);
    }
}