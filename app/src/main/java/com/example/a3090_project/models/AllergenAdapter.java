package com.example.a3090_project.models;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;

import java.util.ArrayList;
import java.util.List;

public class AllergenAdapter extends RecyclerView.Adapter<AllergenAdapter.IngredientViewHolder> {
    private List<String> ingredients;

    private RecyclerView recyclerView;

    public AllergenAdapter(List<String> ingredients, RecyclerView recyclerView) {
        this.ingredients = ingredients;
        this.recyclerView = recyclerView;
    }

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ingredient, parent, false);
        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        holder.editText.setText(ingredients.get(position));


    }

    @Override
    public int getItemCount() {
        return ingredients.size();
    }

    public List<String> getCurrentValues() {
        List<String> values = new ArrayList<>();
        for (int i = 0; i < getItemCount(); i++) {
            // Find the ViewHolder for this position
            RecyclerView.ViewHolder vh = recyclerView.findViewHolderForAdapterPosition(i);
            if (vh instanceof IngredientViewHolder) {
                EditText editText = ((IngredientViewHolder) vh).editText;
                String text = editText.getText().toString().trim();
                if (!text.isEmpty()) {
                    values.add(text);
                }
            }
        }
        return values;
    }


    public String[] getIngredients() {
        return getCurrentValues().toArray(new String[0]);
    }


    static class IngredientViewHolder extends RecyclerView.ViewHolder {
        EditText editText;
        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            editText = itemView.findViewById(R.id.ingredientEditText);
        }
    }

    public void addIngredient() {
        ingredients.add(""); // empty string for new one
        notifyItemInserted(ingredients.size() - 1);
    }
}

