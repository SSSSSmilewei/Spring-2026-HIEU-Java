package service; // 声明当前代码位于 service 包（业务逻辑处理文件夹）中

import java.io.File;                 // 导入文件类，用于处理 CSV 文件的创建和定位
import java.io.FileWriter;           // 导入文件写入流，专门用于往文本文件中写字符
import java.io.IOException;          // 导入文件读写过程中可能抛出的异常类
import java.io.PrintWriter;          // 导入打印流，提供方便的 println/printf 方法，用于写 CSV 内容
import java.time.DayOfWeek;          // 导入星期枚举类（星期一到星期日）
import java.time.LocalDate;          // 导入日期类（年月日）
import java.time.YearMonth;          // 导入年月类，方便按月统计数据
import java.util.ArrayList;         // 导入动态数组列表
import java.util.Comparator;        // 导入比较器，用于对记录排序
import java.util.HashMap;           // 导入键值对集合，用于统计和聚合数据
import java.util.List;              // 导入列表接口
import java.util.Map;               // 导入键值对接口
import java.util.stream.Collectors; // 导入流收集器，配合 Stream API 提取并过滤列表
import model.StudyRecord;           // 导入学习记录实体类
import model.User;                  // 导入用户实体类
import util.FileUtil;               // 导入自制的本地文件序列化工具类
import util.UIUtil;                 // 导入自制的终端视觉宽度对齐工具类
import util.I18n;                   // 导入自制的多语言管理类

/**
 * 智能学习时间管理平台的核心业务控制层 (Service)
 * 
 * 这一层就像是软件的大脑：
 * 它负责接收用户的指令，调用存储层（FileUtil）保存数据，
 * 执行数学计算、数据分类统计（热力图、连胜统计、学科分布），以及控制趣味动画的绘制。
 * 
 * 每一个方法内部都写了非常详尽的中文注释，即使你完全没有接触过 Java 语法，也能逐行看明白算法的实现逻辑。
 */
public class TimeManagementService {
    // 定义保存数据的二进制文件名
    private static final String USER_FILE = "users.dat";
    private static final String RECORD_FILE = "records.dat";

    // 定义控制台输出彩色字体的 ANSI Escape Codes 常量
    private static final String RESET = "\u001B[0m";   // 重置（变回普通白色）
    private static final String RED = "\u001B[31m";     // 红色
    private static final String GREEN = "\u001B[32m";   // 绿色
    private static final String YELLOW = "\u001B[33m";  // 黄色
    private static final String BLUE = "\u001B[34m";    // 蓝色
    private static final String PURPLE = "\u001B[35m";  // 紫色
    private static final String CYAN = "\u001B[36m";    // 青色

    // 内存中的数据缓存
    private final List<User> users;             // 系统注册的所有用户列表
    private final List<StudyRecord> records;     // 系统记录的所有用户学习历史记录列表
    private User currentUser;                   // 记录当前登录的在线用户状态（为 null 表示未登录）

    /**
     * 构造方法。当系统启动、创建 TimeManagementService 对象时，
     * 自动从 users.dat 和 records.dat 文件中反序列化加载数据到内存缓存中。
     */
    public TimeManagementService() {
        this.users = FileUtil.loadData(USER_FILE);       // 读入所有注册用户
        this.records = FileUtil.loadData(RECORD_FILE);   // 读入所有学习记录
        this.currentUser = null;                         // 初始状态下没有用户登录
    }

    /**
     * 获取当前正在运行（已登录）的用户对象
     *
     * @return 返回当前登录的用户实例
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * 用户注册逻辑。
     * 
     * @param username 准备注册的用户名
     * @param password 准备设置的密码
     * @return 注册成功返回 true；如果输入为空或用户名已被他人抢注，返回 false。
     */
    public boolean register(String username, String password) {
        String name = normalize(username); // 去掉用户名两侧的空白字符
        String pwd = normalize(password);   // 去掉密码两侧的空白字符
        
        // 校验：用户名或密码如果为空串，直接返回注册失败
        if (name.isEmpty() || pwd.isEmpty()) {
            return false;
        }
        
        // 遍历目前所有的用户，检查是否已经有人使用了该名字（不区分大小写）
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(name)) {
                return false; // 用户名重复，注册失败
            }
        }
        
        // 将新创建的用户对象塞入列表，并立即调用 saveData 写入硬盘文件持久化
        users.add(new User(name, pwd));
        FileUtil.saveData(USER_FILE, users);
        return true; // 注册成功
    }

    /**
     * 用户登录逻辑。
     *
     * @param username 用户名
     * @param password 密码
     * @return 验证通过并登录成功返回 true，否则返回 false。
     */
    public boolean login(String username, String password) {
        String name = normalize(username);
        String pwd = normalize(password);
        
        // 遍历所有注册过的用户，比对用户名和密码（区分大小写）
        for (User user : users) {
            if (user.getUsername().equals(name) && user.getPassword().equals(pwd)) {
                this.currentUser = user; // 将当前登录用户指向这个匹配成功的 user 对象
                return true; // 登录验证成功
            }
        }
        return false; // 未找到匹配的账号密码，验证失败
    }

    /**
     * 用户注销逻辑，清空当前用户的登录会话状态。
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * 覆盖/修改当前登录用户密码的逻辑。
     *
     * @param oldPwd 原始旧密码
     * @param newPwd 想要设定的新密码
     * @return 修改成功返回 true，若未登录或旧密码比对不一致则返回 false。
     */
    public boolean changePassword(String oldPwd, String newPwd) {
        if (currentUser == null) {
            return false; // 安全防线：如果根本没有用户登录，禁止修改
        }
        // 校验旧密码输入是否正确
        if (!currentUser.getPassword().equals(normalize(oldPwd))) {
            return false; // 旧密码校验错误，失败
        }
        
        // 覆写密码，并将更新后的用户列表写回本地 users.dat 文件
        currentUser.setPassword(normalize(newPwd));
        FileUtil.saveData(USER_FILE, users);
        return true;
    }

    /**
     * 新增学习时长记录的逻辑。
     *
     * @param date     学习发生的具体日期
     * @param subject  学科科目名称
     * @param duration 学习持续的时间（分钟）
     * @param remarks  随笔备注
     */
    public void addRecord(LocalDate date, String subject, int duration, String remarks) {
        if (currentUser == null) {
            throw new IllegalStateException("Not logged in"); // 安全防护：未登录状态抛出异常
        }
        if (date == null || normalize(subject).isEmpty()) {
            throw new IllegalArgumentException("Date/Subject empty"); // 参数验证
        }
        if (duration <= 0 || duration > 600) {
            throw new IllegalArgumentException("Duration invalid"); // 单次时长限制在 1 到 600 分钟（10小时）之间
        }
        
        // 创建一条新学习记录对象，并存入 records 全局列表中，随后写入 records.dat 文件
        records.add(new StudyRecord(currentUser.getUsername(), date, normalize(subject), duration, normalize(remarks)));
        FileUtil.saveData(RECORD_FILE, records);
    }

    /**
     * 获取当前登录用户的所有学习记录，并按照日期由近到远（降序）排序。
     *
     * @return 当前用户排序后的记录列表
     */
    public List<StudyRecord> getMyRecords() {
        if (currentUser == null) {
            return new ArrayList<>(); // 未登录时安全返回空列表
        }
        // 使用 Java 8 的 Stream 流式处理：
        // 1. filter: 只保留记录里 username 等于当前登录用户名的那些记录
        // 2. sorted: 按日期降序（reversed()）排序，最新的一天排在最前面
        // 3. collect: 把排好序的数据重新汇聚成一个 List 集合返回
        return records.stream()
                .filter(record -> record.getUsername().equals(currentUser.getUsername()))
                .sorted(Comparator.comparing(StudyRecord::getDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * 删除当前用户的某一指定记录。
     *
     * @param index 该记录在 getMyRecords() 列表中的索引号
     * @return 删除成功返回 true，若索引越界则返回 false。
     */
    public boolean deleteRecord(int index) {
        List<StudyRecord> myRecords = getMyRecords();
        if (index < 0 || index >= myRecords.size()) {
            return false; // 索引越界安全拦截
        }
        
        StudyRecord target = myRecords.get(index); // 取得在当前列表里要删除的那个对象
        records.remove(target);                    // 从系统全局总数据 records 中剔除该对象
        FileUtil.saveData(RECORD_FILE, records);   // 更新 records.dat 本地文件
        return true;
    }

    /**
     * 修改/重新覆盖写入当前用户的某一条学习记录。
     *
     * @param index    记录索引号
     * @param date     新日期
     * @param subject  新科目
     * @param duration 新时长
     * @param remarks  新备注
     * @return 成功返回 true，失败返回 false。
     */
    public boolean updateRecord(int index, LocalDate date, String subject, int duration, String remarks) {
        List<StudyRecord> myRecords = getMyRecords();
        if (index < 0 || index >= myRecords.size()) {
            return false; // 索引安全检查
        }
        
        StudyRecord target = myRecords.get(index); // 取得指向数据表中那条记录的内存地址
        // 修改各个字段的值
        target.setDate(date);
        target.setSubject(normalize(subject));
        target.setDuration(duration);
        target.setRemarks(normalize(remarks));
        
        FileUtil.saveData(RECORD_FILE, records);   // 将修改结果持久化到文件
        return true;
    }

    /**
     * 核心看板功能：在命令行中绘制最近 12 周的 GitHub 风格绿色像素学习热力图 (displayHeatmap)。
     * 
     * 实现原理解析：
     * 1. 建立一个临时 Map<LocalDate, Integer> 记录每日的学习总时间。
     * 2. 以今天为基准，向前推算 11 周前的周一作为起始日期。
     * 3. 双层循环，按“行”打印：
     *    - 外层循环表示一星期中的第几天（周一到周日，共 7 行）。
     *    - 内层循环代表过去的 12 周（共 12 列）。
     * 4. 根据某一天累计学习的分钟数，利用 ANSI 彩色控制码渲染不同深度的颜色方块（░░ ▒▒ ▓▓ ██）。
     */
    public void displayHeatmap() {
        // 打印热力图面板的顶部边框，使用 UIUtil 自动计算宽度，确保终端右侧边框对齐
        System.out.println("\n" + CYAN + "╔════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(YELLOW + I18n.get("heatmap.title") + RESET, 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);
        
        // 统计每一天学了多少分钟
        Map<LocalDate, Integer> durationByDate = new HashMap<>();
        for (StudyRecord record : getMyRecords()) {
            durationByDate.put(record.getDate(), durationByDate.getOrDefault(record.getDate(), 0) + record.getDuration());
        }

        LocalDate today = LocalDate.now(); // 获取今天日期
        // 往前退 11 周并对齐到周一，作为热力图最左上角那一格所代表的日期
        LocalDate start = today.minusWeeks(11).with(DayOfWeek.MONDAY);
        
        // 根据不同语言环境切换星期缩写
        String[] weekDays = {"一", "二", "三", "四", "五", "六", "日"};
        if ("en".equals(I18n.getLanguage())) weekDays = new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        if ("eo".equals(I18n.getLanguage())) weekDays = new String[]{"Lun", "Mar", "Mer", "Ĵaŭ", "Ven", "Sab", "Dim"};

        // 外层循环：第几行（0 表示周一，6 表示周日）
        for (int day = 0; day < 7; day++) {
            StringBuilder lineBuilder = new StringBuilder();
            lineBuilder.append(" ").append(weekDays[day]).append(" "); // 打印行首的星期标识
            
            // 内层循环：第几列（从第 0 周到第 11 周）
            for (int week = 0; week < 12; week++) {
                LocalDate cell = start.plusWeeks(week).plusDays(day); // 计算当前格子的具体日期
                
                if (cell.isAfter(today)) {
                    // 如果这格代表未来的日期，打印两个空格占位
                    lineBuilder.append("  ");
                } else {
                    int minutes = durationByDate.getOrDefault(cell, 0); // 查阅那天的学习时间
                    
                    // 分级上色方案（经典 GitHub 绿色像素板）
                    if (minutes == 0) {
                        lineBuilder.append("\u001B[90m░░" + RESET); // 灰色：未学习
                    } else if (minutes < 60) {
                        lineBuilder.append("\u001B[32m▒▒" + RESET); // 绿色：学了不到 1 小时
                    } else if (minutes < 120) {
                        lineBuilder.append("\u001B[33m▓▓" + RESET); // 黄色：学了 1~2 小时
                    } else {
                        lineBuilder.append("\u001B[31m██" + RESET); // 红色：学了 2 小时以上（大佬级别）
                    }
                }
                lineBuilder.append(" "); // 每个格之间留一个空格美化
            }
            // 打印整行，并套上右边界对齐
            System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(lineBuilder.toString(), 68) + CYAN + "║" + RESET);
        }
        
        // 打印热力图尾部图例
        System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(I18n.get("heatmap.legend"), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
    }

    /**
     * 排行榜功能 (displayLeaderboard)。
     * 计算并对全服所有用户的学习时长进行降序排名。
     *
     * @param period 排行统计区间，可传入 "week" (本周), "month" (本月) 或其他 (全时期)
     */
    public void displayLeaderboard(String period) {
        System.out.println("\n" + PURPLE + "╔════════════════════════════════════════════════╗" + RESET);
        // 获取翻译后的区间称谓
        String pTitle = switch (period.toLowerCase()) {
            case "week" -> I18n.get("lb.week");
            case "month" -> I18n.get("lb.month");
            default -> I18n.get("lb.all");
        };
        System.out.println(PURPLE + "║" + RESET + UIUtil.formatLine(YELLOW + String.format(I18n.get("lb.title"), pTitle) + RESET, 48) + PURPLE + "║" + RESET);
        System.out.println(PURPLE + "╠════════════════════════════════════════════════╣" + RESET);
        
        // 统计各个用户的累计时长 Map<用户名, 总分钟>
        Map<String, Integer> totals = new HashMap<>();
        LocalDate today = LocalDate.now();
        
        // 遍历整个数据库中的每一条记录进行过滤汇总
        for (StudyRecord record : records) {
            boolean match;
            if ("week".equalsIgnoreCase(period)) {
                // 如果统计本周，检查记录日期是否在过去 7 天内
                match = record.getDate().isAfter(today.minusWeeks(1).minusDays(1));
            } else if ("month".equalsIgnoreCase(period)) {
                // 如果统计本月，检查记录年份月份是否与今天一致
                match = YearMonth.from(record.getDate()).equals(YearMonth.from(today));
            } else {
                match = true; // 统计总榜，无条件通过
            }
            if (match) {
                // 累加对应用户的学习时长
                totals.put(record.getUsername(), totals.getOrDefault(record.getUsername(), 0) + record.getDuration());
            }
        }

        // 把键值对转为 List，然后使用 Comparator 进行从高到低（右边比左边）的值排序
        List<Map.Entry<String, Integer>> ranked = new ArrayList<>(totals.entrySet());
        ranked.sort((left, right) -> right.getValue().compareTo(left.getValue()));

        // 如果数据库完全为空，提示无匹配记录并安全返回
        if (ranked.isEmpty()) {
            System.out.println(PURPLE + "║" + RESET + UIUtil.formatLine("  " + I18n.get("dist.empty"), 48) + PURPLE + "║" + RESET);
            System.out.println(PURPLE + "╚════════════════════════════════════════════════╝" + RESET + "\n");
            return;
        }

        // 打印表头
        System.out.println(PURPLE + "║" + RESET + UIUtil.formatLine("  Rank │ Username   │ Total Min", 48) + PURPLE + "║" + RESET);
        System.out.println(PURPLE + "╠═══════╪══════════════╪═════════════════════════╣" + RESET);
        
        // 循环打印各用户的排名
        int rank = 1;
        for (Map.Entry<String, Integer> entry : ranked) {
            // 前三名配以奖杯 Emoji
            String medal = rank == 1 ? "🥇" : (rank == 2 ? "🥈" : (rank == 3 ? "🥉" : "  "));
            String username = UIUtil.padRight(entry.getKey(), 10); // 右侧填充空格，保证用户名栏整齐
            String line = String.format("  %-3d%s │ %s   │ %d", rank++, medal, username, entry.getValue());
            System.out.println(PURPLE + "║" + RESET + UIUtil.formatLine(line, 48) + PURPLE + "║" + RESET);
        }
        System.out.println(PURPLE + "╚════════════════════════════════════════════════╝" + RESET + "\n");
    }

    /**
     * 极客番茄钟守护进程 (startPomodoro)
     * 
     * 实现原理解析：
     * 1. 打印精美通知框。
     * 2. 进入倒计时循环：通过 Thread.sleep(60000L)（让线程沉睡 60 秒）控制时间流逝。
     * 3. 每次打印剩余分钟数，用 "\r" (回车符) 让控制台光标回到当前行的开头，从而实现覆盖刷新效果，不会刷屏。
     * 4. 时间到后展示一个红色的番茄 ASCII 艺术图。
     * 5. 自动调用 addRecord() 将本次专注时长录入到本地数据栈中。
     */
    public void startPomodoro(String subject, int minutes) {
        if (currentUser == null) throw new IllegalStateException("Not logged in");
        if (normalize(subject).isEmpty() || minutes <= 0 || minutes > 180) {
            throw new IllegalArgumentException("Invalid args");
        }
        
        // 展示启动信息
        System.out.println("\n" + RED + "╔════════════════════════════════════════════════╗" + RESET);
        System.out.println(RED + "║" + RESET + UIUtil.formatLine(YELLOW + I18n.get("pom.title") + RESET, 48) + RED + "║" + RESET);
        System.out.println(RED + "╠════════════════════════════════════════════════╣" + RESET);
        System.out.println(RED + "║" + RESET + UIUtil.formatLine("  " + I18n.get("pom.start") + normalize(subject), 48) + RED + "║" + RESET);
        System.out.println(RED + "║" + RESET + UIUtil.formatLine("  ⏱️  " + minutes + " min", 48) + RED + "║" + RESET);
        System.out.println(RED + "╚════════════════════════════════════════════════╝" + RESET + "\n");
        
        // 倒计时核心循环
        try {
            for (int i = minutes; i >= 1; i--) {
                // 使用 \r 覆盖打印倒计时状态，看起来像个简单的倒计时组件
                System.out.printf(RED + "  " + I18n.get("pom.tick") + YELLOW + "%d" + RED + " min" + RESET + " \r", i);
                Thread.sleep(60000L); // 睡眠 60 秒（1分钟）
            }
        } catch (InterruptedException ex) {
            // 如果睡眠中的线程收到中断信号，重置中断状态以便外部感知
            Thread.currentThread().interrupt();
        }
        
        // 倒计时结束，打印完结语和番茄 ASCII Art
        System.out.println("\n");
        System.out.println(GREEN + "      " + I18n.get("pom.finish") + " " + RESET);
        System.out.println(RED + "            _.-=-._");
        System.out.println(RED + "          .-'       '-.");
        System.out.println(RED + "         /             \\");
        System.out.println(RED + "        |               |");
        System.out.println(RED + "        |               |");
        System.out.println(RED + "         \\             /");
        System.out.println(RED + "          '-._______.-'" + RESET);
        
        System.out.println("\n" + GREEN + "╔════════════════════════════════════════════════╗" + RESET);
        System.out.println(GREEN + "║" + RESET + UIUtil.formatLine("  " + I18n.get("pom.auto"), 48) + GREEN + "║" + RESET);
        System.out.println(GREEN + "╚════════════════════════════════════════════════╝" + RESET + "\n");
        
        // 将本次番茄钟时间写入系统数据
        addRecord(LocalDate.now(), normalize(subject), minutes, "Pomodoro");
    }

    /**
     * 学科学习时间占比分布统计 (displaySubjectDistribution)。
     * 计算各个科目的累计耗时占总学习时间的百分比，并渲染成水平条形图（类似于饼图的命令行展开版本）。
     */
    public void displaySubjectDistribution() {
        System.out.println("\n" + CYAN + "╔════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(YELLOW + I18n.get("dist.title") + RESET, 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);

        List<StudyRecord> myRecords = getMyRecords();
        if (myRecords.isEmpty()) {
            System.out.println(CYAN + "║" + RESET + UIUtil.formatLine("  " + I18n.get("dist.empty"), 68) + CYAN + "║" + RESET);
            System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
            return;
        }

        // 统计各个学科的分钟数，同时累加总学习时间
        Map<String, Integer> subjectTimeMap = new HashMap<>();
        int totalMinutes = 0;
        for (StudyRecord record : myRecords) {
            subjectTimeMap.put(record.getSubject(), subjectTimeMap.getOrDefault(record.getSubject(), 0) + record.getDuration());
            totalMinutes += record.getDuration();
        }

        // 将学科转换成 List 并按照时间降序排序
        List<Map.Entry<String, Integer>> sortedSubjects = new ArrayList<>(subjectTimeMap.entrySet());
        sortedSubjects.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        // 为每一个学科绘制进度占比条
        for (Map.Entry<String, Integer> entry : sortedSubjects) {
            String subject = entry.getKey();
            int minutes = entry.getValue();
            // 四舍五入计算百分比值
            int percentage = (int) Math.round((double) minutes / totalMinutes * 100);
            
            // 计算 20 格进度条中该涂黑多少格。5% 代表一格。
            int filled = percentage / 5;
            StringBuilder bar = new StringBuilder();
            for (int i = 0; i < 20; i++) {
                if (i < filled) bar.append("\u001B[32m█\u001B[0m"); // 绿色满格
                else bar.append("\u001B[90m░\u001B[0m");              // 灰色空格
            }

            String subjectPad = UIUtil.padRight(subject, 8); // 左对齐学科名称
            String line = String.format("  %s [%s] %3d%% (%4d min)", subjectPad, bar.toString(), percentage, minutes);
            System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(line, 68) + CYAN + "║" + RESET);
        }
        System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
    }

    /**
     * 学习趋势与打卡连胜引擎统计 (displayTrendAndStreak)。
     * 计算：
     * 1. 周环比趋势：比对本周与上周学习的总时长，算出正负百分比增速。
     * 2. 连续打卡天数：统计包含今天或者昨天开始计算，连续不间断有学习记录的连胜天数。
     * 3. 历史最高连续学习天数。
     */
    public void displayTrendAndStreak() {
        System.out.println("\n" + CYAN + "╔════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(YELLOW + I18n.get("trend.title") + RESET, 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);

        List<StudyRecord> myRecords = getMyRecords();
        if (myRecords.isEmpty()) {
            System.out.println(CYAN + "║" + RESET + UIUtil.formatLine("  " + I18n.get("dist.empty"), 68) + CYAN + "║" + RESET);
            System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate startOfThisWeek = today.with(DayOfWeek.MONDAY); // 本周周一
        LocalDate startOfLastWeek = startOfThisWeek.minusWeeks(1); // 上周周一
        
        int thisWeekMinutes = 0;
        int lastWeekMinutes = 0;

        // 累加两周的时长
        for (StudyRecord record : myRecords) {
            LocalDate d = record.getDate();
            if (!d.isBefore(startOfThisWeek) && !d.isAfter(today)) {
                thisWeekMinutes += record.getDuration();
            } else if (!d.isBefore(startOfLastWeek) && d.isBefore(startOfThisWeek)) {
                lastWeekMinutes += record.getDuration();
            }
        }

        String trendIcon = "➖";
        String trendText = I18n.get("trend.flat");
        int percentChange = 0;
        
        // 计算环比比率
        if (lastWeekMinutes == 0) {
            if (thisWeekMinutes > 0) {
                trendIcon = "🚀";
                trendText = I18n.get("trend.boom"); // 从无到有的非线性爆发
            }
        } else {
            percentChange = (int) Math.round((double) (thisWeekMinutes - lastWeekMinutes) / lastWeekMinutes * 100);
            if (percentChange > 0) {
                trendIcon = "📈";
                trendText = String.format(I18n.get("trend.up"), percentChange);
            } else if (percentChange < 0) {
                trendIcon = "📉";
                trendText = String.format(I18n.get("trend.down"), Math.abs(percentChange));
            }
        }

        String trendLine = String.format(I18n.get("trend.week"), thisWeekMinutes, lastWeekMinutes, trendIcon, trendText);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(trendLine, 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);

        // 提取出所有不重复的有打卡学习的日期，并进行升序排序
        List<LocalDate> studyDays = myRecords.stream()
                .map(StudyRecord::getDate)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        int currentStreak = 0; // 当前连胜
        int maxStreak = 0;     // 历史最高连胜
        int tempStreak = 0;
        LocalDate prevDate = null;

        // 计算历史最高连胜
        for (LocalDate d : studyDays) {
            if (prevDate == null) {
                tempStreak = 1;
            } else if (prevDate.plusDays(1).equals(d)) {
                // 日期恰好连续，打卡天数加 1
                tempStreak++;
            } else {
                tempStreak = 1; // 断开，重新计算
            }
            if (tempStreak > maxStreak) {
                maxStreak = tempStreak;
            }
            prevDate = d;
        }

        // 计算当前连胜（从今天往回推算，或者今天没有学习时从昨天开始往回推算）
        LocalDate checkDate = today;
        while (studyDays.contains(checkDate)) {
            currentStreak++;
            checkDate = checkDate.minusDays(1);
        }
        // 如果今天尚未打卡，检查昨天是否有打卡记录。
        // 这是合理的，例如今天是周三，如果周二学了，算连续 1 天（只要今天还没过完就不能直接判定断开）。
        if (currentStreak == 0 && studyDays.contains(today.minusDays(1))) {
            checkDate = today.minusDays(1);
            while (studyDays.contains(checkDate)) {
                currentStreak++;
                checkDate = checkDate.minusDays(1);
            }
        }

        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(String.format(I18n.get("trend.streak.cur"), currentStreak), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(String.format(I18n.get("trend.streak.max"), maxStreak), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
    }

    /**
     * 设置本周目标时长（写入内存并同步本地 users.dat）
     *
     * @param minutes 目标分钟数
     */
    public void setWeeklyGoal(int minutes) {
        if (currentUser == null) return;
        currentUser.setWeeklyGoalMinutes(minutes);
        FileUtil.saveData(USER_FILE, users);
    }

    /**
     * 目标看板 (displayGoalProgress)。
     * 获取用户本周的累积时长，与设定指标做比对，画出达成率进度条。
     */
    public void displayGoalProgress() {
        if (currentUser == null) return;
        
        System.out.println("\n" + CYAN + "╔════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(YELLOW + I18n.get("goal.title") + RESET, 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);

        int goalMinutes = currentUser.getWeeklyGoalMinutes();
        if (goalMinutes <= 0) {
            // 未设定目标时打印警示信息
            System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(I18n.get("goal.none"), 68) + CYAN + "║" + RESET);
            System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate startOfThisWeek = today.with(DayOfWeek.MONDAY);
        
        // 统计本周累计时长
        int thisWeekMinutes = 0;
        for (StudyRecord record : getMyRecords()) {
            LocalDate d = record.getDate();
            if (!d.isBefore(startOfThisWeek) && !d.isAfter(today)) {
                thisWeekMinutes += record.getDuration();
            }
        }

        // 计算完成百分比，最高限制在 100% 封顶
        int percentage = (int) Math.min(100, Math.round((double) thisWeekMinutes / goalMinutes * 100));
        
        int filled = percentage / 5;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            if (i < filled) bar.append("\u001B[32m█\u001B[0m");
            else bar.append("\u001B[90m░\u001B[0m");
        }

        // 格式化输出时长（转换为小时与分钟）
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(String.format(I18n.get("goal.target"), goalMinutes / 60, goalMinutes % 60), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(String.format(I18n.get("goal.current"), thisWeekMinutes / 60, thisWeekMinutes % 60), 68) + CYAN + "║" + RESET);
        
        String progressLine = String.format(I18n.get("goal.progress"), bar.toString(), percentage);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(progressLine, 68) + CYAN + "║" + RESET);
        
        // 溢出达成彩蛋
        if (percentage >= 100) {
            System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);
            System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(I18n.get("goal.done"), 68) + CYAN + "║" + RESET);
        }
        System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
    }

    /**
     * 将当前用户的所有学习记录以 CSV 电子表格的格式保存到本地文本中 (exportDataToCSV)。
     * 文件会被创建在程序根目录下，命名为 `my_records_[用户名].csv`。
     */
    public void exportDataToCSV() {
        if (currentUser == null) return;
        List<StudyRecord> myRecords = getMyRecords();
        if (myRecords.isEmpty()) {
            System.out.println("\n" + RED + I18n.get("dist.empty") + RESET + "\n");
            return;
        }

        String fileName = "my_records_" + currentUser.getUsername() + ".csv";
        File file = new File(fileName);
        
        // try-with-resources：创建文件写入器，向其中打印表头与每行数据
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("Date,Subject,Duration,Remarks"); // CSV 头部
            for (StudyRecord record : myRecords) {
                String date = record.getDate().toString();
                String subject = escapeCSV(record.getSubject()); // 处理特殊字符转义，防止破坏 CSV 排版
                String duration = String.valueOf(record.getDuration());
                String remarks = escapeCSV(record.getRemarks());
                writer.printf("%s,%s,%s,%s\n", date, subject, duration, remarks);
            }
            
            // 导出成功提示框
            System.out.println("\n" + GREEN + "╔════════════════════════════════════════════════════════════════════╗" + RESET);
            System.out.println(GREEN + "║" + RESET + UIUtil.formatLine(I18n.get("csv.title"), 68) + GREEN + "║" + RESET);
            System.out.println(GREEN + "║" + RESET + UIUtil.formatLine(String.format(I18n.get("csv.loc"), file.getAbsolutePath()), 68) + GREEN + "║" + RESET);
            System.out.println(GREEN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
        } catch (IOException e) {
            System.out.println("\n" + RED + I18n.get("csv.fail") + e.getMessage() + RESET + "\n");
        }
    }

    /**
     * CSV 特殊符号转义函数。
     * 在标准 CSV 文件中，如果数据项里包含了逗号 (,)、双引号 (") 或换行符 (\n)，
     * 必须将该数据项用双引号包裹，且数据内的双引号要变成连续两个双引号。
     */
    private String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // 辅助工具：去除多余的空格，如果传入 null 则返回空字符串，保证系统安全性
    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * 关于系统内核页面展示 (displayAboutPage)。
     */
    public void displayAboutPage() {
        System.out.println("\n" + CYAN + "╔════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine(YELLOW + I18n.get("about.title") + RESET, 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine("  " + I18n.get("about.name"), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine("  " + I18n.get("about.devs"), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine("  " + I18n.get("about.ai"), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine("  " + I18n.get("about.license"), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╠════════════════════════════════════════════════════════════════════╣" + RESET);
        System.out.println(CYAN + "║" + RESET + UIUtil.formatLine("  " + I18n.get("about.easteregg"), 68) + CYAN + "║" + RESET);
        System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════╝" + RESET + "\n");
    }

    public void displayMooEasterEgg() {
        System.out.print("\n" + YELLOW);
        
        // 预留足够高度，防止终端向上滚动导致重写错位
        for (int i = 0; i < 8; i++) System.out.println();
        System.out.print("\033[8A"); // ANSI 光标上移 8 行

        for (int frame = 0; frame < 15; frame++) {
            String padding = " ".repeat(frame * 2); // 模拟向右移动
            System.out.println(padding + "         (__) ");
            System.out.println(padding + "         (oo) ");
            System.out.println(padding + "   /------\\/ ");
            System.out.println(padding + "  / |    ||   ");
            
            // 模拟奔跑动作的交替动画
            if (frame % 2 == 0) {
                System.out.println(padding + " *  /\\---/\\ ");
            } else {
                System.out.println(padding + " *  ||---|| ");
            }
            System.out.println(padding + "    ~~   ~~   ");
            System.out.println(padding + "....\"" + I18n.get("about.easteregg") + "\"....");
            System.out.println(RESET);
            
            try {
                Thread.sleep(150); // 每帧停留 150 毫秒
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            // 如果不是最后一帧，则将光标上移 8 行覆盖刚才打印的内容
            if (frame < 14) {
                System.out.print("\033[8A"); 
            }
        }
    }

    public void displayPrideAnimation() {
        System.out.println("\n");
        String[] colors = {"\u001B[41m", "\u001B[43m", "\u001B[42m", "\u001B[46m", "\u001B[44m", "\u001B[45m", "\u001B[41m"};
        
        for (int i = 0; i < 5; i++) System.out.println();
        System.out.print("\033[5A");

        for (int frame = 0; frame < 20; frame++) {
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < colors.length; j++) {
                    // 色块随帧数平移，形成流动动画
                    String color = colors[(j + frame) % colors.length];
                    System.out.print(color + "       " + RESET);
                }
                System.out.println();
            }
            System.out.println("\n🏳️‍🌈 Celebrate Love & Pride! 🏳️‍🌈");
            
            try {
                Thread.sleep(100); 
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            if (frame < 19) {
                System.out.print("\033[5A"); 
            }
        }
        System.out.println();
    }
}
