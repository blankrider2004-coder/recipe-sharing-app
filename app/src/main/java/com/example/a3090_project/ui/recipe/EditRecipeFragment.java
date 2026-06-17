package com.example.a3090_project.ui.recipe;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.a3090_project.R;
import com.example.a3090_project.models.AllergenAdapter;
import com.example.a3090_project.models.FileUtils;
import com.example.a3090_project.models.IngredientsAdapter;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.VolleyMultipartRequest;
import com.example.a3090_project.models.VolleySingleton;
import com.example.a3090_project.models.backendConnection;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class EditRecipeFragment extends Fragment {

    private RecyclerView ingredientsRecyclerView;
    private Button addIngredientButton;

    private RecyclerView alergenRecylcerView;
    private Button addAlergenButton;

    private Switch vegetarianSwitch;
    private boolean isVegetarian;

    private Button sendRecipeButton;

    private Button addRecipeImage;
    private ImageView recipeImage;
    private EditText inputName;
    private EditText inputDesc;
    private Uri test;

    public static final String TAG = "EditRecipeFragmentTag";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_edit_recipe, container, false);

        if(getArguments() != null){
            String mealJson = getArguments().getString("EDIT_MEAL_JSON");
            Recipe meal = new Recipe();
            meal.fromJson(mealJson);


            //hook up UI elements
            ingredientsRecyclerView = root.findViewById(R.id.ingredientsRecyclerView);
            addIngredientButton = root.findViewById(R.id.addIngredientButton);
            alergenRecylcerView = root.findViewById(R.id.allergensRecyclerView);
            addAlergenButton = root.findViewById(R.id.addAllergensButton);
            recipeImage = root.findViewById(R.id.newMealImage);
            addRecipeImage = root.findViewById(R.id.add_recipe_image_button);
            vegetarianSwitch = root.findViewById(R.id.veg_switch);
            sendRecipeButton = root.findViewById(R.id.send_recipe_button);
            inputName = root.findViewById(R.id.recipe_name_box);
            inputDesc = root.findViewById(R.id.recipe_description);

            //setup ingredient recycler
            IngredientsAdapter adapter = new IngredientsAdapter(meal.getIngredients(), ingredientsRecyclerView);
            ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            ingredientsRecyclerView.setAdapter(adapter);

            //Add new ingredient when button is clicked
            addIngredientButton.setOnClickListener(v -> adapter.addIngredient());



            //set up visual in the recipe page
            inputName.setHint(meal.getName());
            inputDesc.setHint(meal.getDescription());
            //recipeImage.setImageBitmap(meal.getImage());


            //setup allergen recycler
            AllergenAdapter allergenAdapter = new AllergenAdapter(new ArrayList<>(), alergenRecylcerView);
            alergenRecylcerView.setLayoutManager(new LinearLayoutManager(getContext()));
            alergenRecylcerView.setAdapter(allergenAdapter);

            addAlergenButton.setOnClickListener(v -> allergenAdapter.addIngredient());



            if(meal.getIsVegetarian() == View.VISIBLE) {
                isVegetarian = true;
            }
            vegetarianSwitch.setChecked(isVegetarian);
            vegetarianSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                isVegetarian = isChecked;
            });


            //set up image find declaration
            ActivityResultLauncher imagePickerLauncher = registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            Uri imageUri = result.getData().getData();
                            test = imageUri;
                            recipeImage.setImageURI(imageUri);


                        }
                    }
            );


            backendConnection backend = new backendConnection(requireContext());

            sendRecipeButton.setOnClickListener(v -> {

                String newName = inputName.getText().toString().trim();
                if (!newName.isEmpty()) {
                    meal.setName(newName);
                }

                String newDesc = inputDesc.getText().toString().trim();
                if (!newDesc.isEmpty()) {
                    meal.setDescription(newDesc);
                }


                meal.setIngredients(adapter.getIngredients());
                meal.setAllergens(allergenAdapter.getIngredients());

                // Java
                boolean switchState = vegetarianSwitch.isChecked();
                if (switchState) {
                    meal.setVegetarian(true);
                    Log.d("EditRecipeFragment", "set true");
                } else {
                    meal.setVegetarian(false);
                    Log.d("EditRecipeFragment", "set false");
                }
                Log.d("EditRecipeFragment", "Vegetarian state: " + isVegetarian );

                if (test != null) {
                    uploadImage(meal.getId(), test);
                }


                Log.d("EditRecipeFragment", "Recipe Being Sent: " + meal.toString());
                backend.editRecipe(meal.getId(), meal.toJson(), new backendConnection.VolleyCallback(){


                    @Override
                    public void onSuccess(String result) {
                        Log.d("EditRecipeFragment","Recipe sucessfully edited: " + result);
                    }

                    @Override
                    public void onError(String error) {
                        Log.e("EditRecipeFragment", "Error editing recipe: "+ error);
                    }
                });

                Navigation.findNavController(v).navigate(R.id.nav_home);

            });

            addRecipeImage.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                imagePickerLauncher.launch(intent);
            });

        }

        return root;
    }

    @Override
    public void onStop() {
        super.onStop();
        VolleySingleton.getInstance(requireContext()).getRequestQueue().cancelAll(TAG);
    }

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

            request.setTag(TAG);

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