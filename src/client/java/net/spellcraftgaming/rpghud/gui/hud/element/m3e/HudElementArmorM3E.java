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
 * M3E 护甲条：次行左列，位于生命条正上方、左对齐（与 simple 一致），紫色 tone 60。
 * <p>
 * 不再使用原版的盔甲图标贴图，改为一条 + 数值。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementArmorM3E extends HudElement {

	private static final int ARMOR_MAX = 20;

	public HudElementArmorM3E() {
		super(HudElementType.ARMOR, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return RPGHudUtils.isSurvival();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		int armor = this.mc.player.getArmorValue();
		if(armor <= 0)
			return;

		int x = M3ELayout.leftX(scaledWidth) + this.settings.getPositionValue(Settings.armor_position)[0];
		int y = M3ELayout.subY(scaledHeight) + this.settings.getPositionValue(Settings.armor_position)[1];
		int w = M3ELayout.SIDE_W;
		int h = M3ELayout.SUB_H;

		M3ETheme.drawFloatingPanel(graphics, x - 3, y - 3, w + 6, h + 6, (h + 6) / 2, M3ETheme.PANEL, M3ETheme.PANEL_STROKE);
		M3ETheme.drawPillBar(graphics, x, y, w, h, Math.min(armor, ARMOR_MAX) / (double) ARMOR_MAX,
				M3ETheme.BAR_TRACK, M3ETheme.TONE_60);

		M3ETheme.drawBarValue(graphics, this.mc.font, String.valueOf(armor), x, y, w, h, M3ETheme.TEXT,
				this.settings.getBoolValue(Settings.debug_number_size));
	}
}
