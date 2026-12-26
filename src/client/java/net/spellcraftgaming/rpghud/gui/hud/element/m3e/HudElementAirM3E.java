package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.tags.FluidTags;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.RPGHudUtils;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 氧气条：次行右列，位于饥饿条正上方，紫色最亮的 tone 90，水下最醒目。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementAirM3E extends HudElement {

	public HudElementAirM3E() {
		super(HudElementType.AIR, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return (this.mc.player.isEyeInFluid(FluidTags.WATER) || this.mc.player.getAirSupply() < this.mc.player.getMaxAirSupply())
				       && RPGHudUtils.isSurvival();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		int air = this.mc.player.getAirSupply();
		double maxAir = this.mc.player.getMaxAirSupply();
		if(maxAir <= 0)
			return;

		int x = M3ELayout.rightX(scaledWidth) + this.settings.getPositionValue(Settings.air_position)[0];
		int y = M3ELayout.subY(scaledHeight) + this.settings.getPositionValue(Settings.air_position)[1];
		int w = M3ELayout.SIDE_W;
		int h = M3ELayout.SUB_H;

		M3ETheme.drawFloatingPanel(graphics, x - 3, y - 3, w + 6, h + 6, (h + 6) / 2, M3ETheme.PANEL, M3ETheme.PANEL_STROKE);
		M3ETheme.drawPillBar(graphics, x, y, w, h, air / maxAir, M3ETheme.BAR_TRACK, M3ETheme.TONE_90);
	}
}
