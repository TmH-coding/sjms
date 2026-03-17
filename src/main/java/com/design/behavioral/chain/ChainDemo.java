package com.design.behavioral.chain;

/**
 * ============================================================
 * 责任链模式 (Chain of Responsibility Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   公司请假审批 —— 请1天假组长批，请3天部门经理批，
 *   请7天以上总经理批。一级一级往上传。
 *
 * 【生活场景】
 *   报销审批 —— 500元以下主管直接批，500-5000元经理批，
 *   5000元以上需要总监批。你只管提交，系统自动找对的人审批。
 *
 * 【核心思想】
 *   将请求沿着处理者链传递，直到有一个处理者处理为止。
 *   发送者不需要知道哪个处理者会处理它。
 *
 * 【适用场景】
 *   - 审批流程（OA系统）
 *   - 过滤器链（Servlet Filter）
 *   - Spring拦截器链（HandlerInterceptor）
 *   - 日志级别（DEBUG -> INFO -> WARN -> ERROR）
 *
 * 【优点】
 *   1. 解耦发送者和接收者
 *   2. 动态组合处理链
 *
 * 【缺点】
 *   1. 可能没人处理（请求到链尾都没人管）
 *   2. 链太长影响性能
 * ============================================================
 */

// ==================== 场景：报销审批流程 ====================

// 审批人抽象类
abstract class Approver {
    protected String name;
    protected Approver nextApprover; // 下一个审批人

    public Approver(String name) {
        this.name = name;
    }

    // 设置下一个审批人（链式调用）
    public Approver setNext(Approver next) {
        this.nextApprover = next;
        return next; // 返回下一个，方便链式设置
    }

    public void approve(String applicant, double amount, String reason) {
        if (canApprove(amount)) {
            doApprove(applicant, amount, reason);
        } else if (nextApprover != null) {
            System.out.println("  [" + name + "] 金额 ¥" + amount + " 超出我的审批权限，转交上级...");
            nextApprover.approve(applicant, amount, reason);
        } else {
            System.out.println("  [系统] 没有人能审批 ¥" + amount + " 的报销申请！");
        }
    }

    protected abstract boolean canApprove(double amount);
    protected abstract void doApprove(String applicant, double amount, String reason);
}

// 组长：500元以内
class TeamLeader extends Approver {
    public TeamLeader(String name) { super(name); }

    @Override
    protected boolean canApprove(double amount) { return amount <= 500; }

    @Override
    protected void doApprove(String applicant, double amount, String reason) {
        System.out.println("  [组长-" + name + "] 审批通过！");
        System.out.println("    申请人: " + applicant + ", 金额: ¥" + amount + ", 事由: " + reason);
    }
}

// 部门经理：5000元以内
class DeptManager extends Approver {
    public DeptManager(String name) { super(name); }

    @Override
    protected boolean canApprove(double amount) { return amount <= 5000; }

    @Override
    protected void doApprove(String applicant, double amount, String reason) {
        System.out.println("  [经理-" + name + "] 审批通过！");
        System.out.println("    申请人: " + applicant + ", 金额: ¥" + amount + ", 事由: " + reason);
    }
}

// 总监：50000元以内
class Director extends Approver {
    public Director(String name) { super(name); }

    @Override
    protected boolean canApprove(double amount) { return amount <= 50000; }

    @Override
    protected void doApprove(String applicant, double amount, String reason) {
        System.out.println("  [总监-" + name + "] 审批通过！");
        System.out.println("    申请人: " + applicant + ", 金额: ¥" + amount + ", 事由: " + reason);
    }
}

// CEO：无上限
class CEO extends Approver {
    public CEO(String name) { super(name); }

    @Override
    protected boolean canApprove(double amount) { return true; }

    @Override
    protected void doApprove(String applicant, double amount, String reason) {
        System.out.println("  [CEO-" + name + "] 审批通过！");
        System.out.println("    申请人: " + applicant + ", 金额: ¥" + amount + ", 事由: " + reason);
    }
}

// ==================== 测试 ====================
public class ChainDemo {

    public static void main(String[] args) {
        System.out.println("========== 责任链模式演示 ==========\n");

        // 构建审批链: 组长 -> 经理 -> 总监 -> CEO
        Approver teamLeader = new TeamLeader("小王");
        Approver manager = new DeptManager("张经理");
        Approver director = new Director("李总监");
        Approver ceo = new CEO("王总");

        teamLeader.setNext(manager).setNext(director).setNext(ceo);

        // 提交不同金额的报销，自动找到对应审批人
        System.out.println("--- 报销申请1：买办公用品 ¥200 ---");
        teamLeader.approve("张三", 200, "购买办公用品");

        System.out.println();

        System.out.println("--- 报销申请2：团队聚餐 ¥3000 ---");
        teamLeader.approve("李四", 3000, "团队聚餐");

        System.out.println();

        System.out.println("--- 报销申请3：购买服务器 ¥30000 ---");
        teamLeader.approve("王五", 30000, "购买服务器");

        System.out.println();

        System.out.println("--- 报销申请4：年度培训 ¥100000 ---");
        teamLeader.approve("赵六", 100000, "全员年度培训费用");

        System.out.println("\n【总结】");
        System.out.println("  提交报销的人不需要知道该找谁审批；");
        System.out.println("  请求沿着链自动传递，直到找到能处理的人；");
        System.out.println("  新增审批层级只需要加个节点，不影响已有代码。");
    }
}
