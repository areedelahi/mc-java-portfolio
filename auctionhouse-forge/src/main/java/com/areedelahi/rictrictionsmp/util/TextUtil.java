/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.text.ITextComponent
 *  net.minecraft.util.text.Style
 *  net.minecraft.util.text.TextComponentString
 *  net.minecraft.util.text.event.ClickEvent
 *  net.minecraft.util.text.event.ClickEvent$Action
 *  net.minecraft.util.text.event.HoverEvent
 *  net.minecraft.util.text.event.HoverEvent$Action
 */
package com.areedelahi.rictrictionsmp.util;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;

public final class TextUtil {
    private TextUtil() {
    }

    public static ITextComponent fromLegacy(String input) {
        if (input == null || input.isEmpty()) {
            return new TextComponentString("");
        }
        return new TextComponentString(TextUtil.translateColorCodes(input));
    }

    public static ITextComponent runnableCommand(String message, String command, String hoverText) {
        TextComponentString component = new TextComponentString(TextUtil.translateColorCodes(message));
        Style style = new Style();
        if (command != null && !command.isEmpty()) {
            style.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command.startsWith("/") ? command : "/" + command));
        }
        if (hoverText != null && !hoverText.isEmpty()) {
            style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextUtil.fromLegacy(hoverText)));
        }
        component.setStyle(style);
        return component;
    }

    public static ITextComponent clickableMessage(String message, String url, String hoverText) {
        TextComponentString component = new TextComponentString(TextUtil.translateColorCodes(message));
        Style style = new Style();
        if (url != null && !url.isEmpty()) {
            style.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url));
        }
        if (hoverText != null && !hoverText.isEmpty()) {
            style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextUtil.fromLegacy(hoverText)));
        }
        component.setStyle(style);
        return component;
    }

    public static String translateColorCodes(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String normalized = TextUtil.stripUnsupportedColorTags(input);
        char[] chars = normalized.toCharArray();
        for (int i = 0; i < chars.length - 1; ++i) {
            if (chars[i] != '&' || !TextUtil.isColorCode(chars[i + 1])) continue;
            chars[i] = 167;
        }
        return new String(chars);
    }

    private static String stripUnsupportedColorTags(String input) {
        String result = input.replaceAll("</?#[0-9A-Fa-f]{6}>", "");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < result.length(); ++i) {
            String hex;
            if (result.charAt(i) == '&' && i + 7 < result.length() && result.charAt(i + 1) == '#' && (hex = result.substring(i + 2, i + 8)).matches("[0-9A-Fa-f]{6}")) {
                builder.append(TextUtil.mapHexToLegacyColor(hex));
                i += 7;
                continue;
            }
            if (result.charAt(i) == '&' && i + 8 < result.length() && result.charAt(i + 1) == '#' && (hex = result.substring(i + 3, i + 9)).matches("[0-9A-Fa-f]{6}")) {
                builder.append(TextUtil.mapHexToLegacyColor(hex));
                i += 8;
                continue;
            }
            builder.append(result.charAt(i));
        }
        return builder.toString();
    }

    private static String mapHexToLegacyColor(String hex) {
        int rgb = Integer.parseInt(hex, 16);
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        if (g > r && g > b) {
            return "&a";
        }
        if (b > r && b > g) {
            return "&9";
        }
        if (r > g && r > b) {
            return "&c";
        }
        if (r > 200 && g > 200) {
            return "&e";
        }
        if (r > 160 && g > 100 && b < 80) {
            return "&6";
        }
        if (r < 80 && g < 80 && b < 80) {
            return "&8";
        }
        return "&f";
    }

    private static boolean isColorCode(char code) {
        return code >= '0' && code <= '9' || code >= 'a' && code <= 'f' || code >= 'A' && code <= 'F' || code == 'r' || code == 'R' || code == 'k' || code == 'K' || code == 'l' || code == 'L' || code == 'm' || code == 'M' || code == 'n' || code == 'N' || code == 'o' || code == 'O';
    }
}

