package petgame;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import petgame.model.BasicPet;
import petgame.model.Food;
import petgame.model.Item;
import petgame.model.Pet;
import petgame.model.User;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class WebMain {
    // 设为静态变量，以便在网页请求中保持同一个宠物状态
    private static User user;
    private static Pet myPet;

    public static void main(String[] args) throws IOException {
        // 1. 初始化用户和宠物
        user = new User("主人");
        myPet = new BasicPet("小白", "猫");
        user.adoptPet(myPet);

        // 2. 创建内置的 HTTP 服务器，监听 8080 端口
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // 3. 配置路由
        server.createContext("/", new HtmlHandler()); // 返回网页 HTML
        server.createContext("/api/status", new StatusHandler()); // 获取当前宠物状态
        server.createContext("/api/action", new ActionHandler()); // 处理用户操作

        server.setExecutor(null);
        server.start();
        System.out.println("网页版宠物系统已启动！请在浏览器中访问: http://localhost:8080");
    }

    // --- 路由处理器：返回网页前端 HTML ---
    static class HtmlHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String html = "<!DOCTYPE html>\n" +
                    "<html lang='zh-CN'>\n" +
                    "<head>\n" +
                    "    <meta charset='UTF-8'>\n" +
                    "    <title>宠物养成游戏</title>\n" +
                    "    <style>\n" +
                    "        body { font-family: 'Microsoft YaHei', sans-serif; text-align: center; background-color: #f0f8ff; margin-top: 50px; }\n" +
                    "        .card { background: white; border-radius: 10px; padding: 20px; width: 400px; margin: 0 auto; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }\n" +
                    "        .btn { background: #4CAF50; color: white; border: none; padding: 10px 20px; margin: 5px; border-radius: 5px; cursor: pointer; }\n" +
                    "        .btn:hover { background: #45a049; }\n" +
                    "        .log { margin-top: 20px; color: #666; font-size: 14px; text-align: left; background: #eee; padding: 10px; border-radius: 5px; height: 100px; overflow-y: auto; }\n" +
                    "        .stat { font-weight: bold; color: #ff5722; }\n" +
                    "    </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "    <div class='card'>\n" +
                    "        <h1>🐶 宠物养成中心 🐱</h1>\n" +
                    "        <h2 id='petName'>宠物名字 (类型)</h2>\n" +
                    "        <p>成长阶段: <span id='stage' class='stat'></span></p>\n" +
                    "        <p>心情: <span id='mood' class='stat'></span> / 体力: <span id='energy' class='stat'></span> / 清洁度: <span id='clean' class='stat'></span></p>\n" +
                    "        <hr>\n" +
                    "        <button class='btn' onclick=\"doAction('feed')\">🍖 喂食</button>\n" +
                    "        <button class='btn' onclick=\"doAction('interact')\">✋ 抚摸互动</button>\n" +
                    "        <button class='btn' onclick=\"doAction('gift')\">🎁 送玩具</button>\n" +
                    "        <button class='btn' onclick=\"doAction('clean')\">🧹 打扫房间</button>\n" +
                    "        <button class='btn' onclick=\"doAction('grow')\" style='background:#ff9800;'>⭐ 让它成长</button>\n" +
                    "        <div class='log' id='log'>欢迎来到宠物养成游戏！</div>\n" +
                    "    </div>\n" +
                    "    <script>\n" +
                    "        function updateStatus() {\n" +
                    "            fetch('/api/status').then(res => res.json()).then(data => {\n" +
                    "                document.getElementById('petName').innerText = data.name + ' (' + data.type + ')';\n" +
                    "                document.getElementById('stage').innerText = data.stage;\n" +
                    "                document.getElementById('mood').innerText = data.mood;\n" +
                    "                document.getElementById('energy').innerText = data.energy;\n" +
                    "                document.getElementById('clean').innerText = data.cleanliness;\n" +
                    "            });\n" +
                    "        }\n" +
                    "        function doAction(action) {\n" +
                    "            fetch('/api/action?type=' + action, { method: 'POST' }).then(res => res.text()).then(msg => {\n" +
                    "                let logDiv = document.getElementById('log');\n" +
                    "                logDiv.innerHTML = msg + '<br>' + logDiv.innerHTML;\n" +
                    "                updateStatus();\n" +
                    "            });\n" +
                    "        }\n" +
                    "        updateStatus();\n" +
                    "    </script>\n" +
                    "</body>\n" +
                    "</html>";
            sendResponse(exchange, html, "text/html; charset=UTF-8");
        }
    }

    // --- 路由处理器：返回宠物的 JSON 状态 ---
    static class StatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // 提供一些简单的属性读取方法，利用反射提取或者修改原始类以提供 getter，这里我们简单构建 JSON
            String json = String.format("{\"name\":\"%s\", \"type\":\"%s\", \"mood\":%d, \"energy\":%d, \"cleanliness\":%d, \"stage\":\"%s\"}",
                    getFieldValue(myPet, "name"), getFieldValue(myPet, "type"), 
                    getFieldValue(myPet, "mood"), getFieldValue(myPet, "energy"), 
                    getFieldValue(myPet, "cleanliness"), getStageDescription());
            
            sendResponse(exchange, json, "application/json; charset=UTF-8");
        }
    }

    // --- 路由处理器：执行操作 ---
    static class ActionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String msg = "操作未知";
            
            if (query != null && query.contains("type=feed")) {
                myPet.feed(new Food("高级鱼罐头", 20));
                msg = "你给小白喂了高级鱼罐头，体力增加了！";
            } else if (query != null && query.contains("type=interact")) {
                myPet.interact();
                msg = "你抚摸了小白，它的心情变好了！";
            } else if (query != null && query.contains("type=gift")) {
                myPet.receiveGift(new Item("毛线球", 15));
                msg = "你送了毛线球，小白非常开心！";
            } else if (query != null && query.contains("type=clean")) {
                myPet.clean();
                msg = "你打扫了房间，现在非常干净了！";
            } else if (query != null && query.contains("type=grow")) {
                if(myPet.canGrow()) {
                    myPet.grow();
                    msg = "🎉 恭喜！小白成长为【成体】啦！";
                } else {
                    msg = "小白的状态还不够成长哦 (心情、体力、清洁需>=80)。";
                }
            }
            sendResponse(exchange, msg, "text/plain; charset=UTF-8");
        }
    }

    private static void sendResponse(HttpExchange exchange, String response, String contentType) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    // 辅助方法：为了不修改你之前的 Pet 核心代码，利用反射获取属性值来生成 JSON
    private static Object getFieldValue(Object obj, String fieldName) {
        try {
            java.lang.reflect.Field field = Pet.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            return "";
        }
    }

    private static String getStageDescription() {
        try {
            java.lang.reflect.Field field = Pet.class.getDeclaredField("stage");
            field.setAccessible(true);
            Object stageObj = field.get(myPet);
            return (String) stageObj.getClass().getMethod("getDescription").invoke(stageObj);
        } catch (Exception e) {
            return "未知";
        }
    }
}
