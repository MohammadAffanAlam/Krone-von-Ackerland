package edu.kit.kastel.commandhandler.turncommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;
import edu.kit.kastel.logic.GameLogicException;

/**
 * Command handler for flipping a unit on the board, revealing its stats.
 * @author uurce
 */
public class FlipCommand extends Command {
    private static final String FLIP_COMMAND_NAME = "flip";
    private final String userPlayerName;

    /**
     * Creates a new flip command handler object.
     * @param game The game instance to run the command for.
     * @param userPlayerName The name of the user's player object, who is flipping the unit.
     */
    public FlipCommand(Game game, String userPlayerName) {
        super(FLIP_COMMAND_NAME, game);
        this.userPlayerName = userPlayerName;
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.equals(FLIP_COMMAND_NAME)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        try {
            return game.flipUnit(userPlayerName);
        } catch (GameLogicException gameLogicException) {
            throw new CommandExecutionException(gameLogicException.getMessage());
        }
    }
}
