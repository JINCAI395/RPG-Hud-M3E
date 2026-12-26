package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import com.google.common.collect.Ordering;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.settings.Settings;

import java.util.Collection;

/**
 * M3E 状态效果：右上角一列悬浮 chip，每项是「圆形图标底 + 图标 + 剩余时间」。
 * <p>
 * 有益效果用 primary-container 圆底，有害效果用 error-container 圆底。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementStatusEffectsM3E extends HudElement {

	/** 单个 chip 的高度与间距 */
	private static final int ROW_H = 22;
	private static final int ICON = 18;

	public HudElementStatusEffectsM3E() {
		super(HudElementType.STATUS_EFFECTS, 0, 0, 0, 0, true);
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		float scale = getScale();
		graphics.pose().scale(scale, scale);

		Collection<MobEffectInstance> collection = this.mc.player.getActiveEffects();
		if(!collection.isEmpty()) {
			boolean vertical = this.settings.getBoolValue(Settings.status_vertical);
			int row = 0;

			for(MobEffectInstance instance : Ordering.natural().reverse().sortedCopy(collection)) {
				Holder<MobEffect> effect = instance.getEffect();
				if(!instance.showIcon())
					continue;

				int chipW = ICON + 8;
				String timer = formatTimer(instance);

				int x = (int) (scaledWidth * getInvertedScale()) - chipW - 4
						        + this.settings.getPositionValue(Settings.status_position)[0];
				int y = 4 + this.settings.getPositionValue(Settings.status_position)[1];
				if(vertical) {
					y += row * ROW_H;
				} else {
					x -= row * (chipW + 3);
				}
				row++;

				boolean beneficial = effect.value().isBeneficial();
				int circleColor = beneficial ? M3ETheme.PRIMARY_CONTAINER : M3ETheme.ERROR_CONTAINER;

				// 悬浮圆形图标底
				M3ETheme.fillRoundedRect(graphics, x, y + 2, chipW, chipW, chipW / 2, M3ETheme.PANEL_SHADOW);
				M3ETheme.fillRoundedRect(graphics, x, y, chipW, chipW, chipW / 2, circleColor);
				M3ETheme.drawRoundedStroke(graphics, x, y, chipW, chipW, chipW / 2, M3ETheme.PANEL_STROKE);

				// 即将结束时图标闪烁
				float alpha = 1.0F;
				if(instance.getDuration() <= 200) {
					int i1 = 10 - instance.getDuration() / 20;
					alpha = Mth.clamp((float) instance.getDuration() / 10.0F / 5.0F * 0.5F, 0.5F, 1F)
							        + Mth.cos((float) instance.getDuration() * (float) Math.PI / 7F)
									          * Mth.clamp((float) i1 / 10.0F * 0.25F, 0.1F, 0.25F);
				}
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Hud.getMobEffectSprite(effect), x + 4, y + 4, ICON, ICON, ARGB.white(alpha));

				if(timer != null) {
					graphics.centeredText(this.mc.font, timer, x + chipW / 2 + 1, y + chipW - 9, M3ETheme.TEXT);
				}
			}
		}

		graphics.pose().scale(getInvertedScale(), getInvertedScale());
	}

	/**
	 * 剩余时间；环境效果（信标）不显示，返回 null
	 */
	private String formatTimer(MobEffectInstance instance) {
		if(!this.settings.getBoolValue(Settings.status_time) || instance.isAmbient())
			return null;
		int duration = instance.getDuration() / 20;
		if(duration >= 600)
			return "*:**";
		return duration / 60 + ":" + (duration % 60 < 10 ? "0" + (duration % 60) : (duration % 60));
	}

	@Override
	public int getPosX(int scaledWidth) {
		return (int) (scaledWidth * getInvertedScale() + this.settings.getPositionValue(Settings.status_position)[0]);
	}

	@Override
	public int getPosY(int scaledHeight) {
		return 1 + this.settings.getPositionValue(Settings.status_position)[1];
	}

	@Override
	public float getScale() {
		return (float) this.settings.getDoubleValue(Settings.status_scale);
	}
}
