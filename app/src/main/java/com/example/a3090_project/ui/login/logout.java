package com.example.a3090_project.ui.login;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.a3090_project.R;
import com.example.a3090_project.models.App;
import com.example.a3090_project.models.WebSocketService;
import com.example.a3090_project.models.backendConnection;

public class logout extends Fragment {

    private Button logoutButton;
    private Button deleteAccountButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_logout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        logoutButton = view.findViewById(R.id.btnLogout);
        deleteAccountButton = view.findViewById(R.id.btnDeleteAccount);

        // --- Logout ---
        logoutButton.setOnClickListener(v -> {
            clearUserSession();
            Intent wsIntent = new Intent(getContext(), WebSocketService.class);
            wsIntent.setAction("DISCONNECT");
            wsIntent.putExtra("key", "notifications");
            getContext().startService(wsIntent);

            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(v).navigate(R.id.nav_login);
        });

        // --- Delete Account ---
        deleteAccountButton.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Account")
                    .setMessage("Are you sure you want to permanently delete your account?")
                    .setPositiveButton("Yes", (dialog, which) -> deleteUserAccount(v))
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    private void clearUserSession() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("USER_PREFS", requireContext().MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    private void deleteUserAccount(View v) {
        backendConnection backend = new backendConnection(requireContext());

        Long userId = App.getInstance().getCurrentUser().getId();
        if (userId == null) {
            Toast.makeText(requireContext(), "Error: No user ID found", Toast.LENGTH_SHORT).show();
            return;
        }

        backend.deleteUser(userId, new backendConnection.VolleyCallback() {
            @Override
            public void onSuccess(String result) {
                Log.d("LogoutFragment", "User deleted successfully: " + result);
                clearUserSession();
                Toast.makeText(requireContext(), "Account deleted successfully", Toast.LENGTH_SHORT).show();

                // Navigate back to sign-up / login page
                NavController navController = Navigation.findNavController(v);
                navController.navigate(R.id.nav_login);
            }

            @Override
            public void onError(String error) {
                Log.e("LogoutFragment", "Error deleting user: " + error);
                Toast.makeText(requireContext(), "Failed to delete account", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
