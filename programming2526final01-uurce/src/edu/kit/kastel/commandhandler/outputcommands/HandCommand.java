package edu.kit.kastel.commandhandler.outputcommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.GameLogicException;
import edu.kit.kastel.logic.gamelogic.Game;

/**
 * Command handler for showing the user's hand.
 * @author uurce
 */
public class HandCommand extends Command {
    private static final String HAND_COMMAND_NAME = "hand";

    /**
     * Creates a new hand command handler object.
     * @param game The game instance to run the command for.
     */
    public HandCommand(Game game) {
        super(HAND_COMMAND_NAME, game);
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.equals(HAND_COMMAND_NAME)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        try {
            return game.showUserPlayerHand();
        } catch (GameLogicException gameLogicException) {
            throw new CommandExecutionException(gameLogicException.getMessage());
        }
    }
}
