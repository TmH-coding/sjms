package com.design.structural.adapter;

/**
 * ============================================================
 * 适配器模式 (Adapter Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   充电转换头 —— 你的苹果手机是Lightning口，但只有Type-C的线，
 *   加个转换头就能充了。
 *
 * 【生活场景】
 *   你公司系统原来用的是老版支付接口，现在要接入新版微信支付SDK，
 *   接口对不上，写个适配器把新接口"翻译"成老接口的样子。
 *
 * 【核心思想】
 *   将一个类的接口转换成客户端期望的另一个接口，
 *   让原本不兼容的类可以一起工作。
 *
 * 【适用场景】
 *   - 接入第三方库，接口格式不匹配
 *   - 老系统升级，新旧接口不兼容
 *   - JDBC驱动就是适配器（统一不同数据库的差异）
 *
 * 【优点】
 *   1. 不修改原有代码，符合开闭原则
 *   2. 让不兼容的接口能一起工作
 *
 * 【缺点】
 *   1. 过多使用会让系统变复杂
 * ============================================================
 */

// ==================== 场景：老系统接入新版支付SDK ====================

// --- 老系统一直用的支付接口（Target，目标接口）---
interface OldPaymentService {
    void oldPay(String userId, double amount);
    String oldQueryStatus(String orderId);
}

// --- 新版微信SDK（Adaptee，被适配的类，接口完全不同）---
class NewWeChatSDK {
    public boolean executePayment(String openId, long amountInCents, String description) {
        System.out.println("  [新版微信SDK] 发起支付:");
        System.out.println("    openId=" + openId + ", 金额=" + amountInCents + "分, 描述=" + description);
        return true;
    }

    public String getPaymentResult(String transactionId) {
        System.out.println("  [新版微信SDK] 查询交易: " + transactionId);
        return "SUCCESS";
    }
}

// --- 适配器（把新SDK"翻译"成老接口的样子）---
class WeChatPaymentAdapter implements OldPaymentService {

    private NewWeChatSDK newSdk; // 持有新SDK的引用

    public WeChatPaymentAdapter(NewWeChatSDK newSdk) {
        this.newSdk = newSdk;
    }

    @Override
    public void oldPay(String userId, double amount) {
        // 把老接口的参数 "翻译" 成新SDK需要的格式
        String openId = "wx_" + userId;           // 用户ID -> openId
        long amountInCents = (long) (amount * 100); // 元 -> 分
        String description = "订单支付";

        System.out.println("  [适配器] 正在把旧格式转换为新格式...");
        System.out.println("    userId(" + userId + ") -> openId(" + openId + ")");
        System.out.println("    amount(" + amount + "元) -> amountInCents(" + amountInCents + "分)");

        boolean result = newSdk.executePayment(openId, amountInCents, description);
        System.out.println("  [适配器] 支付结果: " + (result ? "成功" : "失败"));
    }

    @Override
    public String oldQueryStatus(String orderId) {
        System.out.println("  [适配器] 把orderId转换为transactionId...");
        String transactionId = "TX_" + orderId;
        return newSdk.getPaymentResult(transactionId);
    }
}

// ==================== 测试 ====================
public class AdapterDemo {

    // 老系统代码，只认 OldPaymentService 接口
    static void processOrder(OldPaymentService paymentService, String userId, double amount) {
        System.out.println("  >> 开始处理订单...");
        paymentService.oldPay(userId, amount);
        String status = paymentService.oldQueryStatus("ORD_20240101");
        System.out.println("  >> 订单状态: " + status);
    }

    public static void main(String[] args) {
        System.out.println("========== 适配器模式演示 ==========\n");

        // 新版微信SDK（接口格式和老系统不一样）
        NewWeChatSDK newSdk = new NewWeChatSDK();

        // 用适配器包装一下，让它看起来像老接口
        OldPaymentService adapter = new WeChatPaymentAdapter(newSdk);

        // 老系统代码一行不用改！
        System.out.println("--- 老系统通过适配器调用新版SDK ---");
        processOrder(adapter, "user_001", 99.9);

        System.out.println("\n【总结】");
        System.out.println("  老系统代码不用动，新SDK也不用改，");
        System.out.println("  中间加个适配器做\"翻译\"，两边就通了！");
        System.out.println("  就像Type-C转Lightning的转换头一样。");
    }
}
