package petgame.model;

public class Item {
    private String name;
    private int moodValue;

    public Item(String name, int moodValue) {
        this.name = name;
        this.moodValue = moodValue;
    }

    public String getName() { return name; }
    public int getMoodValue() { return moodValue; }
}
