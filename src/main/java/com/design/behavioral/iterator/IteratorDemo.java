package com.design.behavioral.iterator;

/**
 * ============================================================
 * 迭代器模式 (Iterator Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   电视遥控器换台 —— 你按"下一个"就跳到下一个频道，
 *   不需要知道频道列表是怎么存储的。
 *
 * 【生活场景】
 *   翻书 —— 你只需要"翻到下一页"，
 *   不需要关心这本书是装订的、活页的还是电子的。
 *
 * 【核心思想】
 *   提供一种方法顺序访问集合中的元素，而不暴露集合的内部结构。
 *
 * 【适用场景】
 *   - Java 的 Iterator 接口
 *   - for-each 循环底层就是迭代器
 *   - 不同数据结构（数组、链表、树）提供统一的遍历方式
 *
 * 【优点】
 *   1. 统一遍历接口，不管内部结构是什么
 *   2. 可以有多种遍历方式
 *
 * 【缺点】
 *   1. 简单集合用迭代器有点大材小用
 * ============================================================
 */

// ==================== 场景：自定义班级花名册（支持多种遍历方式） ====================

// 学生类
class Student {
    private String name;
    private int score;
    private String gender;

    public Student(String name, int score, String gender) {
        this.name = name;
        this.score = score;
        this.gender = gender;
    }

    public String getName() { return name; }
    public int getScore() { return score; }
    public String getGender() { return gender; }

    @Override
    public String toString() {
        return name + "(成绩:" + score + ", " + gender + ")";
    }
}

// 迭代器接口
interface StudentIterator {
    boolean hasNext();
    Student next();
    void reset();
}

// 集合接口
interface StudentCollection {
    void addStudent(Student student);
    StudentIterator createIterator();                  // 正常遍历
    StudentIterator createScoreDescIterator();         // 按成绩降序
    StudentIterator createFilterIterator(String gender); // 按性别过滤
}

// 具体集合
class ClassRoom implements StudentCollection {
    private Student[] students = new Student[50];
    private int count = 0;

    @Override
    public void addStudent(Student student) {
        students[count++] = student;
    }

    // 正常迭代器
    @Override
    public StudentIterator createIterator() {
        return new NormalIterator();
    }

    // 成绩降序迭代器
    @Override
    public StudentIterator createScoreDescIterator() {
        return new ScoreDescIterator();
    }

    // 性别过滤迭代器
    @Override
    public StudentIterator createFilterIterator(String gender) {
        return new GenderFilterIterator(gender);
    }

    // --- 迭代器实现（内部类，可以访问外部类的私有成员）---
    private class NormalIterator implements StudentIterator {
        private int cursor = 0;

        @Override
        public boolean hasNext() { return cursor < count; }

        @Override
        public Student next() { return students[cursor++]; }

        @Override
        public void reset() { cursor = 0; }
    }

    private class ScoreDescIterator implements StudentIterator {
        private Student[] sorted;
        private int cursor = 0;

        ScoreDescIterator() {
            sorted = new Student[count];
            System.arraycopy(students, 0, sorted, 0, count);
            // 简单冒泡排序
            for (int i = 0; i < count - 1; i++) {
                for (int j = 0; j < count - 1 - i; j++) {
                    if (sorted[j].getScore() < sorted[j + 1].getScore()) {
                        Student temp = sorted[j];
                        sorted[j] = sorted[j + 1];
                        sorted[j + 1] = temp;
                    }
                }
            }
        }

        @Override
        public boolean hasNext() { return cursor < count; }

        @Override
        public Student next() { return sorted[cursor++]; }

        @Override
        public void reset() { cursor = 0; }
    }

    private class GenderFilterIterator implements StudentIterator {
        private String gender;
        private int cursor = 0;

        GenderFilterIterator(String gender) {
            this.gender = gender;
        }

        @Override
        public boolean hasNext() {
            while (cursor < count) {
                if (students[cursor].getGender().equals(gender)) return true;
                cursor++;
            }
            return false;
        }

        @Override
        public Student next() { return students[cursor++]; }

        @Override
        public void reset() { cursor = 0; }
    }
}

// ==================== 测试 ====================
public class IteratorDemo {

    static void printAll(String title, StudentIterator iterator) {
        System.out.println("  " + title + ":");
        int index = 1;
        while (iterator.hasNext()) {
            System.out.println("    " + index + ". " + iterator.next());
            index++;
        }
    }

    public static void main(String[] args) {
        System.out.println("========== 迭代器模式演示 ==========\n");

        ClassRoom classRoom = new ClassRoom();
        classRoom.addStudent(new Student("张三", 85, "男"));
        classRoom.addStudent(new Student("李四", 92, "女"));
        classRoom.addStudent(new Student("王五", 78, "男"));
        classRoom.addStudent(new Student("赵六", 95, "女"));
        classRoom.addStudent(new Student("孙七", 88, "男"));
        classRoom.addStudent(new Student("钱八", 90, "女"));

        // 三种遍历方式，集合内部结构完全不暴露
        System.out.println("--- 按入学顺序遍历 ---");
        printAll("花名册", classRoom.createIterator());

        System.out.println();

        System.out.println("--- 按成绩从高到低 ---");
        printAll("成绩排名", classRoom.createScoreDescIterator());

        System.out.println();

        System.out.println("--- 只看女生 ---");
        printAll("女生名单", classRoom.createFilterIterator("女"));

        System.out.println();

        System.out.println("--- 只看男生 ---");
        printAll("男生名单", classRoom.createFilterIterator("男"));

        System.out.println("\n【总结】");
        System.out.println("  不管底层是数组还是链表，遍历方式都是 hasNext()+next()；");
        System.out.println("  同一个集合可以提供多种迭代器：正序、排序、过滤......");
        System.out.println("  Java的 for-each 底层就是调用 Iterator！");
    }
}
