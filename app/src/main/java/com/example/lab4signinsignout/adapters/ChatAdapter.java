package com.example.lab4signinsignout.adapters;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4signinsignout.databinding.ItemContainerReceivedMessageBinding;
import com.example.lab4signinsignout.databinding.ItemContainerSentMessageBinding;
import com.example.lab4signinsignout.models.ChatMessage;

import java.util.List;

/** Displays sent and received messages with different row layouts. */
public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;

    private final Bitmap receiverProfileImage;
    private final List<ChatMessage> chatMessages;
    private final String senderId;

    /**
     * Creates an adapter for the messages in one chat.
     *
     * @param receiverProfileImage the other user's photo, or null if they have none
     * @param chatMessages the messages to show, oldest first
     * @param senderId the ID of the signed-in user, used to tell sent from received
     */
    public ChatAdapter(Bitmap receiverProfileImage, List<ChatMessage> chatMessages,
                       String senderId) {
        this.receiverProfileImage = receiverProfileImage;
        this.chatMessages = chatMessages;
        this.senderId = senderId;
    }

    /**
     * Creates a sent or received message row.
     *
     * @param parent the list that will hold the row
     * @param viewType which kind of row to create
     * @return a holder for the new row
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_SENT) {
            return new SentMessageViewHolder(
                    ItemContainerSentMessageBinding.inflate(inflater, parent, false));
        } else {
            return new ReceiverMessageViewHolder(
                    ItemContainerReceivedMessageBinding.inflate(inflater, parent, false));
        }
    }

    /**
     * Fills a row with the message at the given position.
     *
     * @param holder the row to fill
     * @param position the message's position in the list
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == VIEW_TYPE_SENT) {
            ((SentMessageViewHolder) holder).setData(chatMessages.get(position));
        } else {
            ((ReceiverMessageViewHolder) holder)
                    .setData(chatMessages.get(position), receiverProfileImage);
        }
    }

    /**
     * Counts the messages in the chat.
     *
     * @return the number of messages
     */
    @Override
    public int getItemCount() {
        return chatMessages.size();
    }

    /** A message is "sent" if the signed-in user wrote it. */
    @Override
    public int getItemViewType(int position) {
        if (chatMessages.get(position).senderId.equals(senderId)) {
            return VIEW_TYPE_SENT;
        } else {
            return VIEW_TYPE_RECEIVED;
        }
    }

    /** Holds the views for a message you sent. */
    static class SentMessageViewHolder extends RecyclerView.ViewHolder {
        private final ItemContainerSentMessageBinding binding;

        /**
         * Creates a holder for a sent message row.
         *
         * @param itemBinding the views of the row
         */
        SentMessageViewHolder(ItemContainerSentMessageBinding itemBinding) {
            super(itemBinding.getRoot());
            binding = itemBinding;
        }

        /**
         * Shows a sent message and its time.
         *
         * @param chatMessage the message to show
         */
        void setData(ChatMessage chatMessage) {
            binding.textMessage.setText(chatMessage.message);
            binding.textDateTime.setText(chatMessage.dateTime);
        }
    }

    /** Holds the views for a message you received. */
    static class ReceiverMessageViewHolder extends RecyclerView.ViewHolder {
        private final ItemContainerReceivedMessageBinding binding;

        /**
         * Creates a holder for a received message row.
         *
         * @param itemBinding the views of the row
         */
        ReceiverMessageViewHolder(ItemContainerReceivedMessageBinding itemBinding) {
            super(itemBinding.getRoot());
            binding = itemBinding;
        }

        /**
         * Shows a received message, its time and the sender's photo.
         *
         * @param chatMessage the message to show
         * @param receiverProfileImage the sender's photo, or null if they have none
         */
        void setData(ChatMessage chatMessage, Bitmap receiverProfileImage) {
            binding.textMessage.setText(chatMessage.message);
            binding.textDateTime.setText(chatMessage.dateTime);
            // This is null if the other user has no photo.
            binding.imageProfile.setImageBitmap(receiverProfileImage);
        }
    }
}
