package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.RPGHudUtils;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 坐骑血量条：额外行右列的悬浮胶囊，紫色 tone 70。
 * <p>
 * 位置对应 simple 样式里饥饿条上方那一行（屏幕中心 +7，宽 84）。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementHealthMountM3E extends HudElement {

	public HudElementHealthMountM3E() {
		super(HudElementType.HEALTH_MOUNT, 0, 0, 0, 0, false);
		parent = HudElementType.WIDGET;
	}

	@Override
	public boolean checkConditions() {
		return this.mc.player.getVehicle() instanceof LivingEntity && RPGHudUtils.isSurvival();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		LivingEntity mount = (LivingEntity) this.mc.player.getVehicle();
		int health = Mth.ceil(mount.getHealth());
		int healthMax = Mth.ceil(mount.getMaxHealth());
		if(healthMax <= 0)
			return;
		if(health > healthMax)
			health = healthMax;

		int w = M3ELayout.SIDE_W;
		int h = M3ELayout.SUB_H;
		int x = M3ELayout.rightX(scaledWidth) + this.settings.getPositionValue(Settings.mount_health_position)[0];
		int y = M3ELayout.extraY(scaledHeight) + this.settings.getPositionValue(Settings.mount_health_position)[1];

		M3ETheme.drawFloatingPanel(graphics, x - 3, y - 3, w + 6, h + 6, (h + 6) / 2, M3ETheme.PANEL, M3ETheme.PANEL_STROKE);
		M3ETheme.drawPillBar(graphics, x, y, w, h, (double) health / (double) healthMax, M3ETheme.BAR_TRACK, M3ETheme.TONE_70);

		if(this.settings.getBoolValue(Settings.show_numbers_health)) {
			String text = this.settings.getBoolValue(Settings.mount_health_percentage)
					              ? Mth.floor((double) health / (double) healthMax * 100) + "%"
					              : health + "/" + healthMax;
			M3ETheme.drawBarValue(graphics, this.mc.font, text, x, y, w, h, M3ETheme.TEXT,
					this.settings.getBoolValue(Settings.debug_number_size));
		}
	}
}
