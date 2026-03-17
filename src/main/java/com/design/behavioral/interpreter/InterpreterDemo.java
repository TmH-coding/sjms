package com.design.behavioral.interpreter;

/**
 * ============================================================
 * 解释器模式 (Interpreter Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   翻译官 —— 你说中文，老外说英文，
 *   翻译官把你的话"解释"成对方能懂的语言。
 *
 * 【生活场景】
 *   计算器 —— 输入 "3 + 5 * 2"，计算器会"解释"这个表达式，
 *   按照运算规则给出结果 13。
 *
 * 【核心思想】
 *   给定一个语言（如数学表达式、SQL、正则表达式），
 *   定义它的文法的一种表示，并定义一个解释器来解释这种语言中的句子。
 *
 * 【适用场景】
 *   - 数学表达式计算
 *   - 正则表达式引擎
 *   - SQL解析
 *   - Spring的SpEL表达式
 *   - 规则引擎
 *
 * 【优点】
 *   1. 容易改变和扩展文法
 *   2. 每条文法规则都是一个类，易于实现
 *
 * 【缺点】
 *   1. 复杂文法难以维护
 *   2. 性能一般
 * ============================================================
 */

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

// ==================== 场景：简易规则引擎（计算员工年终奖） ====================

// 抽象表达式
interface Expression {
    int interpret(Map<String, Integer> context);
    String explain(); // 用于输出表达式说明
}

// 终结符表达式：变量（从上下文中取值）
class VariableExpression implements Expression {
    private String name;

    public VariableExpression(String name) {
        this.name = name;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return context.getOrDefault(name, 0);
    }

    @Override
    public String explain() { return name; }
}

// 终结符表达式：常量
class NumberExpression implements Expression {
    private int number;

    public NumberExpression(int number) {
        this.number = number;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return number;
    }

    @Override
    public String explain() { return String.valueOf(number); }
}

// 非终结符表达式：加法
class AddExpression implements Expression {
    private Expression left;
    private Expression right;

    public AddExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return left.interpret(context) + right.interpret(context);
    }

    @Override
    public String explain() { return "(" + left.explain() + " + " + right.explain() + ")"; }
}

// 非终结符表达式：乘法
class MultiplyExpression implements Expression {
    private Expression left;
    private Expression right;

    public MultiplyExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return left.interpret(context) * right.interpret(context);
    }

    @Override
    public String explain() { return "(" + left.explain() + " * " + right.explain() + ")"; }
}

// 非终结符表达式：比较（大于）
class GreaterThanExpression implements Expression {
    private Expression left;
    private Expression right;

    public GreaterThanExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return left.interpret(context) > right.interpret(context) ? 1 : 0;
    }

    @Override
    public String explain() { return "(" + left.explain() + " > " + right.explain() + ")"; }
}

// 非终结符表达式：三元条件
class IfExpression implements Expression {
    private Expression condition;
    private Expression thenExpr;
    private Expression elseExpr;

    public IfExpression(Expression condition, Expression thenExpr, Expression elseExpr) {
        this.condition = condition;
        this.thenExpr = thenExpr;
        this.elseExpr = elseExpr;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return condition.interpret(context) != 0
                ? thenExpr.interpret(context)
                : elseExpr.interpret(context);
    }

    @Override
    public String explain() {
        return "IF " + condition.explain()
                + " THEN " + thenExpr.explain()
                + " ELSE " + elseExpr.explain();
    }
}

// ==================== 测试 ====================
public class InterpreterDemo {

    public static void main(String[] args) {
        System.out.println("========== 解释器模式演示 ==========\n");

        System.out.println("--- 场景：年终奖计算规则引擎 ---\n");

        // 规则：年终奖 = 基本工资 * 绩效系数
        // 如果工龄 > 5 年，额外加 10000
        // 公式: IF (工龄 > 5) THEN (基本工资 * 绩效系数 + 10000) ELSE (基本工资 * 绩效系数)

        // 构建表达式树
        Expression salary = new VariableExpression("基本工资");
        Expression performance = new VariableExpression("绩效系数");
        Expression years = new VariableExpression("工龄");

        Expression baseBonus = new MultiplyExpression(salary, performance);
        Expression seniorBonus = new AddExpression(baseBonus, new NumberExpression(10000));
        Expression isSenior = new GreaterThanExpression(years, new NumberExpression(5));

        Expression bonusRule = new IfExpression(isSenior, seniorBonus, baseBonus);

        System.out.println("  计算规则: " + bonusRule.explain());
        System.out.println();

        // 员工1：张三，工龄8年
        System.out.println("--- 计算张三的年终奖 ---");
        Map<String, Integer> zhangsan = new HashMap<>();
        zhangsan.put("基本工资", 20000);
        zhangsan.put("绩效系数", 3);
        zhangsan.put("工龄", 8);
        System.out.println("  基本工资=20000, 绩效系数=3, 工龄=8年");
        System.out.println("  年终奖 = " + bonusRule.interpret(zhangsan) + " 元");
        System.out.println("  （20000 * 3 + 10000 = 70000，因为工龄>5有额外奖金）");

        System.out.println();

        // 员工2：李四，工龄3年
        System.out.println("--- 计算李四的年终奖 ---");
        Map<String, Integer> lisi = new HashMap<>();
        lisi.put("基本工资", 15000);
        lisi.put("绩效系数", 2);
        lisi.put("工龄", 3);
        System.out.println("  基本工资=15000, 绩效系数=2, 工龄=3年");
        System.out.println("  年终奖 = " + bonusRule.interpret(lisi) + " 元");
        System.out.println("  （15000 * 2 = 30000，工龄不足5年没有额外奖金）");

        System.out.println();

        // 简单表达式演示
        System.out.println("--- 简单数学表达式: (a + b) * c ---");
        Expression a = new VariableExpression("a");
        Expression b = new VariableExpression("b");
        Expression c = new VariableExpression("c");
        Expression expr = new MultiplyExpression(new AddExpression(a, b), c);
        System.out.println("  表达式: " + expr.explain());

        Map<String, Integer> vars = new HashMap<>();
        vars.put("a", 3);
        vars.put("b", 5);
        vars.put("c", 2);
        System.out.println("  当 a=3, b=5, c=2 时，结果 = " + expr.interpret(vars));

        System.out.println("\n【总结】");
        System.out.println("  解释器模式把规则\"翻译\"成可执行的对象树；");
        System.out.println("  Spring的SpEL、MyBatis的动态SQL底层都有解释器的影子；");
        System.out.println("  适合简单规则，复杂的建议用规则引擎（如Drools）。");
    }
}
