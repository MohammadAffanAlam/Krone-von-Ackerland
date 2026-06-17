package edu.kit.kastel.logic;


/**
 * An exception class for any errors in the logic handling of the game.
 * @author uurce
 */
public class GameLogicException extends Exception {
    /**
     * Creates an exception for an error in the logic handling.
     * @param message The error message to be outputted
     */
    public GameLogicException(String message) {
        super(message);
    }
}
