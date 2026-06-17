package com.example.a3090_project.ui.recipe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;
import com.example.a3090_project.models.Ingredient;

import java.util.List;

public class IngredientsTextAdapter extends RecyclerView.Adapter<IngredientsTextAdapter.IngredientViewHolder> {

    private List<Ingredient> ingredients;

    public IngredientsTextAdapter(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.text_ingredient, parent, false);
        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        Ingredient ingredient = ingredients.get(position);
        holder.textView.setText(ingredient.getName());
    }

    @Override
    public int getItemCount() {
        return ingredients != null ? ingredients.size() : 0;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    static class IngredientViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.ingredientText);
        }
    }
}
