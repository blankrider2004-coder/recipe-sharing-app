package com.example.a3090_project.ui.home;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a3090_project.R;
import com.example.a3090_project.databinding.FragmentHomeBinding;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.WebSocketService;
import com.example.a3090_project.ui.recipe.RecipeAdapter;
import com.example.a3090_project.models.backendConnection;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment {

    RecyclerView recyclerView;
    RecyclerView recommendedRecyclerView;

    RecipeAdapter adapter;
    RecipeAdapter recommendedAdapter;

    List<Recipe> recipeList;
    List<Recipe> recommendedList;

    public static final String TAG = "HomeFragmentTag";
    private static final String WS_URL =
            "ws://coms-3090-055.class.las.iastate.edu:8080/notifications/";

    private FragmentHomeBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        updateNavHeaderUsername();

        backendConnection backend = new backendConnection(requireContext());


        recyclerView = root.findViewById(R.id.recipe_RecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        recipeList = new ArrayList<>();
        adapter = new RecipeAdapter(recipeList, recipe -> {
            Bundle args = new Bundle();
            args.putString("RECIPE_JSON", recipe.toJson());
            Navigation.findNavController(requireView()).navigate(R.id.nav_recipe, args);
        });
        recyclerView.setAdapter(adapter);


        recommendedRecyclerView = root.findViewById(R.id.recommendedRecyclerView);
        recommendedRecyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );

        recommendedList = new ArrayList<>();
        recommendedAdapter = new RecipeAdapter(recommendedList, recipe -> {
            Bundle args = new Bundle();
            args.putString("RECIPE_JSON", recipe.toJson());
            Navigation.findNavController(requireView()).navigate(R.id.nav_recipe, args);
        });
        recommendedRecyclerView.setAdapter(recommendedAdapter);


        for (int i = 1; i <= 6; i++) {
            backend.getRecipe(i, new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {

                    Recipe recipe = new Recipe();
                    recipe.fromJson(result);

                    recipeList.add(recipe);
                    adapter.notifyItemInserted(recipeList.size() - 1);


                    updateRecommendedList();
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Error fetching recipe: " + error);
                }
            });
        }


        backend.checkUser(TAG, App.getInstance().getCurrentUser().toJson(),
                new backendConnection.VolleyCallback() {
                    @Override
                    public void onSuccess(String result) {
                        App.getInstance().getCurrentUser().fromJson(result);
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "User update error: " + error);
                    }
                });


        Intent wsIntent = new Intent(requireContext(), WebSocketService.class);
        wsIntent.setAction("CONNECT");
        wsIntent.putExtra("url",
                WS_URL + App.getInstance().getCurrentUser().getUsername());
        wsIntent.putExtra("key", "notifications");

        requireContext().getApplicationContext().startService(wsIntent);

        return root;
    }

    private void updateRecommendedList() {

        if (recipeList.isEmpty()) return;


        List<Recipe> sorted = new ArrayList<>(recipeList);
        Collections.sort(sorted,
                (a, b) -> Double.compare(b.getRating(), a.getRating()));


        recommendedList.clear();
        for (int i = 0; i < Math.min(3, sorted.size()); i++) {
            recommendedList.add(sorted.get(i));
        }

        recommendedAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void updateNavHeaderUsername() {
        NavigationView navigationView =
                requireActivity().findViewById(R.id.nav_view);

        if (navigationView != null) {
            View headerView = navigationView.getHeaderView(0);
            TextView usernameTextView =
                    headerView.findViewById(R.id.username_Edit_Box);

            usernameTextView.setText(App.getInstance().getCurrentUserName());
        }
    }
}
