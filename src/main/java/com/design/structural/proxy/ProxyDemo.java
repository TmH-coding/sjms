package com.design.structural.proxy;

/**
 * ============================================================
 * 代理模式 (Proxy Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   找房产中介 —— 你不直接找房东，中介帮你看房、谈价格、签合同。
 *   中介就是房东的代理。
 *
 * 【生活场景】
 *   明星经纪人 —— 找明星拍广告，你不能直接找明星，
 *   得先过经纪人这关。经纪人会帮明星筛选、谈价、安排档期。
 *
 * 【核心思想】
 *   为其他对象提供一种代理，以控制对这个对象的访问。
 *   代理对象和真实对象实现同一接口，在访问真实对象前后可以做额外处理。
 *
 * 【适用场景】
 *   - Spring AOP（代理模式的经典应用）
 *   - MyBatis Mapper接口（动态代理）
 *   - 远程代理（RPC调用）
 *   - 缓存代理、日志代理、权限代理
 *
 * 【优点】
 *   1. 不修改原有代码就能增强功能
 *   2. 控制对象的访问权限
 *
 * 【缺点】
 *   1. 增加了一层代理，性能略有损失
 * ============================================================
 */

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

// ==================== 场景：数据库操作增加日志和权限控制 ====================

// 接口
interface UserDao {
    void addUser(String name);
    String findUser(int id);
    void deleteUser(int id);
}

// 真实对象（真正干活的）
class UserDaoImpl implements UserDao {
    @Override
    public void addUser(String name) {
        System.out.println("    [数据库] INSERT INTO user(name) VALUES('" + name + "')");
    }

    @Override
    public String findUser(int id) {
        System.out.println("    [数据库] SELECT * FROM user WHERE id = " + id);
        return "用户" + id;
    }

    @Override
    public void deleteUser(int id) {
        System.out.println("    [数据库] DELETE FROM user WHERE id = " + id);
    }
}

// ============= 方式一：静态代理 =============
class UserDaoStaticProxy implements UserDao {
    private UserDao target; // 被代理的对象
    private String currentUser;

    public UserDaoStaticProxy(UserDao target, String currentUser) {
        this.target = target;
        this.currentUser = currentUser;
    }

    @Override
    public void addUser(String name) {
        logBefore("addUser");
        target.addUser(name);
        logAfter("addUser");
    }

    @Override
    public String findUser(int id) {
        logBefore("findUser");
        String result = target.findUser(id);
        logAfter("findUser");
        return result;
    }

    @Override
    public void deleteUser(int id) {
        // 权限检查！
        if (!"admin".equals(currentUser)) {
            System.out.println("    [代理-权限] 拒绝！用户 " + currentUser + " 没有删除权限！");
            return;
        }
        logBefore("deleteUser");
        target.deleteUser(id);
        logAfter("deleteUser");
    }

    private void logBefore(String method) {
        System.out.println("    [代理-日志] 操作人: " + currentUser + ", 调用: " + method);
    }

    private void logAfter(String method) {
        System.out.println("    [代理-日志] " + method + " 执行完成");
    }
}

// ============= 方式二：JDK动态代理（更灵活） =============
class DynamicProxyHandler implements InvocationHandler {
    private Object target;
    private String currentUser;

    public DynamicProxyHandler(Object target, String currentUser) {
        this.target = target;
        this.currentUser = currentUser;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String methodName = method.getName();

        // 权限拦截
        if ("deleteUser".equals(methodName) && !"admin".equals(currentUser)) {
            System.out.println("    [动态代理-权限] 拒绝！" + currentUser + " 无删除权限");
            return null;
        }

        // 前置增强
        long start = System.currentTimeMillis();
        System.out.println("    [动态代理-日志] >> " + currentUser + " 调用 " + methodName);

        // 调用真实方法
        Object result = method.invoke(target, args);

        // 后置增强
        long cost = System.currentTimeMillis() - start;
        System.out.println("    [动态代理-日志] << " + methodName + " 完成, 耗时: " + cost + "ms");

        return result;
    }

    @SuppressWarnings("unchecked")
    public static <T> T createProxy(T target, String currentUser) {
        return (T) Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                target.getClass().getInterfaces(),
                new DynamicProxyHandler(target, currentUser));
    }
}

// ==================== 测试 ====================
public class ProxyDemo {

    public static void main(String[] args) {
        System.out.println("========== 代理模式演示 ==========\n");

        UserDao realDao = new UserDaoImpl();

        // 方式一：静态代理
        System.out.println("===== 静态代理 =====\n");

        System.out.println("--- 普通用户操作 ---");
        UserDao proxyForUser = new UserDaoStaticProxy(realDao, "张三");
        proxyForUser.addUser("李四");
        System.out.println();
        proxyForUser.findUser(1);
        System.out.println();
        proxyForUser.deleteUser(1); // 会被拦截！

        System.out.println();

        System.out.println("--- 管理员操作 ---");
        UserDao proxyForAdmin = new UserDaoStaticProxy(realDao, "admin");
        proxyForAdmin.deleteUser(1); // 管理员可以删

        System.out.println("\n===== JDK动态代理 =====\n");

        System.out.println("--- 普通用户操作 ---");
        UserDao dynamicProxy = DynamicProxyHandler.createProxy(realDao, "王五");
        dynamicProxy.addUser("赵六");
        System.out.println();
        dynamicProxy.deleteUser(2); // 被拦截

        System.out.println();

        System.out.println("--- 管理员操作 ---");
        UserDao adminProxy = DynamicProxyHandler.createProxy(realDao, "admin");
        adminProxy.deleteUser(2); // 管理员可以

        System.out.println("\n【总结】");
        System.out.println("  代理模式在不修改原有代码的情况下增加了日志和权限控制；");
        System.out.println("  静态代理：简单直观，但每个接口都要写一个代理类；");
        System.out.println("  动态代理：更灵活，一个Handler通杀所有接口；");
        System.out.println("  Spring AOP 底层就是用动态代理实现的！");
    }
}
