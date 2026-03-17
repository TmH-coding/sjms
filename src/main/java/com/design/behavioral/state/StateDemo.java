package com.design.behavioral.state;

/**
 * ============================================================
 * 状态模式 (State Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   交通信号灯 —— 红灯停、绿灯行、黄灯等一等。
 *   灯的颜色（状态）不同，行为就不同。
 *
 * 【生活场景】
 *   订单状态 —— 待支付->已支付->已发货->已签收->已完成。
 *   不同状态下，可执行的操作不同（待支付可以取消，已发货不能取消）。
 *
 * 【核心思想】
 *   允许一个对象在内部状态改变时改变它的行为。
 *   把每种状态的行为封装到独立的类中，消除大量的 if-else。
 *
 * 【适用场景】
 *   - 订单状态机
 *   - 审批流程
 *   - 游戏角色状态（正常/中毒/眩晕）
 *   - TCP连接状态
 *
 * 【优点】
 *   1. 消除大量 if-else / switch-case
 *   2. 符合开闭原则，新增状态只需加一个类
 *
 * 【缺点】
 *   1. 状态多了类也多
 * ============================================================
 */

// ==================== 场景：电商订单状态机 ====================

// 状态接口
interface OrderState {
    void pay(OrderContext order);
    void ship(OrderContext order);
    void receive(OrderContext order);
    void cancel(OrderContext order);
    String getName();
}

// 上下文：订单
class OrderContext {
    private OrderState state;
    private String orderId;

    public OrderContext(String orderId) {
        this.orderId = orderId;
        this.state = new PendingPayState(); // 初始状态：待支付
    }

    public void setState(OrderState state) {
        System.out.println("  [订单" + orderId + "] 状态变更: " + this.state.getName() + " -> " + state.getName());
        this.state = state;
    }

    public void pay() {
        System.out.println("\n  >> 用户点击\"支付\"");
        state.pay(this);
    }

    public void ship() {
        System.out.println("\n  >> 商家点击\"发货\"");
        state.ship(this);
    }

    public void receive() {
        System.out.println("\n  >> 用户点击\"确认收货\"");
        state.receive(this);
    }

    public void cancel() {
        System.out.println("\n  >> 用户点击\"取消订单\"");
        state.cancel(this);
    }

    public String getStateName() { return state.getName(); }
}

// --- 具体状态：待支付 ---
class PendingPayState implements OrderState {
    @Override
    public void pay(OrderContext order) {
        System.out.println("  [待支付] 支付成功！");
        order.setState(new PaidState());
    }

    @Override
    public void ship(OrderContext order) {
        System.out.println("  [待支付] 还没付款呢，不能发货！");
    }

    @Override
    public void receive(OrderContext order) {
        System.out.println("  [待支付] 还没付款呢，不能确认收货！");
    }

    @Override
    public void cancel(OrderContext order) {
        System.out.println("  [待支付] 订单已取消。");
        order.setState(new CancelledState());
    }

    @Override
    public String getName() { return "待支付"; }
}

// --- 具体状态：已支付 ---
class PaidState implements OrderState {
    @Override
    public void pay(OrderContext order) {
        System.out.println("  [已支付] 已经付过款了，请勿重复支付！");
    }

    @Override
    public void ship(OrderContext order) {
        System.out.println("  [已支付] 商家已发货！物流运输中...");
        order.setState(new ShippedState());
    }

    @Override
    public void receive(OrderContext order) {
        System.out.println("  [已支付] 还没发货呢，不能确认收货！");
    }

    @Override
    public void cancel(OrderContext order) {
        System.out.println("  [已支付] 正在退款... 订单已取消。");
        order.setState(new CancelledState());
    }

    @Override
    public String getName() { return "已支付"; }
}

// --- 具体状态：已发货 ---
class ShippedState implements OrderState {
    @Override
    public void pay(OrderContext order) {
        System.out.println("  [已发货] 已经付过款了！");
    }

    @Override
    public void ship(OrderContext order) {
        System.out.println("  [已发货] 已经发过货了，请勿重复操作！");
    }

    @Override
    public void receive(OrderContext order) {
        System.out.println("  [已发货] 确认收货成功！订单完成！");
        order.setState(new CompletedState());
    }

    @Override
    public void cancel(OrderContext order) {
        System.out.println("  [已发货] 商品已发出，无法取消，请申请退货！");
    }

    @Override
    public String getName() { return "已发货"; }
}

// --- 具体状态：已完成 ---
class CompletedState implements OrderState {
    @Override
    public void pay(OrderContext order) {
        System.out.println("  [已完成] 订单已结束。");
    }

    @Override
    public void ship(OrderContext order) {
        System.out.println("  [已完成] 订单已结束。");
    }

    @Override
    public void receive(OrderContext order) {
        System.out.println("  [已完成] 订单已结束。");
    }

    @Override
    public void cancel(OrderContext order) {
        System.out.println("  [已完成] 订单已结束，无法取消。");
    }

    @Override
    public String getName() { return "已完成"; }
}

// --- 具体状态：已取消 ---
class CancelledState implements OrderState {
    @Override
    public void pay(OrderContext order) {
        System.out.println("  [已取消] 订单已取消，无法支付。");
    }

    @Override
    public void ship(OrderContext order) {
        System.out.println("  [已取消] 订单已取消。");
    }

    @Override
    public void receive(OrderContext order) {
        System.out.println("  [已取消] 订单已取消。");
    }

    @Override
    public void cancel(OrderContext order) {
        System.out.println("  [已取消] 订单已经取消了。");
    }

    @Override
    public String getName() { return "已取消"; }
}

// ==================== 测试 ====================
public class StateDemo {

    public static void main(String[] args) {
        System.out.println("========== 状态模式演示 ==========\n");

        // 正常流程
        System.out.println("===== 订单1：正常购买流程 =====");
        OrderContext order1 = new OrderContext("20240101001");
        order1.pay();       // 待支付 -> 已支付
        order1.ship();      // 已支付 -> 已发货
        order1.receive();   // 已发货 -> 已完成

        System.out.println("\n===== 订单2：支付后取消 =====");
        OrderContext order2 = new OrderContext("20240101002");
        order2.pay();       // 待支付 -> 已支付
        order2.cancel();    // 已支付 -> 已取消

        System.out.println("\n===== 订单3：各种违规操作 =====");
        OrderContext order3 = new OrderContext("20240101003");
        order3.ship();      // 没付款就发货？不行！
        order3.receive();   // 没付款就收货？不行！
        order3.pay();       // 先付款
        order3.ship();      // 发货
        order3.cancel();    // 已发货了取消？不行！

        System.out.println("\n【总结】");
        System.out.println("  如果用if-else: if(state==\"待支付\") { if(action==\"pay\") {...} ... }");
        System.out.println("  5个状态×4个操作 = 20个if分支，改起来要命！");
        System.out.println("  状态模式：每个状态一个类，逻辑清晰，扩展方便！");
    }
}
