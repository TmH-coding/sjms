package com.design.behavioral.strategy;

/**
 * ============================================================
 * 策略模式 (Strategy Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   导航选路线 —— 同样从A到B，你可以选"最短路线"、"不走高速"、"避开拥堵"。
 *   目的地一样，策略不同，走法不同。
 *
 * 【生活场景】
 *   电商促销 —— 同一件商品，满减、打折、直减、会员价……
 *   不同活动用不同的价格计算策略。
 *
 * 【核心思想】
 *   定义一系列算法，把它们一个个封装起来，并且使它们可以互相替换。
 *   让算法的变化独立于使用算法的客户。
 *
 * 【适用场景】
 *   - 多种排序算法切换
 *   - 支付方式选择
 *   - 优惠计算
 *   - Spring中的Resource接口
 *
 * 【优点】
 *   1. 消除if-else
 *   2. 算法可以自由切换
 *   3. 易于扩展新算法
 *
 * 【缺点】
 *   1. 客户端必须知道所有策略类（可以配合工厂模式解决）
 * ============================================================
 */

// ==================== 场景：电商促销价格计算 ====================

// 策略接口
interface PromotionStrategy {
    double calculatePrice(double originalPrice);
    String getDescription();
}

// 原价（无优惠）
class NoPromotionStrategy implements PromotionStrategy {
    @Override
    public double calculatePrice(double originalPrice) {
        return originalPrice;
    }

    @Override
    public String getDescription() { return "原价（无优惠）"; }
}

// 打折
class DiscountStrategy implements PromotionStrategy {
    private double discount; // 如 0.8 表示八折

    public DiscountStrategy(double discount) {
        this.discount = discount;
    }

    @Override
    public double calculatePrice(double originalPrice) {
        return originalPrice * discount;
    }

    @Override
    public String getDescription() {
        return (int)(discount * 10) + "折优惠";
    }
}

// 满减
class FullReductionStrategy implements PromotionStrategy {
    private double threshold; // 满多少
    private double reduction; // 减多少

    public FullReductionStrategy(double threshold, double reduction) {
        this.threshold = threshold;
        this.reduction = reduction;
    }

    @Override
    public double calculatePrice(double originalPrice) {
        if (originalPrice >= threshold) {
            return originalPrice - reduction;
        }
        return originalPrice;
    }

    @Override
    public String getDescription() {
        return "满" + (int)threshold + "减" + (int)reduction;
    }
}

// 直减
class DirectReductionStrategy implements PromotionStrategy {
    private double reduction;

    public DirectReductionStrategy(double reduction) {
        this.reduction = reduction;
    }

    @Override
    public double calculatePrice(double originalPrice) {
        return Math.max(0, originalPrice - reduction);
    }

    @Override
    public String getDescription() {
        return "直减" + (int)reduction + "元";
    }
}

// 会员价（不同等级不同折扣）
class VipStrategy implements PromotionStrategy {
    private int vipLevel;

    public VipStrategy(int vipLevel) {
        this.vipLevel = vipLevel;
    }

    @Override
    public double calculatePrice(double originalPrice) {
        double discount;
        switch (vipLevel) {
            case 1: discount = 0.95; break;
            case 2: discount = 0.90; break;
            case 3: discount = 0.85; break;
            default: discount = 1.0;
        }
        return originalPrice * discount;
    }

    @Override
    public String getDescription() {
        return "VIP" + vipLevel + "会员价";
    }
}

// 上下文：购物车
class ShoppingCart {
    private PromotionStrategy strategy;

    public ShoppingCart(PromotionStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PromotionStrategy strategy) {
        this.strategy = strategy;
    }

    public void checkout(String itemName, double originalPrice) {
        double finalPrice = strategy.calculatePrice(originalPrice);
        System.out.println("  商品: " + itemName);
        System.out.println("  原价: ¥" + originalPrice);
        System.out.println("  活动: " + strategy.getDescription());
        System.out.println("  实付: ¥" + String.format("%.2f", finalPrice));
        System.out.println("  省了: ¥" + String.format("%.2f", originalPrice - finalPrice));
    }
}

// ==================== 测试 ====================
public class StrategyDemo {

    public static void main(String[] args) {
        System.out.println("========== 策略模式演示 ==========\n");

        ShoppingCart cart = new ShoppingCart(new NoPromotionStrategy());

        // 场景1：原价
        System.out.println("--- 场景1：普通购买 ---");
        cart.setStrategy(new NoPromotionStrategy());
        cart.checkout("机械键盘", 399);

        System.out.println();

        // 场景2：双11打折
        System.out.println("--- 场景2：双11 八折 ---");
        cart.setStrategy(new DiscountStrategy(0.8));
        cart.checkout("机械键盘", 399);

        System.out.println();

        // 场景3：满减
        System.out.println("--- 场景3：满300减50 ---");
        cart.setStrategy(new FullReductionStrategy(300, 50));
        cart.checkout("机械键盘", 399);

        System.out.println();

        // 场景4：直减
        System.out.println("--- 场景4：新人专享直减100 ---");
        cart.setStrategy(new DirectReductionStrategy(100));
        cart.checkout("机械键盘", 399);

        System.out.println();

        // 场景5：会员价
        System.out.println("--- 场景5：VIP3会员价 ---");
        cart.setStrategy(new VipStrategy(3));
        cart.checkout("机械键盘", 399);

        System.out.println("\n【总结】");
        System.out.println("  同一个商品，不同促销策略，计算方式不同；");
        System.out.println("  新增活动只需要加一个Strategy类，不需要改购物车代码；");
        System.out.println("  替代了大量的 if(活动==\"满减\") else if(活动==\"打折\") ...");
    }
}
