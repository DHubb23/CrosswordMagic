package edu.jsu.mcis.cs408.crosswordmagic.model.dao;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

public class GuessDAO {

    private final DAOFactory daoFactory;

    GuessDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public void create(int puzzleid, int wordid) {
        SQLiteDatabase db = daoFactory.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(daoFactory.getProperty("sql_field_puzzleid"), puzzleid);
        values.put(daoFactory.getProperty("sql_field_wordid"), wordid);

        db.insert(daoFactory.getProperty("sql_table_guesses"), null, values);
        db.close();
    }

}
