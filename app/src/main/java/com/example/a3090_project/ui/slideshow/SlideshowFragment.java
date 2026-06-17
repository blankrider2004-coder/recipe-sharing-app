package com.example.a3090_project.ui.slideshow;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.VolleySingleton;
import com.example.a3090_project.models.backendConnection;
import com.example.a3090_project.ui.recipe.RecipeAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class SlideshowFragment extends Fragment implements RecipeAdapter.OnRecipeClickListener {

    private EditText etFoodName, etIngredients;
    private CheckBox cbVegetarian;
    private Button btnSearch;
    private RecyclerView recyclerView;
    private Spinner spinnerSortRating;

    private RecipeAdapter adapter;
    private List<Recipe> recipeList = new ArrayList<>();
    private List<Recipe> allRecipes = new ArrayList<>();
    private backendConnection backend;

    private int currentSortIndex = 0;
    private long lastTypedTime = 0;
    private static final long SEARCH_DELAY = 100;
    public static final String TAG = "SlideshowFragmentTag";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        new ViewModelProvider(this).get(SlideshowViewModel.class);
        View view = inflater.inflate(R.layout.fragment_slideshow, container, false);

        etFoodName = view.findViewById(R.id.etFoodName);
        etIngredients = view.findViewById(R.id.etIngredients);
        cbVegetarian = view.findViewById(R.id.cbVegetarian);
        btnSearch = view.findViewById(R.id.btnSearch);
        recyclerView = view.findViewById(R.id.recyclerViewRecipes);
        spinnerSortRating = view.findViewById(R.id.spinnerSortRating);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecipeAdapter(recipeList, this);
        recyclerView.setAdapter(adapter);

        backend = new backendConnection(requireContext());

        fetchAllRecipes();


        btnSearch.setOnClickListener(v -> performSearch());


        etFoodName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                lastTypedTime = System.currentTimeMillis();
                recyclerView.postDelayed(() -> {
                    if (System.currentTimeMillis() - lastTypedTime >= SEARCH_DELAY) {
                        performLiveSearch(query);
                    }
                }, SEARCH_DELAY);
            }
            @Override public void afterTextChanged(Editable s) {}
        });


        spinnerSortRating.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                currentSortIndex = position;
                applySortingIfSelected();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        return view;
    }


    private void performLiveSearch(String query) {
        boolean isVeg = cbVegetarian.isChecked();

        if (query.isEmpty()) {
            fetchAllRecipes();
            return;
        }

        if (isVeg) {
            backend.searchVegetarianRecipes(new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    List<Recipe> filtered = filterLocallyByName(result, query);
                    updateRecipeList(new Gson().toJson(filtered));
                }

                @Override
                public void onError(String error) {
                    Log.e("SlideshowFragment", "Live vegetarian search error: " + error);
                    localFilter(query);
                }
            });
        } else {
            backend.searchRecipes(query, new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    updateRecipeList(result);
                }

                @Override
                public void onError(String error) {
                    Log.e("SlideshowFragment", "Live search error: " + error);
                    localFilter(query);
                }
            });
        }
    }


    private void performSearch() {
        String name = etFoodName.getText().toString().trim();
        String ingredients = etIngredients.getText().toString().trim();
        boolean isVeg = cbVegetarian.isChecked();

        if (isVeg) {
            backend.searchVegetarianRecipes(new backendConnection.VolleyCallback() {
                @Override public void onSuccess(String result) {
                    List<Recipe> filtered = filterLocallyByName(result, name);
                    updateRecipeList(new Gson().toJson(filtered));
                }
                @Override public void onError(String error) {
                    Log.e("SlideshowFragment", "Vegetarian search error: " + error);
                }
            });
            return;
        }

        if (!ingredients.isEmpty()) {
            backend.searchRecipesByIngredients(ingredients, new backendConnection.VolleyCallback() {
                @Override public void onSuccess(String result) { updateRecipeList(result); }
                @Override public void onError(String error) { Log.e("SlideshowFragment", "Ingredient search error: " + error); }
            });
            return;
        }

        if (!name.isEmpty()) {
            backend.searchRecipes(name, new backendConnection.VolleyCallback() {
                @Override public void onSuccess(String result) { updateRecipeList(result); }
                @Override public void onError(String error) { Log.e("SlideshowFragment", "Name search error: " + error); }
            });
            return;
        }

        fetchAllRecipes();
    }


    private void fetchAllRecipes() {
        backend.getAllRecipies(new backendConnection.VolleyCallback() {
            @Override public void onSuccess(String result) { updateRecipeList(result); }
            @Override public void onError(String error) {
                Log.e("SlideshowFragment", "Error fetching recipes: " + error);
            }
        });
    }


    private void updateRecipeList(String jsonResponse) {
        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<ArrayList<Recipe>>() {}.getType();
            List<Recipe> results = gson.fromJson(jsonResponse, listType);

            recipeList.clear();
            if (results != null) recipeList.addAll(results);

            allRecipes.clear();
            allRecipes.addAll(recipeList);

            requireActivity().runOnUiThread(() -> {
                applySortingIfSelected();
                adapter.notifyDataSetChanged();
            });
        } catch (Exception e) {
            Log.e("SlideshowFragment", "Parsing error: " + e.getMessage());
        }
    }


    private void localFilter(String query) {
        recipeList.clear();
        String lowerQuery = query.toLowerCase(Locale.ROOT);

        for (Recipe r : allRecipes) {
            if (r.getName() != null && r.getName().toLowerCase(Locale.ROOT).contains(lowerQuery)) {
                recipeList.add(r);
            }
        }

        applySortingIfSelected();
        adapter.notifyDataSetChanged();
    }


    private List<Recipe> filterLocallyByName(String json, String query) {
        Gson gson = new Gson();
        Type listType = new TypeToken<ArrayList<Recipe>>() {}.getType();
        List<Recipe> results = gson.fromJson(json, listType);
        List<Recipe> filtered = new ArrayList<>();

        String lowerQuery = query.toLowerCase(Locale.ROOT);
        for (Recipe r : results) {
            if (r.getName() != null && r.getName().toLowerCase(Locale.ROOT).contains(lowerQuery)) {
                filtered.add(r);
            }
        }
        return filtered;
    }


    private void applySortingIfSelected() {
        if (currentSortIndex != 0) sortRecipesByRating();
        adapter.notifyDataSetChanged();
    }

    private void sortRecipesByRating() {
        if (recipeList == null || recipeList.isEmpty()) return;
        Collections.sort(recipeList, (r1, r2) -> {
            double rating1 = r1.getRating();
            double rating2 = r2.getRating();
            if (currentSortIndex == 1) return Double.compare(rating2, rating1);
            else if (currentSortIndex == 2) return Double.compare(rating1, rating2);
            return 0;
        });
    }

    @Override
    public void onStop() {
        super.onStop();
        VolleySingleton.getInstance(requireContext()).getRequestQueue().cancelAll(TAG);
    }


    @Override
    public void onRecipeClick(Recipe recipe) {
        Bundle bundle = new Bundle();
        bundle.putString("RECIPE_JSON", recipe.toJson());
        Navigation.findNavController(requireView()).navigate(R.id.nav_recipe, bundle);
    }
}
