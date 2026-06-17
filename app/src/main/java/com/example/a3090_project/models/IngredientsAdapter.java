package com.example.a3090_project.models;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;

import java.util.ArrayList;
import java.util.List;

public class IngredientsAdapter extends RecyclerView.Adapter<IngredientsAdapter.IngredientViewHolder> {
    private List<Ingredient> ingredients;

    private RecyclerView recyclerView;

    public IngredientsAdapter(List<Ingredient> ingredients, RecyclerView recyclerView) {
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
        Ingredient ingredient = ingredients.get(position);
        holder.editText.setText(ingredient.getName() != null ? ingredient.getName() : "");
        holder.vegetarian.setVisibility(View.VISIBLE);

        holder.vegetarian.setChecked(ingredient.isVegetarian());

        holder.vegetarian.setOnCheckedChangeListener(null);
        holder.vegetarian.setChecked(ingredient.isVegetarian());
        holder.vegetarian.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ingredient.setVegetarian(isChecked);
        });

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


    public List<Ingredient> getIngredients() {
        for (int i = 0; i < ingredients.size(); i++) {
            RecyclerView.ViewHolder vh = recyclerView.findViewHolderForAdapterPosition(i);
            if (vh instanceof IngredientViewHolder) {
                EditText editText = ((IngredientViewHolder) vh).editText;
                CheckBox vegetarian = ((IngredientViewHolder) vh).vegetarian;
                ingredients.get(i).setName(editText.getText().toString().trim());
                ingredients.get(i).setVegetarian(vegetarian.isChecked());
            }
        }
        return ingredients;
    }



    static class IngredientViewHolder extends RecyclerView.ViewHolder {
        EditText editText;
        CheckBox vegetarian;
        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            editText = itemView.findViewById(R.id.ingredientEditText);
            vegetarian = itemView.findViewById(R.id.isVegetarian);
        }
    }

    public void addIngredient() {
        ingredients.add(new Ingredient()); // create new Ingredient object instead of empty string
        //Log.d("IngredientAdapter", "ingredient object: " + ingredients.toString());
        notifyItemInserted(ingredients.size() - 1);
    }

}

