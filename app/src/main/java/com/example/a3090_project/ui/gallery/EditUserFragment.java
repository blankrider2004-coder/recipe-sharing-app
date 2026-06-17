package com.example.a3090_project.ui.gallery;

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
import android.text.TextUtils;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.a3090_project.R;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.VolleyMultipartRequest;
import com.example.a3090_project.models.VolleySingleton;
import com.example.a3090_project.models.backendConnection;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class EditUserFragment extends Fragment {

    private EditText usernameEdit;
    private EditText passwordEdit;
    private ImageView profileImage;
    private Button uploadImage;
    private Button confirm;
    private Uri test;

    private static final int PICK_IMAGE_REQUEST = 1;

    private static final String TAG = "EditUserFragment";



    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_user_edit, container, false);

        //set the edited user to the app instance

        if(getArguments() != null) {
            String recipeJson = getArguments().getString("EDIT_USER_JSON");
            User user = new User();
            user.fromJson(recipeJson);
            //User user = App.getInstance().getCurrentUser();

            // define the username and password buttons and on screen items
            usernameEdit = root.findViewById(R.id.usernameEditBox);
            passwordEdit = root.findViewById(R.id.editPassword);
            confirm = root.findViewById(R.id.confirmEditButton);
            profileImage = root.findViewById(R.id.userProfileImage);
            uploadImage = root.findViewById(R.id.getUserImageButton);

            usernameEdit.setHint(user.getUsername());
            passwordEdit.setHint(user.getPassword());




            //set up image find declaration
            ActivityResultLauncher imagePickerLauncher = registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            Uri imageUri = result.getData().getData();
                            test = imageUri;
                            profileImage.setImageURI(imageUri);


                        }
                    }
            );


            //define the on click listener for the sending of the user data
            confirm.setOnClickListener(v -> {

                //if statement to not have user box empty if not changed
                if (!TextUtils.isEmpty(usernameEdit.getText())) {
                    user.setPassword(passwordEdit.getText().toString());
                }

                if (!TextUtils.isEmpty(passwordEdit.getText())) {
                    user.setUsername(usernameEdit.getText().toString());
                }


                if(test != null){
                    uploadImageMethod(user.getUserID(), test);
                }

                backendConnection backend = new backendConnection(requireContext());
                backend.editUser(user.getUserID(), App.getInstance().getCurrentUser().toJson(), new backendConnection.VolleyCallback() {

                    @Override
                    public void onSuccess(String result) {
                        Log.d("EditUserFragment", "User updated: " + user.toString());
                        Bundle args = new Bundle();
                        args.putString("USER_JSON", user.toJson());

                        Navigation.findNavController(v).navigate(R.id.nav_gallery, args);
                    }

                    @Override
                    public void onError(String error) {
                        Log.e("EditUserFragment", "Error Editing user: " + error);
                        Toast.makeText(requireContext(), "Error Editing User", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(v).navigate(R.id.nav_home);
                    }
                });

            });

            uploadImage.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                imagePickerLauncher.launch(intent);
            });

        }
        return root;
    }



    // In EditUserFragment.java

    private void uploadImageMethod(long userId, Uri imageUri) {
        String uploadUrl = "http://coms-3090-055.class.las.iastate.edu:8080/users/" + userId + "/profile";
        Log.d("EditUserImage", "Using userId: " + userId);
        RequestQueue queue = Volley.newRequestQueue(requireContext());

        Bitmap bitmap = null;
        try {
            bitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), imageUri);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
            byte[] imageData = baos.toByteArray();

            Map<String, VolleyMultipartRequest.DataPart> imagePart = new HashMap<>();
            imagePart.put("image", new VolleyMultipartRequest.DataPart("profile_image.jpg", imageData, "image/jpeg")); // Changed filename to be descriptive

            Map<String, String> stringParams = new HashMap<>();

            VolleyMultipartRequest request = new VolleyMultipartRequest(
                    Request.Method.POST,
                    uploadUrl,
                    stringParams,
                    imagePart,
                    response -> Log.d("EditUserImage", "Success Sending User Image: " + new String(response.data) ),
                    error -> {
                        if (error.networkResponse != null) {
                            Log.e("EditUserImage", "Error Status Code: " + error.networkResponse.statusCode);
                            // Log the response body if available to see the server error message
                            if (error.networkResponse.data != null) {
                                Log.e("EditUserImage", "Error Response: " + new String(error.networkResponse.data));
                            }
                        }
                        Log.e("EditUserImage", "Error Sending User Image: " + error.toString());
                    }
            );

            request.setTag(TAG);

            queue.add(request);

        } catch (IOException e) {
            Log.e("UPLOAD", "Failed to read image", e);
        }
    }

}
