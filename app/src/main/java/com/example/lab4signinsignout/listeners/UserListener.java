package com.example.lab4signinsignout.listeners;

import com.example.lab4signinsignout.models.User;

/** Lets a screen respond when a user row is tapped. */
public interface UserListener {
    void onUserClicked(User user);
}
