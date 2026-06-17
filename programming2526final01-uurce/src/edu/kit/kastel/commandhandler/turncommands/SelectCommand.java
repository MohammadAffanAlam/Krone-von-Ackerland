package edu.kit.kastel.commandhandler.turncommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;

/**
 * Command handler for selecting a cell in the game board.
 * @author uurce
 */
public class SelectCommand extends Command {
    private static final String SELECT_COMMAND_NAME = "select";
    private static final String SELECT_COMMAND_REGEX = "select [A-G][1-7]";
    private static final char FIRST_COLUMN_OF_BOARD = 'A';
    private static final int LAST_ROW_OF_BOARD = 7;

    /**
     * Creates a new select command handler object.
     * @param game The game instance to run the command for.
     */
    public SelectCommand(Game game) {
        super(SELECT_COMMAND_NAME, game);
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.matches(SELECT_COMMAND_REGEX)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        String argument = input.split(COMMAND_INPUT_SEPARATOR)[1];
        int column = argument.charAt(0) - FIRST_COLUMN_OF_BOARD;
        int row = LAST_ROW_OF_BOARD - Integer.parseInt(String.valueOf(argument.charAt(1)));

        return game.selectCell(new int[]{row, column});
    }
}
