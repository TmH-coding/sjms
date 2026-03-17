package com.design.creational.singleton;

/**
 * ============================================================
 * 单例模式 (Singleton Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   全公司只有一个打印机，谁要打印都得用这一台。
 *
 * 【生活场景】
 *   公司里的配置中心 —— 整个系统只需要一个配置管理器，
 *   所有模块读配置都从同一个地方读，避免配置不一致。
 *
 * 【核心思想】
 *   确保一个类只有一个实例，并提供一个全局访问点。
 *
 * 【适用场景】
 *   - 数据库连接池（只需要一个池子）
 *   - 日志管理器（统一写日志）
 *   - 配置中心（全局唯一配置）
 *   - Spring中的Bean默认就是单例的
 *
 * 【优点】
 *   1. 节省内存，避免重复创建对象
 *   2. 全局唯一，保证数据一致性
 *
 * 【缺点】
 *   1. 不好做单元测试（全局状态）
 *   2. 违反单一职责原则（管了太多事）
 * ============================================================
 */

// ==================== 方式一：饿汉式（最简单，推荐） ====================
// 类加载时就创建实例，简单粗暴，线程安全
class ConfigManagerEager {

    // 类加载时就创建好了，就像公司一开门打印机就摆好了
    private static final ConfigManagerEager INSTANCE = new ConfigManagerEager();

    private String appName = "我的应用";

    // 私有构造方法 —— 不让外面 new
    private ConfigManagerEager() {
        System.out.println("【饿汉式】配置管理器初始化了！");
    }

    // 全局唯一入口
    public static ConfigManagerEager getInstance() {
        return INSTANCE;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }
}

// ==================== 方式二：懒汉式 + 双重检查锁（面试常考） ====================
// 用到的时候才创建，节省资源
class ConfigManagerLazy {

    // volatile 防止指令重排序
    private static volatile ConfigManagerLazy INSTANCE;

    private String dbUrl = "jdbc:mysql://localhost:3306/mydb";

    private ConfigManagerLazy() {
        System.out.println("【懒汉式】配置管理器初始化了！");
    }

    public static ConfigManagerLazy getInstance() {
        if (INSTANCE == null) {                    // 第一次检查，避免不必要的加锁
            synchronized (ConfigManagerLazy.class) {
                if (INSTANCE == null) {            // 第二次检查，防止重复创建
                    INSTANCE = new ConfigManagerLazy();
                }
            }
        }
        return INSTANCE;
    }

    public String getDbUrl() {
        return dbUrl;
    }
}

// ==================== 方式三：静态内部类（最优雅，推荐） ====================
// 结合了饿汉式的线程安全和懒汉式的延迟加载
class ConfigManagerInnerClass {

    private String env = "production";

    private ConfigManagerInnerClass() {
        System.out.println("【静态内部类】配置管理器初始化了！");
    }

    // 静态内部类在被使用时才加载，天然线程安全
    private static class Holder {
        private static final ConfigManagerInnerClass INSTANCE = new ConfigManagerInnerClass();
    }

    public static ConfigManagerInnerClass getInstance() {
        return Holder.INSTANCE;
    }

    public String getEnv() {
        return env;
    }
}

// ==================== 方式四：枚举（最安全，防反射和序列化攻击） ====================
enum ConfigManagerEnum {
    INSTANCE;

    private String version = "1.0.0";

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}

// ==================== 测试 ====================
public class SingletonDemo {

    public static void main(String[] args) {
        System.out.println("========== 单例模式演示 ==========\n");

        // 1. 饿汉式
        System.out.println("--- 饿汉式 ---");
        ConfigManagerEager config1 = ConfigManagerEager.getInstance();
        ConfigManagerEager config2 = ConfigManagerEager.getInstance();
        System.out.println("两次获取是同一个对象吗？ " + (config1 == config2));
        System.out.println("应用名: " + config1.getAppName());

        System.out.println();

        // 2. 懒汉式
        System.out.println("--- 懒汉式（双重检查锁） ---");
        ConfigManagerLazy lazy1 = ConfigManagerLazy.getInstance();
        ConfigManagerLazy lazy2 = ConfigManagerLazy.getInstance();
        System.out.println("两次获取是同一个对象吗？ " + (lazy1 == lazy2));
        System.out.println("数据库URL: " + lazy1.getDbUrl());

        System.out.println();

        // 3. 静态内部类
        System.out.println("--- 静态内部类 ---");
        ConfigManagerInnerClass inner1 = ConfigManagerInnerClass.getInstance();
        ConfigManagerInnerClass inner2 = ConfigManagerInnerClass.getInstance();
        System.out.println("两次获取是同一个对象吗？ " + (inner1 == inner2));
        System.out.println("环境: " + inner1.getEnv());

        System.out.println();

        // 4. 枚举
        System.out.println("--- 枚举（最安全） ---");
        ConfigManagerEnum enum1 = ConfigManagerEnum.INSTANCE;
        ConfigManagerEnum enum2 = ConfigManagerEnum.INSTANCE;
        System.out.println("两次获取是同一个对象吗？ " + (enum1 == enum2));
        System.out.println("版本: " + enum1.getVersion());

        System.out.println("\n【总结】不管获取多少次，拿到的永远是同一个对象！");
    }
}
