package com.design.structural.flyweight;

/**
 * ============================================================
 * 享元模式 (Flyweight Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   共享单车 —— 100个人不需要每人买一辆自行车，
 *   共享10辆就够了，谁用谁骑，用完放回去。
 *
 * 【生活场景】
 *   围棋 —— 棋盘上361个交叉点可以放棋子，
 *   但棋子只有黑白两种，不需要创建361个棋子对象，
 *   只需要2个棋子对象 + 各自的位置信息就行。
 *
 * 【核心思想】
 *   运用共享技术，复用已有对象，减少内存占用。
 *   把对象的状态分为：
 *   - 内部状态（可以共享的）：如棋子的颜色
 *   - 外部状态（不能共享的）：如棋子的位置
 *
 * 【适用场景】
 *   - String常量池
 *   - Integer缓存（-128~127）
 *   - 数据库连接池
 *   - 线程池
 *
 * 【优点】
 *   1. 大大减少内存使用量
 *
 * 【缺点】
 *   1. 增加了系统复杂度，需要区分内外部状态
 * ============================================================
 */

import java.util.HashMap;
import java.util.Map;

// ==================== 场景：围棋游戏 ====================

// 享元接口
interface ChessPiece {
    // 外部状态（位置）通过参数传入，不存储在对象中
    void place(int x, int y);
    String getColor();
}

// 具体享元（可共享的）
class ConcreteChessPiece implements ChessPiece {
    private String color; // 内部状态，可以共享

    public ConcreteChessPiece(String color) {
        this.color = color;
        System.out.println("  [创建] 创建了一个" + color + "棋子（只会创建一次）");
    }

    @Override
    public void place(int x, int y) {
        System.out.println("    " + color + "棋 落子在 (" + x + ", " + y + ")");
    }

    @Override
    public String getColor() {
        return color;
    }
}

// 享元工厂
class ChessPieceFactory {
    private static Map<String, ChessPiece> pool = new HashMap<>();

    public static ChessPiece getChessPiece(String color) {
        // 如果池子里有，就直接拿；没有才创建
        if (!pool.containsKey(color)) {
            pool.put(color, new ConcreteChessPiece(color));
        }
        return pool.get(color);
    }

    public static int getPoolSize() {
        return pool.size();
    }
}

// ==================== 测试 ====================
public class FlyweightDemo {

    public static void main(String[] args) {
        System.out.println("========== 享元模式演示 ==========\n");

        System.out.println("--- 模拟围棋对弈 ---\n");

        // 下了很多步棋，但棋子对象只有黑白两个
        System.out.println("第1手:");
        ChessPiece black1 = ChessPieceFactory.getChessPiece("黑");
        black1.place(3, 3);

        System.out.println("第2手:");
        ChessPiece white1 = ChessPieceFactory.getChessPiece("白");
        white1.place(15, 15);

        System.out.println("第3手:");
        ChessPiece black2 = ChessPieceFactory.getChessPiece("黑");
        black2.place(4, 4);

        System.out.println("第4手:");
        ChessPiece white2 = ChessPieceFactory.getChessPiece("白");
        white2.place(16, 16);

        System.out.println("第5手:");
        ChessPiece black3 = ChessPieceFactory.getChessPiece("黑");
        black3.place(5, 3);

        System.out.println("第6手:");
        ChessPiece white3 = ChessPieceFactory.getChessPiece("白");
        white3.place(14, 14);

        System.out.println();

        // 验证对象复用
        System.out.println("--- 验证对象复用 ---");
        System.out.println("  black1 == black2 == black3 ? " + (black1 == black2 && black2 == black3));
        System.out.println("  white1 == white2 == white3 ? " + (white1 == white2 && white2 == white3));
        System.out.println("  享元池中对象数量: " + ChessPieceFactory.getPoolSize());

        System.out.println();

        System.out.println("--- 类比Java内置享元 ---");
        // Integer 缓存也是享元模式
        Integer a = Integer.valueOf(100);
        Integer b = Integer.valueOf(100);
        Integer c = Integer.valueOf(200);
        Integer d = Integer.valueOf(200);
        System.out.println("  Integer(100) == Integer(100) ? " + (a == b) + "  // -128~127 有缓存");
        System.out.println("  Integer(200) == Integer(200) ? " + (c == d) + " // 超出缓存范围");

        // String 常量池也是享元模式
        String s1 = "hello";
        String s2 = "hello";
        System.out.println("  \"hello\" == \"hello\" ?       " + (s1 == s2) + "  // String常量池");

        System.out.println("\n【总结】");
        System.out.println("  下了6步棋，实际只创建了2个棋子对象（黑+白）；");
        System.out.println("  如果不用享元模式，需要创建6个对象，下100步就要100个；");
        System.out.println("  享元模式通过共享，大大节省了内存！");
    }
}
