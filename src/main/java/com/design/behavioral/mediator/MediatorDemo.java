package com.design.behavioral.mediator;

/**
 * ============================================================
 * 中介者模式 (Mediator Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   机场塔台 —— 飞机之间不直接通信，全部通过塔台协调，
 *   避免飞机之间乱成一锅粥。
 *
 * 【生活场景】
 *   微信群 —— 大家不用一对一私聊，在群里说一句所有人都能看到。
 *   群就是中介者。
 *
 * 【核心思想】
 *   用一个中介对象来封装一系列对象之间的交互。
 *   让对象之间不直接引用彼此，降低耦合。
 *
 * 【适用场景】
 *   - 聊天室
 *   - MVC中的Controller（协调Model和View）
 *   - 机场塔台调度
 *
 * 【优点】
 *   1. 减少对象之间的直接依赖
 *   2. 交互逻辑集中管理
 *
 * 【缺点】
 *   1. 中介者可能变得很复杂
 * ============================================================
 */

import java.util.ArrayList;
import java.util.List;

// ==================== 场景：聊天室 ====================

// 中介者接口
interface ChatRoom {
    void register(User user);
    void sendMessage(String message, User sender);
    void sendPrivateMessage(String message, User sender, User receiver);
}

// 用户（同事类）
class User {
    private String name;
    private ChatRoom chatRoom;

    public User(String name) {
        this.name = name;
    }

    public void setChatRoom(ChatRoom chatRoom) {
        this.chatRoom = chatRoom;
    }

    public String getName() { return name; }

    // 发群消息
    public void send(String message) {
        System.out.println("  [" + name + "] 发送群消息: " + message);
        chatRoom.sendMessage(message, this);
    }

    // 发私信
    public void sendTo(String message, User receiver) {
        System.out.println("  [" + name + "] 私信 [" + receiver.getName() + "]: " + message);
        chatRoom.sendPrivateMessage(message, this, receiver);
    }

    // 收到消息
    public void receive(String message, User sender) {
        System.out.println("    -> [" + name + "] 收到来自 [" + sender.getName() + "] 的消息: " + message);
    }
}

// 具体中介者：聊天室实现
class WeChatGroup implements ChatRoom {
    private String groupName;
    private List<User> members = new ArrayList<>();

    public WeChatGroup(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public void register(User user) {
        members.add(user);
        user.setChatRoom(this);
        System.out.println("  [" + groupName + "] " + user.getName() + " 加入了群聊");
    }

    @Override
    public void sendMessage(String message, User sender) {
        // 转发给除了发送者之外的所有人
        for (User member : members) {
            if (member != sender) {
                member.receive(message, sender);
            }
        }
    }

    @Override
    public void sendPrivateMessage(String message, User sender, User receiver) {
        receiver.receive("[私信] " + message, sender);
    }
}

// ==================== 测试 ====================
public class MediatorDemo {

    public static void main(String[] args) {
        System.out.println("========== 中介者模式演示 ==========\n");

        // 创建聊天室（中介者）
        ChatRoom group = new WeChatGroup("Java技术交流群");

        // 创建用户
        User zhangsan = new User("张三");
        User lisi = new User("李四");
        User wangwu = new User("王五");
        User zhaoliu = new User("赵六");

        // 加入群聊
        System.out.println("--- 用户加入群聊 ---");
        group.register(zhangsan);
        group.register(lisi);
        group.register(wangwu);
        group.register(zhaoliu);

        System.out.println();

        // 群消息
        System.out.println("--- 群聊消息 ---");
        zhangsan.send("大家好，有人了解设计模式吗？");

        System.out.println();

        lisi.send("了解，中介者模式就很实用！");

        System.out.println();

        // 私信
        System.out.println("--- 私信 ---");
        wangwu.sendTo("三哥，我有个问题想请教你", zhangsan);

        System.out.println();

        zhaoliu.sendTo("李四，周末一起学习吧", lisi);

        System.out.println("\n【总结】");
        System.out.println("  如果没有中介者：4个人之间有 4×3=12 条通信线路");
        System.out.println("  有了中介者：每个人只跟中介者通信，只有 4 条线路");
        System.out.println("  人越多，中介者的优势越明显！");
    }
}
