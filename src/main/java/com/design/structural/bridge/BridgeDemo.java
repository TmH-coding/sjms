package com.design.structural.bridge;

/**
 * ============================================================
 * 桥接模式 (Bridge Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   手机和充电器分开卖 —— 手机是手机，充电器是充电器，
 *   你的华为手机可以用小米的充电器，小米手机也能用华为的充电器。
 *   两个维度独立变化，通过"桥"连接。
 *
 * 【生活场景】
 *   消息发送 —— 消息类型（普通消息/紧急消息/特急消息）是一个维度，
 *   发送方式（短信/邮件/微信）是另一个维度。
 *   如果用继承，3×3=9个类；用桥接，3+3=6个类就搞定。
 *
 * 【核心思想】
 *   将抽象部分和实现部分分离，使它们可以独立变化。
 *   用"组合"代替"继承"来连接两个维度。
 *
 * 【适用场景】
 *   - 多维度变化的系统（形状×颜色、消息类型×发送渠道）
 *   - JDBC驱动（Driver接口是抽象，各数据库实现是实现）
 *
 * 【优点】
 *   1. 两个维度独立扩展，互不影响
 *   2. 避免类爆炸（继承方式会产生 M×N 个类）
 *
 * 【缺点】
 *   1. 增加了系统复杂度
 * ============================================================
 */

// ==================== 场景：消息通知系统 ====================

// ===== 维度一：发送渠道（实现部分） =====
interface MessageSender {
    void send(String title, String content, String to);
}

class SmsSender implements MessageSender {
    @Override
    public void send(String title, String content, String to) {
        System.out.println("    [短信] 发送给 " + to + ": " + content);
    }
}

class EmailSender implements MessageSender {
    @Override
    public void send(String title, String content, String to) {
        System.out.println("    [邮件] 发送给 " + to);
        System.out.println("           标题: " + title);
        System.out.println("           内容: " + content);
    }
}

class WeChatSender implements MessageSender {
    @Override
    public void send(String title, String content, String to) {
        System.out.println("    [微信] 推送给 " + to + ": 【" + title + "】" + content);
    }
}

// ===== 维度二：消息类型（抽象部分） =====
abstract class Message {
    // 这就是"桥" —— 抽象部分持有实现部分的引用
    protected MessageSender sender;

    public Message(MessageSender sender) {
        this.sender = sender;
    }

    public abstract void notify(String to, String content);
}

// 普通消息
class NormalMessage extends Message {
    public NormalMessage(MessageSender sender) {
        super(sender);
    }

    @Override
    public void notify(String to, String content) {
        System.out.println("  [普通消息]");
        sender.send("通知", content, to);
    }
}

// 紧急消息
class UrgentMessage extends Message {
    public UrgentMessage(MessageSender sender) {
        super(sender);
    }

    @Override
    public void notify(String to, String content) {
        System.out.println("  [紧急消息] !!!");
        sender.send("【紧急】", "⚠ " + content + " ⚠", to);
    }
}

// 特急消息
class CriticalMessage extends Message {
    public CriticalMessage(MessageSender sender) {
        super(sender);
    }

    @Override
    public void notify(String to, String content) {
        System.out.println("  [特急消息] !!! 连发三次确保收到 !!!");
        String title = "【特急】";
        String body = "!!! " + content + " !!!";
        sender.send(title, body, to);
        sender.send(title, body, to);
        sender.send(title, body, to);
    }
}

// ==================== 测试 ====================
public class BridgeDemo {
    public static void main(String[] args) {
        System.out.println("========== 桥接模式演示 ==========\n");

        // 消息类型和发送渠道可以自由组合！
        System.out.println("--- 普通消息 + 短信 ---");
        new NormalMessage(new SmsSender()).notify("张三", "你的快递到了");

        System.out.println();

        System.out.println("--- 紧急消息 + 邮件 ---");
        new UrgentMessage(new EmailSender()).notify("李四", "服务器CPU使用率95%");

        System.out.println();

        System.out.println("--- 特急消息 + 微信 ---");
        new CriticalMessage(new WeChatSender()).notify("王五", "生产环境数据库宕机");

        System.out.println();

        System.out.println("--- 紧急消息 + 微信（自由组合）---");
        new UrgentMessage(new WeChatSender()).notify("运维组", "磁盘空间不足10%");

        System.out.println("\n【总结】");
        System.out.println("  消息类型有3种，发送渠道有3种");
        System.out.println("  如果用继承：需要 3×3 = 9 个子类");
        System.out.println("  用桥接模式：只需要 3+3 = 6 个类，自由组合！");
    }
}
