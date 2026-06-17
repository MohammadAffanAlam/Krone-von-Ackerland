package edu.kit.kastel.logic.gamelogic;

import edu.kit.kastel.logic.GameLogicException;
import edu.kit.kastel.logic.gameboardlogic.AdjacentCellDirections;
import edu.kit.kastel.logic.gameboardlogic.GameBoard;
import edu.kit.kastel.logic.gameboardlogic.GamePiece;
import edu.kit.kastel.logic.gameboardlogic.Unit;
import edu.kit.kastel.logic.gameboardlogic.UnitStats;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Class that handles the moves of the game AI.
 * @author uurce
 */
public class GameAI {
    private static final int GRID_SIZE = 7;
    private static final int FARMER_KING_MOVEMENT_DISTANCE_SCORE = -1;
    private static final int FELLOW_PRESENT_SCORE = -3;
    private static final int SURROUNDING_FELLOWS_SCORE = 1;
    private static final int SURROUNDING_ENEMIES_SCORE = -2;
    private static final int UNIT_STEPS_MULTIPLIER = 10;
    private static final int ATTACKING_HIDDEN_UNIT_SCORE_DECREMENT = -500;
    private static final int STANDARD_DUEL_SCORE_MULTIPLIER = 2;
    private static final int BLOCKADE_AND_EN_PLACE_SCORE_COEFFICIENT = 100;
    private final Player aiPlayer;
    private final Game game;
    private final Random random;

    /**
     * Creates a new instance of a game AI Object.
     * @param aiPlayer The player for which the AI plays for.
     * @param game The game instance in which the AI plays in.
     * @param random The random object used for the calculations of the random decisions.
     */
    public GameAI(Player aiPlayer, Game game, Random random) {
        this.aiPlayer = aiPlayer;
        this.random = random;
        this.game = game;
    }

    /**
     * Returns an array of adjacent cell directions in the cardinal directions.
     * @return An array of 4 adjacent cell directions: top, right, bottom, left.
     */
    private static AdjacentCellDirections[] getCardinalDirections() {
        return new AdjacentCellDirections[]{AdjacentCellDirections.TOP, AdjacentCellDirections.RIGHT,
                                            AdjacentCellDirections.BOTTOM, AdjacentCellDirections.LEFT};
    }

    /**
     * Method which moves the AI's farmer king.
     * @return A string output of what occurred as a result of the AI's move.
     * @throws GameLogicException throws any game logic exceptions from moving a piece.
     */
    public String moveFarmerKing() throws GameLogicException {
        GameBoard board = game.getGameBoard();
        int[] farmerKingCell = board.getAIFarmerKingCell();
        List<int[]> optimalMoves = new LinkedList<>();
        List<Integer> optimalMoveWeightings = new ArrayList<>();
        int maxScore = Integer.MIN_VALUE;
        for (int[] adjacentCell : AdjacentCellDirections.getAdjacentCells(farmerKingCell, true)) {
            int score = FARMER_KING_MOVEMENT_DISTANCE_SCORE;
            GamePiece piece = board.getPiece(adjacentCell);
            if (piece != null && !piece.getTeamName().equals(aiPlayer.getPlayerName())) {
                continue;
            }
            if (piece != null && piece.getTeamName().equals(aiPlayer.getPlayerName())) {
                score += FELLOW_PRESENT_SCORE;
            }
            for (int[] surroundingCell : AdjacentCellDirections.getAdjacentCells(adjacentCell, false)) {
                boolean isCurrentCell = farmerKingCell[0] == surroundingCell[0] && farmerKingCell[1] == surroundingCell[1];
                if (isCurrentCell || board.getPiece(surroundingCell) == null) {
                    continue;
                }
                if (board.getPiece(surroundingCell).getTeamName().equals(aiPlayer.getPlayerName())) {
                    score += SURROUNDING_FELLOWS_SCORE;
                } else {
                    score += SURROUNDING_ENEMIES_SCORE;
                }
            }
            if (score >= maxScore) {
                if (score > maxScore) {
                    maxScore = score;
                    optimalMoves.clear();
                    optimalMoveWeightings.clear();
                }
                optimalMoves.add(adjacentCell);
                optimalMoveWeightings.add(1);
            }
        }
        int enPlaceScore = 0;
        for (int[] surroundingCell : AdjacentCellDirections.getAdjacentCells(farmerKingCell, false)) {
            boolean isCurrentCell = farmerKingCell[0] == surroundingCell[0] && farmerKingCell[1] == surroundingCell[1];
            if (isCurrentCell || board.getPiece(surroundingCell) == null) {
                continue;
            }
            if (board.getPiece(surroundingCell).getTeamName().equals(aiPlayer.getPlayerName())) {
                enPlaceScore += SURROUNDING_FELLOWS_SCORE;
            } else {
                enPlaceScore += SURROUNDING_ENEMIES_SCORE;
            }
        }
        if (enPlaceScore >= maxScore) {
            if (enPlaceScore > maxScore) {
                optimalMoves.clear();
                optimalMoveWeightings.clear();
            }
            optimalMoves.add(farmerKingCell);
            optimalMoveWeightings.add(1);
        }
        game.selectCell(farmerKingCell);
        return game.movePiece(optimalMoves.get(randomSampling(optimalMoveWeightings)), aiPlayer.getPlayerName());
    }

    /**
     * Method which places a new unit from the AI's player's hand.
     * @return A string output of what occurred as a result of the AI's decision.
     * @throws GameLogicException throws any game logic exceptions from placing a unit.
     */
    public String placeNewUnit() throws GameLogicException {
        GameBoard board = game.getGameBoard();
        int[] aiFarmerKingCell = game.getGameBoard().getAIFarmerKingCell();
        int[] enemyFarmerKingCell = game.getGameBoard().getUserFarmerKingCell();
        List<int[]> optimalCells = new LinkedList<>();
        List<Integer> optimalCellWeightings = new ArrayList<>();
        int maxScore = Integer.MIN_VALUE;

        for (int[] adjacentCell : AdjacentCellDirections.getAdjacentCells(aiFarmerKingCell, false)) {
            int score = -Math.abs(enemyFarmerKingCell[0] - adjacentCell[0]) - Math.abs(enemyFarmerKingCell[1] - adjacentCell[1]);

            for (int[] surroundingCell : AdjacentCellDirections.getAdjacentCells(adjacentCell, true)) {
                GamePiece surroundingPiece = board.getPiece(surroundingCell);
                if (surroundingPiece != null && surroundingPiece.getTeamName().equals(aiPlayer.getPlayerName())) {
                    score -= SURROUNDING_FELLOWS_SCORE;
                } else if (surroundingPiece != null) {
                    score -= SURROUNDING_ENEMIES_SCORE;
                }
            }

            if (score > maxScore) {
                maxScore = score;
                optimalCells.clear();
                optimalCellWeightings.clear();
                optimalCells.add(adjacentCell);
                optimalCellWeightings.add(1);
            } else if (score == maxScore) {
                optimalCells.add(adjacentCell);
                optimalCellWeightings.add(1);
            }
        }

        if (optimalCells.isEmpty()) {
            return "";
        }

        int[] placementCell = optimalCells.get(randomSampling(optimalCellWeightings));
        game.selectCell(placementCell);

        List<Integer> unitSelectionWeightings = new ArrayList<>();
        for (int i = 0; i < aiPlayer.getHandSize(); i++) {
            unitSelectionWeightings.add(aiPlayer.getUnitFromHand(i).getAttackStat());
        }

        Unit newUnit = aiPlayer.getUnitFromHand(randomSampling(unitSelectionWeightings));

        aiPlayer.removeUnitFromHand(newUnit);
        return game.placeNewUnit(newUnit, aiPlayer.getPlayerName()) + game
                + System.lineSeparator() + game.showSelectedCell(aiPlayer.getPlayerName());
    }

    /**
     * Method which does a move for all of the unit's belonging to the AI player.
     * @return A string output of what occurred as a result of the AI's decision.
     * @throws GameLogicException throws any game logic exceptions from moving a unit.
     */
    public String moveUnit() throws GameLogicException {
        String output = "";
        Map<int[], List<Integer>> unitWeightings = getBestUnitWeighting();

        while (!unitWeightings.isEmpty() && !game.isGameOver()) {
            int[] selectedCell = null;
            for (int[] cell : unitWeightings.keySet()) {
                selectedCell = cell;
            }

            AIMoveDecision aiMoveDecision = AIMoveDecision.values()[randomSampling(unitWeightings.get(selectedCell))];
            game.selectCell(selectedCell); // Selected Cell can not be null as the unitWeightings key set is guaranteed to have an element.
            switch (aiMoveDecision) {
                case MOVE_UP, MOVE_RIGHT, MOVE_DOWN, MOVE_LEFT:
                    int newRow = selectedCell[0] + aiMoveDecision.getVerticalMovement();
                    int newColumn = selectedCell[1] + aiMoveDecision.getHorizontalMovement();
                    output += game.movePiece(new int[]{newRow, newColumn}, aiPlayer.getPlayerName());
                    break;
                case BLOCKADE:
                    output += game.blockadeUnit(aiPlayer.getPlayerName());
                    break;
                default:
                    output += game.movePiece(selectedCell, aiPlayer.getPlayerName());
                    break;
            }
            output += System.lineSeparator();
            unitWeightings = getBestUnitWeighting();
        }

        return output;
    }

    private List<Integer> getUnitWeighting(int[] cell) {
        GameBoard board = game.getGameBoard();
        int[] enemyFarmerKingCell = board.getUserFarmerKingCell();

        Unit unit = (Unit) board.getPiece(cell);

        if (unit.hasPieceMoved()) {
            return null;
        }

        List<Integer> weightings = new ArrayList<>();
        for (AdjacentCellDirections adjacentDirection : getCardinalDirections()) {
            int[] adjacentCell = {cell[0] + adjacentDirection.getVerticalShift(), cell[1] + adjacentDirection.getHorizontalShift()};
            int score = 0;
            if (0 > adjacentCell[0] || adjacentCell[0] >= GRID_SIZE || 0 > adjacentCell[1] || adjacentCell[1] >= GRID_SIZE) {
                weightings.add(score);
                continue;
            }
            GamePiece piece = board.getPiece(adjacentCell);
            if (piece == null) {
                int steps = Math.abs(enemyFarmerKingCell[0] - adjacentCell[0]) + Math.abs(enemyFarmerKingCell[1] - adjacentCell[1]);
                score += UNIT_STEPS_MULTIPLIER * steps;
                for (int[] surroundingCell : AdjacentCellDirections.getAdjacentCells(adjacentCell, true)) {
                    GamePiece surroundingPiece = board.getPiece(surroundingCell);
                    if (surroundingPiece != null && !surroundingPiece.getTeamName().equals(aiPlayer.getPlayerName())
                            && surroundingPiece.isUnit()) {
                        score--;
                    }
                }
            } else if (piece.getTeamName().equals(aiPlayer.getPlayerName()) && piece.isUnit()) {
                UnitStats mergedStats = unit.getMergedStats((Unit) piece);

                if (mergedStats == null) {
                    score -= ((Unit) piece).getAttackStat() + ((Unit) piece).getDefenseStat();
                } else {
                    score += mergedStats.attackStat() + mergedStats.defenseStat() - unit.getAttackStat() - unit.getDefenseStat();
                }
            } else if (piece.getTeamName().equals(aiPlayer.getPlayerName()) && !piece.isUnit()) {
                weightings.add(0);
                continue;
            } else if (!piece.isUnit()) {
                score += unit.getAttackStat();
            } else if (((Unit) piece).isHidden()) {
                score += unit.getAttackStat() + ATTACKING_HIDDEN_UNIT_SCORE_DECREMENT;
            } else if (((Unit) piece).isBlockading()) {
                score += unit.getAttackStat() - ((Unit) piece).getDefenseStat();
            } else {
                score += STANDARD_DUEL_SCORE_MULTIPLIER * (unit.getAttackStat() - ((Unit) piece).getAttackStat());
            }
            weightings.add(score);
        }

        int maxEnemyAttack = board.getUserMaxAttack(cell);
        weightings.add(Math.max(1, (unit.getDefenseStat() - maxEnemyAttack) / BLOCKADE_AND_EN_PLACE_SCORE_COEFFICIENT));
        weightings.add(Math.max(0, (unit.getAttackStat() - maxEnemyAttack) / BLOCKADE_AND_EN_PLACE_SCORE_COEFFICIENT));

        return weightings;
    }

    private Map<int[], List<Integer>> getBestUnitWeighting() {
        GameBoard board = game.getGameBoard();
        Map<int[], List<Integer>> bestUnitWeightings = new HashMap<>();
        int maxTotalScore = Integer.MIN_VALUE;

        for (int[] cell : board.getAIBoardUnitCells()) {
            List<Integer> unitWeighting = getUnitWeighting(cell);

            if (unitWeighting == null) {
                continue;
            }

            int totalScore = 0;
            for (int weighting : unitWeighting) {
                totalScore += weighting;
            }

            if (totalScore > maxTotalScore) {
                bestUnitWeightings.clear();
                maxTotalScore = totalScore;
                bestUnitWeightings.put(cell, unitWeighting);
            }
        }

        return bestUnitWeightings;
    }

    /**
     * Method which discards a card from the AI's hand when necessary.
     * @return A string output of what occurred as a result of the AI's decision.
     */
    public Unit discardUnitDecision() {
        if (aiPlayer.isHandFull()) {
            List<Integer> unitDiscardWeightings = new ArrayList<>();
            for (int i = 0; i < aiPlayer.getHandSize(); i++) {
                try {
                    unitDiscardWeightings.add(aiPlayer.getUnitFromHand(i).getAttackStat() + aiPlayer.getUnitFromHand(i).getDefenseStat());
                } catch (GameLogicException ignored) {
                    // Unreachable exception, as the index's are always within the hand's range.
                }
            }

            try {
                Unit unit = aiPlayer.getUnitFromHand(reverseRandomSampling(unitDiscardWeightings));
                aiPlayer.removeUnitFromHand(unit);
                return unit;
            } catch (GameLogicException ignored) {
                return null;
            }
        }
        return null;
    }

    private int randomSampling(List<Integer> weightings) {
        if (weightings.size() == 1) {
            return 0;
        }
        int totalWeighting = 0;

        for (int weighting : weightings) {
            totalWeighting += Math.max(weighting, 0);
        }

        int randomSelection = random.nextInt(1, totalWeighting + 1);

        for (int i = 0; i < weightings.size(); i++) {
            randomSelection -= Math.max(weightings.get(i), 0);

            if (randomSelection <= 0) {
                return i;
            }
        }
        return weightings.size() - 1;
    }

    private int reverseRandomSampling(List<Integer> weightings) {
        List<Integer> newWeightings = new ArrayList<>();

        int maxWeighting = 0;
        for (int weighting : weightings) {
            maxWeighting = Math.max(maxWeighting, weighting);
        }

        for (int weighting : weightings) {
            newWeightings.add(maxWeighting - weighting);
        }

        return randomSampling(newWeightings);
    }
}
