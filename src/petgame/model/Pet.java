package petgame.model;

import petgame.enums.GrowthStage;

public abstract class Pet {
    protected String name;
    protected String type; // 猫、狗、鸟、迷你猪
    protected int mood;
    protected int energy;
    protected int cleanliness;
    protected GrowthStage stage;

    public Pet(String name, String type) {
        this.name = name;
        this.type = type;
        this.mood = 50;        // 初始心情
        this.energy = 50;      // 初始体力
        this.cleanliness = 50; // 初始清洁度
        this.stage = GrowthStage.BABY;
    }

    // 喂食功能 (3.2)
    public void feed(Food food) {
        System.out.println("喂食 " + food.getName() + "，体力增加 " + food.getEnergyValue());
        this.energy = Math.min(this.energy + food.getEnergyValue(), stage.getMaxStatLimit());
    }

    // 互动功能 (3.3)
    public void interact() {
        System.out.println("抚摸了 " + name + "，心情变好了！");
        this.mood = Math.min(this.mood + 10, stage.getMaxStatLimit());
        if (stage == GrowthStage.ADULT) {
            System.out.println("【解锁】成体互动：和 " + name + " 一起去散步了！");
            this.mood = Math.min(this.mood + 20, stage.getMaxStatLimit());
        }
    }

    // 赠送礼物功能 (3.4)
    public void receiveGift(Item item) {
        System.out.println("赠送了 " + item.getName() + "，心情增加 " + item.getMoodValue());
        this.mood = Math.min(this.mood + item.getMoodValue(), stage.getMaxStatLimit());
    }

    // 打扫功能 (3.5)
    public void clean() {
        System.out.println("打扫了培育房间，清洁度大幅提升！");
        this.cleanliness = stage.getMaxStatLimit();
    }

    // 检查是否可成长 (3.6)
    public boolean canGrow() {
        return this.stage == GrowthStage.BABY && this.mood >= 80 && this.energy >= 80 && this.cleanliness >= 80;
    }

    // 成长功能 (3.6)
    public void grow() {
        if (canGrow()) {
            this.stage = GrowthStage.ADULT;
            System.out.println("🎉 恭喜！" + name + " 成长为【成体】啦！外观发生了变化，状态上限提升到了 " + stage.getMaxStatLimit());
        } else {
            System.out.println(name + " 现在的状态还不足以成长哦。");
        }
    }

    public void showStatus() {
        System.out.println(String.format("[%s](%s) - 心情:%d, 体力:%d, 清洁度:%d, 阶段:%s", 
            name, type, mood, energy, cleanliness, stage.getDescription()));
    }
}
