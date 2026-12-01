package com.petgame.model;

public class Pet {
    private String name;
    private String type; 
    private int mood;
    private int energy;
    private int cleanliness;
    private GrowthStage stage;

    public Pet(String name, String type) {
        this.name = name;
        this.type = type;
        this.mood = 50;        
        this.energy = 50;      
        this.cleanliness = 50; 
        this.stage = GrowthStage.BABY;
    }

    public void feed(int energyValue) {
        this.energy = Math.min(this.energy + energyValue, stage.getMaxStatLimit());
    }

    public void interact() {
        this.mood = Math.min(this.mood + 10, stage.getMaxStatLimit());
        if (stage == GrowthStage.ADULT) {
            this.mood = Math.min(this.mood + 20, stage.getMaxStatLimit());
        }
    }

    public void receiveGift(int moodValue) {
        this.mood = Math.min(this.mood + moodValue, stage.getMaxStatLimit());
    }

    public void clean() {
        this.cleanliness = stage.getMaxStatLimit();
    }

    public boolean canGrow() {
        return this.stage == GrowthStage.BABY && this.mood >= 80 && this.energy >= 80 && this.cleanliness >= 80;
    }

    public void grow() {
        if (canGrow()) {
            this.stage = GrowthStage.ADULT;
        }
    }

    // Getters and Setters for JSON serialization
    public String getName() { return name; }
    public String getType() { return type; }
    public int getMood() { return mood; }
    public int getEnergy() { return energy; }
    public int getCleanliness() { return cleanliness; }
    public String getStage() { return stage.getDescription(); }
}
