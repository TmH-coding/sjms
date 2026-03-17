package com.design.creational.prototype;

/**
 * ============================================================
 * 原型模式 (Prototype Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   复印文件 —— 不用重新打字，直接复印一份就行。
 *
 * 【生活场景】
 *   简历投递 —— 你有一份基础简历，投不同公司时，
 *   复制一份，改改公司名和岗位，其他内容都一样。
 *
 * 【核心思想】
 *   用原型实例指定创建对象的种类，通过拷贝这个原型来创建新对象。
 *   说白了就是：克隆（clone）。
 *
 * 【适用场景】
 *   - 对象创建成本很高（比如需要查数据库、复杂计算）
 *   - 需要大量相似对象（游戏中的敌人、子弹）
 *   - Spring的 scope="prototype"
 *
 * 【优点】
 *   1. 性能好，直接内存拷贝，比 new 快
 *   2. 简化对象创建过程
 *
 * 【缺点】
 *   1. 深拷贝需要自己处理（对象里有对象）
 *   2. 需要实现 Cloneable 接口
 * ============================================================
 */

import java.util.ArrayList;
import java.util.List;

// ==================== 场景：简历投递 ====================

// 工作经历（用来演示深拷贝）
class WorkExperience implements Cloneable {
    private String company;
    private String position;
    private String duration;

    public WorkExperience(String company, String position, String duration) {
        this.company = company;
        this.position = position;
        this.duration = duration;
    }

    @Override
    protected WorkExperience clone() throws CloneNotSupportedException {
        return (WorkExperience) super.clone();
    }

    @Override
    public String toString() {
        return company + " | " + position + " | " + duration;
    }

    public void setCompany(String company) { this.company = company; }
    public void setPosition(String position) { this.position = position; }
}

// 简历类
class Resume implements Cloneable {
    private String name;
    private int age;
    private String education;
    private List<WorkExperience> experiences;

    public Resume(String name, int age, String education) {
        this.name = name;
        this.age = age;
        this.education = education;
        this.experiences = new ArrayList<>();
        System.out.println("  [创建] 正在创建简历对象（模拟耗时操作）...");
    }

    public void addExperience(WorkExperience exp) {
        experiences.add(exp);
    }

    // 浅拷贝（只拷贝基本类型和引用地址）
    @Override
    protected Resume clone() throws CloneNotSupportedException {
        System.out.println("  [克隆] 正在克隆简历（浅拷贝）...");
        return (Resume) super.clone();
    }

    // 深拷贝（连对象里的对象也拷贝一份）
    public Resume deepClone() throws CloneNotSupportedException {
        System.out.println("  [克隆] 正在克隆简历（深拷贝）...");
        Resume cloned = (Resume) super.clone();
        // 手动拷贝集合
        cloned.experiences = new ArrayList<>();
        for (WorkExperience exp : this.experiences) {
            cloned.experiences.add(exp.clone());
        }
        return cloned;
    }

    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  ┌──────── 简历 ────────┐\n");
        sb.append("  │ 姓名: ").append(name).append("\n");
        sb.append("  │ 年龄: ").append(age).append("\n");
        sb.append("  │ 学历: ").append(education).append("\n");
        sb.append("  │ 工作经历:\n");
        for (WorkExperience exp : experiences) {
            sb.append("  │   - ").append(exp).append("\n");
        }
        sb.append("  └──────────────────────┘");
        return sb.toString();
    }
}

// ==================== 测试 ====================
public class PrototypeDemo {

    public static void main(String[] args) throws CloneNotSupportedException {
        System.out.println("========== 原型模式演示 ==========\n");

        // 创建原型简历（耗时操作）
        System.out.println("--- 创建原型简历 ---");
        Resume prototype = new Resume("张三", 28, "本科");
        prototype.addExperience(new WorkExperience("阿里巴巴", "Java工程师", "2020-2022"));
        prototype.addExperience(new WorkExperience("腾讯", "高级Java工程师", "2022-2024"));
        System.out.println(prototype);

        System.out.println();

        // 浅拷贝演示
        System.out.println("--- 浅拷贝：投递字节跳动 ---");
        Resume resume1 = prototype.clone();
        resume1.setName("张三（投递字节跳动）");
        System.out.println(resume1);

        System.out.println();

        // 深拷贝演示
        System.out.println("--- 深拷贝：投递美团 ---");
        Resume resume2 = prototype.deepClone();
        resume2.setName("张三（投递美团）");
        System.out.println(resume2);

        System.out.println();

        // 再克隆一份
        System.out.println("--- 深拷贝：投递京东 ---");
        Resume resume3 = prototype.deepClone();
        resume3.setName("张三（投递京东）");
        System.out.println(resume3);

        System.out.println("\n【总结】");
        System.out.println("  - 创建原型对象：1次（耗时）");
        System.out.println("  - 克隆对象：3次（快速）");
        System.out.println("  - 如果每次都 new，就要创建4次，太慢了！");
        System.out.println("  - 原型模式通过克隆，大大提升了性能！");
    }
}
