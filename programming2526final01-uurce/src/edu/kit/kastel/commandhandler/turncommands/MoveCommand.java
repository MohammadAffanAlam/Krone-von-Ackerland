package edu.kit.kastel.commandhandler.turncommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;
import edu.kit.kastel.logic.GameLogicException;

/**
 * Command handler for move a game piece from a selected cell on the game board
 * to a different cell on the game board.
 * @author uurce
 */
public class MoveCommand extends Command {
    private static final String MOVE_COMMAND_NAME = "move";
    private static final String MOVE_COMMAND_REGEX = "move [A-G][1-7]";
    private static final char FIRST_COLUMN_OF_BOARD = 'A';
    private static final int LAST_ROW_OF_BOARD = 7;
    private final String userPlayerName;

    /**
     * Creates a new move command handler object.
     * @param game The game instance to run the command for.
     * @param userPlayerName The name of the user's player object, whose units are to be moved.
     */
    public MoveCommand(Game game, String userPlayerName) {
        super(MOVE_COMMAND_NAME, game);
        this.userPlayerName = userPlayerName;
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.matches(MOVE_COMMAND_REGEX)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        String argument = input.split(COMMAND_INPUT_SEPARATOR)[1];
        int column = argument.charAt(0) - FIRST_COLUMN_OF_BOARD;
        int row = LAST_ROW_OF_BOARD - Integer.parseInt(String.valueOf(argument.charAt(1)));

        try {
            return game.movePiece(new int[]{row, column}, userPlayerName);
        } catch (GameLogicException gameLogicException) {
            throw new CommandExecutionException(gameLogicException.getMessage());
        }
    }
}
