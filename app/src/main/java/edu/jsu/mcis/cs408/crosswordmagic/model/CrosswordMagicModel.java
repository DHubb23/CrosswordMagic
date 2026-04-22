package edu.jsu.mcis.cs408.crosswordmagic.model;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;

import edu.jsu.mcis.cs408.crosswordmagic.R;
import edu.jsu.mcis.cs408.crosswordmagic.controller.CrosswordMagicController;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.DAOFactory;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.PuzzleDAO;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.WebServiceDAO;
import edu.jsu.mcis.cs408.crosswordmagic.model.dao.WordDAO;


public class CrosswordMagicModel extends AbstractModel {

    private final int DEFAULT_PUZZLE_ID = 1;
    private Context context;
    private Puzzle puzzle;

    public CrosswordMagicModel(Context context) {
        this.context = context;
        if (puzzle == null){
            DAOFactory daoFactory = new DAOFactory(context);
            PuzzleDAO puzzleDAO = daoFactory.getPuzzleDAO();
            this.puzzle = puzzleDAO.find(DEFAULT_PUZZLE_ID);
        }
    }
    public CrosswordMagicModel(Context context, int puzzleId) {
        this.context = context;
        DAOFactory daoFactory = new DAOFactory(context);
        PuzzleDAO puzzleDAO = daoFactory.getPuzzleDAO();
        this.puzzle = puzzleDAO.find(puzzleId);
    }

    public void getPuzzleList(){
        DAOFactory daoFactory = new DAOFactory(context);
        PuzzleDAO puzzleDAO = daoFactory.getPuzzleDAO();
        PuzzleListItem[] puzzles = puzzleDAO.list();
        firePropertyChange(CrosswordMagicController.PUZZLE_LIST_PROPERTY, null, puzzles);
    }
    public void getWebPuzzleList() {
        DAOFactory daoFactory = new DAOFactory(context);
        WebServiceDAO webDAO = daoFactory.getWebServiceDAO();
        JSONArray data = webDAO.list();
        firePropertyChange(CrosswordMagicController.WEB_PUZZLE_LIST_PROPERTY, null, data);
    }
    public void getDownloadPuzzle(int webId) {
        new Thread(() -> {
            DAOFactory daoFactory = new DAOFactory(context);
            WebServiceDAO webDAO = daoFactory.getWebServiceDAO();
            PuzzleDAO puzzleDAO = daoFactory.getPuzzleDAO();
            WordDAO wordDAO = daoFactory.getWordDAO();

            try {
                android.util.Log.d("MODEL_DEBUG", "Starting download for Web ID: " + webId);
                JSONObject json = webDAO.getPuzzleData(webId);

                if (json != null) {
                    String name = json.getString("name");
                    String desc = json.optString("description", "");
                    int rows = json.optInt("height");
                    int cols = json.optInt("width");

                    HashMap<String, String> puzzleParams = new HashMap<>();
                    puzzleParams.put("name", name);
                    puzzleParams.put("description", desc);
                    puzzleParams.put("height", String.valueOf(rows));
                    puzzleParams.put("width", String.valueOf(cols));

                    Puzzle newPuzzle = new Puzzle(puzzleParams);
                    int databaseId = puzzleDAO.create(newPuzzle);
                    android.util.Log.d("MODEL_DEBUG", "Puzzle saved. Local Database ID: " + databaseId);

                    JSONArray clues = json.getJSONArray("puzzle");
                    for (int i = 0; i < clues.length(); i++) {
                        JSONObject c = clues.getJSONObject(i);
                        HashMap<String, String> params = new HashMap<>();

                        params.put("puzzleid", String.valueOf(databaseId));
                        params.put("row", String.valueOf(c.getInt("row")));
                        params.put("column", String.valueOf(c.getInt("column")));
                        params.put("box", String.valueOf(c.getInt("box")));
                        params.put("word", c.getString("word"));

                        // Match the key from your JSON ("description" usually maps to "clue")
                        params.put("clue", c.getString("clue"));

                        String dir = c.getString("direction").toLowerCase();
                        int dirIndex = (dir.startsWith("a")) ? 0 : 1;
                        params.put("direction", String.valueOf(dirIndex));

                        Word word = new Word(params);
                        wordDAO.create(word);
                    }

                    android.util.Log.d("MODEL_DEBUG", "Download Complete. Firing property change.");
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        firePropertyChange(CrosswordMagicController.DOWNLOAD_PROPERTY, null, databaseId);
                    });
                } else {
                    android.util.Log.e("MODEL_DEBUG", "Download failed: JSONObject is null.");
                }
            } catch (Exception e) {
                android.util.Log.e("MODEL_DEBUG", "Error in getDownloadPuzzle: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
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
        else if (propertyName.equals(CrosswordMagicController.DOWNLOAD_PROPERTY)) {
            if (newValue instanceof Integer) {
                getDownloadPuzzle((int) newValue);
            } else {
                getDownloadPuzzle(Integer.parseInt(newValue.toString()));
            }
        }
    }

}