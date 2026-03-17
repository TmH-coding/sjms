package com.design.behavioral.memento;

/**
 * ============================================================
 * 备忘录模式 (Memento Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   游戏存档 —— 打Boss之前先存个档，打输了就读档重来。
 *
 * 【生活场景】
 *   Word的 Ctrl+Z —— 编辑文档的时候，系统帮你保存了每一步的状态，
 *   随时可以回退到之前的版本。
 *
 * 【核心思想】
 *   在不破坏封装性的前提下，捕获一个对象的内部状态，
 *   并在以后需要时恢复。
 *
 * 【适用场景】
 *   - 游戏存档/读档
 *   - 文本编辑器的撤销
 *   - 数据库事务回滚
 *   - 浏览器的后退按钮
 *
 * 【优点】
 *   1. 可以随时恢复到之前的状态
 *   2. 不暴露对象内部细节
 *
 * 【缺点】
 *   1. 频繁保存可能占用大量内存
 * ============================================================
 */

import java.util.ArrayList;
import java.util.List;

// ==================== 场景：RPG游戏存档系统 ====================

// 备忘录（存档）—— 存储角色状态的快照
class GameMemento {
    private String saveName;
    private int level;
    private int hp;
    private int mp;
    private int exp;
    private String location;
    private String timestamp;

    public GameMemento(String saveName, int level, int hp, int mp, int exp, String location) {
        this.saveName = saveName;
        this.level = level;
        this.hp = hp;
        this.mp = mp;
        this.exp = exp;
        this.location = location;
        this.timestamp = java.time.LocalDateTime.now().toString();
    }

    // 只提供 getter，外部不能修改
    public String getSaveName() { return saveName; }
    public int getLevel() { return level; }
    public int getHp() { return hp; }
    public int getMp() { return mp; }
    public int getExp() { return exp; }
    public String getLocation() { return location; }
    public String getTimestamp() { return timestamp; }
}

// 发起人（游戏角色）—— 需要保存和恢复状态的对象
class GameCharacter {
    private String name;
    private int level;
    private int hp;
    private int mp;
    private int exp;
    private String location;

    public GameCharacter(String name) {
        this.name = name;
        this.level = 1;
        this.hp = 100;
        this.mp = 50;
        this.exp = 0;
        this.location = "新手村";
    }

    // 存档
    public GameMemento save(String saveName) {
        System.out.println("  [存档] 保存存档: " + saveName);
        return new GameMemento(saveName, level, hp, mp, exp, location);
    }

    // 读档
    public void load(GameMemento memento) {
        this.level = memento.getLevel();
        this.hp = memento.getHp();
        this.mp = memento.getMp();
        this.exp = memento.getExp();
        this.location = memento.getLocation();
        System.out.println("  [读档] 加载存档: " + memento.getSaveName());
    }

    // 游戏操作
    public void levelUp() {
        level++;
        hp += 20;
        mp += 10;
        System.out.println("  [升级] " + name + " 升到了 Lv." + level + "！");
    }

    public void gainExp(int amount) {
        exp += amount;
        System.out.println("  [经验] 获得 " + amount + " 经验值");
    }

    public void moveTo(String newLocation) {
        location = newLocation;
        System.out.println("  [移动] " + name + " 来到了 " + location);
    }

    public void takeDamage(int damage) {
        hp -= damage;
        System.out.println("  [受伤] " + name + " 受到 " + damage + " 点伤害！");
        if (hp <= 0) {
            System.out.println("  [阵亡] " + name + " 倒下了...");
        }
    }

    public void showStatus() {
        System.out.println("  ┌─────── " + name + " 状态 ───────┐");
        System.out.println("  │ 等级: Lv." + level);
        System.out.println("  │ HP: " + hp + "  MP: " + mp);
        System.out.println("  │ 经验: " + exp);
        System.out.println("  │ 位置: " + location);
        System.out.println("  └──────────────────────────┘");
    }
}

// 管理者（存档管理器）—— 保存多个存档
class SaveManager {
    private List<GameMemento> saves = new ArrayList<>();

    public void addSave(GameMemento memento) {
        saves.add(memento);
    }

    public GameMemento getSave(int index) {
        return saves.get(index);
    }

    public void showAllSaves() {
        System.out.println("  ┌─────── 存档列表 ───────┐");
        for (int i = 0; i < saves.size(); i++) {
            GameMemento m = saves.get(i);
            System.out.println("  │ [" + i + "] " + m.getSaveName()
                    + " Lv." + m.getLevel()
                    + " HP:" + m.getHp()
                    + " " + m.getLocation());
        }
        System.out.println("  └────────────────────────┘");
    }
}

// ==================== 测试 ====================
public class MementoDemo {

    public static void main(String[] args) {
        System.out.println("========== 备忘录模式演示 ==========\n");

        GameCharacter hero = new GameCharacter("勇者");
        SaveManager saveManager = new SaveManager();

        // 冒险开始
        System.out.println("--- 冒险开始 ---");
        hero.showStatus();
        hero.gainExp(100);
        hero.levelUp();
        hero.moveTo("精灵森林");

        System.out.println();

        // 存档1
        System.out.println("--- 在精灵森林存个档 ---");
        saveManager.addSave(hero.save("精灵森林-存档"));
        hero.showStatus();

        System.out.println();

        // 继续冒险
        System.out.println("--- 继续冒险 ---");
        hero.gainExp(200);
        hero.levelUp();
        hero.moveTo("火山洞穴");

        // 存档2
        System.out.println("--- 在火山洞穴存个档 ---");
        saveManager.addSave(hero.save("火山洞穴-存档"));
        hero.showStatus();

        System.out.println();

        // 挑战Boss失败
        System.out.println("--- 挑战火龙Boss ---");
        hero.takeDamage(999);
        hero.showStatus();

        System.out.println();

        // 显示存档列表
        System.out.println("--- 选择存档 ---");
        saveManager.showAllSaves();

        System.out.println();

        // 读档！回到火山洞穴
        System.out.println("--- 读取存档1 ---");
        hero.load(saveManager.getSave(1));
        hero.showStatus();

        System.out.println("\n【总结】");
        System.out.println("  备忘录模式就是\"存档+读档\"！");
        System.out.println("  角色的状态可以随时保存和恢复，而不需要暴露内部细节。");
    }
}
