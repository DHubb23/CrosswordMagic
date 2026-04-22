package edu.jsu.mcis.cs408.crosswordmagic.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import edu.jsu.mcis.cs408.crosswordmagic.R;

public class PuzzleAdapter extends RecyclerView.Adapter<PuzzleAdapter.ViewHolder> {
    private final JSONArray data;
    private final OnItemClickListener listener;
    private int selectedPosition = RecyclerView.NO_POSITION;

    public PuzzleAdapter(JSONArray data, OnItemClickListener listener) {
        this.data = data;
        this.listener = listener;
    }
    public interface OnItemClickListener {
        void onItemClick(int id);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.puzzle_list, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            JSONObject puzzle = data.getJSONObject(position);
            int id = puzzle.getInt("id");
            String labelText = (position + 1) + ": " + puzzle.getString("name");
            holder.nameLabel.setText(labelText);

            if (selectedPosition == position) {
                holder.itemView.setBackgroundColor(0xFFD1C4E9);
            } else {
                holder.itemView.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            }

            holder.itemView.setOnClickListener(v -> {
                int currentPos = holder.getBindingAdapterPosition();
                if (currentPos == RecyclerView.NO_POSITION) return;
                int previousPosition = selectedPosition;
                selectedPosition = currentPos;
                notifyItemChanged(previousPosition);
                notifyItemChanged(selectedPosition);
                listener.onItemClick(id);
            });
        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    public int getItemCount() {
        return data.length();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameLabel;
        public ViewHolder(View v) {
            super(v);
            nameLabel = v.findViewById(R.id.puzzleName);
        }
    }
}