package com.design.behavioral.visitor;

/**
 * ============================================================
 * 访问者模式 (Visitor Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   体检 —— 同一个人（元素），到眼科就查眼睛，到内科就查内脏，到牙科就查牙齿。
 *   人不变，医生（访问者）不同，检查方式不同。
 *
 * 【生活场景】
 *   财务审计 —— 同一份财务报表，
 *   CEO看的是总体营收，CFO看的是成本结构，审计师看的是合规性。
 *
 * 【核心思想】
 *   在不修改元素类的情况下，定义作用于这些元素的新操作。
 *   把操作从元素类中分离出来，放到访问者中。
 *
 * 【适用场景】
 *   - 编译器（AST语法树的各种分析）
 *   - 财务报表的不同角度分析
 *   - 文件系统的不同操作（统计大小、杀毒扫描、权限检查）
 *
 * 【优点】
 *   1. 新增操作容易（加一个Visitor类就行）
 *   2. 相关操作集中在一个Visitor中
 *
 * 【缺点】
 *   1. 新增元素类型困难（每个Visitor都要改）
 *   2. 破坏封装（Visitor需要访问元素内部数据）
 * ============================================================
 */

import java.util.ArrayList;
import java.util.List;

// ==================== 场景：公司财务报表分析 ====================

// 访问者接口
interface FinanceVisitor {
    void visit(SalaryExpense salary);
    void visit(MarketingExpense marketing);
    void visit(ServerExpense server);
    String getReport();
}

// 元素接口
interface Expense {
    void accept(FinanceVisitor visitor);
    String getDepartment();
    double getAmount();
}

// 具体元素：工资支出
class SalaryExpense implements Expense {
    private String department;
    private double amount;
    private int headcount;

    public SalaryExpense(String department, double amount, int headcount) {
        this.department = department;
        this.amount = amount;
        this.headcount = headcount;
    }

    @Override
    public void accept(FinanceVisitor visitor) { visitor.visit(this); }

    @Override
    public String getDepartment() { return department; }

    @Override
    public double getAmount() { return amount; }

    public int getHeadcount() { return headcount; }
}

// 具体元素：市场推广支出
class MarketingExpense implements Expense {
    private String department;
    private double amount;
    private String channel;

    public MarketingExpense(String department, double amount, String channel) {
        this.department = department;
        this.amount = amount;
        this.channel = channel;
    }

    @Override
    public void accept(FinanceVisitor visitor) { visitor.visit(this); }

    @Override
    public String getDepartment() { return department; }

    @Override
    public double getAmount() { return amount; }

    public String getChannel() { return channel; }
}

// 具体元素：服务器支出
class ServerExpense implements Expense {
    private String department;
    private double amount;
    private String provider;

    public ServerExpense(String department, double amount, String provider) {
        this.department = department;
        this.amount = amount;
        this.provider = provider;
    }

    @Override
    public void accept(FinanceVisitor visitor) { visitor.visit(this); }

    @Override
    public String getDepartment() { return department; }

    @Override
    public double getAmount() { return amount; }

    public String getProvider() { return provider; }
}

// --- CEO的视角：关注总体数据 ---
class CEOVisitor implements FinanceVisitor {
    private double totalExpense = 0;
    private StringBuilder sb = new StringBuilder();

    @Override
    public void visit(SalaryExpense salary) {
        totalExpense += salary.getAmount();
        sb.append("    人力成本: ").append(salary.getDepartment())
          .append(" ¥").append(salary.getAmount())
          .append(" (").append(salary.getHeadcount()).append("人)\n");
    }

    @Override
    public void visit(MarketingExpense marketing) {
        totalExpense += marketing.getAmount();
        sb.append("    营销投入: ").append(marketing.getDepartment())
          .append(" ¥").append(marketing.getAmount()).append("\n");
    }

    @Override
    public void visit(ServerExpense server) {
        totalExpense += server.getAmount();
        sb.append("    IT成本:   ").append(server.getDepartment())
          .append(" ¥").append(server.getAmount()).append("\n");
    }

    @Override
    public String getReport() {
        return "  [CEO视角] 总支出概览:\n" + sb + "    ----------\n    总计: ¥" + totalExpense;
    }
}

// --- CFO的视角：关注成本优化 ---
class CFOVisitor implements FinanceVisitor {
    private StringBuilder sb = new StringBuilder();

    @Override
    public void visit(SalaryExpense salary) {
        double avg = salary.getAmount() / salary.getHeadcount();
        sb.append("    ").append(salary.getDepartment())
          .append(": 人均成本 ¥").append(String.format("%.0f", avg));
        if (avg > 30000) sb.append(" ⚠ 偏高，建议优化");
        sb.append("\n");
    }

    @Override
    public void visit(MarketingExpense marketing) {
        sb.append("    ").append(marketing.getDepartment())
          .append(": 渠道=").append(marketing.getChannel())
          .append(", 投入 ¥").append(marketing.getAmount());
        if (marketing.getAmount() > 50000) sb.append(" ⚠ 需评估ROI");
        sb.append("\n");
    }

    @Override
    public void visit(ServerExpense server) {
        sb.append("    ").append(server.getDepartment())
          .append(": 供应商=").append(server.getProvider())
          .append(", 费用 ¥").append(server.getAmount());
        sb.append(" (建议对比其他云厂商报价)\n");
    }

    @Override
    public String getReport() {
        return "  [CFO视角] 成本优化建议:\n" + sb;
    }
}

// ==================== 测试 ====================
public class VisitorDemo {

    public static void main(String[] args) {
        System.out.println("========== 访问者模式演示 ==========\n");

        // 构建公司的各项支出
        List<Expense> expenses = new ArrayList<>();
        expenses.add(new SalaryExpense("技术部", 500000, 15));
        expenses.add(new SalaryExpense("市场部", 200000, 8));
        expenses.add(new MarketingExpense("市场部", 80000, "抖音广告"));
        expenses.add(new MarketingExpense("市场部", 30000, "百度推广"));
        expenses.add(new ServerExpense("技术部", 60000, "阿里云"));

        // CEO看报表
        System.out.println("--- CEO审阅报表 ---");
        CEOVisitor ceo = new CEOVisitor();
        for (Expense expense : expenses) {
            expense.accept(ceo);
        }
        System.out.println(ceo.getReport());

        System.out.println();

        // CFO看报表
        System.out.println("--- CFO审阅报表 ---");
        CFOVisitor cfo = new CFOVisitor();
        for (Expense expense : expenses) {
            expense.accept(cfo);
        }
        System.out.println(cfo.getReport());

        System.out.println("【总结】");
        System.out.println("  同一份数据（支出列表），不同角色看到不同的分析结果；");
        System.out.println("  新增\"审计师视角\"只需加一个Visitor类，数据类不用改！");
    }
}
