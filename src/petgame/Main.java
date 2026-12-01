package petgame;

import petgame.model.*;

// 测试入口
public class Main {
    public static void main(String[] args) {
        System.out.println("=== 欢迎来到数字宠物养成游戏 ===");
        
        // 1. 创建用户与宠物
        User user = new User("主人");
        Pet myPet = new BasicPet("小白", "猫"); // 2.2 宠物种类
        user.adoptPet(myPet);

        myPet.showStatus();

        // 2. 喂食与打扫
        System.out.println("\n--- 互动阶段 ---");
        Food fish = new Food("高级鱼罐头", 40);
        myPet.feed(fish);
        myPet.clean();
        
        // 3. 互动与送礼
        Item toy = new Item("逗猫棒", 35);
        myPet.receiveGift(toy);
        myPet.interact();
        
        myPet.showStatus();

        // 4. 成长测试
        System.out.println("\n--- 成长阶段 ---");
        // 是否满足成长条件：当前 心情、体力、清洁度都应该 >= 80了
        if (myPet.canGrow()) {
            System.out.println("系统提示：你的宠物可以成长了！(模拟用户选择同意)");
            myPet.grow(); // 3.6 成长功能
        }

        myPet.showStatus();
        
        System.out.println("\n--- 成体后互动测试 ---");
        myPet.interact(); // 测试成体解锁的新互动
    }
}
