package com.example.lab4signinsignout.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab4signinsignout.R;
import com.example.lab4signinsignout.databinding.ActivityMainBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

/** Displays the signed-in user's profile and allows signing out. */
public class MainActivity extends AppCompatActivity {
    private static final String KEY_FCM_TOKEN = "fcm_token";

    private ActivityMainBinding binding;
    private DocumentReference userDocument;
    private boolean signingOut;

    /** Checks authentication before displaying the signed-in screen.
     * @param savedInstanceState previously saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            openSignIn();
            return;
        }
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        userDocument = FirebaseFirestore.getInstance()
                .collection("Users").document(user.getUid());
        loadUserDetails();
        getToken();
        setListeners();
    }

    /** Connects the sign-out icon and new chat button to their actions. */
    private void setListeners() {
        binding.imagesSignOut.setOnClickListener(v -> signOut());
        binding.fabNewChat.setOnClickListener(v ->
                startActivity(new Intent(this, UserActivity.class)));
    }

    /** Reads the user's profile from Firestore and displays it. */
    private void loadUserDetails() {
        userDocument.get()
                .addOnSuccessListener(this, this::showUserDetails)
                .addOnFailureListener(this, e ->
                        showToast(getString(R.string.profile_load_failed)));
    }

    /** Shows the name and profile image.
     * @param document the user's Firestore document
     */
    private void showUserDetails(DocumentSnapshot document) {
        if (!document.exists()) {
            showToast(getString(R.string.profile_load_failed));
            return;
        }
        String firstName = document.getString("first_name");
        String lastName = document.getString("last_name");
        String name = (firstName == null ? "" : firstName) + " "
                + (lastName == null ? "" : lastName);
        binding.textName.setText(name.trim());

        // The profile image is optional at sign-up.
        String encodedImage = document.getString("image");
        if (encodedImage != null) {
            byte[] bytes = Base64.decode(encodedImage, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            binding.imageProfile.setImageBitmap(bitmap);
        }
    }

    /** Shows a short message.
     * @param message text to display
     */
    private void showToast(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }

    /** Requests this device's Firebase Cloud Messaging token. */
    private void getToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(this, this::updateToken);
    }

    /** Saves the messaging token in the user's document.
     * @param token this device's messaging token
     */
    private void updateToken(String token) {
        // Don't save the token again if sign-out has already started.
        if (signingOut) return;
        userDocument.update(KEY_FCM_TOKEN, token)
                .addOnSuccessListener(unused ->
                        showToast(getString(R.string.token_updated)))
                .addOnFailureListener(e ->
                        showToast(getString(R.string.token_update_failed)));
    }

    /** Removes the saved token, then signs out. */
    private void signOut() {
        if (signingOut) return;
        signingOut = true;
        showToast(getString(R.string.signing_out));
        Map<String, Object> updates = new HashMap<>();
        updates.put(KEY_FCM_TOKEN, FieldValue.delete());
        userDocument.update(updates)
                .addOnSuccessListener(this, unused -> {
                    FirebaseAuth.getInstance().signOut();
                    openSignIn();
                })
                .addOnFailureListener(this, e -> {
                    signingOut = false;
                    showToast(getString(R.string.sign_out_failed));
                });
    }

    /** Clears authenticated screens from the back stack and returns to sign in. */
    private void openSignIn() {
        Intent intent = new Intent(this, SignInActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
