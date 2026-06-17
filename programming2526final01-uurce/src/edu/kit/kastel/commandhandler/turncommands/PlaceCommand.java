package edu.kit.kastel.commandhandler.turncommands;

import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.logic.gamelogic.Game;
import edu.kit.kastel.logic.GameLogicException;
import edu.kit.kastel.logic.gamelogic.Player;
import edu.kit.kastel.logic.gameboardlogic.Unit;

import java.util.ArrayList;
import java.util.List;

/**
 * Command handler for placing a unit from the player's hand.
 * @author uurce
 */
public class PlaceCommand extends Command {
    private static final String PLACE_COMMAND_NAME = "place";
    private static final String PLACE_COMMAND_REGEX = "place [1-5]( [1-5])?( [1-5])?( [1-5])?( [1-5])?";
    private static final String DUPLICATE_UNIT_INDEX_ERROR = "ERROR: Every index in the hand must be unique.";
    private static final String PLAYER_HAS_ALREADY_PLACED_UNIT_ERROR = "ERROR: The player has already placed a unit on this turn.";
    private final Player userPlayer;

    /**
     * Creates a new place command handler object.
     * @param userPlayer The user's associated player object, from whose hand units will be placed.
     * @param game The game instance to run the command for.
     */
    public PlaceCommand(Game game, Player userPlayer) {
        super(PLACE_COMMAND_NAME, game);
        this.userPlayer = userPlayer;
    }

    @Override
    public String execute(String input) throws CommandExecutionException {
        if (!input.matches(PLACE_COMMAND_REGEX)) {
            throw new CommandExecutionException(INVALID_INPUT_ERROR);
        }
        if (userPlayer.hasPlacedUnitInTurn()) {
            throw new CommandExecutionException(PLAYER_HAS_ALREADY_PLACED_UNIT_ERROR);
        }

        List<Unit> unitsToPlace = new ArrayList<>();
        for (String indexInput : input.split(COMMAND_INPUT_SEPARATOR)) {
            if (indexInput.equals(PLACE_COMMAND_NAME)) {
                continue;
            }

            int index = Integer.parseInt(indexInput) - 1;
            Unit unitToPlace;
            try {
                unitToPlace = userPlayer.getUnitFromHand(index);
            } catch (GameLogicException gameLogicException) {
                throw new CommandExecutionException(gameLogicException.getMessage());
            }
            if (unitsToPlace.contains(unitToPlace)) {
                throw new CommandExecutionException(DUPLICATE_UNIT_INDEX_ERROR);
            }
            unitsToPlace.add(unitToPlace);
        }

        String output = "";
        for (Unit unitToPlace : unitsToPlace) {
            try {
                output += game.placeNewUnit(unitToPlace, userPlayer.getPlayerName());
            } catch (GameLogicException gameLogicException) {
                throw new CommandExecutionException(gameLogicException.getMessage());
            }
            userPlayer.removeUnitFromHand(unitToPlace);
        }
        userPlayer.setPlacedUnitInTurn(true);

        try {
            return output + game + System.lineSeparator() + game.showSelectedCell(userPlayer.getPlayerName());
        } catch (GameLogicException ignored) {
            // Unreachable exception as it would've been caught by the prior try-catch block.
        }
        return null;
    }
}
