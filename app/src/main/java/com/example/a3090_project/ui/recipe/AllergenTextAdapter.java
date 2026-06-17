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

public class AllergenTextAdapter extends RecyclerView.Adapter<AllergenTextAdapter.IngredientViewHolder> {

    private String allergens;
    private String[] allergenArray;

    public AllergenTextAdapter(String allergens) {
        this.allergens = allergens;
        setAllergenArray(allergens);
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

        holder.textView.setText(allergenArray[position]);
    }

    @Override
    public int getItemCount() {
        return allergenArray.length;
    }

    public String getIngredients() {
        return allergens;
    }

    private void setAllergenArray(String allergens){
        this.allergenArray = this.allergens.split(",");
    }

    static class IngredientViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.ingredientText);
        }
    }
}
