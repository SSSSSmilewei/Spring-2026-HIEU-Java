package util; // 声明当前代码位于 util 包（工具文件夹）中

import java.util.HashMap; // 导入 Java 中的哈希映射类。HashMap 用于存储“键值对”(Key-Value)，类似于字典里的“单词-释义”。
import java.util.Map;     // 导入映射接口。Map 是 HashMap 等具体实现类的抽象规范。

/**
 * 轻量级多语言管理类 (I18n / Internationalization)
 * 
 * 为什么叫 I18n？
 * 因为 Internationalization 这个单词首字母是 I，尾字母是 n，中间正好有 18 个字母。
 * 
 * 这个类的作用是：
 * 根据系统当前的语言设置（中文 zh、英文 en、世界语 eo），将各种提示文字（如“请输入用户名”）翻译成对应的语言。
 * 即使是一个没有写过 Java 的人，也能看出这里就像是在装配三本字典（中文词典、英文词典、世界语词典）。
 */
public class I18n {
    // 静态变量：用于保存当前系统选用的语言，默认是 "zh" (中文)
    // static 表示这个变量是属于类本身的，而不是某个具体的对象，全局只有一份。
    private static String currentLang = "zh";

    // 静态常量字典数据库：
    // 最外层的 Map 的键是语言代号（如 "zh"），值是那门语言对应的“子词典”（又是一个 Map）。
    // 子词典的键是翻译项的 ID（例如 "login.success"），值是最终翻译好的文本。
    private static final Map<String, Map<String, String>> dictionary = new HashMap<>();

    // 静态初始化代码块 (static block)。
    // 当 Java 虚拟机第一次加载这个类时，这部分代码会自动执行一次，用于装填词典数据。
    static {
        // ==========================================
        // 1. 装配中文词典 (zh)
        // ==========================================
        Map<String, String> zh = new HashMap<>(); // 创建中文词典的内存空间
        zh.put("init.system", "正在初始化系统资源...");
        zh.put("title.guest", "  📚 学习时间管理平台 📚");
        zh.put("guest.opt.login", "  ► 1. 👤 用户登录");
        zh.put("guest.opt.register", "  ► 2. 📝 用户注册");
        zh.put("guest.opt.lang", "  ► 3. 🌐 切换语言");
        zh.put("guest.opt.exit", "  ► 4. 🚪 退出系统");
        zh.put("prompt.choice", "👉 请选择操作: ");
        zh.put("prompt.invalid", "❌ 无效指令，请重新输入。");
        zh.put("exit.goodbye", "  👋 感谢使用，再见！");
        zh.put("login.title", "┌─── 👤 用户登录 ──────────────────────────────────────┐");
        zh.put("login.user", "│ 请输入用户名: ");
        zh.put("login.pwd", "│ 请输入密码: ");
        zh.put("login.success", "🎉 登录成功！系统就绪。今天打算解决什么 bug？");
        zh.put("login.fail", "❌ 用户名或密码错误，请重试。");
        zh.put("register.title", "┌─── 📝 用户注册 ──────────────────────────────────────┐");
        zh.put("register.user", "│ 请设置用户名: ");
        zh.put("register.pwd", "│ 请设置密码: ");
        zh.put("register.success", "✅ 注册成功！请使用新账号登录。");
        zh.put("register.fail", "❌ 注册失败：用户名可能已存在或输入为空。");
        
        zh.put("user.title", "  🎯 核心操作节点 [当前认证用户: %s]");
        zh.put("user.port.in", "  [ 数据输入端口 ]");
        zh.put("user.opt.1", "  ► 1. ⏱️  提交学习时间");
        zh.put("user.opt.2", "  ► 2. 📋 管理历史记录");
        zh.put("user.opt.3", "  ► 3. 🍅 开启番茄钟");
        zh.put("user.opt.4", "  ► 4. 🎯 设定本周目标");

        zh.put("user.port.out", "  [ 数据输出端口 ]");
        zh.put("user.opt.5", "  ► 5. 🔥 查看我的热力图");
        zh.put("user.opt.6", "  ► 6. 📊 学科时间分布");
        zh.put("user.opt.7", "  ► 7. 📈 趋势与连胜统计");
        zh.put("user.opt.8", "  ► 8. 🏆 查看排行榜");
        zh.put("user.opt.9", "  ► 9. 💾 导出CSV报告");

        zh.put("user.port.sys", "  [ 系统配置 ]");
        zh.put("user.opt.10", "  ► 10.🔐 覆盖当前密码");
        zh.put("user.opt.11", "  ► 11.ℹ️ 关于系统内核");
        zh.put("user.opt.12", "  ► 12.🚪 终止终端会话");
        zh.put("logout.success", "✅ 会话已终止。已安全退出登录，祝你有美好的一天。");
        
        zh.put("about.title", "  ℹ️ 关于系统内核");
        zh.put("about.name", "项目代号 : 抓住巨大山猫机遇 --学生时间管理系统");
        zh.put("about.devs", "开 发 人 : 围笑，繁华道尽，Nu:Yoah");
        zh.put("about.arch", "核心架构 : 100% 原生 JDK，零第三方依赖。本地序列化引擎存储。");
        zh.put("about.ai", "A I 引擎 : Gemini 3.1pro");
        zh.put("about.license", "开源协议 : GNU GPLv3");
        zh.put("about.easteregg", "该山猫有着超级牛力。");

        zh.put("add.title", "┌─── ⏱️ 记录学习时间 ──────────────────────────────────┐");
        zh.put("add.date", "│ 输入日期 (YYYY-MM-DD, 留空为今天): ");
        zh.put("add.subject", "│ 输入科目: ");
        zh.put("add.duration", "│ 输入时长 (分钟): ");
        zh.put("add.remark", "│ 输入备注: ");
        zh.put("add.success", "✅ 记录已同步到本地数据库。");
        zh.put("add.fail", "❌ 数据提交失败: ");

        zh.put("manage.title", "  📋 我的学习记录日志");
        zh.put("manage.empty", "  数据库中无匹配记录。");
        zh.put("manage.opt", "输入索引号进行修改，或输入 D+索引号删除 (例如 D0)，直接按回车返回: ");
        zh.put("manage.del.success", "✅ 记录节点已抹除！");
        zh.put("manage.upd.success", "✅ 记录节点已重写！");
        
        zh.put("heatmap.title", "  🔥 过去 12 周活跃热力图");
        zh.put("heatmap.legend", "  图例: \u001B[90m░░\u001B[0m 0 | \u001B[32m▒▒\u001B[0m 1~59m | \u001B[33m▓▓\u001B[0m 60~119m | \u001B[31m██\u001B[0m 120+m");

        zh.put("lb.title", "  🏆 %s 学习排名向量图");
        zh.put("lb.week", "本周");
        zh.put("lb.month", "本月");
        zh.put("lb.all", "总计");
        zh.put("lb.prompt", "请分配数据查询范围 (1.本周 2.本月 3.总榜, 默认为总榜): ");

        zh.put("pom.title", "  🍅 番茄钟守护进程");
        zh.put("pom.sub", "目标执行脚本 (科目): ");
        zh.put("pom.min", "执行线程存活时间 (分钟): ");
        zh.put("pom.start", "🎯 启动挂起线程: ");
        zh.put("pom.tick", "⏲️  等待唤醒: ");
        zh.put("pom.finish", "🌟 进程结束，恭喜你完成了一次深度算力投入！");
        zh.put("pom.auto", "✅ 数据管道已自动向系统持久化该时间块。");

        zh.put("pwd.title", "┌─── 🔐 覆写口令 ──────────────────────────────────────┐");
        zh.put("pwd.old", "│ 原始口令: ");
        zh.put("pwd.new", "│ 新口令签名: ");
        zh.put("pwd.success", "✅ 口令凭证已更新。");
        zh.put("pwd.fail", "❌ Auth失败：凭证不匹配。");

        zh.put("dist.title", "  📊 学习资源分配");
        zh.put("dist.empty", "  无可用数据集进行分析。");

        zh.put("trend.title", "  📈 数据流与增长曲线");
        zh.put("trend.week", "  当前循环: %d min (上一循环: %d min) | 导数: %s %s");
        zh.put("trend.up", "正增长 %d%%");
        zh.put("trend.down", "负增长 %d%%");
        zh.put("trend.flat", "水平");
        zh.put("trend.boom", "非线性爆发");
        zh.put("trend.streak.cur", "  🔥 线程连续不中断活跃天数: %d 天");
        zh.put("trend.streak.max", "  🏆 理论最高并发连胜天数: %d 天");

        zh.put("goal.title", "  🎯 本周指标状态量");
        zh.put("goal.none", "  [警告] 系统未检测到当前周期的约束指标！");
        zh.put("goal.target", "  🎯 约束目标: %d hr %d min");
        zh.put("goal.current", "  ⏱️  当前吞吐: %d hr %d min");
        zh.put("goal.progress", "  📈 负载进度: [%s] %3d%%");
        zh.put("goal.done", "  🌟 指标溢出！系统负荷已达到预定最大值！");
        zh.put("goal.ask", "👉 重新校准周约束值(小时)？(y/n): ");
        zh.put("goal.input", "输入新参数 (1-100): ");
        zh.put("goal.success", "✅ 约束器已重置为 %d 小时！");

        zh.put("csv.title", "  ✅ 数据流已打包成功导出！");
        zh.put("csv.loc", "  📁 指针位置: %s");
        zh.put("csv.fail", "❌ IO异常，无法转储数据: ");

        dictionary.put("zh", zh); // 将装配好的中文词典放入大词典中，关联“zh”这个键

        // ==========================================
        // 2. 装配英文词典 (en)
        // ==========================================
        Map<String, String> en = new HashMap<>(); // 创建英文词典的内存空间
        en.put("init.system", "Initializing system kernel modules...");
        en.put("title.guest", "  📚 Study Time Management Console 📚");
        en.put("guest.opt.login", "  ► 1. 👤 Establish Session (Login)");
        en.put("guest.opt.register", "  ► 2. 📝 Allocate User (Register)");
        en.put("guest.opt.lang", "  ► 3. 🌐 Switch Locale / 切换语言");
        en.put("guest.opt.exit", "  ► 4. 🚪 Terminate Process (Exit)");
        en.put("prompt.choice", "👉 Execute command: ");
        en.put("prompt.invalid", "❌ Command not found. Please try again.");
        en.put("exit.goodbye", "  👋 Kernel shutting down, goodbye!");
        en.put("login.title", "┌─── 👤 Establish Session ─────────────────────────────┐");
        en.put("login.user", "│ Username: ");
        en.put("login.pwd", "│ Password: ");
        en.put("login.success", "🎉 Session established! System Ready. What's the plan for today?");
        en.put("login.fail", "❌ Authentication failed. Incorrect credentials.");
        en.put("register.title", "┌─── 📝 Allocate User ─────────────────────────────────┐");
        en.put("register.user", "│ Set Username: ");
        en.put("register.pwd", "│ Set Password: ");
        en.put("register.success", "✅ User allocated successfully! Please establish session.");
        en.put("register.fail", "❌ Allocation failed: Null or duplicated username.");

        en.put("user.title", "  🎯 Core Operations Node [Auth User: %s]");
        en.put("user.port.in", "  [ DATA INPUT PORT ]");
        en.put("user.opt.1", "  ► 1. ⏱️  Commit Study Record");
        en.put("user.opt.2", "  ► 2. 📋 Manage Local Logs");
        en.put("user.opt.3", "  ► 3. 🍅 Start Pomodoro Daemon");
        en.put("user.opt.4", "  ► 4. 🎯 Set Weekly Params");

        en.put("user.port.out", "  [ DATA OUTPUT PORT ]");
        en.put("user.opt.5", "  ► 5. 🔥 Render Activity Matrix");
        en.put("user.opt.6", "  ► 6. 📊 Subject Allocation Vector");
        en.put("user.opt.7", "  ► 7. 📈 Compile Trend & Streaks");
        en.put("user.opt.8", "  ► 8. 🏆 Query Leaderboard DB");
        en.put("user.opt.9", "  ► 9. 💾 Dump Data to CSV");

        en.put("user.port.sys", "  [ SYSTEM CONFIG ]");
        en.put("user.opt.10", "  ► 10.🔐 Override Auth Token");
        en.put("user.opt.11", "  ► 11.ℹ️ Print Kernel Metadata");
        en.put("user.opt.12", "  ► 12.🚪 Destroy Session");
        en.put("logout.success", "✅ Session Destroyed. Have a nice day.");

        en.put("about.title", "  ℹ️ Kernel Metadata");
        en.put("about.name", "Project: Seize the Giant Bobcat Opportunity - Time Manager");
        en.put("about.devs", "Devs   : Weixiao, Fanhuadaojin, Nu:Yoah");
        en.put("about.arch", "Arch   : 100% Native JDK, Zero-Dep. Standard File I/O Engine.");
        en.put("about.ai", "AI Unit: Gemini 3.1pro");
        en.put("about.license", "License: GNU GPLv3");
        en.put("about.easteregg", "This bobcat has Super Cow Powers...");

        en.put("add.title", "┌─── ⏱️ Commit Study Record ──────────────────────────┐");
        en.put("add.date", "│ Date (YYYY-MM-DD, empty for today): ");
        en.put("add.subject", "│ Subject: ");
        en.put("add.duration", "│ Duration (min): ");
        en.put("add.remark", "│ Remarks: ");
        en.put("add.success", "✅ Record synced to local storage.");
        en.put("add.fail", "❌ Write operation failed: ");

        en.put("manage.title", "  📋 Study Logs Output");
        en.put("manage.empty", "  0 records matched in database.");
        en.put("manage.opt", "Enter index to rewrite, D+index to drop (e.g., D0), or ENTER to return: ");
        en.put("manage.del.success", "✅ Node dropped!");
        en.put("manage.upd.success", "✅ Node rewritten!");
        
        en.put("heatmap.title", "  🔥 12-Week Activity Matrix");
        en.put("heatmap.legend", "  Legend: \u001B[90m░░\u001B[0m 0 | \u001B[32m▒▒\u001B[0m 1~59m | \u001B[33m▓▓\u001B[0m 60~119m | \u001B[31m██\u001B[0m 120+m");

        en.put("lb.title", "  🏆 %s Leaderboard Query");
        en.put("lb.week", "Weekly");
        en.put("lb.month", "Monthly");
        en.put("lb.all", "All-Time");
        en.put("lb.prompt", "Input query scope (1.Week 2.Month 3.All-Time, default=3): ");

        en.put("pom.title", "  🍅 Pomodoro Daemon");
        en.put("pom.sub", "Target task: ");
        en.put("pom.min", "Thread TTL (min): ");
        en.put("pom.start", "🎯 Invoking thread: ");
        en.put("pom.tick", "⏲️  Waiting to wake: ");
        en.put("pom.finish", "🌟 Process finished! Deep work session completed.");
        en.put("pom.auto", "✅ Data pipeline automatically persisted this block.");

        en.put("pwd.title", "┌─── 🔐 Override Auth Token ───────────────────────────┐");
        en.put("pwd.old", "│ Current Token: ");
        en.put("pwd.new", "│ New Token: ");
        en.put("pwd.success", "✅ Auth token overridden.");
        en.put("pwd.fail", "❌ Validation failed. Tokens do not match.");

        en.put("dist.title", "  📊 Subject Allocation Vector");
        en.put("dist.empty", "  No dataset found.");

        en.put("trend.title", "  📈 Trend & Streaks Engine");
        en.put("trend.week", "  Current loop: %d min (Prev: %d min) | Delta: %s %s");
        en.put("trend.up", "Positive %d%%");
        en.put("trend.down", "Negative %d%%");
        en.put("trend.flat", "Stagnant");
        en.put("trend.boom", "Non-linear burst");
        en.put("trend.streak.cur", "  🔥 Uninterrupted thread days: %d");
        en.put("trend.streak.max", "  🏆 Max theoretical concurrency: %d days");

        en.put("goal.title", "  🎯 Weekly Parameter Constraints");
        en.put("goal.none", "  [Warning] Constraint not declared for current cycle!");
        en.put("goal.target", "  🎯 Limit value: %d hr %d min");
        en.put("goal.current", "  ⏱️  Current load: %d hr %d min");
        en.put("goal.progress", "  📈 Load factor: [%s] %3d%%");
        en.put("goal.done", "  🌟 Constraint breached! System load maxed out.");
        en.put("goal.ask", "👉 Recalibrate constraints (hours)? (y/n): ");
        en.put("goal.input", "Input parameter (1-100): ");
        en.put("goal.success", "✅ Calibrated to %d hours!");

        en.put("csv.title", "  ✅ Database dump successful!");
        en.put("csv.loc", "  📁 Pointer: %s");
        en.put("csv.fail", "❌ I/O exception during dump: ");

        dictionary.put("en", en); // 将装配好的英文词典放入大词典中，关联“en”这个键

        // ==========================================
        // 3. 装配世界语词典 (eo - Esperanto)
        // ==========================================
        Map<String, String> eo = new HashMap<>(); // 创建世界语词典的内存空间
        eo.put("init.system", "Komencante sistemajn modulojn...");
        eo.put("title.guest", "  📚 Studa Tempo Administra Konzolo 📚");
        eo.put("guest.opt.login", "  ► 1. 👤 Krei Seancon (Ensaluti)");
        eo.put("guest.opt.register", "  ► 2. 📝 Asigni Uzanton (Registriĝi)");
        eo.put("guest.opt.lang", "  ► 3. 🌐 Ŝanĝi Lokon / Switch Language");
        eo.put("guest.opt.exit", "  ► 4. 🚪 Detrui Proceson (Eliri)");
        eo.put("prompt.choice", "👉 Rulu komandon: ");
        eo.put("prompt.invalid", "❌ Komando ne trovita. Bonvolu provi denove.");
        eo.put("exit.goodbye", "  👋 Kerno fermiĝas, ĝis revido!");
        eo.put("login.title", "┌─── 👤 Krei Seancon ──────────────────────────────────┐");
        eo.put("login.user", "│ Uzantnomo: ");
        eo.put("login.pwd", "│ Pasvorto: ");
        eo.put("login.success", "🎉 Seanco kreita! Sistemo preta. Kio estas la plano por hodiaŭ?");
        eo.put("login.fail", "❌ Aŭtentikigo malsukcesis. Malĝustaj detaloj.");
        eo.put("register.title", "┌─── 📝 Asigni Uzanton ────────────────────────────────┐");
        eo.put("register.user", "│ Agordu Uzantnomon: ");
        eo.put("register.pwd", "│ Agordu Pasvorton: ");
        eo.put("register.success", "✅ Uzanto asignita sukcese! Bonvolu krei seancon.");
        eo.put("register.fail", "❌ Asigno malsukcesis: Malplena aŭ duplikata nomo.");

        eo.put("user.title", "  🎯 Kerna Operacia Nodo [Uzanto: %s]");
        eo.put("user.port.in", "  [ DATUMA ENIGA PORTO ]");
        eo.put("user.opt.1", "  ► 1. ⏱️  Enigi Studan Registron");
        eo.put("user.opt.2", "  ► 2. 📋 Administri Lokajn Registrojn");
        eo.put("user.opt.3", "  ► 3. 🍅 Lanĉi Pomodoro-Demonon");
        eo.put("user.opt.4", "  ► 4. 🎯 Agordi Semajnajn Parametrojn");

        eo.put("user.port.out", "  [ DATUMA ELIGA PORTO ]");
        eo.put("user.opt.5", "  ► 5. 🔥 Bildigi Aktivecan Matricon");
        eo.put("user.opt.6", "  ► 6. 📊 Temo-Asigna Vektoro");
        eo.put("user.opt.7", "  ► 7. 📈 Kompili Tendencojn kaj Sinsekvojn");
        eo.put("user.opt.8", "  ► 8. 🏆 Demandi Rangotabelan Datumbazon");
        eo.put("user.opt.9", "  ► 9. 💾 Elverŝi Datumojn al CSV");

        eo.put("user.port.sys", "  [ SISTEMA AGORDO ]");
        eo.put("user.opt.10", "  ► 10.🔐 Anstataŭigi Aŭtentikigan Ĵetonon");
        eo.put("user.opt.11", "  ► 11.ℹ️ Presi Kernajn Metadatumojn");
        eo.put("user.opt.12", "  ► 12.🚪 Detrui Seancon");
        eo.put("logout.success", "✅ Seanco detruita. Bonan tagon.");

        eo.put("about.title", "  ℹ️ Kernaj Metadatumoj");
        eo.put("about.name", "Projekto: Kapti la Grandan Linkan Ŝancon - Temp-Administrilo");
        eo.put("about.devs", "Programistoj: Weixiao, Fanhuadaojin, Nu:Yoah");
        eo.put("about.arch", "Arkitekturo: 100% Naskiĝa JDK, Nul-Dependa. Norma Dosiera IO-Motoro.");
        eo.put("about.ai", "AI Unuo: Gemini 3.1pro");
        eo.put("about.license", "Permesilo: GNU GPLv3");
        eo.put("about.easteregg", "Ĉi tiu linko havas Super Bovinajn Fortojn...");

        eo.put("add.title", "┌─── ⏱️ Enigi Studan Registron ───────────────────────┐");
        eo.put("add.date", "│ Dato (YYYY-MM-DD, malplena por hodiaŭ): ");
        eo.put("add.subject", "│ Temo: ");
        eo.put("add.duration", "│ Daŭro (min): ");
        eo.put("add.remark", "│ Rimarkoj: ");
        eo.put("add.success", "✅ Registro sinkronigita al loka stokado.");
        eo.put("add.fail", "❌ Skriba operacio malsukcesis: ");

        eo.put("manage.title", "  📋 Studaj Registroj Eligo");
        eo.put("manage.empty", "  0 registroj kongruas en datumbazo.");
        eo.put("manage.opt", "Enigu indicon por reverki, D+indico por faligi (ekz. D0), aŭ ENTER por reveni: ");
        eo.put("manage.del.success", "✅ Nodo faligita!");
        eo.put("manage.upd.success", "✅ Nodo reverkita!");
        
        eo.put("heatmap.title", "  🔥 12-Semajna Aktiveca Matrico");
        eo.put("heatmap.legend", "  Legendo: \u001B[90m░░\u001B[0m 0 | \u001B[32m▒▒\u001B[0m 1~59m | \u001B[33m▓▓\u001B[0m 60~119m | \u001B[31m██\u001B[0m 120+m");

        eo.put("lb.title", "  🏆 %s Rangotabela Demando");
        eo.put("lb.week", "Semajna");
        eo.put("lb.month", "Monata");
        eo.put("lb.all", "Ĉiama");
        eo.put("lb.prompt", "Enigu demandan amplekson (1.Semajna 2.Monata 3.Ĉiama, defaŭlto=3): ");

        eo.put("pom.title", "  🍅 Pomodoro-Demono");
        eo.put("pom.sub", "Cela tasko: ");
        eo.put("pom.min", "Fadena TTL (min): ");
        eo.put("pom.start", "🎯 Alvokanta fadenon: ");
        eo.put("pom.tick", "⏲️  Atendanta vekiĝon: ");
        eo.put("pom.finish", "🌟 Proceso finita! Profunda labora seanco kompleta.");
        eo.put("pom.auto", "✅ Datuma dukto aŭtomate persistis ĉi tiun blokon.");

        eo.put("pwd.title", "┌─── 🔐 Anstataŭigi Aŭtentikigan Ĵetonon ────────────────┐");
        eo.put("pwd.old", "│ Nuna Ĵetono: ");
        eo.put("pwd.new", "│ Nova Ĵetono: ");
        eo.put("pwd.success", "✅ Aŭtentikiga ĵetono anstataŭigita.");
        eo.put("pwd.fail", "❌ Validigo malsukcesis. Ĵetonoj ne kongruas.");

        eo.put("dist.title", "  📊 Temo-Asigna Vektoro");
        eo.put("dist.empty", "  Neniu datuma aro trovita.");

        eo.put("trend.title", "  📈 Tendenca kaj Sinsekva Motoro");
        eo.put("trend.week", "  Nuna ciklo: %d min (Antaŭa: %d min) | Delta: %s %s");
        eo.put("trend.up", "Pozitiva %d%%");
        eo.put("trend.down", "Negativa %d%%");
        eo.put("trend.flat", "Stagna");
        eo.put("trend.boom", "Ne-lineara eksplodo");
        eo.put("trend.streak.cur", "  🔥 Seninterrompaj fadenaj tagoj: %d");
        eo.put("trend.streak.max", "  🏆 Maksimuma teoria samtempeco: %d tagoj");

        eo.put("goal.title", "  🎯 Semajnaj Parametraj Limigoj");
        eo.put("goal.none", "  [Warning] Limigo ne deklarita por nuna ciklo!");
        eo.put("goal.target", "  🎯 Limiga valoro: %d hr %d min");
        eo.put("goal.current", "  ⏱️  Nuna ŝarĝo: %d hr %d min");
        eo.put("goal.progress", "  📈 Ŝarĝa faktoro: [%s] %3d%%");
        eo.put("goal.done", "  🌟 Limigo rompita! Sistema ŝarĝo maksimumigita.");
        eo.put("goal.ask", "👉 Rekalibri limigojn (horoj)? (y/n): ");
        eo.put("goal.input", "Enigu parametron (1-100): ");
        eo.put("goal.success", "✅ Kalibrita al %d horoj!");

        eo.put("csv.title", "  ✅ Datumbaza elverŝo sukcesa!");
        eo.put("csv.loc", "  📁 Montrilo: %s");
        eo.put("csv.fail", "❌ I/O escepto dum elverŝo: ");

        dictionary.put("eo", eo); // 将装配好的世界语词典放入大词典中，关联“eo”这个键
    }

    /**
     * 设置当前语言的全局函数
     *
     * @param lang 目标语言代码（如 "zh", "en", "eo"）
     */
    public static void setLanguage(String lang) {
        if (dictionary.containsKey(lang)) {
            currentLang = lang;
        }
    }

    /**
     * 获取当前语言
     */
    public static String getLanguage() {
        return currentLang;
    }

    /**
     * 根据键获取翻译文本
     */
    public static String get(String key) {
        return dictionary.get(currentLang).getOrDefault(key, key);
    }
}
