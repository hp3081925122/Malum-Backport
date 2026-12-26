package com.hp.malumbackport.client.codex;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.client.screen.codex.ArcanaCodexHelper;
import com.sammy.malum.config.ClientConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;

import java.util.ArrayList;
import java.util.List;

/**
 * 魔典文本智能换行与排版渲染工具：
 * 补齐 1.20.1 原版 ArcanaCodexHelper 仅按空格断行导致中文溢出页面的缺陷，
 * 并提供 1.8.2 风格的誓约详情黑底蓝/红高对比缩放排版与居中标题渲染。
 */
public final class CodexTextRenderer {

    /** 避开行首的中文/英文后置标点集合。 */
    private static final String NO_LINE_START_PUNCT = "，。、；：！？》」】）’”.,;:!?)]}";

    private CodexTextRenderer() {
    }

    /**
     * 解析 Malum 1.8.2 文本开头的缩放指令（如 "$m0.8/$正文"），若无则返回默认缩放。
     */
    public static ScaledText parseScaledText(String translated, float defaultScale) {
        if (translated != null && translated.startsWith("$m")) {
            int end = translated.indexOf("/$");
            if (end > 2) {
                try {
                    float scale = Float.parseFloat(translated.substring(2, end).trim());
                    if (scale > 0.2f && scale <= 2.0f) {
                        return new ScaledText(translated.substring(end + 2), scale);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return new ScaledText(translated == null ? "" : translated, defaultScale);
    }

    /**
     * 中英混排智能折行：
     * - 完整保留 Malum 的 $i/$b/$s/$u/$k 与 /$ 样式标记并跨行延续；
     * - 英文按空格整词断行，超长无空格词自动按字符断行；
     * - 中文/全角字符按字安全断行，并尽量避免后置标点孤立出现在行首。
     */
    public static List<String> wrapText(String rawText, int maxWidth) {
        Font font = Minecraft.getInstance().font;
        String text = rawText == null ? "" : rawText;
        List<String> lines = new ArrayList<>();
        if (text.isEmpty() || maxWidth <= 8) {
            return lines;
        }

        boolean italic = false;
        boolean bold = false;
        boolean strikethrough = false;
        boolean underline = false;
        boolean obfuscated = false;

        StringBuilder line = new StringBuilder();
        StringBuilder word = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char chr = text.charAt(i);

            // 解析 Malum 样式前缀 $i / $b / $s / $u / $k
            if (chr == '$' && i + 1 < text.length()) {
                char peek = text.charAt(i + 1);
                ChatFormatting fmt = switch (peek) {
                    case 'i' -> { italic = true; yield ChatFormatting.ITALIC; }
                    case 'b' -> { bold = true; yield ChatFormatting.BOLD; }
                    case 's' -> { strikethrough = true; yield ChatFormatting.STRIKETHROUGH; }
                    case 'u' -> { underline = true; yield ChatFormatting.UNDERLINE; }
                    case 'k' -> { obfuscated = true; yield ChatFormatting.OBFUSCATED; }
                    default -> null;
                };
                if (fmt != null) {
                    word.append(fmt);
                    i++;
                    continue;
                }
            }

            // 解析 Malum 样式重置 /$
            if (chr == '/' && i + 1 < text.length() && text.charAt(i + 1) == '$') {
                italic = bold = strikethrough = underline = obfuscated = false;
                word.append(ChatFormatting.RESET);
                i++;
                continue;
            }

            // 显式换行符
            if (chr == '\n') {
                line = flushWord(font, lines, line, word, maxWidth, false, italic, bold, strikethrough, underline, obfuscated);
                word.setLength(0);
                lines.add(trimTrailingSpace(line.toString()));
                line = buildStylePrefix(italic, bold, strikethrough, underline, obfuscated);
                continue;
            }

            // 空格分隔英文单词
            if (chr == ' ') {
                if (!word.isEmpty()) {
                    line = flushWord(font, lines, line, word, maxWidth, true, italic, bold, strikethrough, underline, obfuscated);
                    word.setLength(0);
                } else if (hasVisibleChars(line) && !endsWithSpace(line)) {
                    line.append(' ');
                }
                continue;
            }

            // CJK 汉字与全角标点可逐字安全断行
            if (isBreakableCjkChar(chr)) {
                if (!word.isEmpty()) {
                    line = flushWord(font, lines, line, word, maxWidth, false, italic, bold, strikethrough, underline, obfuscated);
                    word.setLength(0);
                }
                String chStr = String.valueOf(chr);
                int currentWidth = font.width(line.toString());
                int chWidth = font.width(chStr);
                if (currentWidth + chWidth > maxWidth && hasVisibleChars(line)) {
                    // 标点避行首：允许略超半字宽收在行尾，否则换新行
                    if (isNoLineStartPunct(chr) && currentWidth + chWidth <= maxWidth + 6) {
                        line.append(chr);
                        lines.add(trimTrailingSpace(line.toString()));
                        line = buildStylePrefix(italic, bold, strikethrough, underline, obfuscated);
                        continue;
                    }
                    lines.add(trimTrailingSpace(line.toString()));
                    line = buildStylePrefix(italic, bold, strikethrough, underline, obfuscated);
                }
                line.append(chr);
                continue;
            }

            // 普通 ASCII / 拉丁字符累积为整词
            word.append(chr);
        }

        if (!word.isEmpty()) {
            line = flushWord(font, lines, line, word, maxWidth, false, italic, bold, strikethrough, underline, obfuscated);
        }
        if (hasVisibleChars(line) || lines.isEmpty()) {
            lines.add(trimTrailingSpace(line.toString()));
        }
        return lines;
    }

    private static StringBuilder flushWord(Font font, List<String> lines, StringBuilder line, StringBuilder word,
                                           int maxWidth, boolean appendSpace,
                                           boolean italic, boolean bold, boolean strikethrough, boolean underline, boolean obfuscated) {
        String wordStr = word.toString();
        if (wordStr.isEmpty()) {
            return line;
        }
        if (hasVisibleChars(line) && font.width(line.toString()) + font.width(wordStr) > maxWidth) {
            lines.add(trimTrailingSpace(line.toString()));
            line = buildStylePrefix(italic, bold, strikethrough, underline, obfuscated);
        }
        // 单个极长无空格词本身超过行宽时退化为按字符切分，防止横向越界
        if (font.width(line.toString()) + font.width(wordStr) > maxWidth) {
            for (int j = 0; j < wordStr.length(); j++) {
                char c = wordStr.charAt(j);
                if (c == '\u00A7' && j + 1 < wordStr.length()) {
                    line.append(c).append(wordStr.charAt(j + 1));
                    j++;
                    continue;
                }
                if (hasVisibleChars(line) && font.width(line.toString()) + font.width(String.valueOf(c)) > maxWidth) {
                    lines.add(trimTrailingSpace(line.toString()));
                    line = buildStylePrefix(italic, bold, strikethrough, underline, obfuscated);
                }
                line.append(c);
            }
        } else {
            line.append(wordStr);
        }
        if (appendSpace) {
            line.append(' ');
        }
        return line;
    }

    private static StringBuilder buildStylePrefix(boolean italic, boolean bold, boolean strikethrough, boolean underline, boolean obfuscated) {
        StringBuilder sb = new StringBuilder();
        if (italic) sb.append(ChatFormatting.ITALIC);
        if (bold) sb.append(ChatFormatting.BOLD);
        if (strikethrough) sb.append(ChatFormatting.STRIKETHROUGH);
        if (underline) sb.append(ChatFormatting.UNDERLINE);
        if (obfuscated) sb.append(ChatFormatting.OBFUSCATED);
        return sb;
    }

    private static boolean hasVisibleChars(StringBuilder sb) {
        String stripped = ChatFormatting.stripFormatting(sb.toString());
        return stripped != null && !stripped.isEmpty();
    }

    private static boolean endsWithSpace(StringBuilder sb) {
        return !sb.isEmpty() && sb.charAt(sb.length() - 1) == ' ';
    }

    private static String trimTrailingSpace(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == ' ') {
            end--;
        }
        return s.substring(0, end);
    }

    private static boolean isBreakableCjkChar(char c) {
        return (c >= '\u4E00' && c <= '\u9FFF')
                || (c >= '\u3400' && c <= '\u4DBF')
                || (c >= '\u3000' && c <= '\u303F')
                || (c >= '\uFF00' && c <= '\uFFEF')
                || c == '\u2014' // 中文破折号 —
                || c == '\u2026' // 省略号 …
                || c == '\u201C' || c == '\u201D' || c == '\u2018' || c == '\u2019';
    }

    private static boolean isNoLineStartPunct(char c) {
        return NO_LINE_START_PUNCT.indexOf(c) >= 0;
    }

    /**
     * 在指定矩形框内绘制带自动高度适配与柔光效果的缩放文本（专用于 GeasInfoPage 深黑底正/负收益框）。
     */
    public static void renderScaledBoxText(GuiGraphics guiGraphics, String rawText,
                                           int x, int y, int maxWidth, int maxHeight,
                                           float preferredScale, int mainRgb, int glowRgb) {
        Font font = Minecraft.getInstance().font;
        ScaledText parsed = parseScaledText(rawText, preferredScale);
        float scale = parsed.scale();
        List<String> lines = wrapText(parsed.text(), Math.max(24, (int) (maxWidth / scale)));

        int lineStep = font.lineHeight + 1;
        // 若文本总高度超出黑框，逐步缩小字体确保完整落入框内不越界
        while (lines.size() * lineStep * scale > maxHeight && scale > 0.58f) {
            scale = Math.max(0.58f, scale - 0.05f);
            lines = wrapText(parsed.text(), Math.max(24, (int) (maxWidth / scale)));
        }

        boolean easyReading = ClientConfig.BOOK_THEME.getConfigValue() == ArcanaCodexHelper.BookTheme.EASY_READING;
        int mainColor = 0xFF000000 | (mainRgb & 0xFFFFFF);
        int haloColor = FastColor.ARGB32.color(easyReading ? 0 : 96, (glowRgb >> 16) & 0xFF, (glowRgb >> 8) & 0xFF, glowRgb & 0xFF);

        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0f);
        pose.scale(scale, scale, 1.0f);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int drawY = i * lineStep;
            if (!easyReading) {
                // 仅绘制一层低透明度同色柔光底衬，保持黑底清晰锐利且不产生重影
                guiGraphics.drawString(font, line, 0.75f, drawY + 0.75f, haloColor, false);
            }
            guiGraphics.drawString(font, line, 0.0f, drawY, mainColor, false);
        }
        pose.popPose();
    }

    /**
     * 居中渲染魔典页面顶部标题（与 1.8.2 CodexTextHelper.renderHeadline 一致，超宽自动微缩）。
     */
    public static void renderHeadline(GuiGraphics guiGraphics, Component title, int pageLeft, int pageTop) {
        Font font = Minecraft.getInstance().font;
        String raw = title.getString();
        int width = font.width(raw);
        float scale = 1.0f;
        if (width > 110) {
            scale = Math.max(0.72f, 110.0f / width);
        }
        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        float centerX = pageLeft + 71.0f;
        float topY = pageTop + 5.0f + (1.0f - scale) * 4.0f;
        pose.translate(centerX, topY, 0.0f);
        pose.scale(scale, scale, 1.0f);
        ArcanaCodexHelper.renderText(guiGraphics, Component.literal(raw), -width / 2, 0);
        pose.popPose();
    }

    public record ScaledText(String text, float scale) {
    }
}
