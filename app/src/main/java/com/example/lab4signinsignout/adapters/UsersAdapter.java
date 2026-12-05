package com.example.lab4signinsignout.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4signinsignout.databinding.ItemContainerUserBinding;
import com.example.lab4signinsignout.listeners.UserListener;
import com.example.lab4signinsignout.models.User;

import java.util.List;

/** Displays one row for each user. */
public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder> {
    private final List<User> users;

    private final UserListener userListener;

    /**
     * Creates an adapter for the list of users.
     *
     * @param users the users to show
     * @param userListener told when a user row is tapped
     */
    public UsersAdapter(List<User> users, UserListener userListener) {
        this.users = users;
        this.userListener = userListener;
    }

    /**
     * Creates a user row.
     *
     * @param parent the list that will hold the row
     * @param viewType the kind of row (only one is used)
     * @return a holder for the new row
     */
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemContainerUserBinding binding = ItemContainerUserBinding
                .inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new UserViewHolder(binding);
    }

    /**
     * Fills a row with the user at the given position.
     *
     * @param holder the row to fill
     * @param position the user's position in the list
     */
    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.setUserData(users.get(position));
    }

    /**
     * Counts the users in the list.
     *
     * @return the number of users
     */
    @Override
    public int getItemCount() {
        return users.size();
    }

    /** Converts the stored Base64 text back into an image. */
    private Bitmap getUserImage(String encodedImage) {
        byte[] bytes = Base64.decode(encodedImage, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    /** Holds the views for one user row. */
    class UserViewHolder extends RecyclerView.ViewHolder {
        private final ItemContainerUserBinding binding;

        /**
         * Creates a holder for a user row.
         *
         * @param itemBinding the views of the row
         */
        UserViewHolder(ItemContainerUserBinding itemBinding) {
            super(itemBinding.getRoot());
            binding = itemBinding;
        }

        /**
         * Shows a user's name, email and photo, and opens their chat when tapped.
         *
         * @param user the user to show
         */
        void setUserData(User user) {
            binding.textName.setText(user.name);
            binding.textEmail.setText(user.email);
            // Rows are reused, so clear the old photo if this user has none.
            binding.imageProfile.setImageBitmap(
                    user.image == null ? null : getUserImage(user.image));
            binding.getRoot().setOnClickListener(v -> userListener.onUserClicked(user));
        }
    }
}
