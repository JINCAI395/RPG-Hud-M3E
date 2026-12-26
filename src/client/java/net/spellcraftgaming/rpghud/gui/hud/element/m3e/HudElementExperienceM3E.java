package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.RPGHudUtils;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 经验条：紧贴物品栏胶囊上方、横贯整条宽度的胶囊，紫色 tone 70。
 * <p>
 * 位置对应 simple 样式里横跨 182 宽的经验条，数值按 simple 的做法压在条上。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementExperienceM3E extends HudElement {

	public HudElementExperienceM3E() {
		super(HudElementType.EXPERIENCE, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return RPGHudUtils.isSurvival();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		int expCap = this.mc.player.getXpNeededForNextLevel();
		if(expCap <= 0)
			return;
		int exp = Mth.ceil(expCap * this.mc.player.experienceProgress);

		int w = M3ELayout.BAR_W - 8;
		int h = M3ELayout.EXP_H;
		int x = scaledWidth / 2 - w / 2 + this.settings.getPositionValue(Settings.experience_position)[0];
		int y = M3ELayout.expY(scaledHeight) + this.settings.getPositionValue(Settings.experience_position)[1];

		M3ETheme.drawPillBar(graphics, x, y, w, h, (double) exp / (double) expCap, M3ETheme.BAR_TRACK, M3ETheme.TONE_70);

		if(this.settings.getBoolValue(Settings.show_numbers_experience)) {
			String text = this.settings.getBoolValue(Settings.experience_percentage)
					              ? Mth.floor((double) exp / (double) expCap * 100) + "%"
					              : exp + "/" + expCap;
			M3ETheme.drawBarValue(graphics, this.mc.font, text, x, y, w, h, M3ETheme.TEXT,
					this.settings.getBoolValue(Settings.debug_number_size));
		}
	}
}
