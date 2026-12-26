package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElement;
import net.spellcraftgaming.rpghud.gui.hud.element.HudElementType;
import net.spellcraftgaming.rpghud.settings.Settings;

/**
 * M3E 罗盘：顶部居中的一条悬浮胶囊。
 * <p>
 * 方位字母在胶囊内按朝向滚动，北用 primary 强调；下方一行 chip 显示坐标。
 */
@Environment(value = EnvType.CLIENT)
public class HudElementCompassM3E extends HudElement {

	private static final Identifier ARROW_UP = Identifier.withDefaultNamespace("hud/locator_bar_arrow_up");
	private static final Identifier ARROW_DOWN = Identifier.withDefaultNamespace("hud/locator_bar_arrow_down");

	/** 胶囊宽度与高度 */
	private static final int W = 120;
	private static final int H = 14;

	public HudElementCompassM3E() {
		super(HudElementType.COMPASS, 0, 0, 0, 0, true);
	}

	public static int[] getPlayerPos() {
		Minecraft mc = Minecraft.getInstance();
		return new int[]{(int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ()};
	}

	@Override
	public boolean checkConditions() {
		return this.settings.getBoolValue(Settings.enable_compass)
				       && (!this.settings.getBoolValue(Settings.enable_immersive_compass)
						           || this.mc.player.getInventory().contains(new ItemStack(Items.COMPASS)));
	}

	@Override
	public void drawElement(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int scaledWidth, int scaledHeight) {
		int center = scaledWidth / 2 + this.settings.getPositionValue(Settings.compass_position)[0];
		int posY = 4 + this.settings.getPositionValue(Settings.compass_position)[1];
		int swapSides = this.settings.getBoolValue(Settings.invert_compass) ? -1 : 1;

		int rotation = Math.round(((this.mc.player.yHeadRot % 360) / 360) * 200);
		if(rotation < 0)
			rotation = 200 + rotation;

		int x = center - W / 2;
		M3ETheme.drawFloatingPanel(graphics, x, posY, W, H, H / 2, M3ETheme.PANEL, M3ETheme.PANEL_STROKE);

		// 中心刻度：primary 小圆点，标示正前方
		M3ETheme.fillRoundedRect(graphics, center - 1, posY + H - 4, 2, 2, 1, M3ETheme.PRIMARY);

		// 方位字母：超出胶囊范围的不画
		drawCardinal(graphics, "N", center, posY, rotation, 100, swapSides, M3ETheme.PRIMARY, x);
		drawCardinal(graphics, "E", center, posY, rotation, 150, swapSides, M3ETheme.TEXT, x);
		drawCardinal(graphics, "S", center, posY, rotation, 200, swapSides, M3ETheme.TEXT, x);
		drawCardinal(graphics, "W", center, posY, rotation, 50, swapSides, M3ETheme.TEXT, x);
		drawCardinal(graphics, "S", center, posY, rotation, 0, swapSides, M3ETheme.TEXT, x);

		if(this.settings.getBoolValue(Settings.show_locator))
			renderLocator(graphics, deltaTracker, center, posY + 2);

		if(this.settings.getBoolValue(Settings.enable_compass_coordinates)) {
			int[] pos = getPlayerPos();
			String coords = pos[0] + " / " + pos[1] + " / " + pos[2];
			int textWidth = this.mc.font.width(coords);
			M3ETheme.drawTextChip(graphics, this.mc.font, coords, center - textWidth / 2 - 6, posY + H + 3,
					M3ETheme.PANEL, M3ETheme.TEXT_DIM);
		}
	}

	/**
	 * 画一个方位字母。target 是该方位在 0-200 刻度上的位置，
	 * 超出胶囊左右边界时跳过，避免文字跑到胶囊外面。
	 */
	private void drawCardinal(GuiGraphicsExtractor graphics, String label, int center, int posY, int rotation, int target,
	                          int swapSides, int color, int leftEdge) {
		int offset = (target - rotation) * swapSides;
		int drawX = center + offset;
		if(drawX < leftEdge + 4 || drawX > leftEdge + W - 4)
			return;
		graphics.centeredText(this.mc.font, label, drawX, posY + 3, color);
	}

	public void renderLocator(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int center, int posY) {
		Level level = this.mc.level;
		this.mc.player.connection.getWaypointManager().forEachWaypoint(this.mc.getCameraEntity(), waypoint -> {
			if((Boolean) waypoint.id().left().map(uuid -> uuid.equals(this.mc.getCameraEntity().getUUID())).orElse(false))
				return;
			double d = waypoint.yawAngleToCamera(level, this.mc.gameRenderer.mainCamera(),
					_ -> deltaTracker.getGameTimeDeltaPartialTick(false)) / 1.25;
			if(d <= -61.0 || d > 60.0)
				return;
			int j = Mth.ceil((this.mc.getWindow().getGuiScaledWidth() - 9) / 2.0F);
			WaypointStyle waypointStyleAsset = this.mc.gui.hud.getWaypointStyles().get(waypoint.icon().style);
			float f = Mth.sqrt((float) waypoint.distanceSquared(this.mc.getCameraEntity()));
			Identifier identifier = waypointStyleAsset.sprite(f);

			int k = waypoint.icon().color.orElseGet(() -> waypoint.id().map(
					uuid -> ARGB.setBrightness(ARGB.color(255, uuid.hashCode()), 0.9F),
					name -> ARGB.setBrightness(ARGB.color(255, name.hashCode()), 0.9F)));
			int l = (int) (d * 100.0 / 2.0 / 60.0);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, j + l, posY, 9, 9, k);

			TrackedWaypoint.PitchDirection pitch = waypoint.pitchDirectionToCamera(level, this.mc.gameRenderer,
					entity -> deltaTracker.getGameTimeDeltaPartialTick(false));
			if(pitch != TrackedWaypoint.PitchDirection.NONE) {
				Identifier arrow = pitch == TrackedWaypoint.PitchDirection.DOWN ? ARROW_DOWN : ARROW_UP;
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, arrow, j + l + 1, posY + 6, 7, 5);
			}
		});
	}
}
