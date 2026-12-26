package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.settings.Settings;

import java.util.Objects;

/**
 * M3E 时钟：一个悬浮的 M3 chip。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementClockM3E extends HudElement {

	public HudElementClockM3E() {
		super(HudElementType.CLOCK, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return super.checkConditions()
				       && this.settings.getBoolValue(Settings.enable_clock)
				       && !this.mc.debugEntries.isOverlayVisible()
				       && (!this.settings.getBoolValue(Settings.enable_immersive_clock)
						           || this.mc.player.getInventory().contains(new ItemStack(Items.CLOCK)));
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		String time = getTime();
		int x = 4 + this.settings.getPositionValue(Settings.clock_position)[0];
		int y = 38 + this.settings.getPositionValue(Settings.clock_position)[1];

		if(this.settings.getBoolValue(Settings.reduce_size)) {
			graphics.pose().scale(0.5f, 0.5f);
			M3ETheme.drawTextChip(graphics, this.mc.font, time, x * 2, y * 2, M3ETheme.PANEL, M3ETheme.TEXT);
			graphics.pose().scale(2f, 2f);
		} else {
			M3ETheme.drawTextChip(graphics, this.mc.font, time, x, y, M3ETheme.PANEL, M3ETheme.TEXT);
		}
	}

	/**
	 * 把世界时间格式化成 24 小时制
	 */
	public static String get24HourTimeForString(long currentHour, long currentMin) {
		StringBuilder sb = new StringBuilder();
		if(currentHour == 24)
			currentHour = 0;
		if(currentHour < 10)
			sb.append("0");
		sb.append(currentHour);
		return sb + ":" + getMinuteForString(currentMin);
	}

	/**
	 * 把世界时间格式化成 12 小时制
	 */
	public static String get12HourTimeForString(long currentHour, long currentMin) {
		StringBuilder sb = new StringBuilder();
		String period = "am";
		if(currentHour == 12) {
			period = "pm";
		}
		if(currentHour == 24) {
			currentHour = 12;
			period = "am";
		}
		if(currentHour > 12) {
			currentHour -= 12;
			period = "pm";
		}
		if(currentHour < 10)
			sb.append(0);
		sb.append(currentHour);
		return sb + ":" + getMinuteForString(currentMin) + " " + period;
	}

	public static String getMinuteForString(long currentMin) {
		StringBuilder sb = new StringBuilder();
		if(currentMin < 10)
			sb.append("0");
		sb.append(currentMin);
		return sb.toString();
	}

	public String getTime() {
		long time = this.mc.player.level().getDefaultClockTime();
		long day = time / 24000L;
		long currentTime = time - (24000L * day);
		long currentHour = (currentTime / 1000L) + 6L;
		double currentTimeMin = currentTime - ((currentHour - 6L) * 1000L);
		currentTimeMin = currentTimeMin / (1000.0D / 60.0D);
		int currentMin = (int) currentTimeMin;
		if(currentHour > 24)
			currentHour -= 24L;
		if(Objects.equals(this.settings.getStringValue(Settings.clock_time_format), "time.24")) {
			return get24HourTimeForString(currentHour, currentMin);
		}
		return get12HourTimeForString(currentHour, currentMin);
	}
}
