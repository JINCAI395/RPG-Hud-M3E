package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.RPGHudUtils;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 等级徽章：主行正中间、夹在血量与饥饿之间的小胶囊。
 * <p>
 * 位置对应 simple 样式里居中的 12x8 等级方块，这里换成 primary 填充 +
 * onPrimary 数字的胶囊徽章。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementLevelM3E extends HudElement {

	public HudElementLevelM3E() {
		super(HudElementType.LEVEL, 0, 0, 0, 0, true);
		parent = HudElementType.WIDGET;
	}

	@Override
	public boolean checkConditions() {
		return RPGHudUtils.isSurvival();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		String level = String.valueOf(this.mc.player.experienceLevel);

		int w = M3ELayout.CENTER_W;
		int h = M3ELayout.SIDE_H;
		int x = M3ELayout.centerX(scaledWidth) + this.settings.getPositionValue(Settings.level_position)[0];
		int y = M3ELayout.statY(scaledHeight) + this.settings.getPositionValue(Settings.level_position)[1];

		M3ETheme.fillRoundedRect(graphics, x, y + 2, w, h, h / 2, M3ETheme.PANEL_SHADOW);
		M3ETheme.fillRoundedRect(graphics, x, y, w, h, h / 2, M3ETheme.PRIMARY);
		M3ETheme.drawRoundedStroke(graphics, x, y, w, h, h / 2, M3ETheme.withAlpha(M3ETheme.ON_PRIMARY, 0x40));

		M3ETheme.drawBarValue(graphics, this.mc.font, level, x, y, w, h, M3ETheme.ON_PRIMARY,
				this.settings.getBoolValue(Settings.debug_number_size));
	}
}
