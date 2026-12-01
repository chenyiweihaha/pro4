package com.petgame.model;

public class User {
    private String username;
    private String password;
    private Pet currentPet;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Pet getCurrentPet() { return currentPet; }
    public void setCurrentPet(Pet currentPet) { this.currentPet = currentPet; }
}
