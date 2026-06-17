package edu.kit.kastel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A class that handles the reading of arguments from the program start, ensuring
 * that the arguments are valid and then returning the relevant inputs.
 * @author uurce
 */
public class ArgumentReader {
    private static final String SEED_INPUT_KEY = "seed=";
    private static final String SEED_INPUT_VALUE_REGEX = "(-?[0-9]+)";
    private static final String BOARD_INPUT_KEY = "board=";
    private static final String UNITS_INPUT_KEY = "units=";
    private static final String UNIT_REGEX = "([^0-9]+);([^0-9]+);([0-9]+);([0-9]+)";
    private static final String DECK_INPUT_KEY = "deck=";
    private static final String USER_DECK_INPUT_KEY = "deck1=";
    private static final String AI_DECK_INPUT_KEY = "deck2=";
    private static final String USER_TEAM_NAME_INPUT_KEY = "team1=";
    private static final String AI_TEAM_NAME_INPUT_KEY = "team2=";
    private static final String VERBOSITY_INPUT_KEY = "verbosity=";
    private static final String VERBOSITY_REGEX = "(all|compact)";
    private static final String INVALID_VERBOSITY_INPUT_ERROR = "ERROR: The inputted verbosity is invalid.";
    private static final String COMPACT_VERBOSITY = "compact";
    private static final String ILLEGAL_ARGUMENT_ERROR = "ERROR: There were illegal/unrecognized arguments inputted.";
    private static final String MISSING_ARGUMENT_ERROR = "ERROR: There were necessary arguments missing.";
    private static final String DUPLICATE_INPUT_ERROR = "ERROR: There were duplicate inputs given.";
    private static final String NO_INPUTTED_SEED_ERROR = "ERROR: No seed was given in the program start.";
    private static final String INVALID_SEED_INPUT_ERROR = "ERROR: The inputted seed was invalid.";
    private static final String UNREADABLE_FILE_ERROR = "ERROR: Unable to read the file for the input.";
    private static final String DECK_AND_UNITS_FILE_LENGTH_ERROR = "ERROR: Decks and units files have different file lengths.";
    private static final String NO_INPUTTED_UNITS_ERROR = "ERROR: No path to a file for units was given in the program start.";
    private static final String INVALID_UNITS_FORMAT_ERROR = "ERROR: Input format of units is invalid.";
    private static final String TOO_MANY_UNITS_IN_DECK_ERROR = "ERROR: Deck has too many units.";
    private static final String TOO_LITTLE_UNITS_IN_DECK_ERROR = "ERROR: Deck has too little units.";
    private static final String BOARD_SYMBOL_SET_FILE_ERROR = "ERROR: The input for the board file is invalid.";
    private static final String DECK_FILE_ERROR = "ERROR: The input for the deck file is invalid.";
    private static final String EMPTY_UNIT_FILES_ERROR = "ERROR: The inputted units file was empty.";
    private static final String TOO_LONG_UNIT_FILES_ERROR = "ERROR: The inputted units file was too long.";
    private static final String INPUTTED_PLAYER_NAME_TOO_LONG_ERROR = "ERROR: The inputted player name was too long.";
    private static final String INTEGER_INPUT_REGEX = "\\d+";
    private static final String STANDARD_SYMBOL_SET = "++++++++-|+############=N####";
    private static final int STANDARD_DECK_COUNT = 40;
    private static final int SYMBOL_SET_LENGTH = 29;
    private static final int MAX_PLAYER_NAME_LENGTH = 14;
    private final String[] args;

    /**
     * Initializes an argument reader object based on given arguments.
     * @param args The arguments inputted at the program start to read from.
     */
    public ArgumentReader(String[] args) {
        this.args = args.clone();
    }

    /**
     * Does an initial check to ensure that the mandatory arguments are contained and that no illegal arguments are given.
     * @throws ArgumentReadException Throws exceptions for if there are duplicate arguments, missing arguments, or illegal arguments given.
     */
    public void argumentsCheck() throws ArgumentReadException {
        Set<String> containedKeys = new HashSet<>();
        for (String argument : args) {
            if (argument.startsWith(SEED_INPUT_KEY)) {
                if (containedKeys.contains(SEED_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(SEED_INPUT_KEY);
            } else if (argument.startsWith(BOARD_INPUT_KEY)) {
                if (containedKeys.contains(BOARD_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(BOARD_INPUT_KEY);
            } else if (argument.startsWith(UNITS_INPUT_KEY)) {
                if (containedKeys.contains(UNITS_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(UNITS_INPUT_KEY);
            } else if (argument.startsWith(DECK_INPUT_KEY)) {
                if (containedKeys.contains(DECK_INPUT_KEY) || containedKeys.contains(USER_DECK_INPUT_KEY)
                        || containedKeys.contains(AI_DECK_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(DECK_INPUT_KEY);
            } else if (argument.startsWith(USER_DECK_INPUT_KEY)) {
                if (containedKeys.contains(DECK_INPUT_KEY) || containedKeys.contains(USER_DECK_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(USER_DECK_INPUT_KEY);
            } else if (argument.startsWith(AI_DECK_INPUT_KEY)) {
                if (containedKeys.contains(DECK_INPUT_KEY) || containedKeys.contains(AI_DECK_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(AI_DECK_INPUT_KEY);
            } else if (argument.startsWith(USER_TEAM_NAME_INPUT_KEY)) {
                if (containedKeys.contains(USER_TEAM_NAME_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(USER_TEAM_NAME_INPUT_KEY);
            } else if (argument.startsWith(AI_TEAM_NAME_INPUT_KEY)) {
                if (containedKeys.contains(AI_TEAM_NAME_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(AI_TEAM_NAME_INPUT_KEY);
            } else if (argument.startsWith(VERBOSITY_INPUT_KEY)) {
                if (containedKeys.contains(VERBOSITY_INPUT_KEY)) {
                    throw new ArgumentReadException(DUPLICATE_INPUT_ERROR);
                }
                containedKeys.add(VERBOSITY_INPUT_KEY);
            }
        }
        if (args.length != containedKeys.size()) {
            throw new ArgumentReadException(ILLEGAL_ARGUMENT_ERROR);
        }
        boolean deckKeysNotContained = !containedKeys.contains(DECK_INPUT_KEY)
                && !(containedKeys.contains(USER_DECK_INPUT_KEY) || containedKeys.contains(AI_DECK_INPUT_KEY));
        if (!containedKeys.contains(SEED_INPUT_KEY) || !containedKeys.contains(UNITS_INPUT_KEY) || deckKeysNotContained) {
            throw new ArgumentReadException(MISSING_ARGUMENT_ERROR);
        }
    }

    /**
     * Searches for and returns the seed value from the arguments.
     * @return The long value for the seed.
     * @throws ArgumentReadException Throws exception if no seed was given or if the seed given was invalid.
     */
    public long getSeedValue() throws ArgumentReadException {
        String inputValue = readInputPair(args, SEED_INPUT_KEY);

        if (inputValue == null) {
            throw new ArgumentReadException(NO_INPUTTED_SEED_ERROR);
        }

        if (!inputValue.matches(SEED_INPUT_VALUE_REGEX)) {
            throw new ArgumentReadException(INVALID_SEED_INPUT_ERROR);
        }

        return Long.parseLong(inputValue);
    }

    /**
     * Searches for the file with the board symbol set and returns the board symbol set used to display the game board.
     * @return A string containing the board symbol set used to display the game board.
     * @throws ArgumentReadException Throws an exception if the board file is unreadable or if the symbol set is invalid.
     */
    public String getBoardSymbolSet() throws ArgumentReadException {
        String filePath = readInputPair(args, BOARD_INPUT_KEY);

        if (filePath == null) {
            return STANDARD_SYMBOL_SET;
        }

        List<String> fileInput;
        try {
            fileInput = Files.readAllLines(Path.of(filePath));
        } catch (IOException exception) {
            throw new ArgumentReadException(UNREADABLE_FILE_ERROR);
        }

        for (String input : fileInput) {
            System.out.println(input);
        }

        if (fileInput.size() != 1 || fileInput.get(0).length() != SYMBOL_SET_LENGTH) {
            throw new ArgumentReadException(BOARD_SYMBOL_SET_FILE_ERROR);
        }

        return fileInput.get(0);
    }

    /**
     * Searches for and returns a String list containing data of all available units.
     * @return String list containing data of all available units.
     * @throws ArgumentReadException Throws exceptions for if there is no given filepath, or if the file is unreadable,
     *     or if the input in the file is invalid.
     */
    public List<String> getUnitsList() throws ArgumentReadException {
        String filePath = readInputPair(args, UNITS_INPUT_KEY);

        if (filePath == null) {
            throw new ArgumentReadException(NO_INPUTTED_UNITS_ERROR);
        }

        List<String> fileInput;
        try {
            fileInput = Files.readAllLines(Path.of(filePath));
        } catch (IOException exception) {
            throw new ArgumentReadException(UNREADABLE_FILE_ERROR);
        }

        for (String input : fileInput) {
            System.out.println(input);
        }
        if (fileInput.isEmpty()) {
            throw new ArgumentReadException(EMPTY_UNIT_FILES_ERROR);
        }
        if (fileInput.size() > STANDARD_DECK_COUNT) {
            throw new ArgumentReadException(TOO_LONG_UNIT_FILES_ERROR);
        }

        List<String> availableUnits = new ArrayList<>();

        for (String input : fileInput) {
            if (!input.matches(UNIT_REGEX)) {
                throw new ArgumentReadException(INVALID_UNITS_FORMAT_ERROR);
            }
            availableUnits.add(input);
        }

        return availableUnits;
    }

    /**
     * Searches for and returns an integer list from a file path, describing how many of each unit to have in a deck.
     * @param filePath The filepath to read to get the deck list.
     * @param numOfAvailableUnits The number of different units available based on the units input.
     * @return An integer list describing how many of each unit to have in a deck.
     * @throws ArgumentReadException Throws exceptions for unreadable file, mismatch in
     *     length of deck and unit files, and if the deck file's input is invalid.
     */
    public List<Integer> getDecksList(String filePath, int numOfAvailableUnits) throws ArgumentReadException {
        List<String> fileInput;
        try {
            fileInput = Files.readAllLines(Path.of(filePath));
        } catch (IOException exception) {
            throw new ArgumentReadException(UNREADABLE_FILE_ERROR);
        }

        if (fileInput.size() != numOfAvailableUnits) {
            throw new ArgumentReadException(DECK_AND_UNITS_FILE_LENGTH_ERROR);
        }

        List<Integer> deck = new ArrayList<>();
        int totalUnits = 0;

        for (String input : fileInput) {
            if (!input.matches(INTEGER_INPUT_REGEX)) {
                throw new ArgumentReadException(DECK_FILE_ERROR);
            }

            int numberOfUnit = Integer.parseInt(input);
            totalUnits += numberOfUnit;

            if (totalUnits > STANDARD_DECK_COUNT) {
                throw new ArgumentReadException(TOO_MANY_UNITS_IN_DECK_ERROR);
            }

            deck.add(numberOfUnit);
        }

        if (totalUnits < STANDARD_DECK_COUNT) {
            throw new ArgumentReadException(TOO_LITTLE_UNITS_IN_DECK_ERROR);
        }

        return deck;
    }

    /**
     * Searches for and returns a player name from the arguments.
     * @param key The argument key to search for.
     * @param defaultName The default name to be returned in case no name value was found in the arguments.
     * @return The player name found in the arguments, or the inputted default name if no player name key was found.
     * @throws ArgumentReadException An exception for if the inputted player name exceeds the length of the maximum permitted name length.
     */
    public String getPlayerName(String key, String defaultName) throws ArgumentReadException {
        String playerName = readInputPair(args, key);

        if (playerName == null) {
            return defaultName;
        }

        if (playerName.length() > MAX_PLAYER_NAME_LENGTH) {
            throw new ArgumentReadException(INPUTTED_PLAYER_NAME_TOO_LONG_ERROR);
        }

        return playerName;
    }

    /**
     * Searches for and returns the verbosity value from the arguments.
     * @return True if the verbosity is not compact, and false if it is.
     * @throws ArgumentReadException Exception for when the associated verbosity value invalid is (not compact or all).
     */
    public boolean getVerbosity() throws ArgumentReadException {
        String inputValue = readInputPair(args, VERBOSITY_INPUT_KEY);

        if (inputValue == null) {
            return true;
        }

        if (!inputValue.matches(VERBOSITY_REGEX)) {
            throw new ArgumentReadException(INVALID_VERBOSITY_INPUT_ERROR);
        }

        return !inputValue.matches(COMPACT_VERBOSITY);
    }

    /**
     * For a given key, searches for and returns the associated value in the argument.
     * @param args The inputted arguments from the program start.
     * @param pairKey The key to search for in the arguments.
     * @return The String value paired with the key, or null if the key was not found.
     */
    public String readInputPair(String[] args, String pairKey) {
        for (String argument : args) {
            if (argument.startsWith(pairKey)) {
                return argument.substring(pairKey.length());
            }
        }
        return null;
    }
}
