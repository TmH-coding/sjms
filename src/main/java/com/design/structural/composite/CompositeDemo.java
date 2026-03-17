package com.design.structural.composite;

/**
 * ============================================================
 * 组合模式 (Composite Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   文件夹 —— 文件夹里可以放文件，也可以放文件夹，
 *   文件夹和文件用同样的方式操作（删除、移动、查看大小）。
 *
 * 【生活场景】
 *   公司组织架构 —— 公司下面有部门，部门下面有小组，小组下面有员工。
 *   不管是部门还是员工，都可以统计工资、打印信息。
 *
 * 【核心思想】
 *   将对象组合成树形结构来表示"部分-整体"的层次关系。
 *   让客户端对单个对象和组合对象的使用具有一致性。
 *
 * 【适用场景】
 *   - 文件系统（文件/文件夹）
 *   - 菜单系统（菜单/子菜单/菜单项）
 *   - 组织架构（公司/部门/员工）
 *   - XML/HTML的DOM树
 *
 * 【优点】
 *   1. 统一处理单个对象和组合对象
 *   2. 容易扩展，新增节点类型很方便
 *
 * 【缺点】
 *   1. 设计比较抽象
 * ============================================================
 */

import java.util.ArrayList;
import java.util.List;

// ==================== 场景：公司组织架构 ====================

// 组件抽象（叶子和容器的统一接口）
abstract class OrganizationComponent {
    protected String name;
    protected String position;
    protected double salary;

    public OrganizationComponent(String name, String position, double salary) {
        this.name = name;
        this.position = position;
        this.salary = salary;
    }

    // 统一操作
    public abstract void display(int depth);
    public abstract double getTotalSalary();
    public abstract int getEmployeeCount();

    // 容器操作（叶子可以不实现）
    public void add(OrganizationComponent component) {
        throw new UnsupportedOperationException("不支持添加操作");
    }

    public void remove(OrganizationComponent component) {
        throw new UnsupportedOperationException("不支持删除操作");
    }

    // 辅助方法：缩进
    protected String indent(int depth) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            sb.append("  │");
        }
        return sb.toString();
    }
}

// 叶子节点：员工
class Employee extends OrganizationComponent {

    public Employee(String name, String position, double salary) {
        super(name, position, salary);
    }

    @Override
    public void display(int depth) {
        System.out.println(indent(depth) + "  ├─ " + position + ": " + name
                + " (月薪: ¥" + salary + ")");
    }

    @Override
    public double getTotalSalary() {
        return salary;
    }

    @Override
    public int getEmployeeCount() {
        return 1;
    }
}

// 容器节点：部门
class Department extends OrganizationComponent {
    private List<OrganizationComponent> children = new ArrayList<>();

    public Department(String name, String position, double salary) {
        super(name, position, salary);
    }

    @Override
    public void add(OrganizationComponent component) {
        children.add(component);
    }

    @Override
    public void remove(OrganizationComponent component) {
        children.remove(component);
    }

    @Override
    public void display(int depth) {
        System.out.println(indent(depth) + "  ┌─【" + name + "】" + position
                + " (月薪: ¥" + salary + ")");
        for (OrganizationComponent child : children) {
            child.display(depth + 1);
        }
    }

    @Override
    public double getTotalSalary() {
        double total = salary; // 部门领导自己的工资
        for (OrganizationComponent child : children) {
            total += child.getTotalSalary();
        }
        return total;
    }

    @Override
    public int getEmployeeCount() {
        int count = 1; // 自己
        for (OrganizationComponent child : children) {
            count += child.getEmployeeCount();
        }
        return count;
    }
}

// ==================== 测试 ====================
public class CompositeDemo {

    public static void main(String[] args) {
        System.out.println("========== 组合模式演示 ==========\n");

        // 构建公司组织架构树
        Department company = new Department("ABC科技有限公司", "CEO-王大明", 100000);

        // 技术部
        Department techDept = new Department("技术部", "技术总监-李技术", 50000);
        Department backendTeam = new Department("后端组", "后端组长-赵后端", 30000);
        backendTeam.add(new Employee("张三", "高级Java开发", 25000));
        backendTeam.add(new Employee("李四", "Java开发", 18000));
        backendTeam.add(new Employee("王五", "Java开发", 16000));

        Department frontendTeam = new Department("前端组", "前端组长-钱前端", 28000);
        frontendTeam.add(new Employee("赵六", "前端开发", 20000));
        frontendTeam.add(new Employee("孙七", "前端开发", 17000));

        techDept.add(backendTeam);
        techDept.add(frontendTeam);

        // 市场部
        Department marketDept = new Department("市场部", "市场总监-周市场", 45000);
        marketDept.add(new Employee("吴八", "市场经理", 22000));
        marketDept.add(new Employee("郑九", "市场专员", 12000));

        company.add(techDept);
        company.add(marketDept);

        // 展示整个组织架构
        System.out.println("--- 公司组织架构 ---");
        company.display(0);

        System.out.println();

        // 统一操作：不管是整个公司、一个部门还是一个员工，调用方式都一样！
        System.out.println("--- 薪资统计 ---");
        System.out.println("  整个公司: " + company.getEmployeeCount() + "人, 月薪总计 ¥" + company.getTotalSalary());
        System.out.println("  技术部:   " + techDept.getEmployeeCount() + "人, 月薪总计 ¥" + techDept.getTotalSalary());
        System.out.println("  后端组:   " + backendTeam.getEmployeeCount() + "人, 月薪总计 ¥" + backendTeam.getTotalSalary());
        System.out.println("  市场部:   " + marketDept.getEmployeeCount() + "人, 月薪总计 ¥" + marketDept.getTotalSalary());

        System.out.println("\n【总结】不管是公司、部门还是员工，统计方法调用方式完全一样！");
        System.out.println("  这就是组合模式的威力：统一处理个体和整体。");
    }
}
