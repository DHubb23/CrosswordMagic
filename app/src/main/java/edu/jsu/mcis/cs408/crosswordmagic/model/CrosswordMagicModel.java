package edu.jsu.mcis.cs408.crosswordmagic.model;

import android.content.Context;
import android.util.Log;

import edu.jsu.mcis.cs408.crosswordmagic.R;
import edu.jsu.mcis.cs408.crosswordmagic.controller.CrosswordMagicController;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.DAOFactory;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.PuzzleDAO;

public class CrosswordMagicModel extends AbstractModel {

    private final int DEFAULT_PUZZLE_ID = 1;
    private Context context;
    private static Puzzle puzzle;

    public CrosswordMagicModel(Context context) {
        this.context = context;
        if (puzzle == null){
            DAOFactory daoFactory = new DAOFactory(context);
            PuzzleDAO puzzleDAO = daoFactory.getPuzzleDAO();
            this.puzzle = puzzleDAO.find(DEFAULT_PUZZLE_ID);
        }




    }
    public void getGridDimensions() {
        if (puzzle != null) {
            // GridView expects Integer[] {height, width}
            Integer[] dimensions = new Integer[] { puzzle.getHeight(), puzzle.getWidth() };
            firePropertyChange(CrosswordMagicController.GRID_DIMENSIONS_PROPERTY, null, dimensions);
        }
    }

    public void getGridLetters() {
        if (puzzle != null) {
            firePropertyChange(CrosswordMagicController.GRID_LETTERS_PROPERTY, null, puzzle.getLetters());
        }
    }

    public void getGridNumbers() {
        if (puzzle != null) {
            firePropertyChange(CrosswordMagicController.GRID_NUMBERS_PROPERTY, null, puzzle.getNumbers());
        }
    }

    public void getCluesAcross() {
        if (puzzle != null) {
            firePropertyChange(CrosswordMagicController.CLUES_ACROSS_PROPERTY, null, puzzle.getCluesAcross());
        }
    }

    public void getCluesDown() {
        if (puzzle != null) {
            firePropertyChange(CrosswordMagicController.CLUES_DOWN_PROPERTY, null, puzzle.getCluesDown());
        }
    }
    @Override
    public void setModelProperty(String propertyName, Object newValue) {
        android.util.Log.d("CROSSWORD", "Model received property: " + propertyName);
        if (propertyName.equals("CHECK_GUESS")) {
            Object[] data = (Object[]) newValue;
            int box = (int) data[0];
            String guess = (String) data[1];
            WordDirection result = puzzle.checkGuess(box, guess);

            if (result != null) {
                getGridLetters();
                firePropertyChange("SHOW_CONGRATS", null, context.getString(R.string.correct_guess));
            } else {
                firePropertyChange("GUESS_INCORRECT", null,  context.getString(R.string.incorrect_guess));
            }
        }
    }

}