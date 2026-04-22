package edu.jsu.mcis.cs408.crosswordmagic.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import java.beans.PropertyChangeEvent;
import edu.jsu.mcis.cs408.crosswordmagic.R;
import edu.jsu.mcis.cs408.crosswordmagic.controller.CrosswordMagicController;
import edu.jsu.mcis.cs408.crosswordmagic.model.CrosswordMagicModel;

public class MenuActivity extends AppCompatActivity implements AbstractView {

    private RecyclerView recyclerView;
    private CrosswordMagicController controller;
    private int selectedPuzzleId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        controller = new CrosswordMagicController();
        CrosswordMagicModel model = new CrosswordMagicModel(this);
        controller.addModel(model);
        controller.addView(this);
        controller.getWebPuzzleList();

        Button downloadBtn = findViewById(R.id.downloadbtn);
        downloadBtn.setOnClickListener(v -> {
            if (selectedPuzzleId != -1) {
                controller.getDownloadPuzzle(selectedPuzzleId);
            }
        });
    }

    @Override
    public void modelPropertyChange(PropertyChangeEvent evt) {

        if (evt.getPropertyName().equals(CrosswordMagicController.WEB_PUZZLE_LIST_PROPERTY)) {
            JSONArray data = (JSONArray) evt.getNewValue();
            if (data != null) {
                recyclerView.setAdapter(new PuzzleAdapter(data, id -> {
                    this.selectedPuzzleId = id;
                }));
            }
        } else if (evt.getPropertyName().equals(CrosswordMagicController.DOWNLOAD_PROPERTY)) {
            int newDatabaseId = (int) evt.getNewValue();

            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("puzzleid", newDatabaseId);
            startActivity(intent);
        }
    }
}
