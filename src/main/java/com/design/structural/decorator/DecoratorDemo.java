package com.design.structural.decorator;

/**
 * ============================================================
 * 装饰器模式 (Decorator Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   奶茶加料 —— 基础是一杯原味奶茶，
 *   加珍珠 +3元，加椰果 +2元，加奶盖 +5元，
 *   一层一层往上加，最后结账。
 *
 * 【生活场景】
 *   煎饼果子 —— 基础煎饼5元，加蛋+2元，加肠+3元，加生菜+1元，
 *   动态叠加，你想加几样加几样。
 *
 * 【核心思想】
 *   动态地给对象添加新功能，比用继承更灵活。
 *   装饰器和被装饰对象实现同一接口，可以无限套娃。
 *
 * 【适用场景】
 *   - Java IO流（BufferedInputStream 装饰 FileInputStream）
 *   - Spring AOP（给方法动态添加日志、事务、缓存）
 *   - Web中间件（给请求加认证、日志、限流）
 *
 * 【优点】
 *   1. 比继承灵活，可以动态添加功能
 *   2. 装饰器可以自由组合，排列组合很多种
 *
 * 【缺点】
 *   1. 套太多层debug的时候头疼
 * ============================================================
 */

// ==================== 场景：煎饼果子店 ====================

// 抽象组件：煎饼
interface Pancake {
    String getDescription();
    double getPrice();
}

// 基础煎饼
class BasicPancake implements Pancake {
    @Override
    public String getDescription() {
        return "基础煎饼";
    }

    @Override
    public double getPrice() {
        return 5.0;
    }
}

// 装饰器抽象类
abstract class PancakeDecorator implements Pancake {
    protected Pancake pancake; // 持有被装饰对象

    public PancakeDecorator(Pancake pancake) {
        this.pancake = pancake;
    }
}

// 加鸡蛋
class EggDecorator extends PancakeDecorator {
    public EggDecorator(Pancake pancake) {
        super(pancake);
    }

    @Override
    public String getDescription() {
        return pancake.getDescription() + " + 鸡蛋";
    }

    @Override
    public double getPrice() {
        return pancake.getPrice() + 2.0;
    }
}

// 加烤肠
class SausageDecorator extends PancakeDecorator {
    public SausageDecorator(Pancake pancake) {
        super(pancake);
    }

    @Override
    public String getDescription() {
        return pancake.getDescription() + " + 烤肠";
    }

    @Override
    public double getPrice() {
        return pancake.getPrice() + 3.0;
    }
}

// 加生菜
class LettuceDecorator extends PancakeDecorator {
    public LettuceDecorator(Pancake pancake) {
        super(pancake);
    }

    @Override
    public String getDescription() {
        return pancake.getDescription() + " + 生菜";
    }

    @Override
    public double getPrice() {
        return pancake.getPrice() + 1.0;
    }
}

// 加芝士
class CheeseDecorator extends PancakeDecorator {
    public CheeseDecorator(Pancake pancake) {
        super(pancake);
    }

    @Override
    public String getDescription() {
        return pancake.getDescription() + " + 芝士";
    }

    @Override
    public double getPrice() {
        return pancake.getPrice() + 4.0;
    }
}

// ==================== 测试 ====================
public class DecoratorDemo {

    static void printOrder(Pancake pancake) {
        System.out.println("  品名: " + pancake.getDescription());
        System.out.println("  价格: ¥" + pancake.getPrice());
    }

    public static void main(String[] args) {
        System.out.println("========== 装饰器模式演示 ==========\n");

        // 顾客1：只要基础煎饼
        System.out.println("--- 顾客1：朴素型 ---");
        Pancake p1 = new BasicPancake();
        printOrder(p1);

        System.out.println();

        // 顾客2：加个蛋
        System.out.println("--- 顾客2：加个蛋 ---");
        Pancake p2 = new EggDecorator(new BasicPancake());
        printOrder(p2);

        System.out.println();

        // 顾客3：加蛋加肠
        System.out.println("--- 顾客3：加蛋加肠 ---");
        Pancake p3 = new SausageDecorator(new EggDecorator(new BasicPancake()));
        printOrder(p3);

        System.out.println();

        // 顾客4：全家桶（一层一层装饰）
        System.out.println("--- 顾客4：全家桶（加蛋+加肠+加生菜+加芝士） ---");
        Pancake p4 = new BasicPancake();
        p4 = new EggDecorator(p4);       // 套上鸡蛋
        p4 = new SausageDecorator(p4);   // 再套上烤肠
        p4 = new LettuceDecorator(p4);   // 再套上生菜
        p4 = new CheeseDecorator(p4);    // 再套上芝士
        printOrder(p4);

        System.out.println();

        // 顾客5：双蛋双肠
        System.out.println("--- 顾客5：双蛋双肠（装饰器可以重复使用）---");
        Pancake p5 = new SausageDecorator(
                new SausageDecorator(
                        new EggDecorator(
                                new EggDecorator(
                                        new BasicPancake()))));
        printOrder(p5);

        System.out.println("\n【总结】");
        System.out.println("  装饰器像套娃一样，一层一层往上套；");
        System.out.println("  想加什么加什么，想加几个加几个，灵活！");
        System.out.println("  Java IO 的 new BufferedReader(new InputStreamReader(new FileInputStream(...)))");
        System.out.println("  就是典型的装饰器模式！");
    }
}
