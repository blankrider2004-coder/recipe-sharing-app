package com.example.a3090_project.ui.recipe;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.toolbox.ImageRequest;
import com.example.a3090_project.R;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.Message;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.IngredientsAdapter;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.VolleySingleton;
import com.example.a3090_project.models.backendConnection;
import com.example.a3090_project.ui.reviews.ReveiwDialogFragment;
import com.example.a3090_project.ui.reviews.ReviewAdapter;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class RecipeFragment extends Fragment {


    private Recipe pageRecipe;
    private ImageView recipeImage;
    private TextView recipeName;
    private TextView recipeInstructions;
    private Button sendRecipeReview;
    private RecyclerView ingredientRecycler;
    private RecyclerView allergenRecycler;
    private TextView recipeRating;
    private Button editRecipe;
    private Button deleteRecipe;
    private RecyclerView reviewRecycler;
    private RatingBar mealRating;



    public static final String TAG = "RecipeFragmentTag";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_recipe_page, container, false);

        if (getArguments() != null) {

            String recipeJson = getArguments().getString("RECIPE_JSON");
            Recipe recipe = new Recipe();
            recipe.fromJson(recipeJson);

            recipeRating = root.findViewById(R.id.rating_score);
            recipeImage = root.findViewById(R.id.recipe_image);
            recipeName = root.findViewById(R.id.recipe_name);
            recipeInstructions = root.findViewById(R.id.recipe_instruction);
            sendRecipeReview = root.findViewById(R.id.new_review_button);
            ingredientRecycler = root.findViewById(R.id.ingredientRecyclerView_recipePage);
            allergenRecycler = root.findViewById(R.id.allergenRecyclerveiw);
            editRecipe = root.findViewById(R.id.edit_recipe_button);
            deleteRecipe = root.findViewById(R.id.delete_recipe_button);
            reviewRecycler = root.findViewById(R.id.ReviewRecycler);
            mealRating = root.findViewById(R.id.Recipe_rating_bar);



            IngredientsTextAdapter adapterIngredient = new IngredientsTextAdapter(recipe.getIngredients());
            ingredientRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
            ingredientRecycler.setAdapter(adapterIngredient);

            AllergenTextAdapter adapterAllergen = new AllergenTextAdapter(recipe.getAllergens());
            allergenRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
            allergenRecycler.setAdapter(adapterAllergen);

            backendConnection backendReview = new backendConnection(requireContext());
            List<Message> mess = new ArrayList<>();

            if(recipe.getId() != null) {
                loadMealImage(recipe.getId(), recipeImage);
            }

            ReviewAdapter reviewAdapter = new ReviewAdapter(mess, message -> {
                Bundle args = new Bundle();
                args.putString("USER_JSON", message.getUser().toJson());
                Log.d("USER_JSON", message.getUser().toJson());
                Navigation.findNavController(requireView()).navigate(R.id.nav_gallery, args);
            });

            backendReview.getReviews(recipe.getId(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d("RecipeFragment", "Received message: " + result);

                    Gson gson = new Gson();
                    try {
                        JsonArray jsonArray = JsonParser.parseString(result).getAsJsonArray();
                        mess.clear();
                        backendConnection backend = new backendConnection(requireContext());

                        for (JsonElement element : jsonArray) {
                            Message RecievedMessage = gson.fromJson(element, Message.class);

                            RecievedMessage.setUser(new User());
                            RecievedMessage.getUser().setUsername("Loading...");
                            RecievedMessage.setScore((long) 0);
                            mess.add(RecievedMessage);

                            backend.getUser(RecievedMessage.getUserID(), new backendConnection.VolleyCallback() {
                                @Override
                                public void onSuccess(String result) {
                                    Log.d("RecipeFragment", "Recieved Result of GetUser: " + result);
                                    User user = new User();
                                    user.fromJson(result);
                                    RecievedMessage.setScore((long) 0);
                                    RecievedMessage.setUser(user);


                                    reviewRecycler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (reviewRecycler.isComputingLayout()) {
                                                reviewRecycler.post(this);
                                            } else {
                                                int index = mess.indexOf(RecievedMessage);
                                                if (index != -1) {
                                                    reviewAdapter.notifyItemChanged(index);
                                                }
                                            }
                                        }
                                    });
                                }

                                @Override
                                public void onError(String error) {
                                    Log.e("RecipeFragment", "Error Message: " + error);
                                }
                            });
                        }


                        requireActivity().runOnUiThread(() -> reviewAdapter.notifyDataSetChanged());

                    } catch (Exception e) {
                        Log.e("RecipeFragment", "Error parsing reviews JSON: ", e);
                    }
                }

                @Override
                public void onError(String error) {
                    Log.e("RecipeFragment", "Error: " + error);
                }
            });




            reviewRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
            reviewRecycler.setAdapter(reviewAdapter);
            recipeName.setText(recipe.getName());
            recipeInstructions.setText(recipe.getDescription());
            recipeRating.setText(String.valueOf(recipe.getRating()));
            mealRating.setRating(recipe.getRating());

            List<Recipe> list = App.getInstance().getCurrentUser().getMeals();
            boolean isCreatingUser = false;
            for(Recipe temp : list){
                if(Objects.equals(recipe.getName(), temp.getName())){
                    isCreatingUser = true;
                    break;
                }
            }
            if(isCreatingUser || App.getInstance().getCurrentUser().getAdmin() || App.getInstance().getCurrentUser().getModerator()){
                editRecipe.setVisibility(View.VISIBLE);
            }else {
                editRecipe.setVisibility(View.INVISIBLE);
            }

            if(isCreatingUser  || App.getInstance().getCurrentUser().getAdmin() || App.getInstance().getCurrentUser().getModerator()){
                deleteRecipe.setVisibility(View.VISIBLE);
            } else {
                deleteRecipe.setVisibility(View.INVISIBLE);
            }


            if(reviewAdapter.listContains(App.getInstance().getCurrentUser().getUsername())){
                sendRecipeReview.setVisibility(View.INVISIBLE);

            }

            sendRecipeReview.setOnClickListener(v -> {
                ReveiwDialogFragment dialog = ReveiwDialogFragment.newInstance(recipe);
                dialog.show(getParentFragmentManager(), "ReviewDialog");

            });

            editRecipe.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putString("EDIT_MEAL_JSON", recipe.toJson());
                Navigation.findNavController(v).navigate(R.id.nav_editMeal, args);

            });

            deleteRecipe.setOnClickListener(v -> {

                new AlertDialog.Builder(requireContext())
                        .setTitle("Delete Recipe")
                        .setMessage("Are you sure you want to permanently delete this recipe?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            backendConnection backend = new backendConnection(requireContext());
                            backend.deleteRecipe(recipe.getId(), new backendConnection.VolleyCallback() {

                                @Override
                                public void onSuccess(String result) {
                                    Log.d("RecipeFragment","Recipe Successfully Deleted: "+ result );
                                    Toast.makeText(requireContext(), "Recipe deleted", Toast.LENGTH_SHORT).show();
                                    Navigation.findNavController(v).navigate(R.id.nav_home);
                                }

                                @Override
                                public void onError(String error) {
                                    Log.e("RecipeFragment","Error deleting meal: " + error);
                                    Toast.makeText(requireContext(), "Error Deleting Recipe", Toast.LENGTH_SHORT).show();

                                }
                            });

                        })
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                        .show();


            });
        }

        return root;
    }

    @Override
    public void onStop() {
        super.onStop();
        VolleySingleton.getInstance(requireContext()).getRequestQueue().cancelAll(TAG);
    }

    private void loadMealImage(long mealId, ImageView imageView) {
        String url = "http://coms-3090-055.class.las.iastate.edu:8080/meals/" + mealId + "/image";

        ImageRequest imageRequest = new ImageRequest(
                url,
                imageView::setImageBitmap,
                0,
                0,
                ImageView.ScaleType.CENTER_CROP,
                Bitmap.Config.RGB_565,
                error -> Log.e("RecipeFragment", "Error loading image: " + error.toString())
        );

        VolleySingleton.getInstance(requireContext()).addToRequestQueue(imageRequest);
    }


}