package com.design.creational.abstractfactory;

/**
 * ============================================================
 * 抽象工厂模式 (Abstract Factory Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   你去宜家买家具，选了"北欧风格"，那沙发、桌子、椅子全给你配北欧风的。
 *   选了"中式风格"，就全给你配中式的。一整套一整套地出。
 *
 * 【生活场景】
 *   跨平台UI —— 你的APP要同时适配 Windows 和 Mac，
 *   选了Windows风格，按钮、输入框、弹窗就全是Windows样式的；
 *   选了Mac风格，就全是Mac样式的。保证风格统一。
 *
 * 【核心思想】
 *   提供一个创建一系列相关对象的接口，无需指定具体类。
 *   与工厂方法的区别：工厂方法生产一种产品，抽象工厂生产一整个产品族。
 *
 * 【适用场景】
 *   - 跨平台UI组件（不同系统的按钮、输入框风格不同）
 *   - 多数据库支持（MySQL全套 vs Oracle全套）
 *   - 不同主题的皮肤系统
 *
 * 【优点】
 *   1. 保证产品族的一致性（不会出现北欧沙发+中式桌子的混搭）
 *   2. 切换整套产品族很方便
 *
 * 【缺点】
 *   1. 新增产品种类（比如多一个"灯"）需要修改所有工厂接口
 * ============================================================
 */

// ==================== 场景：跨平台UI组件 ====================

// --- 产品接口 ---
interface Button {
    void render();
    void onClick();
}

interface TextField {
    void render();
    void inputText(String text);
}

interface Dialog {
    void show(String message);
}

// --- Windows 风格产品族 ---
class WindowsButton implements Button {
    @Override
    public void render() {
        System.out.println("  [Windows按钮] ┌──────────┐");
        System.out.println("  [Windows按钮] │  确  定  │");
        System.out.println("  [Windows按钮] └──────────┘");
    }

    @Override
    public void onClick() {
        System.out.println("  [Windows按钮] 触发Click事件！");
    }
}

class WindowsTextField implements TextField {
    @Override
    public void render() {
        System.out.println("  [Windows输入框] ┌────────────────────┐");
        System.out.println("  [Windows输入框] │                    │");
        System.out.println("  [Windows输入框] └────────────────────┘");
    }

    @Override
    public void inputText(String text) {
        System.out.println("  [Windows输入框] 输入了: " + text);
    }
}

class WindowsDialog implements Dialog {
    @Override
    public void show(String message) {
        System.out.println("  [Windows弹窗] ╔════════════════════════╗");
        System.out.println("  [Windows弹窗] ║  " + message);
        System.out.println("  [Windows弹窗] ║          [确定]        ║");
        System.out.println("  [Windows弹窗] ╚════════════════════════╝");
    }
}

// --- Mac 风格产品族 ---
class MacButton implements Button {
    @Override
    public void render() {
        System.out.println("  [Mac按钮]  (  确  定  )");
    }

    @Override
    public void onClick() {
        System.out.println("  [Mac按钮] 触发Click事件！");
    }
}

class MacTextField implements TextField {
    @Override
    public void render() {
        System.out.println("  [Mac输入框]  ⌈                    ⌉");
        System.out.println("  [Mac输入框]  ⌊____________________⌋");
    }

    @Override
    public void inputText(String text) {
        System.out.println("  [Mac输入框] 输入了: " + text);
    }
}

class MacDialog implements Dialog {
    @Override
    public void show(String message) {
        System.out.println("  [Mac弹窗] ╭────────────────────────╮");
        System.out.println("  [Mac弹窗] │  " + message);
        System.out.println("  [Mac弹窗] │        ( 好的 )        │");
        System.out.println("  [Mac弹窗] ╰────────────────────────╯");
    }
}

// --- 抽象工厂 ---
interface UIFactory {
    Button createButton();
    TextField createTextField();
    Dialog createDialog();
}

// --- 具体工厂 ---
class WindowsUIFactory implements UIFactory {
    @Override
    public Button createButton() { return new WindowsButton(); }

    @Override
    public TextField createTextField() { return new WindowsTextField(); }

    @Override
    public Dialog createDialog() { return new WindowsDialog(); }
}

class MacUIFactory implements UIFactory {
    @Override
    public Button createButton() { return new MacButton(); }

    @Override
    public TextField createTextField() { return new MacTextField(); }

    @Override
    public Dialog createDialog() { return new MacDialog(); }
}

// ==================== 测试 ====================
public class AbstractFactoryDemo {

    // 应用程序只依赖抽象工厂，不依赖具体平台
    static void buildLoginPage(UIFactory factory) {
        System.out.println("  >> 正在构建登录页面...");
        TextField usernameField = factory.createTextField();
        TextField passwordField = factory.createTextField();
        Button loginBtn = factory.createButton();
        Dialog dialog = factory.createDialog();

        System.out.println("  >> 渲染用户名输入框:");
        usernameField.render();
        usernameField.inputText("admin");

        System.out.println("  >> 渲染密码输入框:");
        passwordField.render();
        passwordField.inputText("******");

        System.out.println("  >> 渲染登录按钮:");
        loginBtn.render();
        loginBtn.onClick();

        System.out.println("  >> 显示弹窗:");
        dialog.show("登录成功！");
    }

    public static void main(String[] args) {
        System.out.println("========== 抽象工厂模式演示 ==========\n");

        // 模拟检测操作系统
        String os = "windows";

        UIFactory factory;
        if ("mac".equalsIgnoreCase(os)) {
            factory = new MacUIFactory();
        } else {
            factory = new WindowsUIFactory();
        }

        System.out.println("--- 当前平台: " + os.toUpperCase() + " ---");
        buildLoginPage(factory);

        System.out.println("\n--- 切换到 Mac 平台 ---");
        buildLoginPage(new MacUIFactory());

        System.out.println("\n【总结】换一个工厂，整套UI风格就全变了，而应用代码一行不用改！");
    }
}
