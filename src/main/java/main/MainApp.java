package main; // 声明当前代码位于 main 包（程序主入口文件夹）中

import java.time.LocalDate;                     // 导入日期处理类
import java.time.format.DateTimeParseException; // 导入日期格式解析异常类，当用户输入的日期格式不对（如不是 YYYY-MM-DD）时会抛出此异常
import java.util.List;                         // 导入列表接口
import java.util.Scanner;                      // 导入扫描器类，用于监听和读取用户从键盘输入的内容

import model.StudyRecord;             // 导入学习记录实体类
import service.TimeManagementService; // 导入业务控制服务层类
import util.DataInitializer;          // 导入演示数据初始化器类
import util.UIUtil;                   // 导入终端宽度对齐工具类
import util.I18n;                     // 导入多语言管理类

/**
 * 智能学习时间管理平台的控制台主入口类 (MainApp)
 * 
 * 本类是整个程序的起点，包含 `main` 函数。
 * 它主要负责：
 * 1. 引导程序的初始化，加载或生成本地演示数据。
 * 2. 维持控制台的死循环，以确保程序一直处于运行状态，直到用户主动退出。
 * 3. 区分“访客模式”（未登录）和“用户模式”（登录后），展示不同的命令行交互菜单。
 * 4. 接收键盘输入并分发给业务层（SERVICE）处理，随后将执行结果以整齐漂亮的排版绘制回控制台。
 * 5. 控制各种精美的命令行小动画（登录成功动画、退出动画、保存成功滚动条、以及彩蛋山猫奔跑动画）。
 */
public class MainApp {
    // 定义全局静态业务控制服务对象，static 意味着全局只有一份，所有方法共享它。
    private static TimeManagementService SERVICE;
    
    // 创建全局唯一的 Scanner 扫描器指针，用于捕捉标准输入流（System.in，即键盘输入）
    private static final Scanner SCANNER = new Scanner(System.in);
    
    // 猫咪表情动作的旋转帧计数器，用来在每次用户菜单渲染时切换猫的表情动作
    private static int menuCatFrame = 0;

    // ANSI 颜色转义常量定义，控制台彩化输出的秘诀
    private static final String RESET = "\u001B[0m";   // 恢复默认颜色和样式
    private static final String BOLD = "\u001B[1m";     // 加粗字体
    private static final String RED = "\u001B[31m";     // 红色
    private static final String GREEN = "\u001B[32m";   // 绿色
    private static final String YELLOW = "\u001B[33m";  // 黄色
    private static final String BLUE = "\u001B[34m";    // 蓝色
    private static final String PURPLE = "\u001B[35m";  // 紫色
    private static final String CYAN = "\u001B[36m";    // 青色

    // 标志变量：确保开机大 ASCII 字符 Logo 在运行期间只打印一次
    private static boolean startupAnimationPlayed = false;

    /**
     * Java 程序的绝对入口方法 (main 函数)
     * 无论程序以何种方式打包运行，Java 虚拟机都会首先且自动地寻找并执行这个方法。
     *
     * @param args 命令行启动参数（在此系统中暂时没有用到）
     */
    public static void main(String[] args) {
        // 1. 初始化系统，提示加载中
        System.out.println(CYAN + I18n.get("init.system") + RESET);
        
        // 2. 自动检测并建立演示数据，让用户第一次开箱即可体验热力图和排行榜
        DataInitializer.initDemoDataIfNotExists();
        
        // 3. 实例化核心业务控制层对象
        SERVICE = new TimeManagementService();
        
        // 4. 开启无限循环（死循环）！
        // 这是命令行桌面应用程序的经典设计模式。如果不用 while(true) 限制，程序执行完上面三步就会立刻自动关闭退出。
        // 用死循环可以不断询问用户“你想做什么”，直到用户选择了“退出系统”选项，我们再调用 System.exit(0) 终止程序。
        while (true) {
            // 通过调用 SERVICE 获知当前是否已经有用户成功通过了登录密码验证
            if (SERVICE.getCurrentUser() == null) {
                // 如果 currentUser 为空，代表处于未登录状态，展示登录注册的主界面菜单
                showGuestMenu();
            } else {
                // 如果 currentUser 不为空，代表已登录状态，展示强大的学习时间操作面板
                showUserMenu();
            }
        }
    }

    /**
     * 首次启动开机动画（大 ASCII 字体艺术 Logo 渲染）
     */
    private static void playStartupAnimation() {
        if (startupAnimationPlayed) return; // 如果已经打印过了，直接返回，不再刷屏
        System.out.println("\n" + CYAN);
        // 打印系统酷炫的开机英文标志，是由斜杠和下划线拼凑成的字符画
        System.out.println("   _____  _               _           _______  _                     ");
        System.out.println("  / ____|| |             | |         |__   __|(_)                    ");
        System.out.println(" | (___  | |_  _   _   __| | _   _      | |    _  _ __ ___    ___  ");
        System.out.println("  \\___ \\ | __|| | | | / _` || | | |     | |   | || '_ ` _ \\  / _ \\ ");
        System.out.println("  ____) || |_ | |_| || (_| || |_| |     | |   | || | | | | ||  __/ ");
        System.out.println(" |_____/  \\__| \\__,_| \\__,_| \\__, |     |_|   |_||_| |_| |_| \\___| ");
        System.out.println("                              __/ |                                  ");
        System.out.println("                             |___/                                   ");
        System.out.println(RESET);
        // 展示居中对齐的主标题栏
        System.out.println(YELLOW + "               ✨ " + I18n.get("title.guest") + " ✨\n" + RESET);
        startupAnimationPlayed = true; // 设为已播放，之后回到此主页就不会再次打印了
    }

    /**
     * 访客主菜单界面（showGuestMenu）
     */
    private static void showGuestMenu() {
        playStartupAnimation(); // 执行首次启动动画
        
        // 渲染登录菜单边框。UIUtil.formatLine 用于动态填充多余的空格，保证即使使用中文字符，右侧的双竖线 border (║) 也能完美对齐。
        System.out.println(BLUE + "╔══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(CYAN + BOLD + I18n.get("title.guest") + RESET, 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "╠══════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("guest.opt.login"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("guest.opt.register"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("guest.opt.lang"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("guest.opt.exit"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "╚══════════════════════════════════════════════════════╝" + RESET);
        
        System.out.print(YELLOW + "\n" + I18n.get("prompt.choice") + RESET);
        String choice = SCANNER.nextLine(); // 读取用户整行的键盘输入内容

        // 隐藏彩蛋 1：如果输入 "pride"，触发酷炫的横向彩虹流动流动动画
        if ("pride".equalsIgnoreCase(choice)) {
            SERVICE.displayPrideAnimation();
            return;
        }

        // 使用 Java 14 引入的更简洁的 switch 箭头语法进行分支分发
        switch (choice) {
            case "1" -> loginFlow();          // 走登录事务流
            case "2" -> registerFlow();       // 走注册事务流
            case "3" -> switchLanguageFlow(); // 走切换多语言流
            case "4" -> {
                // 退出系统，并展示感谢道别框
                System.out.println("\n" + PURPLE + "╔══════════════════════════════════════════════════════╗" + RESET);
                System.out.println(PURPLE + "║" + RESET + UIUtil.formatLine(I18n.get("exit.goodbye"), 54) + PURPLE + "║" + RESET);
                System.out.println(PURPLE + "╚══════════════════════════════════════════════════════╝" + RESET + "\n");
                System.exit(0); // 安全终止 Java 虚拟机进程，0 代表正常无错退出
            }
            default -> System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n"); // 无效的数字选择
        }
    }

    /**
     * 语言切换事务流
     */
    private static void switchLanguageFlow() {
        System.out.println("\n[1] 中文 (zh)\n[2] English (en)\n[3] Esperanto (eo)");
        System.out.print(I18n.get("prompt.choice"));
        String c = SCANNER.nextLine();
        
        // 调用 I18n.setLanguage 即可全局无缝切换整个字典系统
        if ("1".equals(c)) I18n.setLanguage("zh");
        else if ("2".equals(c)) I18n.setLanguage("en");
        else if ("3".equals(c)) I18n.setLanguage("eo");
        else System.out.println(RED + I18n.get("prompt.invalid") + RESET);
    }

    // 预设的程序员极客幽默随笔名言数组，用在用户每次主菜单顶部
    private static final String[] QUOTES_ZH = {
        "代码能跑就别动它。",
        "我今天写的 bug 已经足够多了。",
        "在我的机器上明明是可以跑的。",
        "There is no place like 127.0.0.1",
        "Talk is cheap. Show me the code."
    };
    private static final String[] QUOTES_EN = {
        "If it works, don't touch it.",
        "I've written enough bugs for today.",
        "It works on my machine.",
        "There is no place like 127.0.0.1",
        "Talk is cheap. Show me the code."
    };
    private static final String[] QUOTES_EO = {
        "Se gxi funkcias, ne tusxu gxin.",
        "Mi skribis suficxe da cimoj por hodiaux.",
        "Gxi funkcias sur mia masxino.",
        "Nenie estas kiel 127.0.0.1",
        "Parolo estas malmultekosta. Montru al mi la kodon."
    };

    /**
     * 随机获取一条极客幽默格言，根据当前语言自适应选择数组
     */
    private static String getRandomQuote() {
        String lang = I18n.getLanguage();
        // 如果是 zh 选中文格言，en 选英文，eo 选世界语
        String[] q = "zh".equals(lang) ? QUOTES_ZH : ("en".equals(lang) ? QUOTES_EN : QUOTES_EO);
        // Math.random() 产生 [0.0, 1.0) 之间的双精度小数，乘以数组长度后强制转型为 int，刚好得到合法的数组索引范围
        return q[(int) (Math.random() * q.length)];
    }

    /**
     * 用户登录后的核心操作主菜单 (showUserMenu)
     * 
     * 我们将操作界面整理为三大清晰的端口板块：
     * 1. [ DATA INPUT PORT ]  (数据输入端口，用来写入学习时间、番茄钟、改配置)
     * 2. [ DATA OUTPUT PORT ] (数据输出端口，用来查看热力图、图标、排行榜、导出表格)
     * 3. [ SYSTEM CONFIG ]    (系统配置，用于改密码、关于系统、注销会话)
     */
    private static void showUserMenu() {
        String username = SERVICE.getCurrentUser().getUsername();
        // 渲染顶部幽默名言
        System.out.println("\n" + PURPLE + "✨ " + getRandomQuote() + RESET);
        System.out.println("\n" + BLUE + "╔══════════════════════════════════════════════════════╗" + RESET);
        
        // 动态猫咪表情包数组。用户每做完一次操作回到菜单，猫的动作和表情都会发生微调，栩栩如生
        String[] catPoses = {
            "   /\\_/\\ ( ^.^ ) < Meow! ",
            "   /\\_/\\ ( -.- ) < Purr... ",
            "   /\\_/\\ ( o.o ) < ? ",
            "   /\\_/\\ ( ^_^ )/ < Hi! "
        };
        // 轮流循环播放这四帧
        String currentCat = catPoses[menuCatFrame % catPoses.length];
        menuCatFrame++;

        // 渲染主菜单结构
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(CYAN + BOLD + String.format(I18n.get("user.title"), username) + RESET, 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(YELLOW + currentCat + RESET, 54) + BLUE + "║" + RESET);
        
        // 1. 数据输入板块
        System.out.println(BLUE + "╠══════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.port.in"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.1"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.2"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.3"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.4"), 54) + BLUE + "║" + RESET);
        
        // 2. 数据输出分析板块
        System.out.println(BLUE + "╠══════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.port.out"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.5"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.6"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.7"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.8"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.9"), 54) + BLUE + "║" + RESET);
        
        // 3. 系统配置与退出板块
        System.out.println(BLUE + "╠══════════════════════════════════════════════════════╣" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.port.sys"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.10"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.11"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("user.opt.12"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "╚══════════════════════════════════════════════════════╝" + RESET);
        
        System.out.print(YELLOW + "\n" + I18n.get("prompt.choice") + RESET);
        String choice = SCANNER.nextLine().trim(); // 获取用户选择的指令并清除首尾空格

        // 彩蛋检测 1 (在已登录菜单依然有效)
        if ("pride".equalsIgnoreCase(choice)) {
            SERVICE.displayPrideAnimation();
            return;
        }
        // 彩蛋检测 2：如果在操作栏输入了 "moo" 等指令，启动高阶山猫彩蛋奔跑动画
        if ("moo".equalsIgnoreCase(choice) || "apt moo".equalsIgnoreCase(choice) || "apt-get moo".equalsIgnoreCase(choice)) {
            SERVICE.displayMooEasterEgg();
            return;
        }

        // 分发处理
        switch (choice) {
            case "1" -> addRecordFlow();                    // 新增学习历史
            case "2" -> manageRecordFlow();                 // 管理或删除历史记录
            case "3" -> pomodoroFlow();                     // 启动番茄时间
            case "4" -> goalFlow();                         // 本周指标设定与查看
            case "5" -> SERVICE.displayHeatmap();           // 打印近 12 周活动像素热力图
            case "6" -> SERVICE.displaySubjectDistribution();// 分析各学科的用时百分比
            case "7" -> SERVICE.displayTrendAndStreak();    // 增长趋势分析与连胜纪录
            case "8" -> leaderboardFlow();                  // 进入排行榜查询流程
            case "9" -> SERVICE.exportDataToCSV();          // 导出 CSV 报表
            case "10" -> changePasswordFlow();              // 覆盖现有登录密码
            case "11" -> SERVICE.displayAboutPage();        // 展示本软件的开发元数据
            case "12" -> {
                SERVICE.logout(); // 退出登录，将会话引脚 currentUser 置为空，这会引导 JVM 在下次 main 循环时切入访客菜单
                System.out.println("\n" + GREEN + I18n.get("logout.success") + RESET + "\n");
                displayLogoutAnimation(); // 播送可爱的退出动画
            }
            default -> System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n");
        }
    }

    /**
     * 登录信息捕获和校验事务流
     */
    private static void loginFlow() {
        try {
            System.out.println("\n" + CYAN + I18n.get("login.title") + RESET);
            System.out.print(CYAN + I18n.get("login.user") + RESET);
            String user = SCANNER.nextLine();
            System.out.print(CYAN + I18n.get("login.pwd") + RESET);
            String pwd = SCANNER.nextLine();
            System.out.println(CYAN + "└──────────────────────────────────────────────────────┘" + RESET);
            
            // 递交账户名和口令给 SERVICE 校验
            if (SERVICE.login(user, pwd)) {
                System.out.println("\n" + GREEN + I18n.get("login.success") + RESET + "\n");
                displayLoginAnimation(); // 唤醒猫咪的登录微动画
            } else {
                System.out.println("\n" + RED + I18n.get("login.fail") + RESET + "\n");
            }
        } catch (Exception ex) {
            System.out.println("\n" + RED + I18n.get("login.fail") + ex.getMessage() + RESET + "\n");
        }
    }

    /**
     * 用户注册信息捕获流程
     */
    private static void registerFlow() {
        try {
            System.out.println("\n" + PURPLE + I18n.get("register.title") + RESET);
            System.out.print(PURPLE + I18n.get("register.user") + RESET);
            String user = SCANNER.nextLine();
            System.out.print(PURPLE + I18n.get("register.pwd") + RESET);
            String pwd = SCANNER.nextLine();
            System.out.println(PURPLE + "└──────────────────────────────────────────────────────┘" + RESET);
            
            // 递交注册数据
            if (SERVICE.register(user, pwd)) {
                System.out.println("\n" + GREEN + I18n.get("register.success") + RESET + "\n");
            } else {
                System.out.println("\n" + RED + I18n.get("register.fail") + RESET + "\n");
            }
        } catch (Exception ex) {
            System.out.println("\n" + RED + I18n.get("register.fail") + ex.getMessage() + RESET + "\n");
        }
    }

    /**
     * 登录小猫表情唤醒特效
     * 使用控制台光标倒退原理实现局部字符擦除重画
     */
    private static void displayLoginAnimation() {
        System.out.print("\n");
        for (int i = 0; i < 2; i++) System.out.println(); // 预留绘制范围
        System.out.print("\033[2A");                      // ANSI 终端控制码：光标向上退 2 行

        String[] frames = {
            "  /\\_/\\  ( - . - )  ...zZ", // 睡眼惺忪的第一帧
            "  /\\_/\\  ( o . o )  ?!",    // 惊醒的第二帧
            "  /\\_/\\  ( ^ _ ^ )  Ready!" // 精神奕奕的最后一帧
        };
        for (int i = 0; i < frames.length; i++) {
            System.out.println(util.UIUtil.formatLine(YELLOW + frames[i] + RESET, 40));
            try { 
                Thread.sleep(150); // 每帧沉睡 150 毫秒
            } catch (Exception e) {}
            // 如果不是最后一帧，将光标再往回退 1 行，这样下一帧的打印就能精准盖在刚才那一行的位置上
            if (i < frames.length - 1) System.out.print("\033[1A");
        }
        System.out.println("\n");
    }

    /**
     * 注销登录时，小猫从清醒到入睡的局部小动画
     */
    private static void displayLogoutAnimation() {
        System.out.print("\n");
        for (int i = 0; i < 2; i++) System.out.println();
        System.out.print("\033[2A");

        String[] frames = {
            "  /\\_/\\  ( ^ _ ^ )  Bye!",  // 第一帧
            "  /\\_/\\  ( - _ - )  ...",   // 第二帧
            "  /\\_/\\  ( - . - )  zZ"    // 第三帧（睡着）
        };
        for (int i = 0; i < frames.length; i++) {
            System.out.println(util.UIUtil.formatLine(YELLOW + frames[i] + RESET, 40));
            try { 
                Thread.sleep(150); 
            } catch (Exception e) {}
            if (i < frames.length - 1) System.out.print("\033[1A");
        }
        System.out.println("\n");
    }

    /**
     * 手动新增一笔时间记录的事务流 (addRecordFlow)
     */
    private static void addRecordFlow() {
        try {
            System.out.println("\n" + YELLOW + I18n.get("add.title") + RESET);
            
            // 捕获日期。如果直接敲回车（isBlank），程序将大度地代之以“今天(LocalDate.now())”
            System.out.print(YELLOW + I18n.get("add.date") + RESET);
            String dateInput = SCANNER.nextLine();
            LocalDate date = dateInput.isBlank() ? LocalDate.now() : LocalDate.parse(dateInput);
            
            // 捕获科目名称
            System.out.print(YELLOW + I18n.get("add.subject") + RESET);
            String subject = SCANNER.nextLine();
            
            // 捕获持续时间（分钟），强制转换为 int 整数，如果输入的不是数字，会触发 NumberFormatException 异常
            System.out.print(YELLOW + I18n.get("add.duration") + RESET);
            int duration = Integer.parseInt(SCANNER.nextLine());
            
            // 捕获备注内容
            System.out.print(YELLOW + I18n.get("add.remark") + RESET);
            String remarks = SCANNER.nextLine();
            System.out.println(YELLOW + "└──────────────────────────────────────────────────────┘" + RESET);

            // 送往服务层
            SERVICE.addRecord(date, subject, duration, remarks);
            // 播放 300 毫秒超高速流畅加载成功条动画
            displayFastSuccessAnimation(I18n.get("add.success"));
        } catch (DateTimeParseException ex) {
            System.out.println("\n" + RED + I18n.get("add.fail") + ex.getMessage() + RESET + "\n");
        } catch (NumberFormatException ex) {
            System.out.println("\n" + RED + I18n.get("add.fail") + ex.getMessage() + RESET + "\n");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("\n" + RED + I18n.get("add.fail") + ex.getMessage() + RESET + "\n");
        }
    }

    /**
     * 极客风格的高速成功进度条动画
     * 仅耗时 300ms 左右，极速渲染成功确认感，既保证了视觉体验又完全不拖累操作效率
     */
    private static void displayFastSuccessAnimation(String message) {
        System.out.println();
        String[] frames = {
            "  [    ] " + message,
            "  [=>  ] " + message,
            "  [==> ] " + message,
            "  [===>] " + message,
            "  [ OK ] " + message
        };
        System.out.print("\033[1A"); // 光标上移 1 行，开始原地覆写
        for (int i = 0; i < frames.length; i++) {
            System.out.println(GREEN + frames[i] + RESET);
            try { 
                Thread.sleep(60); // 每阶段停留 60 毫秒
            } catch (Exception e) {}
            if (i < frames.length - 1) System.out.print("\033[1A");
        }
        System.out.println();
    }

    /**
     * 管理历史学习日志的二级列表面板 (manageRecordFlow)
     * 
     * 主要交互流程：
     * 1. 调取 getMyRecords() 将当前用户的数据悉数拉出并打印。
     * 2. 如果直接按回车，返回上一级操作台。
     * 3. 如果输入 `D + 索引`（如 D0），则理解为要求删除该记录，调用 deleteRecord()。
     * 4. 如果输入纯数字（如 0），则理解为要求对该行记录的字段信息进行重新重写修改。
     */
    private static void manageRecordFlow() {
        List<StudyRecord> records = SERVICE.getMyRecords();
        if (records.isEmpty()) {
            System.out.println("\n" + YELLOW + I18n.get("manage.empty") + RESET + "\n");
            return;
        }
        
        // 打印历史记录卡片
        System.out.println("\n" + BLUE + "╔══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(I18n.get("manage.title"), 54) + BLUE + "║" + RESET);
        System.out.println(BLUE + "╠══════════════════════════════════════════════════════╣" + RESET);
        for (int i = 0; i < records.size(); i++) {
            StudyRecord record = records.get(i);
            String subject = UIUtil.padRight(record.getSubject(), 10);
            // 构造精美对齐的行。%2d 和 %3d 用于预留数字列宽
            String line = String.format(" [%2d] %s | %s | %3d | %s", i, record.getDate(), subject, record.getDuration(), record.getRemarks());
            System.out.println(BLUE + "║" + RESET + UIUtil.formatLine(line, 54) + BLUE + "║" + RESET);
        }
        System.out.println(BLUE + "╚══════════════════════════════════════════════════════╝" + RESET);
        
        System.out.print(YELLOW + "\n" + I18n.get("manage.opt") + RESET);
        String choice = SCANNER.nextLine().trim();

        if (choice.isEmpty()) return; // 直接回车返回

        // 如果命令开头为 D 或 d，进行删除分支
        if (choice.toUpperCase().startsWith("D")) {
            try {
                int index = Integer.parseInt(choice.substring(1)); // 剔除首字母，取得后半部分的索引数字
                if (SERVICE.deleteRecord(index)) {
                    System.out.println("\n" + GREEN + I18n.get("manage.del.success") + RESET + "\n");
                } else {
                    System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n");
                }
            } catch (Exception e) {
                System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n");
            }
        } else {
            // 解析为修改分支
            try {
                int index = Integer.parseInt(choice);
                // 引导捕获覆盖的值
                System.out.print(CYAN + I18n.get("add.date") + RESET);
                LocalDate date = LocalDate.parse(SCANNER.nextLine());
                System.out.print(CYAN + I18n.get("add.subject") + RESET);
                String subject = SCANNER.nextLine();
                System.out.print(CYAN + I18n.get("add.duration") + RESET);
                int duration = Integer.parseInt(SCANNER.nextLine());
                System.out.print(CYAN + I18n.get("add.remark") + RESET);
                String remarks = SCANNER.nextLine();
                
                if (SERVICE.updateRecord(index, date, subject, duration, remarks)) {
                    System.out.println("\n" + GREEN + I18n.get("manage.upd.success") + RESET + "\n");
                } else {
                    System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n");
                }
            } catch (Exception ex) {
                System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n");
            }
        }
    }

    /**
     * 排行榜查询流
     */
    private static void leaderboardFlow() {
        System.out.print(YELLOW + "\n" + I18n.get("lb.prompt") + RESET);
        String choice = SCANNER.nextLine();
        switch (choice) {
            case "1" -> SERVICE.displayLeaderboard("week");
            case "2" -> SERVICE.displayLeaderboard("month");
            default -> SERVICE.displayLeaderboard("all");
        }
    }

    /**
     * 口令修改事务流
     */
    private static void changePasswordFlow() {
        System.out.println("\n" + BLUE + I18n.get("pwd.title") + RESET);
        System.out.print(BLUE + I18n.get("pwd.old") + RESET);
        String oldPwd = SCANNER.nextLine();
        System.out.print(BLUE + I18n.get("pwd.new") + RESET);
        String newPwd = SCANNER.nextLine();
        System.out.println(BLUE + "└──────────────────────────────────────────────────────┘" + RESET);
        
        // 递交服务层完成密码覆盖
        if (SERVICE.changePassword(oldPwd, newPwd)) {
            System.out.println("\n" + GREEN + I18n.get("pwd.success") + RESET + "\n");
        } else {
            System.out.println("\n" + RED + I18n.get("pwd.fail") + RESET + "\n");
        }
    }

    private static void goalFlow() {
        SERVICE.displayGoalProgress();
        System.out.print(YELLOW + I18n.get("goal.ask") + RESET);
        String choice = SCANNER.nextLine();
        if ("y".equalsIgnoreCase(choice.trim())) {
            System.out.print(CYAN + I18n.get("goal.input") + RESET);
            try {
                int hours = Integer.parseInt(SCANNER.nextLine().trim());
                if (hours > 0 && hours <= 100) {
                    SERVICE.setWeeklyGoal(hours * 60);
                    System.out.println("\n" + GREEN + String.format(I18n.get("goal.success"), hours) + RESET + "\n");
                } else {
                    System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n");
                }
            } catch (NumberFormatException e) {
                System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n");
            }
        }
    }

    private static void pomodoroFlow() {
        System.out.println("\n" + RED + I18n.get("pom.title") + RESET);
        System.out.print(RED + I18n.get("pom.sub") + RESET);
        String subject = SCANNER.nextLine();
        System.out.print(RED + I18n.get("pom.min") + RESET);
        try {
            int minutes = Integer.parseInt(SCANNER.nextLine());
            System.out.println(RED + "└──────────────────────────────────────────────────────┘" + RESET);
            SERVICE.startPomodoro(subject, minutes);
        } catch (Exception e) {
            System.out.println("\n" + RED + I18n.get("prompt.invalid") + RESET + "\n");
        }
    }
}
