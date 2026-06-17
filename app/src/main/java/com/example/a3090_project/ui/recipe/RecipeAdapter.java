package com.example.a3090_project.ui.recipe;

import android.graphics.Bitmap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import java.sql.Blob;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.toolbox.ImageRequest;
import com.example.a3090_project.R;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.VolleySingleton;


import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipeList;
    private OnRecipeClickListener listener;

    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    public RecipeAdapter(List<Recipe> recipeList, OnRecipeClickListener listener) {

        this.recipeList = recipeList;
        this.listener = listener;

    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.fragment_recipie_card, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        holder.title.setText(recipe.getName());
        holder.description.setText(recipe.getDescription());
        //holder.image.setImageResource(Integer.parseInt(recipe.getImage()));
        holder.cost.setText(recipe.getPrice());
        holder.difficulty.setText(recipe.getDifficutly());
        holder.rating.setText(String.valueOf(recipe.getRating()));
        holder.vegetarian.setVisibility(recipe.getIsVegetarian());
        holder.itemView.setOnClickListener(v -> listener.onRecipeClick(recipe));
        try {
            loadMealImage(recipe.getId(), holder.image);
        }catch (Exception e){
            Log.e("RecipeAdapter", "Load Image Error: " + e.toString());
        }
    }

    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    private void loadMealImage(long mealId, ImageView imageView) {
        String url = "http://coms-3090-055.class.las.iastate.edu:8080/meals/" + mealId + "/image";

        Bitmap bit;
        ImageRequest imageRequest = new ImageRequest(
                url,
                imageView::setImageBitmap,
                0,
                0,
                ImageView.ScaleType.CENTER_CROP,
                Bitmap.Config.RGB_565,
                error -> Log.e("RecipeAdapter", "Error loading image: " + error.toString())
        );
        String requestTag = RecipeFragment.TAG + "_" + mealId;
        imageRequest.setTag(requestTag);

        VolleySingleton.getInstance(imageView.getContext()).addToRequestQueue(imageRequest);
    }


    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        ImageView image, vegetarian;
        TextView title, description, rating, difficulty, cost;


        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.recipe_image);
            title = itemView.findViewById(R.id.recipe_title);
            description = itemView.findViewById(R.id.recipe_description);
            vegetarian = itemView.findViewById(R.id.vegitarian_symbol);
            rating = itemView.findViewById(R.id.recipe_rating_Number);
            difficulty = itemView.findViewById(R.id.recipe_difficulty_rating);
            cost = itemView.findViewById(R.id.recipe_price_rating);

        }
    }
}

