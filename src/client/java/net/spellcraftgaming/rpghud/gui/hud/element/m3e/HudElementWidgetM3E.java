package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.RPGHudUtils;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 角色卡：左上角一个悬浮的圆角方形头像容器。
 * <p>
 * 用 M3E 的大圆角容器包住玩家皮肤，容器与头像之间留内边距，
 * 呈现「头像卡片」而不是把皮肤直接贴在屏幕上。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementWidgetM3E extends HudElement {

	/** 头像容器边长 */
	private static final int CARD = 30;
	/** 容器圆角（M3E large） */
	private static final int CARD_RADIUS = 10;

	public HudElementWidgetM3E() {
		super(HudElementType.WIDGET, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return RPGHudUtils.isSurvival();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		int x = 4 + this.settings.getPositionValue(Settings.widget_position)[0];
		int y = 4 + this.settings.getPositionValue(Settings.widget_position)[1];

		M3ETheme.drawFloatingPanel(graphics, x, y, CARD, CARD, CARD_RADIUS, M3ETheme.PANEL_PURPLE, M3ETheme.PANEL_STROKE);

		if(this.settings.getBoolValue(Settings.render_player_face)) {
			Identifier skin = getPlayerSkin(this.mc.player);
			int faceX = x + 4 + this.settings.getPositionValue(Settings.face_position)[0];
			int faceY = y + 4 + this.settings.getPositionValue(Settings.face_position)[1];
			// 皮肤源图 32px，按 0.5 缩放渲染成 16px 的脸
			graphics.pose().scale(0.5f, 0.5f);
			graphics.blit(RenderPipelines.GUI_TEXTURED, skin, faceX * 2, faceY * 2, 32, 32, 32, 32, 256, 256);
			graphics.blit(RenderPipelines.GUI_TEXTURED, skin, faceX * 2, faceY * 2, 160, 32, 32, 32, 256, 256);
			graphics.pose().scale(2f, 2f);
		}
	}
}
