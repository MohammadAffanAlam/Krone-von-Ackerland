package edu.kit.kastel.logic.gameboardlogic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Class which stores the 7x7 board used in the game.
 * @author uurce
 */
public class GameBoard {
    private static final int[] STARTING_USER_FARMER_KING_CELL = {6, 3};
    private static final int[] STARTING_AI_FARMER_KING_CELL = {0, 3};
    private static final int GRID_SIZE = 7;
    private static final int CELL_DISPLAY_WIDTH = 3;
    private static final String MOVABLE_PIECE_DISPLAY = "*";
    private static final String BLOCKADED_PIECE_DISPLAY = "b";
    private static final String DEFAULT_PIECE_DISPLAY = " ";
    private static final char USER_PLAYER_PIECE = 'x';
    private static final char AI_PLAYER_PIECE = 'y';
    private static final String ROW_NUMBER_SEPARATOR = " ";
    private static final String MERGED_UNIT_QUALIFIER_SEPARATOR = " ";
    private static final String BOARD_HORIZONTAL_DISPLAY_INDENT = "  ";
    private static final String COLUMN_NUMBERS_DISPLAY = "    A   B   C   D   E   F   G";
    private final GamePiece[][] board;
    private SymbolSetComponent absoluteTopLeftCrossSymbol;
    private SymbolSetComponent absoluteTopRightCrossSymbol;
    private SymbolSetComponent absoluteBottomRightCrossSymbol;
    private SymbolSetComponent absoluteBottomLeftCrossSymbol;
    private SymbolSetComponent topMiddleCrossSymbol;
    private SymbolSetComponent rightMiddleCrossSymbol;
    private SymbolSetComponent bottomMiddleCrossSymbol;
    private SymbolSetComponent leftMiddleCrossSymbol;
    private SymbolSetComponent centralCrossSymbol;
    private SymbolSetComponent horizontalConnectionSymbol;
    private SymbolSetComponent verticalConnectionSymbol;
    private final List<Unit> userBoardUnits;
    private final List<int[]> aiBoardUnitCells;
    private int[] userFarmerKingCell;
    private int[] aiFarmerKingCell;
    private final String userTeamName;

    /**
     * Creates a new gameboard object.
     * @param userTeamName The team name for the user.
     * @param aiTeamName The team name for the AI.
     * @param symbolSet An inputted String of length 29, where each character is an element of the symbol set.
     *                  Used in displaying the game board.
     */
    public GameBoard(String userTeamName, String aiTeamName, String symbolSet) {
        board = new GamePiece[GRID_SIZE][GRID_SIZE];
        this.userTeamName = userTeamName;

        userBoardUnits = new ArrayList<>();
        aiBoardUnitCells = new ArrayList<>();
        placePiece(STARTING_USER_FARMER_KING_CELL, new GamePiece(userTeamName));
        placePiece(STARTING_AI_FARMER_KING_CELL, new GamePiece(aiTeamName));
        getPiece(aiFarmerKingCell).setPieceMoved(true);
        initializeSymbolSets(new ArrayList<>(Arrays.asList(symbolSet.split(""))));
    }

    private void initializeSymbolSets(List<String> symbolList) {
        String absoluteTopLeftCross = symbolList.remove(0);
        String absoluteTopRightCross = symbolList.remove(0);
        String absoluteBottomLeftCross = symbolList.remove(0);
        String absoluteBottomRightCross = symbolList.remove(0);
        String absoluteTopMiddleCross = symbolList.remove(0);
        String absoluteRightMiddleCross = symbolList.remove(0);
        String absoluteBottomMiddleCross = symbolList.remove(0);
        String absoluteLeftMiddleCross = symbolList.remove(0);
        String horizontalConnection = symbolList.remove(0);
        String verticalConnection = symbolList.remove(0);
        String centralCross = symbolList.remove(0);

        absoluteTopLeftCrossSymbol = new SymbolSetComponent(absoluteTopLeftCross, symbolList.remove(0));
        absoluteTopRightCrossSymbol = new SymbolSetComponent(absoluteTopRightCross, symbolList.remove(0));
        absoluteBottomLeftCrossSymbol = new SymbolSetComponent(absoluteBottomLeftCross, symbolList.remove(0));
        absoluteBottomRightCrossSymbol = new SymbolSetComponent(absoluteBottomRightCross, symbolList.remove(0));
        topMiddleCrossSymbol = new SymbolSetComponent(absoluteTopMiddleCross, null, null, symbolList.remove(0), symbolList.remove(0));
        rightMiddleCrossSymbol = new SymbolSetComponent(absoluteRightMiddleCross, symbolList.remove(0), null, symbolList.remove(0), null);
        bottomMiddleCrossSymbol = new SymbolSetComponent(absoluteBottomMiddleCross, symbolList.remove(0), symbolList.remove(0), null, null);
        leftMiddleCrossSymbol = new SymbolSetComponent(absoluteLeftMiddleCross, null, symbolList.remove(0), null, symbolList.remove(0));
        horizontalConnectionSymbol = new SymbolSetComponent(horizontalConnection, symbolList.remove(0));
        verticalConnectionSymbol = new SymbolSetComponent(verticalConnection, symbolList.remove(0));
        centralCrossSymbol = new SymbolSetComponent(centralCross, symbolList.remove(0), symbolList.remove(0),
                symbolList.remove(0), symbolList.remove(0));
    }

    /**
     * Returns a list of all of the user's units on the board.
     * @return A list of the user's units on the board.
     */
    public List<Unit> getUserBoardUnits() {
        return userBoardUnits;
    }

    /**
     * Returns a list of all of the cells of the AI's units on the board.
     * @return A list of all of the cells of the AI's units on the board.
     */
    public List<int[]> getAIBoardUnitCells() {
        return aiBoardUnitCells;
    }

    /**
     * Returns the cell of the user's farmer king.
     * @return The cell of the user's farmer king.
     */
    public int[] getUserFarmerKingCell() {
        return userFarmerKingCell.clone();
    }

    /**
     * Returns the cell of the AI's farmer king.
     * @return The cell of the AI's farmer king.
     */
    public int[] getAIFarmerKingCell() {
        return aiFarmerKingCell.clone();
    }

    /**
     * Gets the game piece at a given cell.
     * @param cell The cell from which to return the game piece from.
     * @return The game piece at the given cell.
     */
    public GamePiece getPiece(int[] cell) {
        return board[cell[0]][cell[1]];
    }

    /**
     * Places a game piece at a given cell.
     * @param cell The cell where to place the game piece.
     * @param piece The game piece to place at the cell.
     */
    public void placePiece(int[] cell, GamePiece piece) {
        removePiece(cell);
        board[cell[0]][cell[1]] = piece;

        if (piece.isUnit() && piece.getTeamName().equals(userTeamName)) {
            userBoardUnits.add((Unit) piece);
        } else if (piece.isUnit()) {
            aiBoardUnitCells.add(cell);
        } else if (piece.getTeamName().equals(userTeamName)) {
            userFarmerKingCell = cell.clone();
        } else {
            aiFarmerKingCell = cell.clone();
        }
    }

    /**
     * Places and merges a unit at a given cell.
     * @param cell The cell to start the merge at.
     * @param mergingUnit The unit to merge at the cell with.
     * @return Returns true if a merge was successful, false otherwise.
     */
    public boolean mergeUnit(int[] cell, Unit mergingUnit) {
        UnitStats mergedStats = mergingUnit.getMergedStats((Unit) board[cell[0]][cell[1]]);
        if (mergedStats == null) {
            placePiece(cell, mergingUnit);
            return false;
        }
        Unit targetUnit = (Unit) board[cell[0]][cell[1]];

        String newQualifier = targetUnit.getQualifier() + MERGED_UNIT_QUALIFIER_SEPARATOR +  mergingUnit.getQualifier();
        String teamName = mergingUnit.getTeamName();
        GamePiece mergedUnit = new Unit(teamName, newQualifier, targetUnit.getRole(), mergedStats.attackStat(), mergedStats.defenseStat());
        placePiece(cell, mergedUnit);
        return true;
    }

    /**
     * Removes a piece from a given cell.
     * @param cell The cell to remove the piece from.
     */
    public void removePiece(int[] cell) {
        if (board[cell[0]][cell[1]] == null) {
            return;
        }

        if (board[cell[0]][cell[1]].isUnit()) {
            Unit unitToBeRemoved = (Unit) board[cell[0]][cell[1]];

            if (unitToBeRemoved.getTeamName().equals(userTeamName)) {
                userBoardUnits.remove(unitToBeRemoved);
            } else {
                aiBoardUnitCells.removeIf(coordinates -> coordinates[0] == cell[0] && coordinates[1] == cell[1]);
            }
        }
        board[cell[0]][cell[1]] = null;
    }


    private String gamePieceRepresentation(int row, int column) {
        if (board[row][column] == null) {
            return DEFAULT_PIECE_DISPLAY.repeat(CELL_DISPLAY_WIDTH);
        }
        String unitRepresentation;
        if (board[row][column].getTeamName().equals(userTeamName) && !board[row][column].isUnit()) {
            unitRepresentation = String.valueOf(Character.toUpperCase(USER_PLAYER_PIECE));
        } else if ((board[row][column].getTeamName().equals(userTeamName))) {
            unitRepresentation = String.valueOf(USER_PLAYER_PIECE);
        } else if (!board[row][column].isUnit()) {
            unitRepresentation = String.valueOf(Character.toUpperCase(AI_PLAYER_PIECE));
        } else {
            unitRepresentation = String.valueOf(AI_PLAYER_PIECE);
        }

        if (!board[row][column].hasPieceMoved()) {
            unitRepresentation = MOVABLE_PIECE_DISPLAY + unitRepresentation;
        } else {
            unitRepresentation = DEFAULT_PIECE_DISPLAY + unitRepresentation;
        }
        if (board[row][column].isUnit() && ((Unit) board[row][column]).isBlockading()) {
            unitRepresentation += BLOCKADED_PIECE_DISPLAY;
        } else {
            unitRepresentation += DEFAULT_PIECE_DISPLAY;
        }
        return unitRepresentation;
    }

    /**
     * Gets a string display of the game board when no cell is selected.
     * @param isNotCompact The verbosity type to output the game board with.
     * @return The string display of the game board.
     */
    public String toString(boolean isNotCompact) {
        return toString(new int[]{-GRID_SIZE, -GRID_SIZE}, isNotCompact);
    }

    /**
     * Gets a string display of the game board with a selected cell.
     * @param isNotCompact The verbosity type to output the game board with.
     * @param selectedCell The cell that is selected on the game board.
     * @return The string display of the game board.
     */
    public String toString(int[] selectedCell, boolean isNotCompact) {
        String output = "";

        for (int i = 0; i < GRID_SIZE; i++) {
            if (isNotCompact) {
                output += BOARD_HORIZONTAL_DISPLAY_INDENT;
                for (int j = 0; j < GRID_SIZE; j++) {
                    output += getCrossSymbol(i, j, selectedCell);

                    if ((selectedCell[0] == i || selectedCell[0] == i - 1) && selectedCell[1] == j) {
                        output += horizontalConnectionSymbol.topLeftSelectedSymbol().repeat(CELL_DISPLAY_WIDTH);
                    } else {
                        output += horizontalConnectionSymbol.unselectedSymbol().repeat(CELL_DISPLAY_WIDTH);
                    }
                }

                output += getCrossSymbol(i, GRID_SIZE, selectedCell) + System.lineSeparator();
            }

            output += GRID_SIZE - i + ROW_NUMBER_SEPARATOR;
            for (int j = 0; j < GRID_SIZE; j++) {

                if (selectedCell[0] == i && (selectedCell[1] == j || selectedCell[1] == j - 1)) {
                    output += verticalConnectionSymbol.topLeftSelectedSymbol() + gamePieceRepresentation(i, j);
                } else {
                    output += verticalConnectionSymbol.unselectedSymbol() + gamePieceRepresentation(i, j);
                }
            }

            if (selectedCell[0] == i && selectedCell[1] == GRID_SIZE - 1) {
                output += verticalConnectionSymbol.topLeftSelectedSymbol() + System.lineSeparator();
            } else {
                output += verticalConnectionSymbol.unselectedSymbol() + System.lineSeparator();
            }
        }

        if (isNotCompact) {
            output += BOARD_HORIZONTAL_DISPLAY_INDENT;
            for (int j = 0; j < GRID_SIZE; j++) {
                output += getCrossSymbol(GRID_SIZE, j, selectedCell);

                if (selectedCell[0] == GRID_SIZE - 1 && selectedCell[1] == j) {
                    output += horizontalConnectionSymbol.topLeftSelectedSymbol().repeat(CELL_DISPLAY_WIDTH);
                } else {
                    output += horizontalConnectionSymbol.unselectedSymbol().repeat(CELL_DISPLAY_WIDTH);
                }
            }
            output += getCrossSymbol(GRID_SIZE, GRID_SIZE, selectedCell) + System.lineSeparator();
        }
        output += COLUMN_NUMBERS_DISPLAY;
        return output;
    }

    private String getCrossSymbol(int row, int column, int[] selectedCell) {
        SymbolSetComponent symbolSetComponent = getCrossSymbolComponent(row, column);

        if (row == selectedCell[0] && column == selectedCell[1]) {
            return symbolSetComponent.topLeftSelectedSymbol();
        } else if (row - 1 == selectedCell[0] && column == selectedCell[1]) {
            return symbolSetComponent.bottomLeftSelectedSymbol();
        } else if (row == selectedCell[0] && column - 1 == selectedCell[1]) {
            return symbolSetComponent.topRightSelectedSymbol();
        } else if (row - 1 == selectedCell[0] && column - 1 == selectedCell[1]) {
            return symbolSetComponent.bottomRightSelectedSymbol();
        } else {
            return symbolSetComponent.unselectedSymbol();
        }
    }

    private SymbolSetComponent getCrossSymbolComponent(int row, int column) {
        SymbolSetComponent symbolSetComponent;

        if (row == 0 && column == 0) {
            symbolSetComponent = absoluteTopLeftCrossSymbol;
        } else if (row == 0 && column == GRID_SIZE) {
            symbolSetComponent = absoluteTopRightCrossSymbol;
        } else if (row == GRID_SIZE && column == 0) {
            symbolSetComponent = absoluteBottomLeftCrossSymbol;
        } else if (row == GRID_SIZE && column == GRID_SIZE) {
            symbolSetComponent = absoluteBottomRightCrossSymbol;
        } else if (row == 0) {
            symbolSetComponent = topMiddleCrossSymbol;
        } else if (column == 0) {
            symbolSetComponent = leftMiddleCrossSymbol;
        } else if (column == GRID_SIZE) {
            symbolSetComponent = rightMiddleCrossSymbol;
        } else if (row == GRID_SIZE) {
            symbolSetComponent = bottomMiddleCrossSymbol;
        } else {
            symbolSetComponent = centralCrossSymbol;
        }
        return symbolSetComponent;
    }

    /**
     * Returns the highest attack stat of all units of the user player adjacent to a given cell.
     * @param cell The cell for which all adjacent cells are to be searched through.
     * @return Returns the highest attack stat of neighbouring units of the user player.
     */
    public int getUserMaxAttack(int[] cell) {
        int userMaxAttack = 0;
        for (int[] adjacentCells : AdjacentCellDirections.getAdjacentCells(cell, true)) {
            GamePiece adjacentPiece = getPiece(adjacentCells);
            if (adjacentPiece != null && adjacentPiece.isUnit() && adjacentPiece.getTeamName().equals(userTeamName)) {
                userMaxAttack = Math.max(userMaxAttack, ((Unit) adjacentPiece).getAttackStat());
            }
        }
        return userMaxAttack;
    }

    /**
     * Resets the pieces on the board for a given player, setting the boolean value
     * of whether the piece has moved to false and removing the blockade from all pieces.
     * @param playerName The name of the player whose pieces are to be reset.
     */
    public void resetPieces(String playerName) {
        boolean isUserGettingReset = playerName.equals(userTeamName);

        getPiece(userFarmerKingCell).setPieceMoved(!isUserGettingReset);
        getPiece(aiFarmerKingCell).setPieceMoved(isUserGettingReset);

        for (Unit userUnit : getUserBoardUnits()) {
            userUnit.setPieceMoved(!isUserGettingReset);
        }

        for (int[] unitCells : aiBoardUnitCells) {
            getPiece(unitCells).setPieceMoved(isUserGettingReset);
        }
    }
}
