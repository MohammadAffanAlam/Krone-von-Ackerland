package edu.kit.kastel.commandhandler.outputcommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;
import edu.kit.kastel.logic.GameLogicException;

/**
 * Command handler for showing information of a unit on the board.
 * @author uurce
 */
public class ShowCommand extends Command {
    private static final String SHOW_COMMAND_NAME = "show";
    private final String userPlayerName;

    /**
     * Creates a new show command handler object.
     * @param game The game instance to run the command for.
     * @param userPlayerName The name of the user's player object, from whose
     *                       perspective the selected cell will be displayed
     *                       (Hidden units from the enemy will be displayed with ???)
     */
    public ShowCommand(Game game, String userPlayerName) {
        super(SHOW_COMMAND_NAME, game);
        this.userPlayerName = userPlayerName;
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.equals(SHOW_COMMAND_NAME)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }

        try {
            return game.showSelectedCell(userPlayerName);
        } catch (GameLogicException gameLogicException) {
            throw new CommandExecutionException(gameLogicException.getMessage());
        }
    }
}
