package util; // 声明代码所在的包为 util（工具包）

import java.time.LocalDate; // 导入日期类，用于为生成的模拟数据生成具体的天数日期
import java.util.List;      // 导入列表接口
import java.util.Random;    // 导入随机数生成器类，用来随机分配学科、日期和时长
import model.StudyRecord;   // 导入学习记录类，这是要生成并保存的数据类型
import model.User;          // 导入用户类，用于创建初始的演示用户

/**
 * 演示数据初始化器
 * 
 * 为什么需要初始化器？
 * 当第一次下载并运行这个程序时，本地是没有 users.dat 和 records.dat 这两个文件的。
 * 如果直接打开，排行榜和热力图将会是一片空白，体验不好。
 * 本类的作用是：如果系统检测到本地没有任何用户数据，就会“自作主张”地创建 4 个演示用户，
 * 并为他们随机生成过去 12 周（84天）内的 120 条学习记录，以便用户能立刻看到丰富多彩的热力图和排行榜。
 */
public class DataInitializer {
    // 声明读写的目标文件名
    private static final String USER_FILE = "users.dat";
    private static final String RECORD_FILE = "records.dat";

    // 控制台颜色代码（ANSI Escape Code）
    // 通过打印这些特殊字符，能让控制台输出彩色的字。
    private static final String CYAN = "\u001B[36m";  // 青色
    private static final String GREEN = "\u001B[32m"; // 绿色
    private static final String RESET = "\u001B[0m";  // 重置颜色，使后续输出变回普通颜色

    /**
     * 核心检测和初始化函数。
     * 每次程序刚启动时，MainApp 都会先调用这个方法。
     */
    public static void initDemoDataIfNotExists() {
        // 使用之前写好的 FileUtil 类，尝试把本地的用户列表和学习记录列表读取出来
        List<User> users = FileUtil.loadData(USER_FILE);
        List<StudyRecord> records = FileUtil.loadData(RECORD_FILE);

        // 在屏幕上输出当前系统里的总用户数量
        System.out.println(CYAN + "[初始化] 当前系统用户数: " + users.size() + RESET);
        
        // 用 isEmpty() 检查用户列表是否不为空。
        // 如果里面已经有用户了（比如之前用户自己注册过），说明不需要导入演示数据，直接 return 结束这个方法。
        if (!users.isEmpty()) {
            System.out.println(CYAN + "[初始化] 已检测到用户数据，正常启动..." + RESET);
            return;
        }

        // 走到这一步，说明 users 列表为空（第一次运行），开始生成演示数据
        System.out.println(CYAN + "[初始化] 首次启动，正在创建演示数据..." + RESET);
        
        // 1. 添加 4 个经典的演示用户
        // new User("名字", "密码")
        users.add(new User("Miku", "password123"));
        users.add(new User("Teto", "password123"));
        users.add(new User("Kafu", "password123"));
        users.add(new User("Zundamon", "password123"));

        // 将新创建的用户列表保存回本地的 users.dat 文件中，实现永久存盘
        FileUtil.saveData(USER_FILE, users);
        System.out.println(GREEN + "[初始化] ✅ 已成功创建 " + users.size() + " 个演示用户" + RESET);

        // 2. 为这 4 个用户随机生成学习记录，填满过去 12 周的热力图
        // new Random(42) 中传入的 42 是“随机数种子”。使用固定的种子可以让每次生成的随机序列都是一模一样的，方便调试和保持演示效果一致。
        Random random = new Random(42);
        
        // 预设的演示学科列表
        String[] subjects = {"数学", "英语", "Java编程", "算法", "数据库", "前端开发", "体育"};

        // 外层循环：遍历刚才创建的每一个用户
        for (User user : users) {
            // 内层循环：为当前这一个用户随机生成 30 条学习历史记录
            for (int i = 0; i < 30; i++) {
                // LocalDate.now() 获得今天的日期；
                // random.nextInt(84) 随机产生一个 0 到 83 之间的整数；
                // minusDays(天数) 代表将今天的日期往前推算这么多天。这确保了生成的记录均匀分布在最近的 12 周内。
                LocalDate date = LocalDate.now().minusDays(random.nextInt(84));
                
                // 从预设的学科数组里随机挑一个科目
                String subject = subjects[random.nextInt(subjects.length)];
                
                // random.nextInt(91) 生成 0 到 90 之间的随机数，再加上 30，使得每次学习时长在 30 ~ 120 分钟之间。
                int duration = 30 + random.nextInt(91);
                
                String remarks = "演示自动生成的学习记录";
                
                // 组装成一条 StudyRecord 记录并塞进 records 列表中
                records.add(new StudyRecord(user.getUsername(), date, subject, duration, remarks));
            }
        }

        // 把这 120 条（4个用户 * 30条）记录保存回本地的 records.dat 文件中
        FileUtil.saveData(RECORD_FILE, records);
        System.out.println(GREEN + "[初始化] ✅ 已成功生成 " + records.size() + " 条模拟学习记录" + RESET);
        System.out.println();
    }
}
