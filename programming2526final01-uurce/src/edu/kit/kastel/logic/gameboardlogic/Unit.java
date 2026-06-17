package edu.kit.kastel.logic.gameboardlogic;

/**
 * Class that handles the logic for a game unit.
 * @author uurce
 */
public class Unit extends GamePiece {
    private static final int COMPATIBILITY_CHECK_DIVISOR = 100;
    private static final String UNIT_DISPLAY = "%s (%d/%d)";
    private static final String STATE_DISPLAY = "%s (Team %s)" + System.lineSeparator() + "ATK: %s" + System.lineSeparator() + "DEF: %s";
    private static final String HIDDEN_UNIT_TEXT = "???";
    private static final String QUALIFIER_AND_ROLE_SEPARATOR_FOR_UNIT_NAME = " ";
    private static final int SMALLEST_PRIME_NUMBER = 2;
    private final UnitStats stats;
    private final String qualifier;
    private boolean hidden;
    private boolean blockading;

    /**
     * Creates a new instance of a Unit object.
     * @param teamName The name of the team of the unit.
     * @param qualifier The unit's qualifier.
     * @param role The unit's role.
     * @param attackStat The unit's attack stat.
     * @param defenseStat The unit's defense stat.
     */
    public Unit(String teamName, String qualifier,  String role, int attackStat, int defenseStat) {
        super(role, teamName);
        stats = new UnitStats(attackStat, defenseStat);
        this.qualifier = qualifier;
        hidden = true;
        blockading = false;
    }

    /**
     * Returns the attack stat of the unit.
     * @return The attack stat of the unit.
     */
    public int getAttackStat() {
        return stats.attackStat();
    }

    /**
     * Returns the defense stat of the unit.
     * @return The defense stat of the unit.
     */
    public int getDefenseStat() {
        return stats.defenseStat();
    }

    /**
     * Returns the qualifier of the unit.
     * @return The qualifier of the unit.
     */
    public String getQualifier() {
        return qualifier;
    }

    /**
     * Returns whether the unit is hidden or not.
     * @return True if the unit is hidden, false if not.
     */
    public boolean isHidden() {
        return hidden;
    }

    /**
     * Returns whether the unit is blocking or not.
     * @return True if the unit is blocking, false if not.
     */
    public boolean isBlockading() {
        return blockading;
    }

    /**
     * Flips a unit on the board, revealing it for all players.
     * @return True if the unit was flipped successfully, false if not (Occurs when the unit was already flipped).
     */
    public boolean reveal() {
        if (hidden) {
            hidden = false;
            return true;
        }
        return false;
    }

    /**
     * Starts or removes the blockade on a unit.
     * @param blockading The boolean value to set the blockade to (True if a blockade is started, false if it is being removed).
     */
    public void setBlockading(boolean blockading) {
        this.blockading = blockading;
    }

    @Override
    public boolean isUnit() {
        return true;
    }

    /**
     * Returns a display for the unit containing its attack and defense stat.
     * @return A string display of the unit name and its stats.
     */
    public String getStatsDisplay() {
        return UNIT_DISPLAY.formatted(toString(), stats.attackStat(), stats.defenseStat());
    }

    @Override
    public String toString() {
        return qualifier + QUALIFIER_AND_ROLE_SEPARATOR_FOR_UNIT_NAME + getRole();
    }

    @Override
    public String showState() {
        return STATE_DISPLAY.formatted(this, getTeamName(), Integer.toString(stats.attackStat()), Integer.toString(stats.defenseStat()));
    }

    @Override
    public String getDuelTargetDisplay() {
        if (hidden) {
            return HIDDEN_UNIT_TEXT;
        }
        return getStatsDisplay();
    }

    /**
     * Shows the state of a hidden unit, not showing any of the unit's stats or its information.
     * @return A string of the state of a hidden unit.
     */
    public String showStateHidden() {
        return STATE_DISPLAY.formatted(HIDDEN_UNIT_TEXT, getTeamName(), HIDDEN_UNIT_TEXT, HIDDEN_UNIT_TEXT);
    }

    /**
     * Calculates and returns the attack and defense stat of the unit that would result from a merge between this unit
     * and a specified target unit.
     * @param targetUnit The unit that the merge unit's stats are calculated based on.
     * @return If a merge is possible, then a 2-dimensional integer array with the first index being the attack stat
     *     and the second index being the defense stat is returned. If no merge is possible, returns null.
     */
    public UnitStats getMergedStats(Unit targetUnit) {
        if ((getRole() + qualifier).equals(targetUnit.getRole() + targetUnit.qualifier)) {
            return null;
        }
        int targetAttackStat = targetUnit.getAttackStat();
        int targetDefenseStat = targetUnit.getDefenseStat();

        if (stats.attackStat() != targetAttackStat && stats.attackStat() == targetDefenseStat && stats.defenseStat() == targetAttackStat) {
            int symbiosisStats = Math.max(targetUnit.getAttackStat(), stats.attackStat());
            return new UnitStats(symbiosisStats, symbiosisStats);
        }

        int attackDivisor = getGreatestCommonDivisor(stats.attackStat(), targetAttackStat);
        int defenseDivisor = getGreatestCommonDivisor(stats.defenseStat(), targetDefenseStat);
        int greatestStatusDivisor = Math.max(attackDivisor, defenseDivisor);

        if (greatestStatusDivisor > COMPATIBILITY_CHECK_DIVISOR) {
            int conspiratorialAttackStat = stats.attackStat() + targetAttackStat - greatestStatusDivisor;
            int conspiratorialDefenseStat = stats.defenseStat() + targetDefenseStat - greatestStatusDivisor;
            return new UnitStats(conspiratorialAttackStat, conspiratorialDefenseStat);
        }

        boolean primeCompatibilityAttack = isPrime(stats.attackStat() / COMPATIBILITY_CHECK_DIVISOR);
        primeCompatibilityAttack = primeCompatibilityAttack && isPrime(targetAttackStat / COMPATIBILITY_CHECK_DIVISOR);
        boolean primeCompatibilityDefense = isPrime(stats.defenseStat() / COMPATIBILITY_CHECK_DIVISOR);
        primeCompatibilityDefense = primeCompatibilityDefense && isPrime(targetDefenseStat / COMPATIBILITY_CHECK_DIVISOR);

        if (greatestStatusDivisor == COMPATIBILITY_CHECK_DIVISOR && primeCompatibilityAttack && primeCompatibilityDefense) {
            int primeAttackStat = stats.attackStat() + targetAttackStat;
            int primeDefenseStat = stats.defenseStat() + targetDefenseStat;
            return new UnitStats(primeAttackStat, primeDefenseStat);
        }

        return null;
    }


    private int getGreatestCommonDivisor(int firstNum, int secondNum) {
        if (secondNum == 0) {
            return firstNum;
        }
        return getGreatestCommonDivisor(secondNum, firstNum % secondNum);
    }

    private boolean isPrime(int num) {
        for (int i = SMALLEST_PRIME_NUMBER; i < num / SMALLEST_PRIME_NUMBER; i++) {
            if (num % i == 0) {
                return false;
            }
        }
        return true;
    }
}
