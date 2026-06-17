package edu.kit.kastel.commandhandler.outputcommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;

/**
 * Command handler for displaying the game board, including the selected cell
 * and the units on the fields.
 * @author uurce
 */
public class BoardCommand extends Command {
    private static final String BOARD_COMMAND_NAME = "board";

    /**
     * Creates a new board command handler object.
     * @param game The game instance to run the command for.
     */
    public BoardCommand(Game game) {
        super(BOARD_COMMAND_NAME, game);
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.equals(BOARD_COMMAND_NAME)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        return game.toString();
    }
}
