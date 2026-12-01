package app.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.model.Pet;
import app.model.User;
import app.service.UserService;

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

    @GetMapping("/roster")
    public Map<String, Object> getRoster(HttpSession session) {
        User user = getUser(session);
        return user == null ? Collections.emptyMap() : user.getPetRoster();
    }

    @PostMapping("/activate")
    public Map<String, Boolean> activatePet(@RequestParam String id, HttpSession session) {
        User user = getUser(session);
        return Collections.singletonMap("success", user != null && user.activatePet(id));
    }

    @PostMapping("/select")
    public Map<String, Object> selectPet(@RequestParam String name, @RequestParam String type, HttpSession session) {
        Map<String, Object> res = new HashMap<>();
        User user = getUser(session);
        if (user != null) {
            user.adoptPet(new Pet(name, type));
            res.put("success", true);
            res.put("message", "ペットをお迎えしました！");
        } else {
            res.put("success", false);
            res.put("message", "先にログインしてください。");
        }
        return res;
    }

    @PostMapping("/action")
    public Map<String, String> doAction(@RequestParam String type, HttpSession session) {
        Map<String, String> response = new HashMap<>();
        User user = getUser(session);
        Pet currentPet = user == null ? null : user.getCurrentPet();
        if (currentPet == null) {
            response.put("message", "ログインして、お世話するペットを選んでください。");
            return response;
        }

        String message = "";
        
        int maxEnergy = "成体".equals(currentPet.getStage()) ? 200 : 100;

        switch (type) {
            case "feed_banana":
                if (currentPet.getEnergy() >= maxEnergy) {
                    message = "体力は満タンです。今はごはんをあげる必要はありません。";
                } else {
                    currentPet.feed(5);
                    message = "バナナをあげました。体力+5！";
                }
                break;
            case "feed_apple":
                if (currentPet.getEnergy() >= maxEnergy) {
                    message = "体力は満タンです。今はごはんをあげる必要はありません。";
                } else {
                    currentPet.feed(7);
                    message = "リンゴをあげました。体力+7！";
                }
                break;
            case "feed_strawberry":
                if (currentPet.getEnergy() >= maxEnergy) {
                    message = "体力は満タンです。今はごはんをあげる必要はありません。";
                } else {
                    currentPet.feed(10);
                    message = "いちごをあげました。体力+10！";
                }
                break;
            case "feed_petfood":
                if (currentPet.getEnergy() >= maxEnergy) {
                    message = "体力は満タンです。今はごはんをあげる必要はありません。";
                } else {
                    currentPet.feed(20);
                    message = "ペットフードをあげました。体力+20！";
                }
                break;
            case "interact":
                if (currentPet.getMood() >= maxEnergy) { // Mood and Energy share max limits based on stage
                    message = "ペットはごきげんです。少し休ませてあげましょう。";
                } else {
                    currentPet.interact(); // +10 / +20 based on Pet class interact logic
                    message = "ペットをなでました。気分が上がりました！";
                }
                break;
            case "walk":
                if (!"成体".equals(currentPet.getStage())) {
                    message = "ペットが成体になると散歩に行けます。";
                } else if (currentPet.getMood() >= maxEnergy) {
                    message = "ペットはごきげんです。少し休ませてあげましょう。";
                } else {
                    currentPet.interact(); // 可以复用interact加心情的逻辑
                    message = "散歩に行きました。気分が大きく上がりました！";
                }
                break;
            case "toy":
                if (!"成体".equals(currentPet.getStage())) {
                    message = "ペットが成体になるとおもちゃで遊べます。";
                } else if (currentPet.getMood() >= maxEnergy) {
                    message = "ペットはごきげんです。少し休ませてあげましょう。";
                } else {
                    currentPet.interact();
                    message = "おもちゃで遊びました。ペットは楽しそうです！";
                }
                break;
            case "gift":
                currentPet.receiveGift(15);
                message = "おもちゃをプレゼントしました。気分が大きく上がりました！";
                break;
            case "gift_toy":
                if (currentPet.getMood() >= maxEnergy) {
                    message = "気分は満タンです。今はおもちゃをあげる必要はありません。";
                } else {
                    currentPet.receiveGift(15);
                    message = "おもちゃをプレゼントしました。気分が大きく上がりました！";
                }
                break;
            case "gift_clothes":
                if (currentPet.getMood() >= maxEnergy) {
                    message = "気分は満タンです。今は洋服をあげる必要はありません。";
                } else {
                    currentPet.receiveGift(25);
                    message = "かわいい洋服をプレゼントしました。ペットはうれしそうです！";
                }
                break;
            case "clean":
                currentPet.clean();
                message = "部屋を掃除しました！";
                break;
            case "grow":
                if ("成体".equals(currentPet.getStage())) {
                    message = "ペットはすでに成体です。";
                } else if (currentPet.canGrow()) {
                    currentPet.grow();
                    message = "🎉 おめでとう！ ペットが成体になりました。各ステータスの上限が200になりました！";
                } else {
                    message = "成長には、気分・体力・清潔度がそれぞれ80以上必要です。";
                }
                break;
            default:
                message = "この操作には対応していません。";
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
