package com.example.a3090_project.ui.recipe;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.a3090_project.R;
import com.example.a3090_project.models.AllergenAdapter;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.Ingredient;
import com.example.a3090_project.models.IngredientsAdapter;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.VolleyMultipartRequest;
import com.example.a3090_project.models.VolleySingleton;
import com.example.a3090_project.models.backendConnection;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewRecipeFragment extends Fragment {

    private RecyclerView ingredientsRecyclerView;
    private Button addIngredientButton;

    private RecyclerView alergenRecylcerView;
    private Button addAlergenButton;

    private Switch vegetarianSwitch;
    private boolean isVegetarian;

    private Button sendRecipeButton;

    private Button addRecipeImage;
    private ImageView recipeImage;



    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_new_recipe, container, false);



        //hook up UI elements
        ingredientsRecyclerView = root.findViewById(R.id.ingredientsRecyclerView);
        addIngredientButton = root.findViewById(R.id.addIngredientButton);

        //set up RecyclerView
        IngredientsAdapter adapter = new IngredientsAdapter(new ArrayList<>(), ingredientsRecyclerView);
        ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ingredientsRecyclerView.setAdapter(adapter);

        //Add new ingredient when button is clicked
        addIngredientButton.setOnClickListener(v -> adapter.addIngredient());

        //division for allergen setting for
        alergenRecylcerView = root.findViewById(R.id.allergensRecyclerView);
        addAlergenButton = root.findViewById(R.id.addAllergensButton);

        AllergenAdapter allergenAdapter = new AllergenAdapter(new ArrayList<>(), alergenRecylcerView);
        alergenRecylcerView.setLayoutManager(new LinearLayoutManager(getContext()));
        alergenRecylcerView.setAdapter(allergenAdapter);

        addAlergenButton.setOnClickListener(v -> allergenAdapter.addIngredient());

        //define image items
        recipeImage = root.findViewById(R.id.newMealImage);
        addRecipeImage = root.findViewById(R.id.add_recipe_image_button);




        //setup for switch to set value of allergen

        vegetarianSwitch = root.findViewById(R.id.veg_switch);
        vegetarianSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isVegetarian = true;
        });

        //button for creating recipe into recipe object and sending recipe to server

        //variable definition for sending to server and sending the information
        backendConnection backend = new backendConnection(requireContext());
        Recipe sendRecipe = new Recipe();

        //set up image find declaration
//        ActivityResultLauncher imagePickerLauncher = registerForActivityResult(
//                new ActivityResultContracts.StartActivityForResult(),
//                result -> {
//                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
//                        Uri imageUri = result.getData().getData();
//                        recipeImage.setImageURI(imageUri);
//
//                        //uploadImage();
//
//                        try {
//                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(
//                                    requireActivity().getContentResolver(),
//                                    imageUri
//                            );
//
//                            // sets
//                            //sendRecipe.bitmapToByteArray(bitmap);
//
//
//                        } catch (IOException e) {
//                            e.printStackTrace();
//                        }
//                    }
//                }
//        );




        sendRecipeButton = root.findViewById(R.id.send_recipe_button);
        // set the button
        sendRecipeButton.setOnClickListener(v -> {

            //set the recipe object to hold the values of set Text
            EditText inputName = root.findViewById(R.id.recipe_name_box);
            sendRecipe.setName(inputName.getText().toString());

            EditText inputDesc = root.findViewById(R.id.recipe_description);
            sendRecipe.setDescription(inputDesc.getText().toString());

            List<Ingredient> ingredients = adapter.getIngredients();
            sendRecipe.setIngredients(ingredients);

            String[] allergens = allergenAdapter.getIngredients();
            sendRecipe.setAllergens(allergens);

            sendRecipe.setVegetarian(isVegetarian);

            sendRecipe.setRecipe_Score(0);
            sendRecipe.setCost_score(5.0);
            sendRecipe.setDifficulty_score(5.0);
            sendRecipe.setUser(App.getInstance().getCurrentUser());


            //ties the recipe to the user account
            //App.getInstance().getCurrentUser().addMeals(sendRecipe);
            //updates user account to have the new meal in the list
            User user = App.getInstance().getCurrentUser();
            //App.getInstance().getCurrentUser().addMeals(sendRecipe);
            backend.sendRecipe(sendRecipe.toJson(), user.getUserID(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d("NewRecipeFragment", "Recipe sent: " + result);
                }

                @Override
                public void onError(String error) {
                    Log.e("NewRecipeFragment", "Error sending recipe: " + error);
                }


            });


//            backend.addRecipeToUser(user.getUserID(), sendRecipe.toJson(), new backendConnection.VolleyCallback(){
//                @Override
//                public void onSuccess(String result) {
//                    Log.d("NewRecipeFragment", "User updated: " + user.toString());
//                }
//
//                @Override
//                public void onError(String error) {
//                    Log.e("NewRecipeFragment", "Error Editing user: " + error);
//                }
//            });




            Navigation.findNavController(v).navigate(R.id.nav_home);

        });

//        addRecipeImage.setOnClickListener(v -> {
//            Intent intent = new Intent(Intent.ACTION_PICK);
//            intent.setType("image/*");
//            imagePickerLauncher.launch(intent);
//        });


        return root;
    }


//    @Override
//    public void onStop() {
//        super.onStop();
//        VolleySingleton.getInstance(requireContext()).getRequestQueue().cancelAll(TAG);
//    }

    private void uploadImage(long mealId, Uri imageUri) {
        String uploadUrl = "http://coms-3090-055.class.las.iastate.edu:8080/meals/" + mealId + "/images/upload";
        RequestQueue queue = Volley.newRequestQueue(requireContext());

        Bitmap bitmap = null;
        try {
            bitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), imageUri);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
            byte[] imageData = baos.toByteArray();

            Map<String, VolleyMultipartRequest.DataPart> imagePart = new HashMap<>();
            imagePart.put("image", new VolleyMultipartRequest.DataPart("upload.jpg", imageData, "image/jpeg"));

            VolleyMultipartRequest request = new VolleyMultipartRequest(
                    Request.Method.POST,
                    uploadUrl,
                    new HashMap<>(),
                    imagePart,
                    response -> Log.d("UPLOAD", "Success: " + new String(response.data)),
                    error -> Log.e("UPLOAD", "Error: " + error.toString())
            );

            queue.add(request);
        } catch (IOException e) {
            Log.e("UPLOAD", "Failed to read image", e);
        } finally {

            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }
    }



}
