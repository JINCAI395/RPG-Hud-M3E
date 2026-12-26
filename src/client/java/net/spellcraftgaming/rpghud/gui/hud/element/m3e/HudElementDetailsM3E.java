package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.main.ModRPGHud;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 物品详情：左下角一列悬浮 chip，每项是「物品图标 + 数值」。
 * <p>
 * 功能与原版一致（护甲耐久、手持物耐久、方块数量、箭矢数量），
 * 只是把原先的裸文字换成了 M3 chip。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementDetailsM3E extends HudElement {

	/** 每行 chip 高度 */
	private static final int ROW_H = 14;

	protected int count1;
	protected int count2;
	protected int count3;
	protected ItemStack itemMainHandLast = ItemStack.EMPTY;
	protected ItemStack itemOffhandLast = ItemStack.EMPTY;
	protected ItemStack itemMainHandLastArrow = ItemStack.EMPTY;
	protected ItemStack itemArrow = ItemStack.EMPTY;

	public HudElementDetailsM3E() {
		super(HudElementType.DETAILS, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return !this.mc.debugEntries.isOverlayVisible() && !this.isChatOpen();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		int baseX = 4 + this.settings.getPositionValue(Settings.armor_det_position)[0];
		int baseY = scaledHeight - 4 - ROW_H + this.settings.getPositionValue(Settings.armor_det_position)[1];

		// 统一从下往上排，先算出总行数才能定位，这里直接用游标向上累加
		int row = 0;

		if(this.settings.getBoolValue(Settings.show_armor)) {
			for(int i = Inventory.EQUIPMENT_SLOT_MAPPING.size() + 35; i >= 36; i--) {
				ItemStack item = this.mc.player.getInventory().getItem(i);
				if(!item.isEmpty() && item.has(DataComponents.DAMAGE)) {
					String text = (item.getMaxDamage() - item.getDamageValue()) + "/" + item.getMaxDamage();
					drawRow(graphics, item, text, baseX, baseY - row * ROW_H, true);
					row++;
				}
			}
		}

		int itemX = baseX + this.settings.getPositionValue(Settings.item_det_position)[0];
		int itemY = baseY + this.settings.getPositionValue(Settings.item_det_position)[1];
		row += drawItemDetails(graphics, 0, itemX, itemY, row);
		row += drawItemDetails(graphics, 1, itemX, itemY, row);

		if(this.settings.getBoolValue(Settings.show_arrow_count)) {
			int arrowX = baseX + this.settings.getPositionValue(Settings.arrow_det_position)[0];
			int arrowY = baseY + this.settings.getPositionValue(Settings.arrow_det_position)[1];
			row += drawArrowCount(graphics, arrowX, arrowY, row);
		}
	}

	/**
	 * 画一行 chip：物品图标 + 文字 + 可选耐久条
	 */
	private void drawRow(GuiGraphicsExtractor graphics, ItemStack item, String text, int x, int y, boolean durabilityBar) {
		int textWidth = this.mc.font.width(text);
		int w = textWidth + 26;
		int h = ROW_H - 2;

		M3ETheme.drawFloatingPanel(graphics, x, y, w, h, h / 2, M3ETheme.PANEL, M3ETheme.PANEL_STROKE);
		graphics.item(item, x + 4, y - 1);

		if(durabilityBar && this.settings.getBoolValue(Settings.show_durability_bar) && item.isBarVisible()) {
			int barWidth = item.getBarWidth();
			int barColor = item.getBarColor();
			M3ETheme.drawPill(graphics, x + 22, y + h - 4, textWidth + 2, 2, M3ETheme.BAR_TRACK);
			M3ETheme.drawPill(graphics, x + 22, y + h - 4, Math.max(2, barWidth), 2, barColor);
		}

		graphics.text(this.mc.font, text, x + 22, y + 2, M3ETheme.TEXT, false);
	}

	/**
	 * 画手持物详情，返回占用行数
	 */
	private int drawItemDetails(GuiGraphicsExtractor graphics, int hand, int baseX, int baseY, int row) {
		ItemStack item = getItemInHand(hand);
		if(item.isEmpty())
			return 0;

		if(this.settings.getBoolValue(Settings.show_item_durability) && item.isDamageableItem()) {
			String text = (item.getMaxDamage() - item.getDamageValue()) + "/" + item.getMaxDamage();
			drawRow(graphics, item, text, baseX, baseY - row * ROW_H, true);
			return 1;
		}

		if(this.settings.getBoolValue(Settings.show_block_count) && item.getItem() instanceof BlockItem) {
			int size = this.mc.player.getInventory().getNonEquipmentItems().size();
			int total = 0;
			boolean recalc = (hand == 0 ? ModRPGHud.renderDetailsAgain[0] : ModRPGHud.renderDetailsAgain[1])
					                 || !ItemStack.isSameItem(hand == 0 ? this.itemMainHandLast : this.itemOffhandLast, item);
			if(recalc) {
				if(hand == 0) {
					this.itemMainHandLast = item.copy();
					ModRPGHud.renderDetailsAgain[0] = false;
				} else {
					this.itemOffhandLast = item.copy();
					ModRPGHud.renderDetailsAgain[1] = false;
				}
				for(int y = 0; y < size; y++) {
					ItemStack other = this.mc.player.getInventory().getItem(y);
					if(!other.isEmpty() && Item.getId(other.getItem()) == Item.getId(getItemInHand(hand).getItem())) {
						total += other.getCount();
					}
				}
				if(hand == 0)
					this.count1 = total;
				else
					this.count2 = total;
			} else {
				total = hand == 0 ? this.count1 : this.count2;
			}

			drawRow(graphics, item, "x " + total, baseX, baseY - row * ROW_H, false);
			return 1;
		}

		return 0;
	}

	/**
	 * 画箭矢数量，返回占用行数
	 */
	private int drawArrowCount(GuiGraphicsExtractor graphics, int baseX, int baseY, int row) {
		ItemStack item = this.mc.player.getMainHandItem();
		if(item.isEmpty() || !(item.getItem() instanceof BowItem))
			return 0;

		int size = this.mc.player.getInventory().getNonEquipmentItems().size();
		int total = 0;

		if(ModRPGHud.renderDetailsAgain[2] || !ItemStack.isSameItem(this.itemMainHandLastArrow, item)) {
			ModRPGHud.renderDetailsAgain[2] = false;
			ItemStack ammo = findAmmo(this.mc.player);
			if(!ammo.isEmpty()) {
				this.itemArrow = ammo.copy();
				for(int y = 0; y < size; y++) {
					ItemStack other = this.mc.player.getInventory().getItem(y);
					if(ItemStack.isSameItem(ammo, other)) {
						total += addArrowStackIfCorrect(ammo, other);
					}
				}
			} else {
				this.itemArrow = new ItemStack(Items.ARROW);
			}
			this.count3 = total;
		} else {
			total = this.count3;
		}

		if(this.itemArrow.isEmpty())
			this.itemArrow = new ItemStack(Items.ARROW);

		drawRow(graphics, this.itemArrow, "x " + total, baseX, baseY - row * ROW_H, false);

		this.itemMainHandLastArrow = item.copy();
		return 1;
	}

	/**
	 * 找出弓会射出的那支箭
	 */
	protected static ItemStack findAmmo(Player player) {
		Minecraft mc = Minecraft.getInstance();
		if(isArrow(mc.player.getOffhandItem()))
			return mc.player.getOffhandItem();
		if(isArrow(mc.player.getMainHandItem()))
			return mc.player.getMainHandItem();
		for(int i = 0; i < player.getInventory().getNonEquipmentItems().size(); ++i) {
			ItemStack itemstack = player.getInventory().getItem(i);
			if(isArrow(itemstack))
				return itemstack;
		}
		return ItemStack.EMPTY;
	}

	public static ItemStack getItemInHand(int hand) {
		Minecraft mc = Minecraft.getInstance();
		if(hand == 0)
			return mc.player.getMainHandItem();
		if(hand == 1)
			return mc.player.getOffhandItem();
		return ItemStack.EMPTY;
	}

	public static int getOffhandSide() {
		Minecraft mc = Minecraft.getInstance();
		return mc.player.getMainArm() == HumanoidArm.RIGHT ? 0 : 1;
	}

	public static boolean isArrow(ItemStack item) {
		return !item.isEmpty() && ItemStack.isSameItem(item, new ItemStack(Items.ARROW));
	}

	public static int addArrowStackIfCorrect(ItemStack item, ItemStack arrow) {
		if(item.getItem() instanceof TippedArrowItem) {
			PotionContents type1 = item.get(DataComponents.POTION_CONTENTS);
			PotionContents type2 = arrow.get(DataComponents.POTION_CONTENTS);
			if(type1 != null && type2 != null && type1.getAllEffects() == type2.getAllEffects()) {
				return arrow.getCount();
			}
			return arrow.getCount();
		}
		return arrow.getCount();
	}
}
