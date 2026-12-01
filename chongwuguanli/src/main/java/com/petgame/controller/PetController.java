package com.petgame.controller;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.petgame.model.Pet;
import com.petgame.model.User;
import com.petgame.service.UserService;

@RestController
@RequestMapping("/api/pet")
public class PetController {

    @Autowired
    private UserService userService;

    // 去掉硬编码的宠物，改用UserController里的模拟数据库
    @GetMapping("/status")
    public Pet getStatus(HttpSession session) {
        User user = getUser(session);
        return user != null ? user.getCurrentPet() : null;
    }

    @PostMapping("/select")
    public Map<String, Object> selectPet(@RequestParam String name, @RequestParam String type, HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        User user = getUser(session);
        if (user != null) {
            user.setCurrentPet(new Pet(name, type));
            res.put("success", true);
            res.put("message", "ペット選択成功！");
        } else {
            res.put("success", false);
            res.put("message", "未登録");
        }
        return res;
    }

    @PostMapping("/action")
    public Map<String, String> doAction(@RequestParam String type, HttpSession session) {
        Map<String, String> response = new HashMap<>();
        User user = getUser(session);
        if (user == null || user.getCurrentPet() == null) {
            response.put("message", "ペットやユーザが存在しない");
            return response;
        }

        Pet currentPet = user.getCurrentPet();
        String message = "";
        
        int maxEnergy = "成体".equals(currentPet.getStage()) ? 200 : 100;

        switch (type) {
            case "feed_banana":
                if (currentPet.getEnergy() >= maxEnergy) {
                    message = "ペットの体力值MAX，餌はいらないよ！";
                } else {
                    currentPet.feed(5);
                    message = "バナナをあげました，体力+5！";
                }
                break;
            case "feed_apple":
                if (currentPet.getEnergy() >= maxEnergy) {
                    message = "ペットの体力值MAX，餌はいらないよ！";
                } else {
                    currentPet.feed(7);
                    message = "リンゴをあげました，体力+7！";
                }
                break;
            case "feed_strawberry":
                if (currentPet.getEnergy() >= maxEnergy) {
                    message = "ペットの体力值MAX，餌はいらないよ！";
                } else {
                    currentPet.feed(10);
                    message = "いちごをあげました，体力+10！";
                }
                break;
            case "feed_petfood":
                if (currentPet.getEnergy() >= maxEnergy) {
                    message = "ペットの体力值MAX，餌はいらないよ！";
                } else {
                    currentPet.feed(20);
                    message = "ペットフードをあげました，体力+20！";
                }
                break;
            case "interact":
                if (currentPet.getMood() >= maxEnergy) { // Mood and Energy share max limits based on stage
                    message = "ペットの気分がいいので，休憩しよう！";
                } else {
                    currentPet.interact(); // +10 / +20 based on Pet class interact logic
                    message = "ペットを撫でました，気分UP！";
                }
                break;
            case "walk":
                if (!"成体".equals(currentPet.getStage())) {
                    message = "ペットはまだ小さいので，散歩できません！";
                } else if (currentPet.getMood() >= maxEnergy) {
                    message = "ペットの気分がいいので，休憩しよう！";
                } else {
                    currentPet.interact(); // 可以复用interact加心情的逻辑
                    message = "散歩に行きました，気分大上昇！";
                }
                break;
            case "toy":
                if (!"成体".equals(currentPet.getStage())) {
                    message = "ペットまだ小さいので、おもちゃと遊べない";
                } else if (currentPet.getMood() >= maxEnergy) {
                    message = "ペットの気分がいいので，休憩しよう！！";
                } else {
                    currentPet.interact();
                    message = "おもちゃで遊んだ、ペットは楽しんでる";
                }
                break;
            case "gift":
                currentPet.receiveGift(15);
                message = "ペットにおもちゃあげた、気分大上昇";
                break;
            case "gift_toy":
                if (currentPet.getMood() >= maxEnergy) {
                    message = "気分MAX、おもちゃもういらないよ";
                } else {
                    currentPet.receiveGift(15);
                    message = "ペットにおもちゃあげた、気分大上昇";
                }
                break;
            case "gift_clothes":
                if (currentPet.getMood() >= maxEnergy) {
                    message = "気分MAX、服はいらないよ！";
                } else {
                    currentPet.receiveGift(25);
                    message = "かわいい洋服をあげた、ペットは嬉しい";
                }
                break;
            case "clean":
                currentPet.clean();
                message = "部屋掃除済み、もう掃除する必要はないよ";
                break;
            case "grow":
                if ("成体".equals(currentPet.getStage())) {
                    message = "ペットは成長済み、もう大きくなれない！";
                } else if (currentPet.canGrow()) {
                    currentPet.grow();
                    message = "🎉 おめでとう！ペットは【成体】に進化した！状態上限は200になった！";
                } else {
                    message = "まだ成長できません (気分、体力、清潔度>=80)。";
                }
                break;
            default:
                message = "未知操作";
        }

        response.put("message", message);
        return response;
    }

    private User getUser(HttpSession session) {
        String username = (String) session.getAttribute("currentUser");
        if (username == null) return null;
        return userService.getUserByUsername(username);
    }
}
