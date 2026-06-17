package com.example.a3090_project.ui.reviews;

import  java.time.LocalDate;
import java.time.LocalTime;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.example.a3090_project.R;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.Message;
import com.example.a3090_project.models.Recipe;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.backendConnection;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReveiwDialogFragment  extends DialogFragment {

    //variable declaration
    private TextView recipeName;
    private EditText recipeReview;
    private RatingBar userRating;
    private Button sendReview;
    private Message message;
    private static final String TAG = "ReviewDialogFragment";

    //static method that helps build and add items to the review dialog and loads the meal for name
    public static ReveiwDialogFragment newInstance(Recipe recipe) {
        ReveiwDialogFragment fragment = new ReveiwDialogFragment();

        // Put recipe data into a Bundle (only serializable data)
        Bundle args = new Bundle();
        args.putString("REVIEWMEAL_JSON", recipe.toJson());
        // You can add more if you need it later
        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_review, container, false);

        //bind ui elements
        recipeName = root.findViewById(R.id.recipe_name);
        recipeReview = root.findViewById(R.id.meal_Review);
        userRating = root.findViewById(R.id.recipe_rating_bar);
        sendReview = root.findViewById(R.id.sendReview);

        //load the json for the meal
        Bundle args = getArguments();
        Recipe meal = new Recipe();
        meal.fromJson(args.getString("REVIEWMEAL_JSON"));


        message = new Message();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Log.d(TAG, "Code enters time/date if");
            message.setTime(LocalTime.now().toString());
            message.setDate(LocalDate.now().toString());
        }else {
            Log.d(TAG, "Code Does not enter time/date if");
        }
        message.setUser(App.getInstance().getCurrentUser());
        message.setMeal(meal);
        message.setUserID(message.getUser().getUserID());
        message.setMealID(meal.getId());
        //set ui elements to values
        recipeName.setText(meal.getName());


        //send button for the meal review item
        sendReview.setOnClickListener(v -> {
            message.setContent(recipeReview.getText().toString());
            message.setScore((long) userRating.getRating());

            backendConnection backend = new backendConnection(requireContext());
            Log.d(TAG, "String Sent: " + message.toJson());
            backend.sendMealReview(meal.getId(), message.toJson(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d(TAG, "Meal Score Updated: " + result);

                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Received Error: " + error);
                }
            });

            //shit attempt to edit the score of the meal, to improve call and find
            //all reviews, find the total of all reviews and do the math properly
            long newVal;
            if(meal.getRating() == (long) 0){
                newVal = (long) userRating.getRating();
            }else {
                newVal = ((long) userRating.getRating() + meal.getRating()) / 2;
            }

            meal.setRecipe_Score(newVal);

            //edit meal with new
            backend.editRecipe(meal.getId(), meal.toJson(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d(TAG, "Updated Meal With new rating: " + result);
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Error with sending Review: " + error);
                }
            });

            dismiss();
        });

        return root;
    }
}
