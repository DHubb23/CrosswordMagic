package edu.jsu.mcis.cs408.crosswordmagic.controller;

import edu.jsu.mcis.cs408.crosswordmagic.model.WordDirection;

public class CrosswordMagicController extends AbstractController {

    // Property Constants (Must match what the Views are listening for)
    public static final String GRID_DIMENSIONS_PROPERTY = "GRID_DIMENSIONS";
    public static final String GRID_LETTERS_PROPERTY = "GRID_LETTERS";
    public static final String GRID_NUMBERS_PROPERTY = "GRID_NUMBERS";
    public static final String CLUES_ACROSS_PROPERTY = "CLUES_ACROSS";
    public static final String CLUES_DOWN_PROPERTY = "CLUES_DOWN";


    public void getGridDimensions() {
        getModelProperty(GRID_DIMENSIONS_PROPERTY);
    }

    public void getGridLetters() {
        getModelProperty(GRID_LETTERS_PROPERTY);
    }

    public void getGridNumbers() {
        getModelProperty(GRID_NUMBERS_PROPERTY);
    }

    public void getCluesAcross() {
        getModelProperty(CLUES_ACROSS_PROPERTY);
    }

    public void getCluesDown() {
        getModelProperty(CLUES_DOWN_PROPERTY);
    }


    public void checkGuess(int box, String guess) {
        Object[] data = new Object[] { box, guess };
        setModelProperty("CHECK_GUESS", data);
    }

}