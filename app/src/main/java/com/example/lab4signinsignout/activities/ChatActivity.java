package com.example.lab4signinsignout.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab4signinsignout.R;
import com.example.lab4signinsignout.adapters.ChatAdapter;
import com.example.lab4signinsignout.databinding.ActivityChatBinding;
import com.example.lab4signinsignout.models.ChatMessage;
import com.example.lab4signinsignout.models.User;
import com.example.lab4signinsignout.utilities.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/** Screen for a one-on-one chat. Sends messages to Firestore and shows them live. */
public class ChatActivity extends AppCompatActivity {
    private ActivityChatBinding binding;
    private User receiverUser;
    private String currentUserId;
    private List<ChatMessage> chatMessages;
    private ChatAdapter chatAdapter;
    private FirebaseFirestore database;
    private final List<ListenerRegistration> listeners = new ArrayList<>();

    /**
     * Sets up the chat screen, loads the receiver and starts listening for messages.
     *
     * @param savedInstanceState previously saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        loadReceiverDetails();
        if (receiverUser == null) {
            return;
        }
        setListeners();
        init();
        listenMessages();
    }

    /** Stops listening to Firestore when the screen is closed. */
    @Override
    protected void onDestroy() {
        for (ListenerRegistration listener : listeners) {
            listener.remove();
        }
        super.onDestroy();
    }

    /** Sets up the signed-in user, the message list and its adapter. */
    private void init() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }
        currentUserId = currentUser.getUid();
        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(
                getBitmapFromEncodedString(receiverUser.image),
                chatMessages,
                currentUserId);
        binding.chatRecyclerView.setAdapter(chatAdapter);
        database = FirebaseFirestore.getInstance();
    }

    /** Uploads the typed message to the chat collection. */
    private void sendMessages() {
        String text = binding.inputMessage.getText().toString().trim();
        if (text.isEmpty() || database == null) {
            return;
        }
        HashMap<String, Object> message = new HashMap<>();
        message.put(Constants.KEY_SENDER_ID, currentUserId);
        message.put(Constants.KEY_RECEIVER_ID, receiverUser.id);
        message.put(Constants.KEY_MESSAGE, text);
        message.put(Constants.KEY_TIMESTAMP, new Date());
        database.collection(Constants.KEY_COLLECTION_CHAT).add(message)
                .addOnFailureListener(e -> {
                    if (binding.inputMessage.getText().length() == 0) {
                        binding.inputMessage.setText(text);
                    }
                    showToast(getString(R.string.message_send_failed));
                });
        binding.inputMessage.setText(null);
    }

    /** Converts stored Base64 text into an image, or null if there is no photo. */
    private Bitmap getBitmapFromEncodedString(String encodedImage) {
        if (encodedImage == null) {
            return null;
        }
        byte[] bytes = Base64.decode(encodedImage, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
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

    /**
     * Connects the back and send buttons to their actions.
     */
    private void setListeners() {
        binding.imageBack.setOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());
        binding.layoutSend.setOnClickListener(v -> sendMessages());
    }

    /** Formats a date like "Dec 04, 2026 - 06:30 PM" in the phone's language. */
    private String getReadableDateTime(Date date) {
        return new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
                .format(date);
    }

    /** Listens to messages you sent and messages you received. */
    private void listenMessages() {
        if (currentUserId == null) {
            return;
        }
        listeners.add(database.collection(Constants.KEY_COLLECTION_CHAT)
                .whereEqualTo(Constants.KEY_SENDER_ID, currentUserId)
                .whereEqualTo(Constants.KEY_RECEIVER_ID, receiverUser.id)
                .addSnapshotListener(eventListener));
        listeners.add(database.collection(Constants.KEY_COLLECTION_CHAT)
                .whereEqualTo(Constants.KEY_SENDER_ID, receiverUser.id)
                .whereEqualTo(Constants.KEY_RECEIVER_ID, currentUserId)
                .addSnapshotListener(eventListener));
    }

    /** Adds new messages, sorts them by time and scrolls to the newest one. */
    private final EventListener<QuerySnapshot> eventListener = (value, error) -> {
        if (error != null) {
            binding.progressBar.setVisibility(View.GONE);
            showToast(getString(R.string.messages_load_failed));
            return;
        }
        if (value != null) {
            int count = chatMessages.size();
            for (DocumentChange documentChange : value.getDocumentChanges()) {
                if (documentChange.getType() == DocumentChange.Type.ADDED) {
                    Date date = documentChange.getDocument().getDate(Constants.KEY_TIMESTAMP);
                    if (date == null) {
                        continue;
                    }
                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.senderId = documentChange.getDocument()
                            .getString(Constants.KEY_SENDER_ID);
                    chatMessage.receiverId = documentChange.getDocument()
                            .getString(Constants.KEY_RECEIVER_ID);
                    chatMessage.message = documentChange.getDocument()
                            .getString(Constants.KEY_MESSAGE);
                    chatMessage.dateTime = getReadableDateTime(date);
                    chatMessage.dateObject = date;
                    chatMessages.add(chatMessage);
                }
            }
            Collections.sort(chatMessages,
                    (a, b) -> a.dateObject.compareTo(b.dateObject));
            chatAdapter.notifyDataSetChanged();
            if (count != 0 && !chatMessages.isEmpty()) {
                binding.chatRecyclerView.smoothScrollToPosition(chatMessages.size() - 1);
            }
            binding.chatRecyclerView.setVisibility(View.VISIBLE);
        }
        binding.progressBar.setVisibility(View.GONE);
    };

    /**
     * Shows a short message.
     *
     * @param message text to display
     */
    private void showToast(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
