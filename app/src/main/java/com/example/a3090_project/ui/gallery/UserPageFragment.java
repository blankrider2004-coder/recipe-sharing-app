package com.example.a3090_project.ui.gallery;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.media.Image;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.StringRequest;

import com.example.a3090_project.R;
import com.example.a3090_project.databinding.FragmentGalleryBinding;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.VolleySingleton;
import com.example.a3090_project.models.backendConnection;
import com.example.a3090_project.ui.recipe.RecipeAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class UserPageFragment extends Fragment {

    private FragmentGalleryBinding binding;
    private Button EditUser;
    private Button deleteUser;
    private ImageView profileImage;
    private TextView usernameText;
    private RecyclerView recipeHolder;
    private Button backButton;

    List<Recipe> recipeList;


    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        GalleryViewModel galleryViewModel =
                new ViewModelProvider(this).get(GalleryViewModel.class);

        binding = FragmentGalleryBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        //mapping of xml objects
        EditUser = root.findViewById(R.id.EditUserButton);
        usernameText = root.findViewById(R.id.userName);
        deleteUser = root.findViewById(R.id.deleteUserButton);
        recipeHolder = root.findViewById(R.id.userRecipeRecycler);
        profileImage = root.findViewById(R.id.user_Image);
        backButton = root.findViewById(R.id.back_button_profile);



        User tempUser = new User();

        if(getArguments() != null && getArguments().containsKey("USER_JSON")){
            String recipeJson = getArguments().getString("USER_JSON");
            tempUser.fromJson(recipeJson);
            backButton.setVisibility(INVISIBLE);
        } else {
            tempUser = App.getInstance().getCurrentUser();
            Log.d("UserPageFragment","Using Global user: " + tempUser.toString());
        }



//        List<Recipe> testing = tempUser.getMeals();
//        for(Recipe meals : testing){
//            Log.d("UserPageFragment", "User Contains Meals: " + meals.toString());
//        }



        //set text boxes
        usernameText.setText(tempUser.getUsername());
        if(tempUser.getProfileImage() != null) {
            profileImage.setImageBitmap(tempUser.getProfileImage());
        }

        //set the users recipies
        recipeHolder.setLayoutManager(new LinearLayoutManager(getContext()));
        recipeList = new ArrayList<>();
        RecipeAdapter adapter = new RecipeAdapter(recipeList, recipe -> {
            Bundle args = new Bundle();
            args.putString("RECIPE_JSON", recipe.toJson());
            Navigation.findNavController(requireView()).navigate(R.id.nav_recipe, args);
        });
        recipeHolder.setAdapter(adapter);

        backendConnection backend = new backendConnection(requireContext());
        if(tempUser.getMeals() != null) {
            int recipeNum = tempUser.getMeals().size();
            for (int i = 0; i < recipeNum; i++) {
                backend.getRecipe(Math.toIntExact(tempUser.getMeals().get(i).getId()), new backendConnection.VolleyCallback() {
                    @Override
                    public void onSuccess(String result) {
                        Recipe recipe = new Recipe();
                        recipe.fromJson(result);
                        recipeList.add(recipe);
                        adapter.notifyItemInserted(recipeList.size() - 1);
                        Log.d("UserPageFragment", "Recipe name: " + recipe.getName());
                    }

                    @Override
                    public void onError(String error) {
                        Log.e("UserPageFragment", "Error fetching recipe: " + error);
                    }
                });
            }
        }

        if(tempUser.getUserID() != null){
            loadUserImage(tempUser.getUserID(), profileImage);
        }


        if(tempUser == App.getInstance().getCurrentUser() || App.getInstance().getCurrentUser().getAdmin() == true) {
            EditUser.setVisibility(VISIBLE);
            deleteUser.setVisibility(VISIBLE);
        } else {
            EditUser.setVisibility(INVISIBLE);
            deleteUser.setVisibility(INVISIBLE);
        }


        final User userFinal = tempUser;

        //make the edit button work
        EditUser.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("EDIT_USER_JSON", userFinal.toJson());

            Navigation.findNavController(v).navigate(R.id.nav_editUser, args);
        });


        //delete user button
        User finalTempUser = tempUser;
        deleteUser.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Account")
                    .setMessage("Are you sure you want to permanently delete your account?")
                    .setPositiveButton("Yes", (dialog, which) -> deleteUserAccount(v, finalTempUser))
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .show();
        });



        return root;
    }


    private void clearUserSession() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("USER_PREFS", requireContext().MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
    private void deleteUserAccount(View v, User user) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("USER_PREFS", requireContext().MODE_PRIVATE);

        if(user == null){
            return;
        }

        backendConnection backend = new backendConnection(requireContext());

        backend.deleteUser(user.getUserID(), new backendConnection.VolleyCallback() {
                    @Override
                    public void onSuccess(String result) {
                        Log.d("UserPageFragment", "User deleted successfully: " + result);
                        Toast.makeText(requireContext(), "Account deleted", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        Log.e("UserPageFragment", "Error deleting user: " + error.toString());
                        Toast.makeText(requireContext(), "Failed to delete account", Toast.LENGTH_SHORT).show();
                    }

        });

        if(Objects.equals(user.getUserID(), App.getInstance().getCurrentUser().getUserID()));{
            clearUserSession();
            Navigation.findNavController(v).navigate(R.id.nav_login);
        }

    }



    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onStop() {
        super.onStop();
        VolleySingleton.getInstance(requireContext()).getRequestQueue().cancelAll("UserPageFragment");
    }


    private void loadUserImage(long userId, ImageView imageView) {
        String url = "http://coms-3090-055.class.las.iastate.edu:8080/users/" + userId + "/profile";

        ImageRequest imageRequest = new ImageRequest(
                url,
                imageView::setImageBitmap,
                0,
                0,
                ImageView.ScaleType.CENTER_CROP,
                Bitmap.Config.RGB_565,
                error -> Log.e("UserPageFragment", "Error loading image: " + error.toString())
        );

        VolleySingleton.getInstance(requireContext()).addToRequestQueue(imageRequest);
    }


}