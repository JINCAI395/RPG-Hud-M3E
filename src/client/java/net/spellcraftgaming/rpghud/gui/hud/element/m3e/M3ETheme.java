package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Material 3 Expressive —— 紫色 dark scheme（seed #6750A4）。
 * <p>
 * 所有 M3E 元素只从这里取颜色与形状，不在元素里写死色值。
 * 颜色按 M3 的「角色 + tone」组织：容器走 surface / primary-container，
 * 各条用同一个紫色 tonal palette 的不同 tone 区分，保证整体是同一套紫。
 */
@Environment(value = EnvType.CLIENT)
public final class M3ETheme {

	private M3ETheme() {
	}

	/* ---------- 颜色角色 ---------- */
	public static final int PRIMARY = 0xFFD0BCFF;
	public static final int ON_PRIMARY = 0xFF381E72;
	public static final int PRIMARY_CONTAINER = 0xFF4F378B;
	public static final int ON_PRIMARY_CONTAINER = 0xFFEADDFF;
	public static final int SECONDARY = 0xFFCCC2DC;
	public static final int ON_SECONDARY = 0xFF332D41;
	public static final int SECONDARY_CONTAINER = 0xFF4A4458;
	public static final int ON_SECONDARY_CONTAINER = 0xFFE8DEF8;
	public static final int TERTIARY = 0xFFEFB8C8;
	public static final int ON_TERTIARY = 0xFF492532;
	public static final int TERTIARY_CONTAINER = 0xFF633B48;
	public static final int ON_TERTIARY_CONTAINER = 0xFFFFD8E4;
	public static final int ERROR = 0xFFF2B8B5;
	public static final int ON_ERROR = 0xFF601410;
	public static final int ERROR_CONTAINER = 0xFF8C1D18;
	public static final int ON_ERROR_CONTAINER = 0xFFF9DEDC;

	public static final int SURFACE = 0xFF141218;
	public static final int ON_SURFACE = 0xFFE6E0E9;
	public static final int SURFACE_VARIANT = 0xFF49454F;
	public static final int ON_SURFACE_VARIANT = 0xFFCAC4D0;
	public static final int OUTLINE = 0xFF938F99;
	public static final int OUTLINE_VARIANT = 0xFF49454F;
	public static final int SURFACE_CONTAINER_LOWEST = 0xFF0F0D13;
	public static final int SURFACE_CONTAINER_LOW = 0xFF1D1B20;
	public static final int SURFACE_CONTAINER = 0xFF211F26;
	public static final int SURFACE_CONTAINER_HIGH = 0xFF2B2930;
	public static final int SURFACE_CONTAINER_HIGHEST = 0xFF36343B;

	/* ---------- 紫色 tonal 梯度：各条按 tone 区分 ---------- */
	public static final int TONE_90 = 0xFFEADDFF;
	public static final int TONE_80 = 0xFFD0BCFF;
	public static final int TONE_70 = 0xFFB69DF8;
	public static final int TONE_60 = 0xFF9A82DB;
	public static final int TONE_50 = 0xFF7F67BE;
	public static final int TONE_40 = 0xFF6750A4;
	public static final int TONE_30 = 0xFF4F378B;
	public static final int TONE_20 = 0xFF381E72;

	/* ---------- HUD 语义映射 ---------- */
	/** 条形轨道：tone20 60% 透明 */
	public static final int BAR_TRACK = 0x99381E72;
	/** 中性悬浮底板：surface-container 82% */
	public static final int PANEL = 0xD0211F26;
	/** 紫色悬浮底板：primary-container 88%，物品栏用 */
	public static final int PANEL_PURPLE = 0xE04F378B;
	/** 悬浮投影 */
	public static final int PANEL_SHADOW = 0x66000000;
	/** 悬浮高光描边：tone70 40% */
	public static final int PANEL_STROKE = 0x66B69DF8;

	public static final int TEXT = ON_SURFACE;
	public static final int TEXT_DIM = ON_SURFACE_VARIANT;

	/* ---------- 形状 ---------- */
	public static final int RADIUS_SMALL = 4;
	public static final int RADIUS_MEDIUM = 8;
	public static final int RADIUS_LARGE = 12;
	public static final int RADIUS_FULL = 999;

	/**
	 * 替换颜色的 alpha 通道
	 */
	public static int withAlpha(int color, int alpha) {
		return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
	}

	/**
	 * 画一个圆角矩形。逐行 fill 实现，不依赖任何贴图。
	 */
	public static void fillRoundedRect(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int radius, int color) {
		if(w <= 0 || h <= 0 || color == -1)
			return;
		if(((color >> 24) & 0xFF) == 0)
			return;
		int r = Math.min(radius, Math.min(w, h) / 2);
		if(r <= 0) {
			graphics.fill(x, y, x + w, y + h, color);
			return;
		}
		if(h - 2 * r > 0)
			graphics.fill(x, y + r, x + w, y + h - r, color);
		for(int i = 0; i < r; i++) {
			double d = r - i - 0.5D;
			int half = (int) Math.round(Math.sqrt(Math.max(0.0D, (double) r * r - d * d)));
			int inset = r - half;
			graphics.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
			graphics.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
		}
	}

	/**
	 * 圆角描边
	 */
	public static void drawRoundedStroke(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int radius, int color) {
		if(w <= 0 || h <= 0 || color == -1 || ((color >> 24) & 0xFF) == 0)
			return;
		int r = Math.min(radius, Math.min(w, h) / 2);
		if(r <= 0) {
			graphics.fill(x, y, x + w, y + 1, color);
			graphics.fill(x, y + h - 1, x + w, y + h, color);
			graphics.fill(x, y, x + 1, y + h, color);
			graphics.fill(x + w - 1, y, x + w, y + h, color);
			return;
		}
		graphics.fill(x + r, y, x + w - r, y + 1, color);
		graphics.fill(x + r, y + h - 1, x + w - r, y + h, color);
		graphics.fill(x, y + r, x + 1, y + h - r, color);
		graphics.fill(x + w - 1, y + r, x + w, y + h - r, color);
		for(int i = 0; i < r; i++) {
			double d = r - i - 0.5D;
			int half = (int) Math.round(Math.sqrt(Math.max(0.0D, (double) r * r - d * d)));
			int inset = r - half;
			graphics.fill(x + inset, y + i, x + inset + 1, y + i + 1, color);
			graphics.fill(x + w - inset - 1, y + i, x + w - inset, y + i + 1, color);
			graphics.fill(x + inset, y + h - i - 1, x + inset + 1, y + h - i, color);
			graphics.fill(x + w - inset - 1, y + h - i - 1, x + w - inset, y + h - i, color);
		}
	}

	/**
	 * 悬浮容器：偏移的柔和投影 + 底板 + 高光描边。
	 * 这是 M3E「悬浮」观感的来源——容器不贴屏幕边缘，靠投影和描边浮起来。
	 */
	public static void drawFloatingPanel(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int radius, int fillColor, int strokeColor) {
		fillRoundedRect(graphics, x, y + 2, w, h, radius, PANEL_SHADOW);
		fillRoundedRect(graphics, x, y, w, h, radius, fillColor);
		if(strokeColor != -1)
			drawRoundedStroke(graphics, x, y, w, h, radius, strokeColor);
	}

	/**
	 * 胶囊形（full radius）
	 */
	public static void drawPill(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
		fillRoundedRect(graphics, x, y, w, h, h / 2, color);
	}

	/**
	 * 只画胶囊条的填充部分，不动轨道。用于在同一轨道上叠加多层（血量 + 吸收）。
	 */
	public static void drawPillFill(GuiGraphicsExtractor graphics, int x, int y, int w, int h, double value, int color) {
		if(value <= 0.0D)
			return;
		if(value > 1.0D)
			value = 1.0D;
		int fillW = (int) Math.round(w * value);
		if(fillW < h)
			fillW = Math.min(h, w);
		fillRoundedRect(graphics, x, y, fillW, h, h / 2, color);
	}

	/**
	 * 胶囊进度条：轨道 + 填充
	 */
	public static void drawPillBar(GuiGraphicsExtractor graphics, int x, int y, int w, int h, double value, int trackColor, int fillColor) {
		fillRoundedRect(graphics, x, y, w, h, h / 2, trackColor);
		drawPillFill(graphics, x, y, w, h, value, fillColor);
	}

	/**
	 * M3 chip：悬浮胶囊底 + 文字。返回占用的宽度。
	 */
	public static int drawTextChip(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int bgColor, int textColor) {
		int textWidth = font.width(text);
		int w = textWidth + 12;
		int h = 13;
		drawFloatingPanel(graphics, x, y, w, h, h / 2, bgColor, -1);
		graphics.text(font, text, x + 6, y + 2, textColor, false);
		return w;
	}

	/**
	 * 按 simple 样式的做法把数值压在条上：0.5 缩放、水平居中、垂直居中。
	 * <p>
	 * {@code debugNumberSize} 对应设置里的 debug_number_size——某些 GUI 缩放下
	 * 0.5 倍的数字会糊，这时改用 2/3 倍。绘制方式与原 simple 实现完全一致。
	 */
	public static void drawBarValue(GuiGraphicsExtractor graphics, Font font, String text, int barX, int barY, int barW, int barH,
	                                int color, boolean debugNumberSize) {
		float scale = debugNumberSize ? 0.666666666f : 0.5f;
		float inverted = 1f / scale;
		graphics.pose().scale(scale, scale);
		graphics.centeredText(font, text, Math.round((barX + ((float) barW / 2)) * inverted),
				(int) Math.round((barY * inverted) + Math.ceil(inverted * 4 - 4)), color);
		graphics.pose().scale(inverted, inverted);
	}
}
