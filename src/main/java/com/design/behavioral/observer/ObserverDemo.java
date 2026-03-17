package com.design.behavioral.observer;

/**
 * ============================================================
 * 观察者模式 (Observer Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   微信公众号 —— 你关注了一个公众号，它发文章时你会自动收到推送。
 *   取关了就不再收到。
 *
 * 【生活场景】
 *   电商降价提醒 —— 你在京东关注了一个商品，价格降了自动给你发短信/APP推送。
 *
 * 【核心思想】
 *   定义对象之间一对多的依赖关系，当一个对象状态改变时，
 *   所有依赖它的对象都会收到通知并自动更新。
 *
 * 【适用场景】
 *   - 事件监听（按钮点击、鼠标移动）
 *   - 消息队列（发布/订阅模型）
 *   - Spring的事件机制（ApplicationEvent）
 *   - Vue/React的响应式数据
 *
 * 【优点】
 *   1. 松耦合，主题和观察者相互独立
 *   2. 支持广播通信
 *
 * 【缺点】
 *   1. 观察者多了通知会比较慢
 *   2. 可能出现循环通知
 * ============================================================
 */

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// ==================== 场景：电商价格监控系统 ====================

// 事件类型
enum EventType {
    PRICE_DROP, BACK_IN_STOCK, NEW_COUPON
}

// 观察者接口
interface ShopObserver {
    void update(EventType eventType, String productName, String message);
    String getName();
}

// 具体观察者：APP推送
class AppPushObserver implements ShopObserver {
    private String userName;

    public AppPushObserver(String userName) {
        this.userName = userName;
    }

    @Override
    public void update(EventType eventType, String productName, String message) {
        System.out.println("    [APP推送] " + userName + " 收到通知: " + message);
    }

    @Override
    public String getName() { return userName + "(APP)"; }
}

// 具体观察者：短信
class SmsObserver implements ShopObserver {
    private String phone;

    public SmsObserver(String phone) {
        this.phone = phone;
    }

    @Override
    public void update(EventType eventType, String productName, String message) {
        System.out.println("    [短信] 发送到 " + phone + ": " + message);
    }

    @Override
    public String getName() { return phone + "(短信)"; }
}

// 具体观察者：邮件
class EmailObserver implements ShopObserver {
    private String email;

    public EmailObserver(String email) {
        this.email = email;
    }

    @Override
    public void update(EventType eventType, String productName, String message) {
        System.out.println("    [邮件] 发送到 " + email + ": " + message);
    }

    @Override
    public String getName() { return email + "(邮件)"; }
}

// 主题（被观察者）：商品
class Product {
    private String name;
    private double price;
    private boolean inStock;
    // 按事件类型分组的观察者
    private Map<EventType, List<ShopObserver>> observers = new HashMap<>();

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
        this.inStock = true;
        for (EventType type : EventType.values()) {
            observers.put(type, new ArrayList<>());
        }
    }

    // 订阅
    public void subscribe(EventType eventType, ShopObserver observer) {
        observers.get(eventType).add(observer);
        System.out.println("  [订阅] " + observer.getName() + " 订阅了 [" + name + "] 的 " + eventType + " 事件");
    }

    // 取消订阅
    public void unsubscribe(EventType eventType, ShopObserver observer) {
        observers.get(eventType).remove(observer);
        System.out.println("  [取消] " + observer.getName() + " 取消了 [" + name + "] 的 " + eventType + " 事件");
    }

    // 通知所有观察者
    private void notifyObservers(EventType eventType, String message) {
        List<ShopObserver> subs = observers.get(eventType);
        if (subs.isEmpty()) {
            System.out.println("  （没有人订阅此事件）");
            return;
        }
        for (ShopObserver observer : subs) {
            observer.update(eventType, name, message);
        }
    }

    // 业务操作
    public void setPrice(double newPrice) {
        if (newPrice < this.price) {
            String message = name + " 降价了！¥" + this.price + " -> ¥" + newPrice;
            System.out.println("  [商品] " + message);
            this.price = newPrice;
            notifyObservers(EventType.PRICE_DROP, message);
        } else {
            this.price = newPrice;
            System.out.println("  [商品] " + name + " 价格更新为 ¥" + newPrice);
        }
    }

    public void restock() {
        this.inStock = true;
        String message = name + " 到货了！赶快抢购！";
        System.out.println("  [商品] " + message);
        notifyObservers(EventType.BACK_IN_STOCK, message);
    }
}

// ==================== 测试 ====================
public class ObserverDemo {

    public static void main(String[] args) {
        System.out.println("========== 观察者模式演示 ==========\n");

        Product iphone = new Product("iPhone 16 Pro", 8999);

        // 创建观察者
        ShopObserver zhangsan = new AppPushObserver("张三");
        ShopObserver lisiSms = new SmsObserver("138****1234");
        ShopObserver wangwuEmail = new EmailObserver("wangwu@qq.com");

        // 订阅
        System.out.println("--- 用户订阅商品通知 ---");
        iphone.subscribe(EventType.PRICE_DROP, zhangsan);
        iphone.subscribe(EventType.PRICE_DROP, lisiSms);
        iphone.subscribe(EventType.PRICE_DROP, wangwuEmail);
        iphone.subscribe(EventType.BACK_IN_STOCK, zhangsan);
        iphone.subscribe(EventType.BACK_IN_STOCK, lisiSms);

        System.out.println();

        // 触发降价事件
        System.out.println("--- 商品降价了！ ---");
        iphone.setPrice(7999);

        System.out.println();

        // 李四取消订阅
        System.out.println("--- 李四取消降价提醒 ---");
        iphone.unsubscribe(EventType.PRICE_DROP, lisiSms);

        System.out.println();

        // 再次降价
        System.out.println("--- 商品再次降价！ ---");
        iphone.setPrice(6999);

        System.out.println();

        // 到货通知
        System.out.println("--- 商品到货了！ ---");
        iphone.restock();

        System.out.println("\n【总结】");
        System.out.println("  商品状态变了，所有订阅者自动收到通知；");
        System.out.println("  新增通知方式（微信、钉钉）只需加一个Observer类；");
        System.out.println("  这就是Spring事件、消息队列的核心原理！");
    }
}
