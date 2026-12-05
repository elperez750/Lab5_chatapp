package com.example.lab4signinsignout.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab4signinsignout.R;
import com.example.lab4signinsignout.adapters.UsersAdapter;
import com.example.lab4signinsignout.databinding.ActivityUserBinding;
import com.example.lab4signinsignout.listeners.UserListener;
import com.example.lab4signinsignout.models.User;
import com.example.lab4signinsignout.utilities.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/** Screen for selecting a user to chat with. */
public class UserActivity extends AppCompatActivity implements UserListener {
    private ActivityUserBinding binding;

    /**
     * Sets up the user list screen and loads the users.
     *
     * @param savedInstanceState previously saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setListeners();
        getUsers();
    }

    /**
     * Connects the back button to its action.
     */
    private void setListeners() {
        binding.imageBack.setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());
    }

    /** Loads every registered user except the one who is signed in. */
    private void getUsers() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }
        loading(true);
        FirebaseFirestore.getInstance().collection("Users").get()
                .addOnCompleteListener(this, task -> {
                    loading(false);
                    if (!task.isSuccessful() || task.getResult() == null) {
                        showErrorMessage(R.string.users_load_failed);
                        return;
                    }
                    List<User> users = new ArrayList<>();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        if (currentUser.getUid().equals(document.getId())) {
                            continue;
                        }
                        String firstName = document.getString("first_name");
                        String lastName = document.getString("last_name");
                        User user = new User();
                        user.name = ((firstName == null ? "" : firstName) + " "
                                + (lastName == null ? "" : lastName)).trim();
                        user.email = document.getString("email");
                        user.image = document.getString("image");
                        user.token = document.getString("fcm_token");
                        user.id = document.getId();
                        users.add(user);
                    }
                    if (users.isEmpty()) {
                        showErrorMessage(R.string.no_users_available);
                        return;
                    }
                    binding.usersRecyclerView.setAdapter(new UsersAdapter(users, this));
                    binding.usersRecyclerView.setVisibility(View.VISIBLE);
                });
    }

    /** Opens a chat with the tapped user. */
    @Override
    public void onUserClicked(User user) {
        Intent intent = new Intent(getApplicationContext(), ChatActivity.class);
        intent.putExtra(Constants.KEY_USER, user);
        startActivity(intent);
        finish();
    }

    /** Shows a message in place of the user list. */
    private void showErrorMessage(int messageId) {
        binding.textErrorMessage.setText(messageId);
        binding.textErrorMessage.setVisibility(View.VISIBLE);
    }

    /**
     * Shows a short message.
     *
     * @param message text to display
     */
    private void showToast(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Shows or hides the progress indicator.
     *
     * @param isLoading whether the user list is loading
     */
    private void loading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.INVISIBLE);
    }
}
