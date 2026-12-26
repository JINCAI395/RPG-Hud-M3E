package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.settings.Settings;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * M3E 杂项：FPS 计数器与系统时间，各用一个悬浮 chip。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementMiscM3E extends HudElement {

	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

	public HudElementMiscM3E() {
		super(HudElementType.MISC, 0, 0, 0, 0, true);
	}

	@Override
	public boolean checkConditions() {
		return !this.mc.debugEntries.isOverlayVisible();
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		if(this.settings.getBoolValue(Settings.enable_fps))
			renderFps(graphics);
		if(this.settings.getBoolValue(Settings.enable_system_time))
			renderSystemTime(graphics, scaledHeight);
	}

	private void renderFps(GuiGraphicsExtractor graphics) {
		float scale = (float) this.settings.getDoubleValue(Settings.fps_scale);
		String fps = this.mc.getFps() + " FPS";
		int posX = 4 + this.settings.getPositionValue(Settings.fps_position)[0];
		int posY = 54 + this.settings.getPositionValue(Settings.fps_position)[1];

		graphics.pose().scale(scale, scale);
		M3ETheme.drawTextChip(graphics, this.mc.font, fps, (int) (posX / scale), (int) (posY / scale),
				M3ETheme.PANEL, M3ETheme.TEXT_DIM);
		graphics.pose().scale(1f / scale, 1f / scale);
	}

	private void renderSystemTime(GuiGraphicsExtractor graphics, int scaledHeight) {
		float scale = (float) this.settings.getDoubleValue(Settings.system_time_scale);
		String time = TIME_FORMAT.format(LocalDateTime.now());
		int posX = 4 + this.settings.getPositionValue(Settings.system_time_position)[0];
		int posY = scaledHeight - 20 + this.settings.getPositionValue(Settings.system_time_position)[1];

		int background = this.settings.getBoolValue(Settings.enable_system_time_background) ? M3ETheme.PANEL : -1;
		if(background == -1) {
			graphics.pose().scale(scale, scale);
			graphics.text(this.mc.font, time, (int) (posX / scale), (int) (posY / scale), M3ETheme.TEXT_DIM, false);
			graphics.pose().scale(1f / scale, 1f / scale);
			return;
		}

		graphics.pose().scale(scale, scale);
		M3ETheme.drawTextChip(graphics, this.mc.font, time, (int) (posX / scale), (int) (posY / scale),
				M3ETheme.PANEL, M3ETheme.TEXT_DIM);
		graphics.pose().scale(1f / scale, 1f / scale);
	}
}
