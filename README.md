# 🐱 抓住巨大山猫机遇 —— 学生时间管理系统
*(Seize the Giant Bobcat Opportunity - Student Time Management System)*

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Java 21+](https://img.shields.io/badge/Java-21%2B-orange.svg)](https://www.oracle.com/java/)

[English](#english) | [中文说明](#中文说明) | [Esperanto](#esperanto)

---

<a name="中文说明"></a>
## 🇨🇳 中文说明

**抓住巨大山猫机遇 —— 学生时间管理系统** 是一款面向学生和极客的高性能、纯终端（CLI）时间管理与学习数据跟踪系统。本项目秉持**“零外部依赖”（Zero-Dependency）**与**“轻量级存取”**的设计哲学，完全基于 JDK 21+ 原生标准库构建，不需要部署任何第三方数据库（如 MySQL/SQLite）或复杂的重量级框架（如 Spring/Hibernate），实现“即开即用、无缝移植”的终端级极客体验。

---

### 🚀 核心架构与哲学 (Architecture & Philosophy)

1. **零外部依赖 (Zero-Dependency)**
   系统不包含任何 Maven、Gradle 或外部编译库。从底层的终端对齐排版、多语言字典映射，到对象持久化引擎，均使用 Java 原生 API（100% Native JDK API）纯手工编写。这使得系统拥有极高的编译效率与跨平台移植性。

2. **I/O 分离式面板设计**
   为了提供高可读性与清晰的数据交互界面，控制台操作面板被严谨地物理分割为三大引脚端口：
   - **`[ 数据输入端口 ]` (DATA INPUT PORT)**: 负责用户行为数据的捕获，包括学习记录的手动提交、历史日志的管理/覆写、轻量级番茄专注守护线程（Pomodoro Daemon）的启动、以及每周指标参数的动态校准。
   - **`[ 数据输出端口 ]` (DATA OUTPUT PORT)**: 负责高维度学习数据的处理与可视化反馈，包括 12 周活动像素热力图的生成、学科用时分配百分比进度条分析、学习打卡连胜统计引擎、以及多维度的全局排行榜（周榜、月榜、总榜）数据查询，并支持生成符合 RFC 4180 标准的 CSV 转储文件。
   - **`[ 系统配置 ]` (SYSTEM CONFIG)**: 负责会话的生命周期管理（注册、登录、覆写密码、销毁 Session），以及系统内核元数据的打印。

3. **本地对象序列化持久化引擎**
   数据存取基于 Java 原生的二进制对象序列化（Java Object Serialization）技术。通过 `ObjectOutputStream` 与 `ObjectInputStream` 将用户状态与记录直接“冷冻”存储至本地根目录的二进制文件（`users.dat` 与 `records.dat`）中，确保不同用户之间的数据在多用户状态下拥有良好的物理隔离与安全性。

---

### 👥 默认演示用户与测试数据集

为了使新下载本系统的用户能够立刻体验本程序的数据分析能力（如生成完整的热力图、计算复杂的连胜打卡指标、比对全局排行榜等），系统内置了**自动测试数据注入机制（DataInitializer）**：
- **首次启动触发**：当系统检测到本地无任何用户数据文件（系统首次部署）时，会自动在底层数据库注入 **4 个预设演示账号**。
- **随机记录注入**：系统会为这 4 个用户分别随机生成过去 84 天（12 周）内的 **30 条真实学习记录**，科目涵盖“数学、英语、Java编程、算法、数据库、前端开发、体育”，单次时长随机分布在 30 至 120 分钟之间。总共 120 条数据会被安全持久化。
- **预设演示账户列表 (默认密码均为 `password123`)**：
  - `Miku` —— 本地测试默认首选账号。
  - `Teto`
  - `Kafu`
  - `Zundamon`

> **提示**：若想恢复纯净无数据系统，只需在关机状态下将根目录生成的 `users.dat` 和 `records.dat` 文件物理删除，再次启动后自行注册新账号即可。

---

### 🎁 系统内置彩蛋 (Easter Eggs)

系统内核集成了两组用于展示终端渲染能力的趣味彩蛋指令。用户可在登录后的操作面板提示符处直接键入以下隐藏指令：

1. **`moo` / `apt moo` / `apt-get moo` —— 奔跑的山猫动画**
   向经典的 Debian 包管理器 `apt` 致敬。系统将会在控制台启动一个包含 15 帧的局部无闪烁 ASCII 字符动画。山猫将会以交替踏步的形态横向奔跑越过控制台，并带有一段“该山猫有着超级牛力”的文字反馈。该动画基于 ANSI 光标定位控制符 `\033[8A`（光标上移）实现原地覆写。
2. **`pride` —— 横向彩虹流动动画**
   输入 `pride` 将启动包含 20 帧的横向流动炫彩霓虹背景墙动画，并在终端打印“🏳️‍🌈 Celebrate Love & Pride! 🏳️‍🌈”，以此庆祝多元与爱。

---

### 🛠️ 全平台原生打包指南 (Native Deployment)

虽然本项目支持通过通用命令 `/usr/lib/jvm/java-25-openjdk/bin/java -jar target/TimeManager.jar` 直接运行，但为了实现真正的极客便携性，项目利用了 JDK 原生的自打包工具链 `jpackage`，能够将编译出的字节码与裁剪版的 JRE（运行环境）打包成独立的无需安装 Java 环境的原生二进制程序。

#### 1. 编译生成基础 JAR 载体
在终端中执行编译脚本：
```bash
./build_jar.sh
```
这将在 `target/` 目录下生成通用的、包含主清单文件的 `TimeManager.jar`。

#### 2. 原生打包（需要编译环境安装对应平台的 JDK 14+ 及工具链）
根据您的运行操作系统，选择执行以下自适应打包脚本：
- **Linux**: 执行 `./package_linux.sh`
  - *输出*: 生成免安装绿色二进制运行文件夹，并可自动向宿主机生成桌面启动快捷方式（Desktop Shortcut）。
- **Windows**: 双击执行 `package_windows.bat`
  - *输出*: 需要本地装有 WiX Toolset。生成包含自解压功能的 `.exe` 原生安装向导。
- **macOS**: 执行 `./package_mac.sh`
  - *输出*: 生成 macOS 原生应用包 `.app` 应用程序。

---

### 📄 开源许可证说明
本项目完全遵守 **GNU GPLv3 (GNU General Public License v3)** 协议发布。
所有基于本系统二次开发或集成的衍生软件，都必须以相同的开源许可协议进行开源，以促进自由软件社区的发展与交流。

---

<a name="english"></a>
## 🇬🇧 English Description

**Seize the Giant Bobcat Opportunity - Student Time Management System** is a high-performance, CLI-based, zero-dependency time management and academic tracking tool designed for students and geeks. By adhering to a strict **"Zero-Dependency"** and **"Ultra-Lightweight Storage"** engineering philosophy, this software runs entirely on JDK 21+ APIs and standard libraries. It eliminates the need for heavyweight frameworks or external database daemons (like MySQL or SQLite), providing a truly portable "unzip-and-run" terminal utility.

---

### 🚀 Architecture & Philosophy

1. **Zero-Dependency**
   The project does not contain any Gradle or Maven build configurations. Everything—from ANSI screen formatting and multi-lingual dictionary maps to the local storage engine—is written from scratch using Java's standard libraries.

2. **I/O Segregation Design**
   To optimize human-computer interaction, the CLI dashboard is segregated into three distinct ports:
   - **`[ DATA INPUT PORT ]`**: Handles user data capture, including record submission, historical log modifications, the Pomodoro Daemon countdown, and weekly parameter constraints.
   - **`[ DATA OUTPUT PORT ]`**: Handles data aggregation and feedback, including 12-week GitHub-style activity heatmaps, subject allocation vector analysis, streaks computation, leaderboard database queries, and RFC-4180-compliant CSV report exporting.
   - **`[ SYSTEM CONFIG ]`**: Manages the Session lifecycle (Login, Registration, Token overrides, and session termination) alongside kernel metadata printing.

3. **Binary Serialization Engine**
   Data is stored using Java's native binary serialization. Objects are serialized into local `.dat` files (`users.dat` and `records.dat`) in the program's root directory, ensuring complete physical data isolation.

---

### 👥 Default Demo Users & Initial Datasets

To ensure new users can instantly experience the analytical features (such as checking heatmaps and leaderboards), the application features an automatic **mock data injection mechanism (DataInitializer)**:
- **First-run trigger**: If the system detects that no local databases exist, it automatically registers **4 default demo users**.
- **Mock data generation**: For each of the 4 users, the system injects **30 random study records** spanning the past 84 days (12 weeks) across subjects like Math, English, Java, Algorithms, Database, and Frontend, with durations between 30 and 120 minutes.
- **Default Accounts (Password for all accounts: `password123`)**:
  - `Miku` —— The default test account.
  - `Teto`
  - `Kafu`
  - `Zundamon`

> **Note**: To reset the database to a clean slate, shut down the application and delete the `users.dat` and `records.dat` files in the root folder.

---

### 🎁 System Easter Eggs

1. **`moo` / `apt moo` / `apt-get moo` —— Running Bobcat Animation**
   A tribute to Debian's package manager. It triggers a 15-frame ASCII animation of a running Bobcat with the statement: "This bobcat has Super Cow Powers." The animation runs smoothly without screen flicker using the ANSI `\033[8A` cursor code.
2. **`pride` —— Rainbow Wave Animation**
   Triggers a 20-frame horizontal Pride animation and prints "🏳️‍🌈 Celebrate Love & Pride! 🏳️‍🌈".

---

### 🛠️ Native Packaging via jpackage

While the program runs using `java -jar target/TimeManager.jar`, you can package it into standalone binaries using JDK's standard `jpackage` utility.

#### 1. Compile Base Executable JAR
```bash
./build_jar.sh
```
This generates the universal executable `TimeManager.jar` under `target/`.

#### 2. Build Native Application (Requires JDK 14+ on compiling machine)
Run the script matching your target operating system:
- **Linux**: `./package_linux.sh`
- **Windows**: `package_windows.bat`
- **macOS**: `./package_mac.sh`

---

### 📄 License
This program is open-source software licensed under the **GNU GPLv3 (GNU General Public License v3)**.

---

<a name="esperanto"></a>
## 🟩 Esperanto Priskribo

**Kapti la Grandan Linkan Ŝancon - Studenta Temp-Administra Sistemo** estas optimigita, terminal-bazita kaj tute sen-dependeca temp-administrilo por studentoj kaj programistoj. Ĝi funkcias per la normaj JDK 21+ bibliotekoj kaj bezonas neniun eksteran datumbazon (kiel MySQL aŭ SQLite) aŭ pezajn kadrojn.

---

### 🚀 Arkitekturo kaj Trajtoj

1. **Nula Dependeco**
   Neniu Maven aŭ Gradle. Ĉio, inkluzive de la ANSI-ekrana formatilo, la lingvo-vortaroj, kaj la arĥiva motoro, estas programita en pura Java lingvo.

2. **Disigo de Enigaj kaj Eligaj Havenoj**
   La CLI-panelo estas dividita en tri sekciojn:
   - **`[ DATUMA ENIGA PORTO ]`**: Traktas enigon de studtempoj, administradon de logdosieroj, Pomodoro-demonon kaj semajnajn parametrojn.
   - **`[ DATUMA ELIGA PORTO ]`**: Montras la 12-semajnan aktivecan matricon (varmecomapo), temo-procentojn, sinsekvajn tagojn, rangotabelon kaj eksportas al CSV.
   - **`[ SISTEMA AGORDO ]`**: Administras ensaluton, registriĝon, pasvorton kaj montras sistemajn metadatumojn.

3. **Duuma Arĥiva Motoro**
   La datumoj estas konservitaj kiel duumaj dosieroj (`users.dat` kaj `records.dat`) en la radika dosierujo per la naskiĝa Java arĥivigo (`ObjectOutputStream`).

---

### 👥 Defaŭltaj Demonstraj Uzantoj

Kiam vi unue lanĉas la sistemon, la integra **DataInitializer** aŭtomate injektas demonstrajn datumojn:
- Aŭtomate kreas **4 demonstrajn uzantojn** kun la pasvorto `password123`.
- Injektas **30 studajn diskojn** por ĉiu uzanto tra la pasintaj 12 semajnoj.
- **Defaŭltaj Kontoj (Pasvorto por ĉiuj: `password123`)**:
  - `Miku` —— La ĉefa testa konto.
  - `Teto`
  - `Kafu`
  - `Zundamon`

---

### 🎁 Paskaj Ovo-Kajadoj (Paskaj Ovoj)

1. **`moo` / `apt moo` / `apt-get moo` —— Kura Linko**
   Omaĝo al `apt` de Debian. Ĝi montras 15-framan ASCII-animacion de kura Linko kun la frazo: "Ĉi tiu linko havas Super Bovinajn Fortojn." Ĝi uzas la ANSI-kodon `\033[8A` por senpenta redensigado.
2. **`pride` —— Kolora Flag-Ondo**
   Montras 20-framan fluidan animacion kaj la tekston "🏳️‍🌈 Celebrate Love & Pride! 🏳️‍🌈".

---

### 🛠️ Naskiĝa Pakado per jpackage

#### 1. Generi la bazan JAR
```bash
./build_jar.sh
```
Ĝi generas `TimeManager.jar` en la dosierujo `target/`.

#### 2. Konstrui por via Operaciumo (Bezonas JDK 14+ sur la maŝino)
Rulu la skripton por via sistemo:
- **Linukso**: `./package_linux.sh`
- **Vindozo**: `package_windows.bat`
- **Mac**: `./package_mac.sh`

---

### 📄 Permesilo
Tiu programaro estas provizita sub la kondiĉoj de la permesilo **GNU GPLv3**.
