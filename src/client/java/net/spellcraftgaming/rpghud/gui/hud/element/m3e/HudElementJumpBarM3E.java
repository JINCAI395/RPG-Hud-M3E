package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 坐骑跳跃条：额外行左列的悬浮胶囊，紫色 tone 60。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementJumpBarM3E extends HudElement {

	public HudElementJumpBarM3E() {
		super(HudElementType.JUMP_BAR, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return this.mc.player.getVehicle() instanceof LivingEntity
				       && (!this.settings.getBoolValue(Settings.limit_jump_bar) || this.mc.player.getJumpRidingScale() > 0F);
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		float jumpPower = this.mc.player.getJumpRidingScale();

		int w = M3ELayout.SIDE_W;
		int h = M3ELayout.SUB_H;
		int x = M3ELayout.leftX(scaledWidth) + this.settings.getPositionValue(Settings.jump_bar_position)[0];
		int y = M3ELayout.extraY(scaledHeight) + this.settings.getPositionValue(Settings.jump_bar_position)[1];

		M3ETheme.drawFloatingPanel(graphics, x - 3, y - 3, w + 6, h + 6, (h + 6) / 2, M3ETheme.PANEL, M3ETheme.PANEL_STROKE);
		M3ETheme.drawPillBar(graphics, x, y, w, h, jumpPower, M3ETheme.BAR_TRACK, M3ETheme.TONE_60);
	}
}
