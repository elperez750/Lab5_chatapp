package com.example.lab4signinsignout.models;

import java.io.Serializable;

/** A user who can be shown in the chat list. */
public class User implements Serializable {
    public String name, image, email, token, id;
}
