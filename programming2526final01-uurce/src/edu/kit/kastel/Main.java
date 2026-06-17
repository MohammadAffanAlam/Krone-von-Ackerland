package edu.kit.kastel;

import edu.kit.kastel.commandhandler.turncommands.BlockCommand;
import edu.kit.kastel.commandhandler.outputcommands.BoardCommand;
import edu.kit.kastel.commandhandler.Command;
import edu.kit.kastel.commandhandler.CommandExecutionException;
import edu.kit.kastel.commandhandler.turncommands.FlipCommand;
import edu.kit.kastel.commandhandler.outputcommands.HandCommand;
import edu.kit.kastel.commandhandler.turncommands.MoveCommand;
import edu.kit.kastel.commandhandler.turncommands.PlaceCommand;
import edu.kit.kastel.commandhandler.turncommands.SelectCommand;
import edu.kit.kastel.commandhandler.outputcommands.ShowCommand;
import edu.kit.kastel.commandhandler.outputcommands.StateCommand;
import edu.kit.kastel.commandhandler.turncommands.YieldCommand;
import edu.kit.kastel.logic.gamelogic.Game;
import edu.kit.kastel.logic.gamelogic.GameAI;
import edu.kit.kastel.logic.gamelogic.Player;
import edu.kit.kastel.logic.gameboardlogic.Unit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The main class which reads the input files and starts the program, running the game until it ends or the user quits.
 * @author uurce
 */
public final class Main {
    private static final String UNIT_REGEX = "([^0-9]+);([^0-9]+);([0-9]+);([0-9]+)";
    private static final String DECK_INPUT_KEY = "deck=";
    private static final String USER_DECK_INPUT_KEY = "deck1=";
    private static final String AI_DECK_INPUT_KEY = "deck2=";
    private static final String USER_TEAM_NAME_INPUT_KEY = "team1=";
    private static final String AI_TEAM_NAME_INPUT_KEY = "team2=";
    private static final String UNREADABLE_FILE_ERROR = "ERROR: Unable to read the file for the input.";
    private static final String NO_INPUTTED_DECK_ERROR = "ERROR: No path to a file for decks were given in the program start.";
    private static final String COMMAND_NOT_FOUND_ERROR = "ERROR: The inputted command is not valid.";
    private static final String ONLY_HAND_OR_YIELD_COMMANDS_ALLOWED_ERROR = "ERROR: Only the hand or yield commands are currently allowed.";
    private static final String GAME_START_HELP_TEXT = "Use one of the following commands: "
            + "select, board, move, flip, block, hand, place, show, yield, state, quit.";
    private static final String DEFAULT_USER_PLAYER_NAME = "Player";
    private static final String DEFAULT_AI_PLAYER_NAME = "Enemy";
    private static final String COMMAND_INPUT_SEPARATOR = " ";
    private static final String QUIT_COMMAND = "quit";
    private static final String YIELD_COMMAND = "yield";
    private static final String HAND_COMMAND = "hand";
    private static final Map<String, Command> COMMANDS = new HashMap<>();
    private static boolean turnFinished = false;
    private static Game game;
    private static Player userPlayer;
    private static String aiPlayerName;
    private static GameAI gameAI;

    private Main() { }

    /**
     * Main method, which runs the program.
     * @param args The terminal inputs, holding all the key-value pairs including seed, deck, input, and verbosity.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean gameRunning;

        try {
            createGameInstance(args);
        } catch (ArgumentReadException argumentReadException) {
            System.out.println(argumentReadException.getMessage());
            return;
        }
        initializeCommands(game, userPlayer, gameAI, aiPlayerName);
        System.out.println(GAME_START_HELP_TEXT);
        do {
            String userInput = scanner.nextLine();
            gameRunning = handleInput(userInput, game);
        } while (gameRunning);
        scanner.close();
    }

    private static void createGameInstance(String[] args) throws ArgumentReadException {
        ArgumentReader argumentReader = new ArgumentReader(args);
        argumentReader.argumentsCheck();
        long seed = argumentReader.getSeedValue();
        String boardSymbolSet = argumentReader.getBoardSymbolSet();
        List<String> availableUnits = argumentReader.getUnitsList();

        String deckFilePath = argumentReader.readInputPair(args, DECK_INPUT_KEY);
        String userDeckFilePath;
        String aiDeckFilePath;

        if (deckFilePath != null) {
            userDeckFilePath = deckFilePath;
            aiDeckFilePath = deckFilePath;
            printFileContents(deckFilePath);
        } else {
            userDeckFilePath = argumentReader.readInputPair(args, USER_DECK_INPUT_KEY);
            aiDeckFilePath = argumentReader.readInputPair(args, AI_DECK_INPUT_KEY);
            if (userDeckFilePath == null || aiDeckFilePath == null) {
                throw new ArgumentReadException(NO_INPUTTED_DECK_ERROR);
            }
            printFileContents(userDeckFilePath);
            printFileContents(aiDeckFilePath);
        }

        List<Integer> userPlayerDeckNQuantities = argumentReader.getDecksList(userDeckFilePath, availableUnits.size());
        List<Integer> aiPlayerDeckQuantities = argumentReader.getDecksList(aiDeckFilePath, availableUnits.size());
        String userPlayerName = argumentReader.getPlayerName(USER_TEAM_NAME_INPUT_KEY, DEFAULT_USER_PLAYER_NAME);
        aiPlayerName = argumentReader.getPlayerName(AI_TEAM_NAME_INPUT_KEY, DEFAULT_AI_PLAYER_NAME);
        boolean verbosityIsNotCompact = argumentReader.getVerbosity();

        List<Unit> userPlayerDeck = createDeck(userPlayerName, availableUnits, userPlayerDeckNQuantities);
        List<Unit> aiPlayerDeck = createDeck(aiPlayerName, availableUnits, aiPlayerDeckQuantities);

        Random random = new Random(seed);
        userPlayer = new Player(userPlayerName, userPlayerDeck, random);
        Player aiPlayer = new Player(aiPlayerName, aiPlayerDeck, random);

        game = new Game(userPlayer, aiPlayer, verbosityIsNotCompact, boardSymbolSet);
        gameAI = new GameAI(aiPlayer, game, random);
    }

    private static List<Unit> createDeck(String playerName, List<String> availableUnits, List<Integer> deckQuantities) {
        List<Unit> playerDeck = new ArrayList<>();
        for (int i = 0; i < deckQuantities.size(); i++) {
            for (int j = 0; j < deckQuantities.get(i); j++) {
                Matcher inputMatcher = Pattern.compile(UNIT_REGEX).matcher(availableUnits.get(i));
                inputMatcher.matches(); // Matches command to find and store the matcher group.

                int matcherIndex = 1;
                String unitQualifier = inputMatcher.group(matcherIndex);
                matcherIndex++;
                String unitRole = inputMatcher.group(matcherIndex);
                matcherIndex++;
                int unitAttackStat = Integer.parseInt(inputMatcher.group(matcherIndex));
                matcherIndex++;
                int unitDefenseStat = Integer.parseInt(inputMatcher.group(matcherIndex));
                playerDeck.add(new Unit(playerName, unitQualifier, unitRole, unitAttackStat, unitDefenseStat));
            }
        }
        return playerDeck;
    }

    private static void printFileContents(String filePath) throws ArgumentReadException {
        List<String> fileInput;
        try {
            fileInput = Files.readAllLines(Path.of(filePath));
        } catch (IOException exception) {
            throw new ArgumentReadException(UNREADABLE_FILE_ERROR);
        }

        for (String input : fileInput) {
            System.out.println(input);
        }
    }

    /**
     * Initializes all of the command handler objects for each command.
     * @param game The game instance to be used for the commands.
     */
    private static void initializeCommands(Game game, Player userPlayer, GameAI gameAI, String aiPlayerName) {
        addCommand(new SelectCommand(game));
        addCommand(new BoardCommand(game));
        addCommand(new MoveCommand(game, userPlayer.getPlayerName()));
        addCommand(new FlipCommand(game, userPlayer.getPlayerName()));
        addCommand(new BlockCommand(game, userPlayer.getPlayerName()));
        addCommand(new ShowCommand(game, userPlayer.getPlayerName()));
        addCommand(new HandCommand(game));
        addCommand(new PlaceCommand(game, userPlayer));
        addCommand(new StateCommand(game));
        addCommand(new YieldCommand(game, userPlayer, aiPlayerName, gameAI));
    }

    private static boolean handleInput(String input, Game game) {
        if (input.equals(QUIT_COMMAND)) {
            return false;
        }

        for (Command command : COMMANDS.values()) {
            if (input.split(COMMAND_INPUT_SEPARATOR)[0].equals(command.getCommandName())) {
                if (!command.getCommandName().equals(YIELD_COMMAND) && !command.getCommandName().equals(HAND_COMMAND) && turnFinished) {
                    System.out.println(ONLY_HAND_OR_YIELD_COMMANDS_ALLOWED_ERROR);
                    return false;
                }
                if (command.getCommandName().equals(YIELD_COMMAND)) {
                    turnFinished = true;
                }

                try {
                    System.out.println(command.execute(input));
                } catch (CommandExecutionException commandOperationError) {
                    System.out.println(commandOperationError.getMessage());
                }

                if (game.isGameOver()) {
                    return false;
                }
                turnFinished = false;
                return true;
            }
        }

        System.out.println(COMMAND_NOT_FOUND_ERROR);
        return true;
    }

    private static void addCommand(Command command) {
        COMMANDS.put(command.getCommandName(), command);
    }
}
