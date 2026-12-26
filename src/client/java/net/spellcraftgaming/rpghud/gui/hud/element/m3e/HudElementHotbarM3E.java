package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 物品栏：一条悬浮的紫色胶囊。
 * <p>
 * 底板用 primary-container 加投影与高光描边，离屏幕底边留白；
 * 选中格是 primary 亮紫的圆形高亮；副手与攻击指示器各占一个独立的小悬浮胶囊。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementHotbarM3E extends HudElement {

	/** 副手 / 攻击指示器小胶囊边长 */
	private static final int BUBBLE = M3ELayout.SLOT + 6;

	public HudElementHotbarM3E() {
		super(HudElementType.HOTBAR, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return !this.mc.gameMode.isSpectator();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		if(!(this.mc.getCameraEntity() instanceof Player))
			return;

		int x = M3ELayout.barX(scaledWidth) + this.settings.getPositionValue(Settings.hotbar_position)[0];
		int y = M3ELayout.barY(scaledHeight) + this.settings.getPositionValue(Settings.hotbar_position)[1];

		// 悬浮紫色胶囊底板
		M3ETheme.drawFloatingPanel(graphics, x, y, M3ELayout.BAR_W, M3ELayout.BAR_H, M3ELayout.BAR_H / 2,
				M3ETheme.PANEL_PURPLE, M3ETheme.PANEL_STROKE);

		int slotY = y + (M3ELayout.BAR_H - M3ELayout.SLOT) / 2;
		int selected = this.mc.player.getInventory().getSelectedSlot();

		// 选中格：primary 圆形高亮
		int selectedX = x + M3ELayout.PAD + selected * M3ELayout.SLOT;
		M3ETheme.fillRoundedRect(graphics, selectedX, slotY, M3ELayout.SLOT, M3ELayout.SLOT,
				M3ELayout.SLOT / 2, M3ETheme.PRIMARY);

		int seed = 1;
		for(int i = 0; i < M3ELayout.SLOTS; i++) {
			int itemX = x + M3ELayout.PAD + i * M3ELayout.SLOT + 2;
			this.renderHotbarItem(graphics, itemX, slotY + 2, deltaTracker, this.mc.player,
					this.mc.player.getInventory().getItem(i), seed++);
		}

		// 副手：独立的小悬浮胶囊
		ItemStack offhand = this.mc.player.getOffhandItem();
		HumanoidArm arm = this.mc.player.getMainArm().getOpposite();
		if(!offhand.isEmpty()) {
			int bubbleX = (arm == HumanoidArm.LEFT) ? x - BUBBLE - 6 : x + M3ELayout.BAR_W + 6;
			M3ETheme.drawFloatingPanel(graphics, bubbleX, slotY - 3, BUBBLE, BUBBLE, BUBBLE / 2,
					M3ETheme.PANEL_PURPLE, M3ETheme.PANEL_STROKE);
			this.renderHotbarItem(graphics, bubbleX + 5, slotY, deltaTracker, this.mc.player, offhand, seed++);
		}

		// 攻击指示器：与副手对侧的小悬浮胶囊，自下而上填充
		if(this.mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
			float anim = this.mc.player.getAttackAnim(0.0F);
			if(anim < 1.0F) {
				int bubbleX = (arm == HumanoidArm.RIGHT) ? x - BUBBLE - 6 : x + M3ELayout.BAR_W + 6;
				int bubbleY = slotY - 3;
				M3ETheme.drawFloatingPanel(graphics, bubbleX, bubbleY, BUBBLE, BUBBLE, BUBBLE / 2,
						M3ETheme.PANEL, M3ETheme.PANEL_STROKE);
				int filled = Math.max(1, (int) (anim * BUBBLE));
				M3ETheme.fillRoundedRect(graphics, bubbleX, bubbleY + BUBBLE - filled, BUBBLE, filled,
						BUBBLE / 2, M3ETheme.withAlpha(M3ETheme.PRIMARY, 0xB0));
			}
		}
	}
}
