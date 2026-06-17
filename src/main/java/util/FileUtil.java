package util; // 声明当前代码位于 util 包（工具文件夹）中

import java.io.File;                 // 导入 Java 内置的 File 类，用于在代码中代表硬盘上的一个文件或文件夹
import java.io.FileInputStream;      // 导入文件输入流，用于以字节为单位读取文件内容
import java.io.FileOutputStream;     // 导入文件输出流，用于以字节为单位写入文件内容
import java.io.IOException;          // 导入输入输出异常类，处理读写文件时可能发生的各种硬件/权限错误
import java.io.ObjectInputStream;    // 导入对象输入流，用于把文件中的二进制字节反序列化为 Java 对象（“解冻”对象）
import java.io.ObjectOutputStream;   // 导入对象输出流，用于把 Java 对象序列化为二进制字节写入文件（“冷冻”对象）
import java.util.ArrayList;         // 导入动态数组类，用来存储长度可变的数据列表
import java.util.List;              // 导入列表接口，是 ArrayList 的规范抽象

/**
 * 本地数据持久化工具类
 * 
 * 为什么需要持久化？
 * 在通常情况下，程序运行时的变量和数据都保存在“内存”中。一旦程序关闭，内存中的数据就会全部丢失。
 * 为了让数据长久保存，我们需要把内存中的对象写入“硬盘”（也就是持久化），保存为文件。
 * 
 * 本类使用了 Java 原生的“对象序列化”机制：
 * 它能把一个包含了多个用户、多条学习记录的 List 列表，直接打包压缩成二进制文件保存。
 * 下次启动程序时，再从文件中原封不动地还原出来。
 */
public class FileUtil {

    /**
     * 从指定的本地文件中反序列化加载数据列表（解冻数据）
     *
     * @param filePath 目标文件的相对或绝对路径（比如 "users.dat"）
     * @param <T>      Java 中的泛型声明。类似于模板，T 可以代表任何类（如 User、StudyRecord 等），使这个方法能通用
     * @return 包含读取数据的列表。如果文件不存在或读取失败，则安全地返回一个空列表，避免程序崩溃。
     */
    @SuppressWarnings("unchecked") // 压制警告注解。因为反序列化出来的对象是 Object 类型，将其强制转换为 List<T> 时 Java 编译器会发出安全警告。我们明确知道类型是安全的，因此用此注解告诉编译器忽略警告。
    public static <T> List<T> loadData(String filePath) {
        File file = new File(filePath); // 在 Java 中，new 一个 File 只是在内存中建立一个文件路径的“指针”，并不会真的在硬盘创建文件。
        
        // 检查这个文件在硬盘上到底存不存在。如果不存在，说明系统是首次启动或者数据被删除了，
        // 此时我们直接返回一个空的列表（ArrayList）。
        if (!file.exists()) {
            return new ArrayList<>(); 
        }
        
        // 使用 try-with-resources 语法。
        // 写在 try() 括号里的资源流（如 ObjectInputStream），在代码执行完毕后，Java 会自动调用它们的 close() 方法关闭文件。
        // 这就像是用完水龙头自动关水，能有效避免“内存泄漏”和文件被占用无法删除的问题。
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            // ois.readObject() 从二进制文件中读取出保存的对象。
            // (List<T>) 表示“强制类型转换”，把读取出的通用对象转为我们需要的 List 列表。
            return (List<T>) ois.readObject();
        } catch (Exception ex) {
            // catch 块是一个安全网。如果读取过程中文件损坏、被篡改、或者因为权限不足读不到，
            // 程序不会崩溃，而是会直接走到这里，打印日志并返回一个空列表。
            return new ArrayList<>();
        }
    }

    /**
     * 将指定的数据列表序列化保存到本地文件（冷冻数据）
     *
     * @param filePath 目标保存文件的路径
     * @param data     需要保存的 Java 列表数据
     * @param <T>      泛型声明，代表列表中存放的数据类型
     */
    public static <T> void saveData(String filePath, List<T> data) {
        // 同样使用 try-with-resources 语法，自动管理输出流的开启和关闭
        // FileOutputStream 用于向指定路径的文件写入字节
        // ObjectOutputStream 用于将 Java 对象打包转化成可以写入文件的二进制字节流
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(data); // 核心写入操作：将整个列表（以及里面的所有用户或记录对象）一次性写入文件
        } catch (IOException ex) {
            // 如果写文件时由于硬盘满了、无写入权限等原因失败，会捕获异常并打印红色的错误提示
            // \u001B[31m 是终端的 ANSI 控制码，用于在控制台输出红色的文字，[系统错误]
            System.out.println("\u001B[31m[系统错误]\u001B[0m 数据持久化失败: " + ex.getMessage());
        }
    }
}
