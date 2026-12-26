package net.spellcraftgaming.rpghud.gui.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.m3e.*;

/**
 * M3E 紫色样式 —— 本模组唯一的 HUD 样式。
 * <p>
 * 外观取自 Material 3 Expressive 的紫色 dark scheme（seed #6750A4），
 * 底部条形的堆叠方式沿用原 simple 样式。全部元素用代码绘制，不依赖 interface.png 贴图。
 */
@Environment(value = EnvType.CLIENT)
public class HudM3E extends Hud {

	public HudM3E(Minecraft mc, String hudKey, String hudName) {
		super(mc, hudKey, hudName);
	}

	@Override
	public HudElement setElementHotbar() {
		return new HudElementHotbarM3E();
	}

	@Override
	public HudElement setElementHealth() {
		return new HudElementHealthM3E();
	}

	@Override
	public HudElement setElementFood() {
		return new HudElementFoodM3E();
	}

	@Override
	public HudElement setElementArmor() {
		return new HudElementArmorM3E();
	}

	@Override
	public HudElement setElementAir() {
		return new HudElementAirM3E();
	}

	@Override
	public HudElement setElementExperience() {
		return new HudElementExperienceM3E();
	}

	@Override
	public HudElement setElementLevel() {
		return new HudElementLevelM3E();
	}

	@Override
	public HudElement setElementJumpBar() {
		return new HudElementJumpBarM3E();
	}

	@Override
	public HudElement setElementHealthMount() {
		return new HudElementHealthMountM3E();
	}

	@Override
	public HudElement setElementClock() {
		return new HudElementClockM3E();
	}

	@Override
	public HudElement setElementDetails() {
		return new HudElementDetailsM3E();
	}

	@Override
	public HudElement setElementWidget() {
		return new HudElementWidgetM3E();
	}

	@Override
	protected HudElement setElementCompass() {
		return new HudElementCompassM3E();
	}

	@Override
	protected HudElement setElementEntityInspect() {
		return new HudElementEntityInspectM3E();
	}

	@Override
	protected HudElement setElementStatusEffects() {
		return new HudElementStatusEffectsM3E();
	}

	@Override
	protected HudElement setElementMisc() {
		return new HudElementMiscM3E();
	}
}
