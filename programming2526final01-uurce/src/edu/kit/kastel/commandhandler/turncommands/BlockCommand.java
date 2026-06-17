package edu.kit.kastel.commandhandler.turncommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;
import edu.kit.kastel.logic.GameLogicException;

/**
 * Command handler for setting up a blockade with the unit selected on the board.
 * @author uurce
 */
public class BlockCommand extends Command {
    private static final String BLOCK_COMMAND_NAME = "block";
    private final String userPlayerName;

    /**
     * Creates a new block command handler object.
     * @param game The game instance to run the command for.
     * @param userPlayerName The name of the user's player object, whose unit is to set up a blockade.
     */
    public BlockCommand(Game game, String userPlayerName) {
        super(BLOCK_COMMAND_NAME, game);
        this.userPlayerName = userPlayerName;
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.equals(BLOCK_COMMAND_NAME)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        try {
            return game.blockadeUnit(userPlayerName);
        } catch (GameLogicException gameLogicException) {
            throw new CommandExecutionException(gameLogicException.getMessage());
        }
    }
}
