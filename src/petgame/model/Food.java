package petgame.model;

public class Food {
    private String name;
    private int energyValue;

    public Food(String name, int energyValue) {
        this.name = name;
        this.energyValue = energyValue;
    }

    public String getName() { return name; }
    public int getEnergyValue() { return energyValue; }
}
