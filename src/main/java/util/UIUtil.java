package util; // 声明该工具类属于 util 包（即工具包文件夹）

/**
 * 终端界面对齐工具类
 * 
 * 为什么需要这个工具类？
 * 在终端（命令行命令行窗口）中，排版对齐是一个经典难题。
 * 因为：
 * 1. 中文字符和很多表情符号（Emoji）在屏幕上会占用 2 个标准英文字符的宽度（又称宽字符）。
 * 2. 各种彩色和加粗的 ANSI 转义字符（例如 \u001B[32m）在后台是有长度的，但在屏幕上它们完全不显示（视觉宽度为 0）。
 * 3. 很多表情符是由两个 Java 的 char 拼接而成的（Surrogate Pair），或者带有一些控制不占用视觉宽度的特殊修饰字符（如 U+FE0F）。
 * 
 * 本类通过精密地识别这些特殊字符，计算字符串在屏幕上展现时的“真实列数”，并提供完美对齐的填充算法。
 */
public class UIUtil {

    /**
     * 计算字符串在终端中显示的视觉宽度（忽略不可见的 ANSI 颜色/格式转义序列，计算中文字符与 Emoji 的真实列数）
     *
     * @param str 输入字符串（可能包含 ANSI 颜色代码、中文字符、表情等）
     * @return 终端视觉宽度（在终端中占用的列数）
     */
    public static int getVisualWidth(String str) {
        if (str == null) return 0; // 安全校验：如果传入的是空指针，则宽度为 0
        
        // 移除所有控制颜色的 ANSI 转义序列。
        // 用正则表达式把 "\u001B[31m" 这种用于变色的转义符号全部抹掉，只剩下要在屏幕上显示的干净文本。
        String cleanStr = str.replaceAll("\u001B\\[[;\\d]*m", "");
        
        int width = 0; // 累计计算出的屏幕视觉列数
        int len = cleanStr.length(); // 获取字符串的 char 字符长度
        
        // 使用一个循环遍历字符串中的每一个字符
        for (int i = 0; i < len; i++) {
            int codePoint = cleanStr.codePointAt(i); // 获取指定位置字符的 Unicode 码点（比 char 能更完整地表示字符）
            
            // 判断是否遇到了“代理对”(Surrogate Pair)，这是用来表示非常复杂的表情或汉字的技术
            // 如果是高代理字符，说明它和下一个 char 字符共同组成一个字，我们需要将指针 i 往后多移一位，避免重复计算。
            if (Character.isHighSurrogate(cleanStr.charAt(i)) && i + 1 < len) {
                i++; // 消耗两个 char 字符
            }
            
            // 判断该字符在终端中的显示宽度。
            // isFullWidth 方法定义在下方，如果是 CJK（中日韩汉字）或者大表情等双倍宽度的字符，宽度加 2，否则加 1。
            if (isFullWidth(codePoint)) {
                width += 2; // 中文或表情，占两个英文字符宽度
            } else {
                // 特殊修饰符 Variation Selector 16 (U+FE0F) 用于将普通符号渲染成多彩 Emoji 样式，它在屏幕上完全不占用多余的宽度，所以忽略它。
                if (codePoint != 0xFE0F) {
                    width += 1; // 标点符号或英文字母，占一个英文字符宽度
                }
            }
        }
        return width; // 返回计算后的视觉宽度
    }

    /**
     * 将内容右侧填充空格或截断，使其整体视觉宽度恰好等于 targetWidth，从而让终端排版对齐。
     *
     * @param content 原始内容（可能很短，也可能含有中文字符或颜色代码）
     * @param targetWidth 目标视觉宽度（想要对齐到的列数）
     * @return 填充了适量空格、保证终端中视觉对齐的字符串
     */
    public static String formatLine(String content, int targetWidth) {
        if (content == null) content = ""; // 安全防护
        int currentWidth = getVisualWidth(content); // 计算出现在的实际屏幕宽度
        if (currentWidth < targetWidth) {
            // 如果目前不够宽，计算还差几个空格，并用 Java 11 引入的 " ".repeat(...) 来快速拼接所缺少的空格数
            return content + " ".repeat(targetWidth - currentWidth);
        } else if (currentWidth > targetWidth) {
            // 如果超出宽度，为了防止画面崩坏，直接原样返回（当然也可以写截断逻辑，此处原样返回即可）
            return content;
        }
        return content; // 刚好合适，不需要改变
    }

    /**
     * 将字符串向右填充空格到指定的终端视觉宽度。
     * 其功能与 formatLine 类似，用于对列表的各个子项进行单独对齐填充。
     *
     * @param text 原始文本
     * @param targetVisualWidth 目标视觉宽度
     * @return 填充后的字符串
     */
    public static String padRight(String text, int targetVisualWidth) {
        if (text == null) text = "";
        int currentWidth = getVisualWidth(text);
        if (currentWidth < targetVisualWidth) {
            return text + " ".repeat(targetVisualWidth - currentWidth);
        }
        return text;
    }

    /**
     * 核心判断函数：根据 Unicode 编码点，判断该字符是否属于终端宽字符（视觉宽度为 2 字符的字）
     */
    private static boolean isFullWidth(int codePoint) {
        // 1. CJK 统一汉字区间: 4E00 到 9FFF （几乎所有的常用汉字都坐落在这个范围内）
        if (codePoint >= 0x4E00 && codePoint <= 0x9FFF) return true;
        
        // 2. CJK 扩展汉字 A 区: 3400 到 4DBF
        if (codePoint >= 0x3400 && codePoint <= 0x4DBF) return true;
        
        // 3. CJK 扩展汉字 B 到 F 区: 20000 到 2EBEF
        if (codePoint >= 0x20000 && codePoint <= 0x2EBEF) return true;
        
        // 4. CJK 兼容汉字区间: F900 到 FAFF
        if (codePoint >= 0xF900 && codePoint <= 0xFAFF) return true;
        
        // 5. CJK 符号和标点区间: 3000 到 303F (例如中文句号、顿号等)
        if (codePoint >= 0x3000 && codePoint <= 0x303F) return true;
        
        // 6. 全角标点及字母/数字字符: FF00 到 FFEF
        if (codePoint >= 0xFF00 && codePoint <= 0xFFEF) return true;
        
        // 7. 各种 Emoji 表情和杂项符号的编码区间：
        // 颜文字/表情符号 (Emoticons): 1F600 至 1F64F
        if (codePoint >= 0x1F600 && codePoint <= 0x1F64F) return true;
        // 杂项符号和象形文字: 1F300 至 1F5FF
        if (codePoint >= 0x1F300 && codePoint <= 0x1F5FF) return true;
        // 交通和地图符号: 1F680 至 1F6FF
        if (codePoint >= 0x1F680 && codePoint <= 0x1F6FF) return true;
        // 辅助符号和象形文字: 1F900 至 1F9FF
        if (codePoint >= 0x1F900 && codePoint <= 0x1F9FF) return true;
        // 装饰符号 (Dingbats): 2700 至 27BF
        if (codePoint >= 0x2700 && codePoint <= 0x27BF) return true;
        // 封闭式字母数字补充字符: 1F100 至 1F1FF
        if (codePoint >= 0x1F100 && codePoint <= 0x1F1FF) return true;
        // 封闭式表意文字补充字符: 1F200 至 1F2FF
        if (codePoint >= 0x1F200 && codePoint <= 0x1F2FF) return true;
        
        // 8. 杂项符号块中的特定常用 Emoji（例如 ⏱ 计时器，⌛ 沙漏，⏳ 倒计时沙漏，⏰ 闹钟，⌚ 手表等）
        if (codePoint >= 0x2300 && codePoint <= 0x23FF) {
            if (codePoint == 0x23F1 || codePoint == 0x23F3 || codePoint == 0x23F0 || codePoint == 0x231B || codePoint == 0x231A) {
                return true;
            }
        }
        
        return false;
    }
}
