package com.example.giamsatbaitap.model;

public class Profiles {
    public String id;
    public String full_name;
    public String user_role;
    public Profiles(){};

    public Profiles(String id, String full_name, String user_role) {
        this.id = id;
        this.full_name = full_name;
        this.user_role = user_role;
    }
}
