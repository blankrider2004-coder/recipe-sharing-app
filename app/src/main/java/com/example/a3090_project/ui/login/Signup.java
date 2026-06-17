package com.example.a3090_project.ui.login;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.a3090_project.R;
import com.example.a3090_project.models.User;
import com.example.a3090_project.models.backendConnection;

public class Signup extends Fragment {

    private EditText usernameEdt, passwordEdt, confirmEdt;
    private Button toLoginBtn, doSignupBtn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.signup_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        usernameEdt = view.findViewById(R.id.signup_username_edt);
        passwordEdt = view.findViewById(R.id.signup_password_edt);
        confirmEdt  = view.findViewById(R.id.signup_confirm_edt);
        toLoginBtn  = view.findViewById(R.id.signup_login_btn);
        doSignupBtn = view.findViewById(R.id.signup_signup_btn);

        // Navigate back to Login
        toLoginBtn.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.nav_login)
        );

        doSignupBtn.setOnClickListener(v -> {
            String u = safeText(usernameEdt);
            String p = safeText(passwordEdt);
            String c = safeText(confirmEdt);

            if (TextUtils.isEmpty(u) || TextUtils.isEmpty(p) || TextUtils.isEmpty(c)) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!p.equals(c)) {
                Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save credentials
            requireActivity().getSharedPreferences("USER_PREFS", requireContext().MODE_PRIVATE)
                    .edit()
                    .putString("SAVED_USERNAME", u)
                    .putString("SAVED_PASSWORD", p)
                    .apply();

            //send user info to server
            backendConnection backend = new backendConnection(requireContext());
            User sendUser = new User();
            sendUser.setUsername(u);
            sendUser.setPassword(p);
            backend.sendUser(sendUser.toJson(), new backendConnection.VolleyCallback() {
                @Override
                public void onSuccess(String result) {
                    Log.d("SignupActivity", "User sent: " + result);
                }

                @Override
                public void onError(String error) {
                    Log.e("SignupActivity", "Error sending user: " + error);
                }
            });


            Toast.makeText(requireContext(), "Signup successful! Please log in.", Toast.LENGTH_SHORT).show();

            // Navigate back to Login
            Navigation.findNavController(v).navigate(R.id.nav_login);
        });
    }

    private String safeText(EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }
}