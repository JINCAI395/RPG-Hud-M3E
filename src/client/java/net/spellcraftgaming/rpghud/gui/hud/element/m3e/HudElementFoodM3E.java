package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.RPGHudUtils;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 饥饿条：主行右列的悬浮胶囊，紫色 tone 70 填充，与生命条对称。
 * <p>
 * 堆叠位置与 simple 样式一致（屏幕中心 +7，宽 84，高 8）。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementFoodM3E extends HudElement {

	private static final int STAMINA_MAX = 20;

	public HudElementFoodM3E() {
		super(HudElementType.FOOD, 0, 0, 0, 0, true);
		parent = HudElementType.WIDGET;
	}

	@Override
	public boolean checkConditions() {
		return RPGHudUtils.isSurvival();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		FoodData stats = this.mc.player.getFoodData();
		int stamina = stats.getFoodLevel();

		int x = M3ELayout.rightX(scaledWidth) + this.settings.getPositionValue(Settings.hunger_position)[0];
		int y = M3ELayout.statY(scaledHeight) + this.settings.getPositionValue(Settings.hunger_position)[1];
		int w = M3ELayout.SIDE_W;
		int h = M3ELayout.SIDE_H;

		int fill = this.mc.player.hasEffect(MobEffects.HUNGER) ? M3ETheme.ERROR : M3ETheme.TONE_70;

		M3ETheme.drawFloatingPanel(graphics, x - 3, y - 3, w + 6, h + 6, (h + 6) / 2, M3ETheme.PANEL, M3ETheme.PANEL_STROKE);
		M3ETheme.drawPill(graphics, x, y, w, h, M3ETheme.BAR_TRACK);

		// 手持食物时的预填充，用更暗的一层 tone 表示「还没吃到」
		if(stats.needsFood() && this.settings.getBoolValue(Settings.show_hunger_preview)) {
			float nutrition = 0;
			ItemStack main = this.mc.player.getMainHandItem();
			ItemStack off = this.mc.player.getOffhandItem();
			if(!main.isEmpty() && main.has(DataComponents.FOOD)) {
				nutrition = main.get(DataComponents.FOOD).nutrition();
			} else if(!off.isEmpty() && off.has(DataComponents.FOOD)) {
				nutrition = off.get(DataComponents.FOOD).nutrition();
			}
			if(nutrition > 0) {
				int bonus = Math.min((int) (nutrition + stamina), STAMINA_MAX);
				M3ETheme.drawPillFill(graphics, x, y, w, h, bonus / (double) STAMINA_MAX, M3ETheme.TONE_50);
			}
		}

		M3ETheme.drawPillFill(graphics, x, y, w, h, stamina / (double) STAMINA_MAX, fill);

		if(this.settings.getBoolValue(Settings.show_numbers_food)) {
			String text = this.settings.getBoolValue(Settings.hunger_percentage)
					              ? Mth.floor((double) stamina / (double) STAMINA_MAX * 100) + "%"
					              : stamina + "/" + STAMINA_MAX;
			M3ETheme.drawBarValue(graphics, this.mc.font, text, x, y, w, h, M3ETheme.TEXT,
					this.settings.getBoolValue(Settings.debug_number_size));
		}
	}
}
