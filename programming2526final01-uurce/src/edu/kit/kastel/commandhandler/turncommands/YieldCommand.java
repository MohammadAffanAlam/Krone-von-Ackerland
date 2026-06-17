package edu.kit.kastel.commandhandler.turncommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;
import edu.kit.kastel.logic.gamelogic.GameAI;
import edu.kit.kastel.logic.GameLogicException;
import edu.kit.kastel.logic.gamelogic.Player;
import edu.kit.kastel.logic.gameboardlogic.Unit;

/**
 * Command handler for yielding a turn, which could involve the discard of a card from the hand.
 * @author uurce
 */
public class YieldCommand extends Command {
    private static final String YIELD_COMMAND_NAME = "yield";
    private static final String YIELD_COMMAND_REGEX = "yield( [1-5])?";
    private static final String UNIT_DISCARDED_TEXT = "%s discarded %s." + System.lineSeparator();
    private static final String NO_DISCARD_FROM_FULL_HAND_ERROR = "ERROR: A unit must be discarded from the hand because it is full.";
    private static final String UNIT_DISCARD_FROM_PARTIAL_HAND_ERROR = "ERROR: A unit can only be discarded from a full hand.";
    private final Player userPlayer;
    private final String aiPlayerName;
    private final GameAI gameAI;

    /**
     * Creates a new yield command handler object.
     * @param game The game instance to run the command for.
     * @param userPlayer The player object of the user, from whose hand units are to be drawn.
     * @param aiPlayerName The name of the ai player object.
     * @param gameAI The game instance's AI which is controlling the ai player object.
     */
    public YieldCommand(Game game, Player userPlayer, String aiPlayerName, GameAI gameAI) {
        super(YIELD_COMMAND_NAME, game);
        this.userPlayer = userPlayer;
        this.aiPlayerName = aiPlayerName;
        this.gameAI = gameAI;
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.matches(YIELD_COMMAND_REGEX)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        String output = "";
        if (!input.equals(YIELD_COMMAND_NAME)) {
            if (!userPlayer.isHandFull()) {
                throw new CommandExecutionException(UNIT_DISCARD_FROM_PARTIAL_HAND_ERROR);
            }
            int index = Integer.parseInt(input.split(COMMAND_INPUT_SEPARATOR)[1]) - 1;
            Unit unitToDiscard;
            try {
                unitToDiscard = userPlayer.getUnitFromHand(index);
            } catch (GameLogicException gameLogicException) {
                throw new CommandExecutionException(gameLogicException.getMessage());
            }
            output += UNIT_DISCARDED_TEXT.formatted(userPlayer.getPlayerName(), unitToDiscard.getStatsDisplay());
            userPlayer.removeUnitFromHand(unitToDiscard);
        } else if (userPlayer.isHandFull())  {
            throw new CommandExecutionException(NO_DISCARD_FROM_FULL_HAND_ERROR);
        }

        output += game.startPlayerTurn(aiPlayerName);
        try {
            output += gameAI.moveFarmerKing() + System.lineSeparator();
            output += gameAI.placeNewUnit() + System.lineSeparator();
            output += gameAI.moveUnit();
        } catch (GameLogicException gameLogicException) {
            throw new CommandExecutionException(gameLogicException.getMessage());
        }

        if (!game.isGameOver()) {
            Unit discardedUnit = gameAI.discardUnitDecision();
            if (discardedUnit != null) {
                output += UNIT_DISCARDED_TEXT.formatted(aiPlayerName, discardedUnit) + System.lineSeparator();
            }
            output += game.startPlayerTurn(userPlayer.getPlayerName());
        }

        return output.substring(0, output.length() - 1);
    }
}
