package com.example.a3090_project.ui.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.a3090_project.R;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.UserCheck;
import com.example.a3090_project.models.backendConnection;

public class LoginFragment extends Fragment {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button signupButton;
    public static final String TAG = "LoginFragmentTag";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate your fragment layout
        return inflater.inflate(R.layout.login_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        usernameEditText = view.findViewById(R.id.login_username_edt);
        passwordEditText = view.findViewById(R.id.login_password_edt);
        loginButton = view.findViewById(R.id.login_login_btn);
        signupButton = view.findViewById(R.id.login_signup_btn);

        UserCheck user1 = new UserCheck();
        backendConnection backend = new backendConnection(requireContext());


        loginButton.setOnClickListener(v -> {
            String username = safeText(usernameEditText);
            String password = safeText(passwordEditText);

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(requireContext(), "Please enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }
            user1.setPassword(password);
            user1.setUsername(username);

            backend.checkUser(TAG, user1.toJson(), new backendConnection.VolleyCallback(){


                @Override
                public void onSuccess(String result) {

                    App.getInstance().getCurrentUser().fromJson(result);
                    Log.d("LoginActivity", "UserCheck sent: " + result);
                    //.Log.d("LoginActivity", "Recieved Global user: " + App.getInstance().getCurrentUser().toString());
                    /*
                    result should equal boolean value if the sent user is a
                    current user or not

                    if not, it should give a popup to show that
                    "username/password is incorrect"
                    */
                    if(App.getInstance().getCurrentUserName().equals(username) && App.getInstance().getCurrentUser().getPassword().equals(password)){

                        // navigate using NavController instead of Intent
                        Bundle args = new Bundle();
                        args.putString("USERNAME", username);
                        Navigation.findNavController(v).navigate(R.id.nav_home, args);

                    } else {
                        //tells user that username and password wrong if db doesnt contain user
                        Toast.makeText(requireContext(), "Invalid username or password", Toast.LENGTH_SHORT).show();
                        Log.e("LoginConnection", "Error: Value returned false, UserName: " + username + ", Password: " + password + "Expected: " + result.toString() );
                    }
                }
                @Override
                public void onError(String error) {
                    Log.e("LoginActivity", "Error sending userCheck: " + error);
                }
            });



        });


        signupButton.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_singup)
        );
    }


//    public boolean equals(String username, String password, String result){
//        // break apart the result string for what I want
//
//
//
//        //boolean check
//        if(this.username.equals(username) && this.password.equals(password)){
//            return true;
//        }else {
//            return false;
//        }
//    }

    private String safeText(EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }


}
