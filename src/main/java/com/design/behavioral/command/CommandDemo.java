package com.design.behavioral.command;

/**
 * ============================================================
 * 命令模式 (Command Pattern)
 * ============================================================
 *
 * 【一句话理解】
 *   餐厅点菜 —— 你把菜单写好交给服务员，服务员把菜单交给厨师。
 *   菜单就是"命令"，你不需要直接跟厨师说话。
 *
 * 【生活场景】
 *   遥控器 —— 按不同按钮执行不同操作（开灯/关灯/调亮度），
 *   而且遥控器不需要知道灯的具体型号和工作原理。
 *
 * 【核心思想】
 *   将请求封装为对象，使你可以用不同的请求对客户端参数化，
 *   支持请求排队、记录日志、撤销操作。
 *
 * 【适用场景】
 *   - 撤销/重做功能
 *   - 宏命令（一次执行多个操作）
 *   - 任务队列、异步执行
 *   - 事务管理
 *
 * 【优点】
 *   1. 解耦调用者和执行者
 *   2. 方便实现撤销/重做
 *   3. 可以组合命令（宏命令）
 *
 * 【缺点】
 *   1. 每个命令都要写一个类
 * ============================================================
 */

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

// ==================== 场景：文本编辑器（支持撤销/重做） ====================

// 接收者：真正干活的文本文档
class TextDocument {
    private StringBuilder content = new StringBuilder();

    public void insert(int position, String text) {
        content.insert(position, text);
    }

    public void delete(int position, int length) {
        content.delete(position, position + length);
    }

    public String getContent() {
        return content.toString();
    }

    public int length() {
        return content.length();
    }
}

// 命令接口
interface Command {
    void execute();
    void undo();
    String getDescription();
}

// 具体命令：输入文字
class InsertCommand implements Command {
    private TextDocument document;
    private int position;
    private String text;

    public InsertCommand(TextDocument document, int position, String text) {
        this.document = document;
        this.position = position;
        this.text = text;
    }

    @Override
    public void execute() {
        document.insert(position, text);
    }

    @Override
    public void undo() {
        document.delete(position, text.length());
    }

    @Override
    public String getDescription() {
        return "插入文字 '" + text + "' 在位置 " + position;
    }
}

// 具体命令：删除文字
class DeleteCommand implements Command {
    private TextDocument document;
    private int position;
    private int length;
    private String deletedText; // 保存被删除的内容，用于撤销

    public DeleteCommand(TextDocument document, int position, int length) {
        this.document = document;
        this.position = position;
        this.length = length;
    }

    @Override
    public void execute() {
        deletedText = document.getContent().substring(position, position + length);
        document.delete(position, length);
    }

    @Override
    public void undo() {
        document.insert(position, deletedText);
    }

    @Override
    public String getDescription() {
        return "删除 " + length + " 个字符在位置 " + position;
    }
}

// 调用者：编辑器（管理命令的执行和撤销）
class TextEditor {
    private TextDocument document = new TextDocument();
    private Stack<Command> undoStack = new Stack<>();
    private Stack<Command> redoStack = new Stack<>();

    public void executeCommand(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear(); // 执行新命令后清空重做栈
        System.out.println("  [执行] " + command.getDescription());
        System.out.println("  [内容] \"" + document.getContent() + "\"");
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            System.out.println("  [撤销] 没有可撤销的操作！");
            return;
        }
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        System.out.println("  [撤销] " + command.getDescription());
        System.out.println("  [内容] \"" + document.getContent() + "\"");
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            System.out.println("  [重做] 没有可重做的操作！");
            return;
        }
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        System.out.println("  [重做] " + command.getDescription());
        System.out.println("  [内容] \"" + document.getContent() + "\"");
    }

    public TextDocument getDocument() {
        return document;
    }
}

// ==================== 测试 ====================
public class CommandDemo {

    public static void main(String[] args) {
        System.out.println("========== 命令模式演示 ==========\n");

        TextEditor editor = new TextEditor();
        TextDocument doc = editor.getDocument();

        // 一步步输入
        System.out.println("--- 编写内容 ---");
        editor.executeCommand(new InsertCommand(doc, 0, "Hello"));
        editor.executeCommand(new InsertCommand(doc, 5, " World"));
        editor.executeCommand(new InsertCommand(doc, 11, "!"));
        editor.executeCommand(new InsertCommand(doc, 0, "Java "));

        System.out.println();

        // 删除操作
        System.out.println("--- 删除操作 ---");
        editor.executeCommand(new DeleteCommand(doc, 0, 5)); // 删除 "Java "

        System.out.println();

        // 撤销
        System.out.println("--- Ctrl+Z 撤销 ---");
        editor.undo(); // 撤销删除
        editor.undo(); // 撤销 "Java "
        editor.undo(); // 撤销 "!"

        System.out.println();

        // 重做
        System.out.println("--- Ctrl+Y 重做 ---");
        editor.redo(); // 重做 "!"

        System.out.println("\n【总结】");
        System.out.println("  命令模式把每个操作封装成对象，可以保存、撤销、重做；");
        System.out.println("  Word、IDE的撤销功能就是这么实现的！");
    }
}
