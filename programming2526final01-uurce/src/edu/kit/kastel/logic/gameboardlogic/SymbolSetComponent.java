package edu.kit.kastel.logic.gameboardlogic;

/**
 * A record storing the symbol components of the game board display, such as
 * crosses or horizontal or vertical connections, including the symbol when a
 * cell is not selected, and symbols for if the symbol is on any of the 4
 * corners of the selected cell.
 * @param unselectedSymbol The symbol representation for the symbol set component when it is not adjacent a selected cell.
 * @param topLeftSelectedSymbol The symbol representation for the symbol set component when it is the top left of a selected cell.
 * @param topRightSelectedSymbol The symbol representation for the symbol set component when it is the top right of a selected cell.
 * @param bottomRightSelectedSymbol The symbol representation for the symbol set component when it is the bottom right of a selected cell.
 * @param bottomLeftSelectedSymbol The symbol representation for the symbol set component when it is the bottom left of a selected cell.
 * @author uurce
 */
public record SymbolSetComponent(String unselectedSymbol, String bottomRightSelectedSymbol, String bottomLeftSelectedSymbol,
                                 String topRightSelectedSymbol, String topLeftSelectedSymbol) {
    /**
     * Creates a symbol set component where the selected symbol is standard for each possible corner.
     * @param unselectedSymbol The symbol representation for when the component is not adjacent a selected cell.
     * @param selectedSymbol The symbol representation for when the component is adjacent a selected cell.
     */
    public SymbolSetComponent(String unselectedSymbol, String selectedSymbol) {
        this(unselectedSymbol, selectedSymbol, selectedSymbol, selectedSymbol, selectedSymbol);
    }
}
