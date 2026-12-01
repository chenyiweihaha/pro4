package app.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class User {
    private String username;
    private String password;
    private final Map<String, Pet> pets = new LinkedHashMap<>();
    private String activePetId;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public synchronized Pet getCurrentPet() {
        return pets.get(activePetId);
    }

    public synchronized void adoptPet(Pet pet) {
        activePetId = UUID.randomUUID().toString();
        pets.put(activePetId, pet);
    }

    public synchronized boolean activatePet(String id) {
        if (!pets.containsKey(id)) {
            return false;
        }
        activePetId = id;
        return true;
    }

    public synchronized Map<String, Object> getPetRoster() {
        Map<String, Object> roster = new LinkedHashMap<>();
        roster.put("pets", new LinkedHashMap<>(pets));
        roster.put("activePetId", activePetId);
        return roster;
    }
}
