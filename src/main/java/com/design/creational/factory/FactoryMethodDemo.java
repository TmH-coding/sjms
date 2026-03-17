package com.design.creational.factory;

/**
 * ============================================================
 * 工厂方法模式 (Factory Method Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   你去奶茶店说"我要一杯奶茶"，至于怎么做的你不用管，店员给你做好端上来。
 *
 * 【生活场景】
 *   外卖平台下单 —— 你只需要说"我要一份黄焖鸡"，
 *   平台会找到对应的商家来制作，你不需要知道厨房在哪、厨师是谁。
 *
 * 【核心思想】
 *   定义一个创建对象的接口，让子类决定实例化哪个类。
 *   把 new 对象的逻辑交给工厂，调用者不直接 new。
 *
 * 【适用场景】
 *   - 不同支付方式（微信支付、支付宝、银行卡）
 *   - 不同数据库驱动（MySQL、Oracle、PostgreSQL）
 *   - 不同消息发送方式（短信、邮件、推送）
 *
 * 【优点】
 *   1. 调用者不需要知道具体类名，降低耦合
 *   2. 新增产品只需要加一个类，不需要改已有代码（开闭原则）
 *
 * 【缺点】
 *   1. 每新增一个产品就要写一个工厂类，类的数量会增多
 * ============================================================
 */

// ==================== 场景：支付系统 ====================

// 第一步：定义支付接口（产品接口）
interface Payment {
    void pay(double amount);
    String getName();
}

// 第二步：具体产品 —— 微信支付
class WeChatPayment implements Payment {
    @Override
    public void pay(double amount) {
        System.out.println("  微信支付：正在调用微信API...");
        System.out.println("  微信支付成功！支付金额: ¥" + amount);
    }

    @Override
    public String getName() {
        return "微信支付";
    }
}

// 第二步：具体产品 —— 支付宝支付
class AliPayment implements Payment {
    @Override
    public void pay(double amount) {
        System.out.println("  支付宝：正在调用支付宝API...");
        System.out.println("  支付宝支付成功！支付金额: ¥" + amount);
    }

    @Override
    public String getName() {
        return "支付宝";
    }
}

// 第二步：具体产品 —— 银行卡支付
class BankCardPayment implements Payment {
    @Override
    public void pay(double amount) {
        System.out.println("  银行卡：正在调用银联API...");
        System.out.println("  银行卡支付成功！支付金额: ¥" + amount);
    }

    @Override
    public String getName() {
        return "银行卡支付";
    }
}

// 第三步：定义工厂接口
interface PaymentFactory {
    Payment createPayment();
}

// 第四步：具体工厂
class WeChatPaymentFactory implements PaymentFactory {
    @Override
    public Payment createPayment() {
        System.out.println("  [工厂] 正在创建微信支付通道...");
        return new WeChatPayment();
    }
}

class AliPaymentFactory implements PaymentFactory {
    @Override
    public Payment createPayment() {
        System.out.println("  [工厂] 正在创建支付宝支付通道...");
        return new AliPayment();
    }
}

class BankCardPaymentFactory implements PaymentFactory {
    @Override
    public Payment createPayment() {
        System.out.println("  [工厂] 正在创建银行卡支付通道...");
        return new BankCardPayment();
    }
}

// ==================== 简单工厂（附赠，实际开发中最常用） ====================
class SimplePaymentFactory {
    public static Payment createPayment(String type) {
        switch (type.toLowerCase()) {
            case "wechat": return new WeChatPayment();
            case "alipay": return new AliPayment();
            case "bankcard": return new BankCardPayment();
            default: throw new IllegalArgumentException("不支持的支付方式: " + type);
        }
    }
}

// ==================== 测试 ====================
public class FactoryMethodDemo {

    // 模拟收银台 —— 只依赖工厂接口，不依赖具体支付类
    static void checkout(PaymentFactory factory, double amount) {
        Payment payment = factory.createPayment();
        System.out.println("  使用 [" + payment.getName() + "] 进行支付");
        payment.pay(amount);
    }

    public static void main(String[] args) {
        System.out.println("========== 工厂方法模式演示 ==========\n");

        // 场景：用户在收银台选择不同支付方式
        System.out.println("--- 顾客A选择微信支付 ---");
        checkout(new WeChatPaymentFactory(), 99.9);

        System.out.println();

        System.out.println("--- 顾客B选择支付宝支付 ---");
        checkout(new AliPaymentFactory(), 199.0);

        System.out.println();

        System.out.println("--- 顾客C选择银行卡支付 ---");
        checkout(new BankCardPaymentFactory(), 5999.0);

        System.out.println();

        // 简单工厂方式（更简洁）
        System.out.println("--- 简单工厂方式 ---");
        Payment p = SimplePaymentFactory.createPayment("wechat");
        p.pay(66.6);

        System.out.println("\n【总结】调用者不需要知道怎么创建对象，告诉工厂要什么就行！");
    }
}
