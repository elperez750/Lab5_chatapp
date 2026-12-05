package com.example.lab4signinsignout.listeners;

import com.example.lab4signinsignout.models.User;

/** Lets a screen respond when a user row is tapped. */
public interface UserListener {
    /**
     * Called when a user row is tapped.
     *
     * @param user the user that was tapped
     */
    void onUserClicked(User user);
}
