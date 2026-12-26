package net.spellcraftgaming.rpghud.main;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.spellcraftgaming.rpghud.gui.hud.*;
import net.spellcraftgaming.rpghud.settings.Settings;

import java.util.LinkedHashMap;
import java.util.Map;

@Environment(value = EnvType.CLIENT)
public class ModRPGHud implements ClientModInitializer {
	public static ModRPGHud instance;
	public static boolean[] renderDetailsAgain = {false, false, false};
	public static int screenOffset = 0;
	public final String MODID = "rpg-hud";
	/** 唯一可用的 HUD 样式的 key */
	public static final String HUD_KEY_M3E = "m3e";
	public Settings settings;
	public RPGHudCompatibility compatibility;

	/**
	 * Map of all registered HUDs
	 */
	public Map<String, Hud> huds = new LinkedHashMap<String, Hud>();

	public void onInitializeClient() {
		instance = this;
		this.settings = new Settings();

		this.compatibility = new RPGHudCompatibility();

		this.registerHud(new HudM3E(Minecraft.getInstance(), HUD_KEY_M3E, "M3E Purple"));

		if(!isHudKeyValid(this.settings.getStringValue(Settings.hud_type))) {
			this.settings.setSetting(Settings.hud_type, HUD_KEY_M3E);
		}
		new RenderOverlay();

		if(compatibility.compatProspector) screenOffset = 12;
	}

	/**
	 * Register a new HUD
	 *
	 * @param hud the hud to be registered
	 */
	public void registerHud(Hud hud) {
		this.huds.put(hud.getHudKey(), hud);
	}

	/**
	 * Returns the active HUD
	 */
	public Hud getActiveHud() {
		return this.huds.get(this.settings.getStringValue(Settings.hud_type));
	}

	/**
	 * Checks if a Hud with the specified key is registered
	 */
	public boolean isHudKeyValid(String key) {
		return this.huds.containsKey(key);
	}
}
