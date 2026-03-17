package com.design.structural.facade;

/**
 * ============================================================
 * 外观模式 (Facade Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   一键启动汽车 —— 你按一下启动按钮，
 *   引擎、变速箱、空调、仪表盘、安全系统全自动启动。
 *   你不需要一个一个去操作。
 *
 * 【生活场景】
 *   网购下单 —— 你只需要点"立即购买"，
 *   背后的库存检查、创建订单、扣款、通知仓库、发短信全自动完成。
 *
 * 【核心思想】
 *   为复杂的子系统提供一个统一的简单入口。
 *   隐藏系统复杂性，对外提供简单接口。
 *
 * 【适用场景】
 *   - 封装第三方库（统一对外接口）
 *   - 微服务网关（API Gateway）
 *   - SLF4J（统一各种日志框架的接口）
 *
 * 【优点】
 *   1. 简化调用，客户端不需要了解子系统细节
 *   2. 降低耦合，子系统内部变化不影响客户端
 *
 * 【缺点】
 *   1. 外观类可能变成"上帝类"，啥都管
 * ============================================================
 */

// ==================== 场景：网购下单（一键购买） ====================

// --- 子系统1：库存服务 ---
class InventoryService {
    public boolean checkStock(String productId, int quantity) {
        System.out.println("  [库存服务] 检查商品 " + productId + " 库存...");
        System.out.println("  [库存服务] 库存充足！剩余: 100件");
        return true;
    }

    public void reduceStock(String productId, int quantity) {
        System.out.println("  [库存服务] 扣减库存: " + productId + " x " + quantity);
    }
}

// --- 子系统2：订单服务 ---
class OrderService {
    public String createOrder(String userId, String productId, int quantity) {
        String orderId = "ORD" + System.currentTimeMillis();
        System.out.println("  [订单服务] 创建订单: " + orderId);
        System.out.println("  [订单服务] 用户=" + userId + ", 商品=" + productId + ", 数量=" + quantity);
        return orderId;
    }
}

// --- 子系统3：支付服务 ---
class PayService {
    public boolean pay(String userId, String orderId, double amount) {
        System.out.println("  [支付服务] 用户 " + userId + " 支付 ¥" + amount);
        System.out.println("  [支付服务] 支付成功！");
        return true;
    }
}

// --- 子系统4：物流服务 ---
class ShippingService {
    public void ship(String orderId, String address) {
        System.out.println("  [物流服务] 订单 " + orderId + " 已发货");
        System.out.println("  [物流服务] 配送地址: " + address);
    }
}

// --- 子系统5：通知服务 ---
class NotificationService {
    public void sendSms(String phone, String message) {
        System.out.println("  [通知服务] 短信发送给 " + phone + ": " + message);
    }

    public void sendEmail(String email, String message) {
        System.out.println("  [通知服务] 邮件发送给 " + email + ": " + message);
    }
}

// ===== 外观类：把所有复杂操作封装成一个简单方法 =====
class ShoppingFacade {
    private InventoryService inventoryService = new InventoryService();
    private OrderService orderService = new OrderService();
    private PayService payService = new PayService();
    private ShippingService shippingService = new ShippingService();
    private NotificationService notificationService = new NotificationService();

    /**
     * 一键购买 —— 外部只需要调这一个方法
     */
    public boolean quickBuy(String userId, String productId, int quantity,
                            double price, String address, String phone) {
        System.out.println("  >> 开始一键购买流程...\n");

        // 步骤1：检查库存
        System.out.println("  [步骤1/5] 检查库存");
        if (!inventoryService.checkStock(productId, quantity)) {
            System.out.println("  !! 库存不足，下单失败");
            return false;
        }
        System.out.println();

        // 步骤2：创建订单
        System.out.println("  [步骤2/5] 创建订单");
        String orderId = orderService.createOrder(userId, productId, quantity);
        System.out.println();

        // 步骤3：支付
        System.out.println("  [步骤3/5] 支付");
        double totalAmount = price * quantity;
        if (!payService.pay(userId, orderId, totalAmount)) {
            System.out.println("  !! 支付失败");
            return false;
        }
        System.out.println();

        // 步骤4：扣减库存 + 发货
        System.out.println("  [步骤4/5] 扣减库存并发货");
        inventoryService.reduceStock(productId, quantity);
        shippingService.ship(orderId, address);
        System.out.println();

        // 步骤5：发送通知
        System.out.println("  [步骤5/5] 发送通知");
        notificationService.sendSms(phone, "您的订单" + orderId + "已发货！");

        System.out.println("\n  >> 一键购买完成！");
        return true;
    }
}

// ==================== 测试 ====================
public class FacadeDemo {

    public static void main(String[] args) {
        System.out.println("========== 外观模式演示 ==========\n");

        // 客户端只需要和外观类打交道，一行搞定！
        ShoppingFacade facade = new ShoppingFacade();

        System.out.println("--- 用户点击\"立即购买\" ---");
        boolean success = facade.quickBuy(
                "user_001",        // 用户ID
                "IPHONE_16",       // 商品ID
                1,                 // 数量
                6999.0,            // 单价
                "北京市朝阳区xxx",  // 地址
                "13800138000"      // 手机号
        );

        System.out.println("\n购买结果: " + (success ? "成功" : "失败"));

        System.out.println("\n【总结】");
        System.out.println("  用户只点了一下按钮，背后5个子系统协作完成；");
        System.out.println("  外观模式把复杂的流程封装起来，对外只暴露一个简单方法。");
        System.out.println("  就像你在京东点\"立即购买\"，你不需要知道后面有多少个系统在干活！");
    }
}
