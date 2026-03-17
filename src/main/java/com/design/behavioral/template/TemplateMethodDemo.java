package com.design.behavioral.template;

/**
 * ============================================================
 * 模板方法模式 (Template Method Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   做菜的套路 —— 第一步备菜，第二步热油，第三步炒菜，第四步装盘。
 *   步骤固定，但每道菜的具体做法不同。
 *
 * 【生活场景】
 *   面试流程 —— 每个公司面试都是：笔试->技术面->HR面->发offer。
 *   流程一样，但每轮考的内容不同。
 *
 * 【核心思想】
 *   在父类中定义算法的骨架（步骤顺序），将某些步骤的实现延迟到子类。
 *   让子类在不改变算法结构的情况下，重新定义某些步骤。
 *
 * 【适用场景】
 *   - Spring的JdbcTemplate
 *   - Servlet的HttpServlet（doGet/doPost）
 *   - JUnit的测试框架（setUp/test/tearDown）
 *   - 各种XxxTemplate
 *
 * 【优点】
 *   1. 代码复用，公共逻辑写在父类
 *   2. 流程控制在父类，子类只管具体实现
 *
 * 【缺点】
 *   1. 每个不同实现都要一个子类，类数量增多
 * ============================================================
 */

// ==================== 场景：面试流程 ====================

// 模板类：面试流程
abstract class InterviewProcess {

    // 模板方法：定义面试流程（final 不让子类改流程）
    public final void startInterview(String candidate) {
        System.out.println("  ┌─────────────────────────────────┐");
        System.out.println("  │ 候选人: " + candidate);
        System.out.println("  │ 面试公司: " + getCompanyName());
        System.out.println("  └─────────────────────────────────┘");

        // 步骤1：固定的 —— 签到
        checkIn(candidate);

        // 步骤2：子类实现 —— 笔试
        writtenExam(candidate);

        // 步骤3：子类实现 —— 技术面
        technicalInterview(candidate);

        // 步骤4：子类实现 —— HR面
        hrInterview(candidate);

        // 钩子方法：是否有加试环节
        if (needExtraRound()) {
            extraRound(candidate);
        }

        // 步骤5：固定的 —— 结束
        finish(candidate);
    }

    // 固定步骤（已实现）
    private void checkIn(String candidate) {
        System.out.println("  [签到] " + candidate + " 到达公司前台，领取访客卡");
    }

    private void finish(String candidate) {
        System.out.println("  [结束] 面试完成，请 " + candidate + " 回家等通知");
        System.out.println();
    }

    // 抽象步骤（子类必须实现）
    protected abstract String getCompanyName();
    protected abstract void writtenExam(String candidate);
    protected abstract void technicalInterview(String candidate);
    protected abstract void hrInterview(String candidate);

    // 钩子方法（子类可选覆盖，默认不加试）
    protected boolean needExtraRound() { return false; }
    protected void extraRound(String candidate) {}
}

// --- 阿里面试 ---
class AlibabaInterview extends InterviewProcess {
    @Override
    protected String getCompanyName() { return "阿里巴巴"; }

    @Override
    protected void writtenExam(String candidate) {
        System.out.println("  [笔试] 算法题：手写LRU缓存");
        System.out.println("  [笔试] 系统设计：设计一个秒杀系统");
    }

    @Override
    protected void technicalInterview(String candidate) {
        System.out.println("  [技术面] P7面试官提问：");
        System.out.println("    - JVM垃圾回收机制？");
        System.out.println("    - 分布式事务怎么处理？");
        System.out.println("    - 高并发场景下如何保证数据一致性？");
    }

    @Override
    protected void hrInterview(String candidate) {
        System.out.println("  [HR面] 为什么选择阿里？期望薪资？");
    }

    @Override
    protected boolean needExtraRound() { return true; }

    @Override
    protected void extraRound(String candidate) {
        System.out.println("  [加试] 交叉面：另一个部门的P8再面一轮");
    }
}

// --- 字节面试 ---
class ByteDanceInterview extends InterviewProcess {
    @Override
    protected String getCompanyName() { return "字节跳动"; }

    @Override
    protected void writtenExam(String candidate) {
        System.out.println("  [笔试] 算法题：反转链表、二叉树层序遍历");
    }

    @Override
    protected void technicalInterview(String candidate) {
        System.out.println("  [技术面] 面试官提问：");
        System.out.println("    - Redis为什么这么快？");
        System.out.println("    - MySQL索引原理？");
        System.out.println("    - 手撕：快速排序");
    }

    @Override
    protected void hrInterview(String candidate) {
        System.out.println("  [HR面] 职业规划？能接受加班吗？");
    }
    // 字节没有加试，不覆盖钩子方法
}

// --- 国企面试 ---
class StateOwnedInterview extends InterviewProcess {
    @Override
    protected String getCompanyName() { return "某国有银行"; }

    @Override
    protected void writtenExam(String candidate) {
        System.out.println("  [笔试] 行测 + 计算机基础 + 英语翻译");
    }

    @Override
    protected void technicalInterview(String candidate) {
        System.out.println("  [技术面] 面试官提问：");
        System.out.println("    - 介绍一下你的毕业设计？");
        System.out.println("    - 用过什么数据库？");
    }

    @Override
    protected void hrInterview(String candidate) {
        System.out.println("  [HR面] 家是哪里的？愿意加入党组织吗？");
    }
}

// ==================== 测试 ====================
public class TemplateMethodDemo {

    public static void main(String[] args) {
        System.out.println("========== 模板方法模式演示 ==========\n");

        System.out.println("====== 面试1：阿里巴巴（有加试环节）======");
        new AlibabaInterview().startInterview("张三");

        System.out.println("====== 面试2：字节跳动 ======");
        new ByteDanceInterview().startInterview("李四");

        System.out.println("====== 面试3：国有银行 ======");
        new StateOwnedInterview().startInterview("王五");

        System.out.println("【总结】");
        System.out.println("  流程都一样：签到->笔试->技术面->HR面->结束");
        System.out.println("  但每家公司的具体考题不同，由子类决定；");
        System.out.println("  阿里还有\"加试\"环节（钩子方法），其他公司没有；");
        System.out.println("  Spring的 JdbcTemplate、RedisTemplate 就是这个模式！");
    }
}
