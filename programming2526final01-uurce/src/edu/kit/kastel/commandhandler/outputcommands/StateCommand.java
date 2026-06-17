package edu.kit.kastel.commandhandler.outputcommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;

/**
 * Command handler for showing the user's hand.
 * @author uurce
 */
public class StateCommand extends Command {
    private static final String STATE_COMMAND_NAME = "state";

    /**
     * Creates a new hand command handler object.
     * @param game The game instance to run the command for.
     */
    public StateCommand(Game game) {
        super(STATE_COMMAND_NAME, game);
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.equals(STATE_COMMAND_NAME)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        return game.stateGame();
    }
}
