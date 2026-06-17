package model; // 声明这个类在 model 包（文件夹）下

import java.io.Serializable; // 导入 Java 序列化接口，用来将对象转换成二进制并保存到本地文件中
import java.time.LocalDate;   // 导入 Java 8 引入的现代日期处理类，用于表示没有具体时间戳的日期（例如 2026-06-17）

/**
 * 学习记录实体类
 *
 * 用于在内存中表示一条具体的学习时间记录。每一条记录包含：
 * - 哪个用户录入的
 * - 哪一天学的
 * - 学了什么科目
 * - 学了多少分钟
 * - 自定义备注
 *
 * 实现了 Serializable 接口，使其支持冷冻（序列化）保存到硬盘上。
 */
public class StudyRecord implements Serializable {
    // 序列化版本号，用于确保反序列化（从文件读回对象）时类的结构没有发生破坏性变化
    private static final long serialVersionUID = 1L;

    // 成员变量（属性/字段）声明
    private final String username; // 归属的用户名。用 final 限制，表示这笔记录产生后不可篡改拥有者
    private LocalDate date;        // 学习日期（格式通常为 YYYY-MM-DD）
    private String subject;        // 学习科目（如：Java、数学、英语）
    private int duration;          // 学习持续时长（单位：分钟）
    private String remarks;        // 自定义填写的学习备注（如“完成了第三章练习”）

    /**
     * 构造方法。当执行 `new StudyRecord(...)` 时会被调用，
     * 用于接收外部传入的初始值，并将其绑定到本条记录的各个变量上。
     *
     * @param username 关联的用户名
     * @param date     学习日期
     * @param subject  学习科目
     * @param duration 学习时长（分钟）
     * @param remarks  附加备注
     */
    public StudyRecord(String username, LocalDate date, String subject, int duration, String remarks) {
        this.username = username; // this. 用于指代类中定义的成员变量，用来和传入的参数重名时做区分
        this.date = date;
        this.subject = subject;
        this.duration = duration;
        this.remarks = remarks;
    }

    /**
     * 读取（获取）这笔记录所属用户名的方法。
     *
     * @return 拥有本记录的用户名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 读取学习日期的方法。
     *
     * @return 学习发生的日期（LocalDate 对象）
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * 修改/设置学习日期的方法。
     *
     * @param date 新的日期
     */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /**
     * 读取学习科目名称的方法。
     *
     * @return 科目字符串
     */
    public String getSubject() {
        return subject;
    }

    /**
     * 修改/设置学习科目名称的方法。
     *
     * @param subject 新的科目名称
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * 读取学习时长的方法。
     *
     * @return 时长数值（分钟）
     */
    public int getDuration() {
        return duration;
    }

    /**
     * 修改/设置学习时长的方法。
     *
     * @param duration 新的学习时长（分钟）
     */
    public void setDuration(int duration) {
        this.duration = duration;
    }

    /**
     * 读取学习备注的方法。
     *
     * @return 备注字符串
     */
    public String getRemarks() {
        return remarks;
    }

    /**
     * 修改/设置备注内容的方法。
     *
     * @param remarks 新的备注字符串
     */
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
