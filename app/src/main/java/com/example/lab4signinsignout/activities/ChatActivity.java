package com.example.lab4signinsignout.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab4signinsignout.databinding.ActivityChatBinding;
import com.example.lab4signinsignout.models.User;
import com.example.lab4signinsignout.utilities.Constants;

/** Screen for a one-on-one chat. Sending messages is not added yet. */
public class ChatActivity extends AppCompatActivity {
    private ActivityChatBinding binding;
    private User receiverUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        loadReceiverDetails();
        setListeners();
    }

    /** Shows the name of the person you are chatting with. */
    private void loadReceiverDetails() {
        receiverUser = (User) getIntent().getSerializableExtra(Constants.KEY_USER);
        if (receiverUser == null) {
            finish();
            return;
        }
        binding.textName.setText(receiverUser.name);
    }

    private void setListeners() {
        binding.imageBack.setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());
    }
}
