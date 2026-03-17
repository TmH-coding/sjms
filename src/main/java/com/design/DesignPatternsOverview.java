package com.design;

/**
 * ╔═══════════════════════════════════════════════════════════════════════╗
 * ║                    23种设计模式 - 场景案例大全                          ║
 * ║                    Design Patterns with Scenarios                     ║
 * ╚═══════════════════════════════════════════════════════════════════════╝
 *
 * 项目结构说明：每个设计模式都有一个独立的 XxxDemo.java 文件，
 * 包含完整的【场景案例 + 通俗讲解 + 可运行代码】，直接运行 main 方法即可。
 *
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │                    一、创建型模式（5个）                               │
 * │                    如何高效地创建对象                                   │
 * ├───────────┬──────────────────┬──────────────────────────────────────┤
 * │  模式       │  一句话理解       │  生活类比                            │
 * ├───────────┼──────────────────┼──────────────────────────────────────┤
 * │ 单例模式    │ 全公司只有一台打印机 │ 配置中心、连接池、Spring Bean       │
 * │ 工厂方法    │ 奶茶店点单         │ 支付方式（微信/支付宝/银行卡）        │
 * │ 抽象工厂    │ 宜家选风格全套配   │ 跨平台UI（Windows/Mac整套组件）       │
 * │ 建造者模式  │ Subway点餐自选     │ 组装电脑（CPU/内存/显卡按需选配）     │
 * │ 原型模式    │ 复印文件           │ 简历投递（复制一份改改就好）           │
 * └───────────┴──────────────────┴──────────────────────────────────────┘
 *
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │                    二、结构型模式（7个）                               │
 * │                    如何将类和对象组合成更大的结构                       │
 * ├───────────┬──────────────────┬──────────────────────────────────────┤
 * │  模式       │  一句话理解       │  生活类比                            │
 * ├───────────┼──────────────────┼──────────────────────────────────────┤
 * │ 适配器模式  │ 充电转换头         │ 新旧支付SDK对接                      │
 * │ 桥接模式    │ 手机和充电器分开卖  │ 消息类型 × 发送渠道自由组合          │
 * │ 组合模式    │ 文件夹套文件夹     │ 公司组织架构（部门/员工统一操作）      │
 * │ 装饰器模式  │ 煎饼果子加料       │ 煎饼+鸡蛋+烤肠+芝士一层层加          │
 * │ 外观模式    │ 一键启动汽车       │ 网购一键下单（背后5个子系统协作）      │
 * │ 享元模式    │ 共享单车           │ 围棋棋子复用（黑白只要两个对象）       │
 * │ 代理模式    │ 房产中介           │ 数据库操作加日志和权限控制              │
 * └───────────┴──────────────────┴──────────────────────────────────────┘
 *
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │                    三、行为型模式（11个）                              │
 * │                    对象之间如何通信和分配职责                           │
 * ├───────────┬──────────────────┬──────────────────────────────────────┤
 * │  模式       │  一句话理解       │  生活类比                            │
 * ├───────────┼──────────────────┼──────────────────────────────────────┤
 * │ 责任链模式  │ 公司审批流程       │ 报销审批（组长->经理->总监->CEO）     │
 * │ 命令模式    │ 餐厅下单菜单       │ 文本编辑器（支持撤销/重做）            │
 * │ 迭代器模式  │ 遥控器换台         │ 班级花名册（多种遍历方式）             │
 * │ 中介者模式  │ 机场塔台           │ 微信群聊天（不用一对一私聊）           │
 * │ 备忘录模式  │ 游戏存档           │ RPG游戏存档/读档系统                  │
 * │ 观察者模式  │ 关注公众号         │ 电商降价提醒（订阅/推送）              │
 * │ 状态模式    │ 交通信号灯         │ 电商订单状态机（待支付->已发货...）    │
 * │ 策略模式    │ 导航选路线         │ 电商促销（打折/满减/会员价）           │
 * │ 模板方法    │ 做菜的套路         │ 面试流程（阿里/字节/国企）             │
 * │ 访问者模式  │ 体检不同科室       │ 财务报表（CEO/CFO看不同内容）         │
 * │ 解释器模式  │ 翻译官             │ 年终奖规则引擎（表达式计算）           │
 * └───────────┴──────────────────┴──────────────────────────────────────┘
 *
 * 【如何运行】
 *   每个模式对应一个 XxxDemo.java 文件，都有 main 方法，直接运行即可。
 *   例如：运行 SingletonDemo.java 可以看到单例模式的完整演示。
 *
 * 【设计模式六大原则】
 *   1. 单一职责原则（SRP）—— 一个类只负责一件事
 *   2. 开闭原则（OCP）—— 对扩展开放，对修改关闭
 *   3. 里氏替换原则（LSP）—— 子类能替代父类使用
 *   4. 接口隔离原则（ISP）—— 接口要小而专，不要大而全
 *   5. 依赖倒置原则（DIP）—— 依赖抽象而不是具体实现
 *   6. 迪米特法则（LoD）—— 最少知识原则，少跟陌生人说话
 */
public class DesignPatternsOverview {
    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║   23种设计模式 - 场景案例大全         ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println();
        System.out.println("创建型模式（5个）:");
        System.out.println("  1.  单例模式     - creational/singleton/SingletonDemo.java");
        System.out.println("  2.  工厂方法模式 - creational/factory/FactoryMethodDemo.java");
        System.out.println("  3.  抽象工厂模式 - creational/abstractfactory/AbstractFactoryDemo.java");
        System.out.println("  4.  建造者模式   - creational/builder/BuilderDemo.java");
        System.out.println("  5.  原型模式     - creational/prototype/PrototypeDemo.java");
        System.out.println();
        System.out.println("结构型模式（7个）:");
        System.out.println("  6.  适配器模式   - structural/adapter/AdapterDemo.java");
        System.out.println("  7.  桥接模式     - structural/bridge/BridgeDemo.java");
        System.out.println("  8.  组合模式     - structural/composite/CompositeDemo.java");
        System.out.println("  9.  装饰器模式   - structural/decorator/DecoratorDemo.java");
        System.out.println("  10. 外观模式     - structural/facade/FacadeDemo.java");
        System.out.println("  11. 享元模式     - structural/flyweight/FlyweightDemo.java");
        System.out.println("  12. 代理模式     - structural/proxy/ProxyDemo.java");
        System.out.println();
        System.out.println("行为型模式（11个）:");
        System.out.println("  13. 责任链模式   - behavioral/chain/ChainDemo.java");
        System.out.println("  14. 命令模式     - behavioral/command/CommandDemo.java");
        System.out.println("  15. 迭代器模式   - behavioral/iterator/IteratorDemo.java");
        System.out.println("  16. 中介者模式   - behavioral/mediator/MediatorDemo.java");
        System.out.println("  17. 备忘录模式   - behavioral/memento/MementoDemo.java");
        System.out.println("  18. 观察者模式   - behavioral/observer/ObserverDemo.java");
        System.out.println("  19. 状态模式     - behavioral/state/StateDemo.java");
        System.out.println("  20. 策略模式     - behavioral/strategy/StrategyDemo.java");
        System.out.println("  21. 模板方法模式 - behavioral/template/TemplateMethodDemo.java");
        System.out.println("  22. 访问者模式   - behavioral/visitor/VisitorDemo.java");
        System.out.println("  23. 解释器模式   - behavioral/interpreter/InterpreterDemo.java");
        System.out.println();
        System.out.println("每个文件都包含：通俗讲解 + 真实场景 + 可运行Demo");
        System.out.println("直接运行对应的 main 方法即可查看效果！");
    }
}
