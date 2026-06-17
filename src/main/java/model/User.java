package model; // 声明这个文件属于 model 包。在 Java 中，包（package）类似于文件夹，用于对代码文件进行分类整理。

import java.io.Serializable; // 导入 Java 内置的序列化接口。在 Java 中，“接口”是一种行为规范，实现该接口的类可以被转换成字节流保存到硬盘上。

/**
 * 用户实体类
 *
 * 这是一个“实体类”，类似于数据库中的一张表的一行数据。
 * 它用来在内存中表示一个用户，保存用户的名字、密码和每周的学习目标时间。
 *
 * 实现了 Serializable 接口，这意味着这个类的对象可以被“序列化”。
 * “序列化”就像是将内存中的对象冷冻成二进制数据（保存成文件），下次需要时再解冻读取（反序列化）。
 */
public class User implements Serializable {
    // 序列化版本标识符。Java 在反序列化（解冻）时用它来确定保存的数据与当前的类定义是否版本一致。
    private static final long serialVersionUID = 1L;

    // 声明用户的成员变量（属性/字段）。
    // private 表示这个变量是“私有”的，只有当前类内部的方法才能直接访问它，外部无法直接修改，保证了安全性。
    // final 表示这个变量是“只读”的，一旦在构造方法中确定了值，就不能再被重新赋值。
    private final String username; // 用于存储用户名。String 是 Java 中的字符串类型。
    private String password;       // 用于存储用户的密码。
    private int weeklyGoalMinutes; // 用于存储用户每周的学习目标，以分钟为单位。int 是 Java 中的整数类型。

    /**
     * 构造方法（Constructor）。
     * 当我们使用 `new User("用户名", "密码")` 创建新用户时，这个方法会被自动调用。
     * 它的主要任务是给新创建的用户的属性赋予初始值。
     *
     * @param username 外部传入的用户名参数
     * @param password 外部传入的密码参数
     */
    public User(String username, String password) {
        // this.username 指的是上面声明的成员变量 username。
        // 等号右边的 username 是这个构造方法接收到的参数。
        // 这行代码把传入的参数值赋给成员变量。
        this.username = username;
        this.password = password;
    }

    /**
     * 获取用户名的方法（Getter 读方法）。
     * 因为 username 变量是私有的（private），外部代码不能直接 user.username 访问，
     * 必须通过这个公共的（public）方法来间接读取用户名。
     *
     * @return 返回当前用户的用户名
     */
    public String getUsername() {
        return username; // 使用 return 关键字将变量的值返回给调用者
    }

    /**
     * 获取密码的方法（Getter 读方法）。
     *
     * @return 返回当前用户的密码
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置/更新密码的方法（Setter 写方法）。
     * 外部代码如果想修改密码，需要调用这个方法并传入新密码。
     *
     * @param password 传入的新密码
     */
    public void setPassword(String password) {
        // void 表示这个方法不返回任何结果，只负责执行内部的赋值操作。
        this.password = password; // 将成员变量 password 的值更新为传入的新密码
    }

    /**
     * 获取每周目标时长的方法（Getter 读方法）。
     *
     * @return 每周学习目标时长，单位为分钟
     */
    public int getWeeklyGoalMinutes() {
        return weeklyGoalMinutes;
    }

    /**
     * 设置每周目标时长的方法（Setter 写方法）。
     *
     * @param weeklyGoalMinutes 新的目标时长（分钟）
     */
    public void setWeeklyGoalMinutes(int weeklyGoalMinutes) {
        this.weeklyGoalMinutes = weeklyGoalMinutes;
    }
}
