package petgame.enums;

public enum GrowthStage {
    BABY("幼体", 100),
    ADULT("成体", 200);

    private String description;
    private int maxStatLimit; // 该阶段的状态值上限

    GrowthStage(String description, int maxStatLimit) {
        this.description = description;
        this.maxStatLimit = maxStatLimit;
    }

    public String getDescription() { return description; }
    public int getMaxStatLimit() { return maxStatLimit; }
}
