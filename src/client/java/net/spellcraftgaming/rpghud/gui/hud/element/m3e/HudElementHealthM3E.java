package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.RPGHudUtils;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 生命条：主行左列的悬浮胶囊，紫色 tone 80 填充。
 * <p>
 * 堆叠位置与 simple 样式一致（屏幕中心 -91，宽 84，高 8），
 * 数值按 simple 的做法以 0.5 缩放压在条上。
 * 吸收量用 tertiary 垫在底层；中毒 / 凋零 / 低血时切到 error 角色色。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementHealthM3E extends HudElement {

	public HudElementHealthM3E() {
		super(HudElementType.HEALTH, 0, 0, 0, 0, true);
		parent = HudElementType.WIDGET;
	}

	@Override
	public boolean checkConditions() {
		return RPGHudUtils.isSurvival();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		int health = Mth.ceil(this.mc.player.getHealth());
		int absorption = Mth.ceil(this.mc.player.getAbsorptionAmount());
		int healthMax = Mth.ceil(this.mc.player.getMaxHealth());
		if(healthMax <= 0)
			return;

		int x = M3ELayout.leftX(scaledWidth) + this.settings.getPositionValue(Settings.health_position)[0];
		int y = M3ELayout.statY(scaledHeight) + this.settings.getPositionValue(Settings.health_position)[1];
		int w = M3ELayout.SIDE_W;
		int h = M3ELayout.SIDE_H;

		double max = healthMax + absorption;

		int fill = M3ETheme.TONE_80;
		if(this.mc.player.hasEffect(MobEffects.POISON)) {
			fill = M3ETheme.TERTIARY;
		} else if(this.mc.player.hasEffect(MobEffects.WITHER)) {
			fill = M3ETheme.ERROR;
		} else if(health <= healthMax * 0.2F) {
			fill = M3ETheme.ERROR;
		}

		// 悬浮容器 + 轨道 + 两层填充（吸收垫底）
		M3ETheme.drawFloatingPanel(graphics, x - 3, y - 3, w + 6, h + 6, (h + 6) / 2, M3ETheme.PANEL, M3ETheme.PANEL_STROKE);
		M3ETheme.drawPill(graphics, x, y, w, h, M3ETheme.BAR_TRACK);
		if(absorption > 1)
			M3ETheme.drawPillFill(graphics, x, y, w, h, (health + absorption) / max, M3ETheme.TERTIARY);
		M3ETheme.drawPillFill(graphics, x, y, w, h, health / max, fill);

		if(this.settings.getBoolValue(Settings.show_numbers_health)) {
			String text = this.settings.getBoolValue(Settings.health_percentage)
					              ? Mth.floor((double) health / (double) healthMax * 100) + "%"
					              : (health + absorption) + "/" + healthMax;
			M3ETheme.drawBarValue(graphics, this.mc.font, text, x, y, w, h, M3ETheme.TEXT,
					this.settings.getBoolValue(Settings.debug_number_size));
		}
	}
}
