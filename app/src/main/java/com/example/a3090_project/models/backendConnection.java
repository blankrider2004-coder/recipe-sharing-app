package com.example.a3090_project.models;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.widget.ImageView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.a3090_project.models.VolleySingleton;
import com.example.a3090_project.ui.notification.Notification;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;


public class backendConnection {

    private static final String URL_REQUEST = "http://coms-3090-055.class.las.iastate.edu:8080";

    private Context context;

    public backendConnection(Context context) {
        this.context = context;
    }


    public void getRecipe(int recipeID, final VolleyCallback callback){
        //variable declaration
        String url = URL_REQUEST + "/meals/" + recipeID;

        //initialize connection
        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    Log.d("backendConnectionGetMeal", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("backendConnectionGetMeal", "Error: " + error.toString());
                    callback.onError(error.toString());
                }
        );

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public void sendRecipe(String jsonToSend,long userID, final VolleyCallback callback){
        //variable declaration
        String urlAppend = "/meals/" + userID;
        String url = URL_REQUEST+urlAppend;
        //initialize connection
        StringRequest stringRequest = new StringRequest(
            Request.Method.POST,
                url,
                response -> callback.onSuccess(response),
                error -> {
                    if (error.networkResponse != null) {
                        try {
                            // Get the status code
                            int statusCode = error.networkResponse.statusCode;

                            // Get the server's response body (the actual error message)
                            String responseBody = new String(error.networkResponse.data, "utf-8");

                            String detailedError = "Volley ServerError [" + statusCode + "]: " + responseBody;
                            Log.e("backendConnectionSendRecipe", detailedError);
                            callback.onError(detailedError);

                        } catch (Exception e) {
                            // Log if decoding failed, but still pass the basic error
                            Log.e("backendConnectionSendRecipe", "Error decoding server response: " + e.getMessage());
                            callback.onError(error.toString());
                        }
                    } else {
                        // This handles cases like NoConnectionError or TimeoutError
                        Log.e("backendConnectionSendRecipe", "Error: " + error.toString());
                        callback.onError(error.toString());
                    }
                }
        ) {
            @Override
            public byte[] getBody(){
                return jsonToSend.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }

        };
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public void getUser(long userID, final VolleyCallback callback){
        String url = URL_REQUEST + "/users/" + userID;

        //initialize connection
        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    Log.d("backendConnectionGetUser", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("backendConnectionGetUser", "Error: " + error.toString());
                    callback.onError(error.toString());
                }
        );

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public void sendUser(String jsonToSend, final VolleyCallback callback){
        //variable declaration
        String urlAppend = "/users";
        String url = URL_REQUEST+urlAppend;

        //initialize connection

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        ) {
            @Override
            public byte[] getBody(){
                return jsonToSend.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }

        };
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);

    }

    public void checkUser(String tag, String jsonToSend, final VolleyCallback callback){
        String urlAppend = "/users/login";
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        ) {
            @Override
            public byte[] getBody(){
                return jsonToSend.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }

        };
        stringRequest.setTag(tag);
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);

    }


    // method to request to delete user from database
    public void deleteUser(Long userID, final VolleyCallback callback){


        String urlAppend = "/users/" + userID;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        ){

        };
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    //returns all meals useful for searching and/or other stuff
    public void getAllRecipies(final VolleyCallback callback){
        String urlAppend = "/meals";
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response ->{
                    Log.d("backendConnectionGetAllMeals", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("backendConnectionGetAllMeals", "Error: " + error.toString());
                    callback.onError(error.toString());
                }
        );
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    //used to delete a recipe from the database
    public void deleteRecipe(Long mealID, final VolleyCallback callback){


        String urlAppend = "/meals/" + mealID;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        ) {
        };
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public void editUser(Long userID, String editedJson, final VolleyCallback callback){
        String urlAppend = "/users/" + userID;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.PATCH,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        ){
            @Override
            public byte[] getBody(){
                return editedJson.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }

        };;
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public void editRecipe(Long recipeID, String editedMeal, final VolleyCallback callback){
        String urlAppend = "/meals/" + recipeID;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.PATCH,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        ){
            @Override
            public byte[] getBody(){
                return editedMeal.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }

        };;
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public void addRecipeToUser(Long userID, String meal, final VolleyCallback callback){
        String urlAppend = "/users/" + userID + "/meals";
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.PATCH,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        ){
            @Override
            public byte[] getBody(){
                return meal.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public void searchRecipes(String mealName, final VolleyCallback callback){
        String urlAppend = "/meals/search?name=" + mealName;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response ->{
                    Log.d("BackendConnectionSearch", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("BackendConnectionSearch", "Error: " + error);
                    callback.onError(error.toString());
                });

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);

    }

    // Search recipes by ingredients (comma-separated)
    public void searchRecipesByIngredients(String ingredients, final VolleyCallback callback) {
        String urlAppend = "/meals/search/ingredients?names=" + ingredients;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    Log.d("BackendConnectionSearchIngredients", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("BackendConnectionSearchIngredients", "Error: " + error.toString());
                    callback.onError(error.toString());
                }
        );

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    // Search only vegetarian recipes
    public void searchVegetarianRecipes(final VolleyCallback callback) {
        String urlAppend = "/meals/vegetarian";
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    Log.d("BackendConnectionSearchVegetarian", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("BackendConnectionSearchVegetarian", "Error: " + error.toString());
                    callback.onError(error.toString());
                }
        );

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }



    public void searchUsers(String UserName, final VolleyCallback callback){
        String urlAppend = "/users/search?username=" + UserName ;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    Log.d("BackendConnectionUserSearch", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("BackendConnectionUserSearch", "Error: " + error.toString());
                    callback.onError(error.toString());
                }
        );

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public void sendMealReview(Long mealID, String messageJson, final VolleyCallback callback){
        String urlAppend = "/meals/" + mealID + "/messages";
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    Log.d("BackendConnectionSendMealReview", "Response: " + response);
                },
                error -> {
                    Log.e("BackendConnectionSendMealReview", "Error: " + error.toString());
                }
        ) {
            @Override
            public byte[] getBody() {
                return messageJson.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public void getReviews(long mealID, final VolleyCallback callback){
        String urlAppend = "/meals/" + mealID + "/messages";
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    Log.d("BackendConnectionGetReviews", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("BackendConnectionGetReviews", "Error: " + error.toString());
                    callback.onError(error.toString());
                }
        );


        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public void makeImageRequest(long mealId, final VolleyCallback callback) {
        // Create a new ImageRequest object to request the image from the URL
        String urlAppend = "/meals/" + mealId + "/image";
        String url = URL_REQUEST + urlAppend;

        ImageView imageView = null;

        ImageRequest imageRequest = new ImageRequest(
                url, // URL of the image to fetch
                new Response.Listener<Bitmap>() {
                    @Override
                    public void onResponse(Bitmap response) {
                        // Called when the image is successfully fetched
                        // Set the fetched image (Bitmap) to the ImageView
                        imageView.setImageBitmap(response);
                        // Log a success message
                        Log.d("Image Request", "Image loaded successfully.");
                    }
                },
                0, // Width of the image (0 to use the original width)
                0, // Height of the image (0 to use the original height)
                ImageView.ScaleType.FIT_XY, // Scale type for the image (adjust to fit)
                Bitmap.Config.RGB_565, // Bitmap configuration for better memory usage
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Log.e("Volley Error", error.toString());

                    }
                }
        );

        // Add the ImageRequest to the Volley request queue for processing
        VolleySingleton.getInstance(context).addToRequestQueue(imageRequest);
    }


    public void sendMealImage(long mealId, Bitmap image, final VolleyCallback callback){
        String urlAppend = "/meals/" + mealId + "/image";
        String url = URL_REQUEST + urlAppend;

        ImageRequest imageRequest = new ImageRequest(
                url,
                new Response.Listener<Bitmap>() {
                    @Override
                    public void onResponse(Bitmap response) {

                    }
                },
                0,
                0,
                ImageView.ScaleType.FIT_XY,
                Bitmap.Config.RGB_565,
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                    }
                }
        );
        VolleySingleton.getInstance(context).addToRequestQueue(imageRequest);
    }


    public void readNotif(long notifId, String notif , final VolleyCallback callback){
        String urlAppend = "/notifications/" + notifId + "/read";
        String url = URL_REQUEST + urlAppend;


        StringRequest stringRequest = new StringRequest(
                Request.Method.PATCH,
                url,
                response -> {

                    callback.onSuccess(response);
                },
                error -> {
                    callback.onError(error.toString());
                }

        ){
            @Override
            public byte[] getBody(){
                return notif.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public void getRooms(final VolleyCallback callback){
        String urlAppend = "/rooms";
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    Log.d("backendConnectionGetRooms", "Recieved Rooms: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("backendConnectionGetRooms", "Room error recieved: " + error.toString());
                    callback.onError(error.toString());
                }
        );
    VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public void makeRoom(String roomJson, final VolleyCallback callback){
        String url = URL_REQUEST + "/rooms";

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    Log.d("backendConnectionPostRoom", "Response: " + response);
                    callback.onSuccess(response);
                },
                error -> {
                    Log.e("backendConnectionPostRoom", "Error: " + error.toString());
                    callback.onError(error.toString());
                }
        ){
            @Override
            public byte[] getBody() {
                return roomJson.getBytes();
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }


    public void deleteReview(long id, final VolleyCallback callback){ //@DeleteMapping("/messages/{id}")
        String urlAppend = "/messages/" + id;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        );

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public void deleteChatMessage(long id, final VolleyCallback callback){ //chat/{chatId}
        String urlAppend = "/chat/" + id;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        );

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    public void deleteChatRoom(long id, final VolleyCallback callback) { ///rooms/{roomId}
        String urlAppend = "/rooms/" + id;
        String url = URL_REQUEST + urlAppend;

        StringRequest stringRequest = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> callback.onSuccess(response),
                error -> callback.onError(error.toString())
        );

        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);

    }





    public interface VolleyCallback {
        void onSuccess(String result);
        void onError(String error);
    }

}
