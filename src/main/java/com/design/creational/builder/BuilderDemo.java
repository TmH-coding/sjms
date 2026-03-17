package com.design.creational.builder;

/**
 * ============================================================
 * 建造者模式 (Builder Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   去Subway点餐，面包选全麦的，肉选鸡肉，蔬菜加生菜和番茄，酱选蜂蜜芥末……
 *   一步步选，最后"出餐"，你就拿到了专属三明治。
 *
 * 【生活场景】
 *   组装电脑 —— CPU选i7，显卡选RTX4090，内存选32G，硬盘选1T SSD……
 *   你可以按需选配，最后一键组装出你要的电脑。
 *
 * 【核心思想】
 *   将一个复杂对象的构建过程和它的表示分离，
 *   使得同样的构建过程可以创建不同的对象。
 *
 * 【适用场景】
 *   - 构造参数超多的对象（避免几十个参数的构造方法）
 *   - MyBatis的SqlSessionFactoryBuilder
 *   - StringBuilder 本身就是建造者模式
 *   - Lombok的 @Builder 注解
 *
 * 【优点】
 *   1. 链式调用，代码可读性强
 *   2. 可以按需设置参数，不设置的用默认值
 *   3. 构建过程清晰，一步步来
 *
 * 【缺点】
 *   1. 代码量会增多（多了一个Builder类）
 * ============================================================
 */

// ==================== 场景：组装电脑 ====================

class Computer {
    // 必选配置
    private String cpu;
    private String memory;

    // 可选配置
    private String gpu;
    private String ssd;
    private String hdd;
    private String cooler;
    private String powerSupply;
    private String pcCase;

    // 私有构造方法，只能通过Builder创建
    private Computer(Builder builder) {
        this.cpu = builder.cpu;
        this.memory = builder.memory;
        this.gpu = builder.gpu;
        this.ssd = builder.ssd;
        this.hdd = builder.hdd;
        this.cooler = builder.cooler;
        this.powerSupply = builder.powerSupply;
        this.pcCase = builder.pcCase;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  ┌──────── 电脑配置单 ────────┐\n");
        sb.append("  │ CPU:    ").append(cpu).append("\n");
        sb.append("  │ 内存:   ").append(memory).append("\n");
        if (gpu != null) sb.append("  │ 显卡:   ").append(gpu).append("\n");
        if (ssd != null) sb.append("  │ 固态:   ").append(ssd).append("\n");
        if (hdd != null) sb.append("  │ 机械:   ").append(hdd).append("\n");
        if (cooler != null) sb.append("  │ 散热:   ").append(cooler).append("\n");
        if (powerSupply != null) sb.append("  │ 电源:   ").append(powerSupply).append("\n");
        if (pcCase != null) sb.append("  │ 机箱:   ").append(pcCase).append("\n");
        sb.append("  └────────────────────────────┘");
        return sb.toString();
    }

    // ==================== 建造者（核心） ====================
    public static class Builder {
        // 必选
        private String cpu;
        private String memory;

        // 可选（给默认值）
        private String gpu = null;
        private String ssd = null;
        private String hdd = null;
        private String cooler = "原装散热器";
        private String powerSupply = "500W电源";
        private String pcCase = "普通机箱";

        // 必选参数通过构造方法传入
        public Builder(String cpu, String memory) {
            this.cpu = cpu;
            this.memory = memory;
        }

        // 以下都是可选参数，链式调用，每个方法返回 this
        public Builder gpu(String gpu) {
            this.gpu = gpu;
            return this;
        }

        public Builder ssd(String ssd) {
            this.ssd = ssd;
            return this;
        }

        public Builder hdd(String hdd) {
            this.hdd = hdd;
            return this;
        }

        public Builder cooler(String cooler) {
            this.cooler = cooler;
            return this;
        }

        public Builder powerSupply(String powerSupply) {
            this.powerSupply = powerSupply;
            return this;
        }

        public Builder pcCase(String pcCase) {
            this.pcCase = pcCase;
            return this;
        }

        // 最后一步：build() 返回最终对象
        public Computer build() {
            return new Computer(this);
        }
    }
}

// ==================== 测试 ====================
public class BuilderDemo {

    public static void main(String[] args) {
        System.out.println("========== 建造者模式演示 ==========\n");

        // 场景1：办公电脑（只需要基本配置）
        System.out.println("--- 组装办公电脑（基础配置） ---");
        Computer officePC = new Computer.Builder("Intel i5-13400", "16GB DDR4")
                .ssd("256GB SSD")
                .build();
        System.out.println(officePC);

        System.out.println();

        // 场景2：游戏电脑（高配，样样都要好的）
        System.out.println("--- 组装游戏电脑（豪华配置） ---");
        Computer gamingPC = new Computer.Builder("Intel i9-14900K", "64GB DDR5")
                .gpu("RTX 4090 24G")
                .ssd("2TB NVMe SSD")
                .hdd("4TB HDD")
                .cooler("360水冷散热")
                .powerSupply("1000W白金电源")
                .pcCase("全塔RGB机箱")
                .build();
        System.out.println(gamingPC);

        System.out.println();

        // 场景3：开发电脑（大内存，大硬盘）
        System.out.println("--- 组装开发电脑（实用配置） ---");
        Computer devPC = new Computer.Builder("AMD Ryzen 7 7800X", "32GB DDR5")
                .ssd("1TB NVMe SSD")
                .gpu("RTX 4060 8G")
                .cooler("塔式风冷")
                .build();
        System.out.println(devPC);

        System.out.println("\n【总结】同样的构建流程，不同的参数组合，造出不同配置的电脑！");
        System.out.println("【对比】如果用构造方法，你得写: new Computer(cpu, mem, gpu, ssd, hdd, cooler, power, case)");
        System.out.println("       参数太多，根本记不住哪个是哪个。Builder 让每个参数都有名字，清清楚楚！");
    }
}
