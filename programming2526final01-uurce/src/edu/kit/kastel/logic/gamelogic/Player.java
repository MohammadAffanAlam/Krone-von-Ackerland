package edu.kit.kastel.logic.gamelogic;

import edu.kit.kastel.logic.GameLogicException;
import edu.kit.kastel.logic.gameboardlogic.Unit;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * A class which holds the data and models a player in the game.
 * @author uurce
 */
public class Player {
    private static final String INVALID_UNIT_INDEX_ERROR = "ERROR: The inputted index is not contained in the hand.";
    private static final int TOTAL_HEALTH = 8000;
    private static final int MAX_HAND_SIZE = 5;
    private final String playerName;
    private final List<Unit> deck;
    private final List<Unit> hand;
    private boolean placedUnitInTurn = false;
    private int health;

    /**
     * Creates a new player object with a player name and player deck, and then shuffles the deck and pulls out 4 cards.
     * @param playerName The player name of the player.
     * @param deck The starting (unshuffled) deck for the player.
     * @param random The random object to shuffle the deck with.
     */
    public Player(String playerName, List<Unit> deck, Random random) {
        this.playerName = playerName;
        health = TOTAL_HEALTH;
        this.deck = deck;
        Collections.shuffle(deck, random);
        hand = new LinkedList<>();
        for (int i = 0; i < MAX_HAND_SIZE; i++) {
            hand.add(deck.remove(0));
        }
    }

    /**
     * Returns the name of the player.
     * @return String name of the player.
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Reduces the health of the player by the given damage.
     * @param damage The amount to reduce the health by.
     */
    public void reduceHealth(int damage) {
        health -= damage;
    }

    /**
     * Returns the amount of health that the player has.
     * @return The amount of health that the player has.
     */
    public int getHealth() {
        return health;
    }

    /**
     * Returns the amount of cards remaining in the player's deck.
     * @return The number of cards remaining the deck.
     */
    public int getDeckCount() {
        return deck.size();
    }

    /**
     * Return's a unit from the player's hand.
     * @param index The index of the unit to get.
     * @return The unit from the hand.
     * @throws GameLogicException Throws an exception if the index is not contained in the hand.
     */
    public Unit getUnitFromHand(int index) throws GameLogicException {
        if (index >= hand.size()) {
            throw new GameLogicException(INVALID_UNIT_INDEX_ERROR);
        }
        return hand.get(index);
    }

    /**
     * Removes a specific unit from the hand.
     * @param unitToRemove The unit to remove from the hand.
     */
    public void removeUnitFromHand(Unit unitToRemove) {
        hand.remove(unitToRemove);
    }

    /**
     * Return's the amount of card in the player's hand.
     * @return The size of the hand.
     */
    public int getHandSize() {
        return hand.size();
    }

    /**
     * Checks whether the player's hand is full.
     * @return True if the player's hand is full, false if not.
     */
    public boolean isHandFull() {
        return hand.size() >= MAX_HAND_SIZE;
    }

    /**
     * Draws a card from the player's deck and adds it to the player's hand.
     * @return True if the player's deck is empty, ending the game. False otherwise.
     */
    public boolean addCardToHand() {
        if (!isHandFull()) {
            hand.add(deck.remove(0));
        }

        return deck.isEmpty();
    }

    /**
     * Checks whether the player has placed a card during their turn.
     * @return True if the player has already placed a card during their turn, false otherwise.
     */
    public boolean hasPlacedUnitInTurn() {
        return placedUnitInTurn;
    }

    /**
     * Sets the boolean value for whether the player has placed a card during their turn.
     * @param placedUnitInTurn The boolean value to set whether the player has placed a card to.
     */
    public void setPlacedUnitInTurn(boolean placedUnitInTurn) {
        this.placedUnitInTurn = placedUnitInTurn;
    }
}
