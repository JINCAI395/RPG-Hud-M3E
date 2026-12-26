package net.spellcraftgaming.rpghud.gui.hud.element.m3e;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * M3E HUD 的共享布局常量与基准坐标。
 * <p>
 * 堆叠方式沿用原 simple 样式：
 * <ul>
 *     <li>最下方是悬浮的物品栏胶囊；</li>
 *     <li>紧贴其上是一条横贯的经验条；</li>
 *     <li>再往上一行是「血量 | 等级 | 饥饿」三段式，以屏幕中心对称；</li>
 *     <li>最上面一行是次级条：左护甲、右氧气；额外一行是坐骑血量与跳跃条。</li>
 * </ul>
 * 各元素再叠加自己的 position 设置偏移。
 */
@Environment(value = EnvType.CLIENT)
public final class M3ELayout {

	private M3ELayout() {
	}

	/* ---------- 物品栏胶囊 ---------- */
	/** 单个物品格边长 */
	public static final int SLOT = 20;
	public static final int SLOTS = 9;
	/** 物品栏胶囊内边距 */
	public static final int PAD = 5;
	/** 物品栏胶囊宽度 = 9 格 + 两侧内边距 */
	public static final int BAR_W = SLOTS * SLOT + PAD * 2;
	/** 物品栏胶囊高度 */
	public static final int BAR_H = 30;
	/** 悬浮距离：胶囊底边离屏幕底边的留白 */
	public static final int FLOAT_GAP = 10;

	/* ---------- simple 堆叠几何 ---------- */
	/** 左右分列主条宽度（simple 为 84） */
	public static final int SIDE_W = 84;
	/** 主条高度（simple 为 8） */
	public static final int SIDE_H = 8;
	/** 中间等级徽章宽度 */
	public static final int CENTER_W = 14;
	/** 中心两侧间隙（simple 为 7） */
	public static final int GAP = 7;
	/** 次级条高度 */
	public static final int SUB_H = 6;
	/** 经验条高度 */
	public static final int EXP_H = 6;
	/** 行间距 */
	public static final int ROW_GAP = 4;

	/* ---------- 基准坐标 ---------- */
	/** 物品栏胶囊左边缘 */
	public static int barX(int scaledWidth) {
		return scaledWidth / 2 - BAR_W / 2;
	}

	/** 物品栏胶囊顶边 */
	public static int barY(int scaledHeight) {
		return scaledHeight - BAR_H - FLOAT_GAP;
	}

	/** 经验条顶边 */
	public static int expY(int scaledHeight) {
		return barY(scaledHeight) - EXP_H - ROW_GAP;
	}

	/** 主行（血量 / 等级 / 饥饿）顶边 */
	public static int statY(int scaledHeight) {
		return expY(scaledHeight) - SIDE_H - ROW_GAP;
	}

	/** 次行（护甲 / 氧气）顶边 */
	public static int subY(int scaledHeight) {
		return statY(scaledHeight) - SUB_H - ROW_GAP;
	}

	/** 额外行（坐骑血量 / 跳跃条）顶边 */
	public static int extraY(int scaledHeight) {
		return subY(scaledHeight) - SUB_H - ROW_GAP;
	}

	/** 左列左边缘：与 simple 一致，等于 屏幕中心 - 91 */
	public static int leftX(int scaledWidth) {
		return scaledWidth / 2 - SIDE_W - GAP;
	}

	/** 右列左边缘：与 simple 一致，等于 屏幕中心 + 7 */
	public static int rightX(int scaledWidth) {
		return scaledWidth / 2 + GAP;
	}

	/** 中间等级徽章左边缘 */
	public static int centerX(int scaledWidth) {
		return scaledWidth / 2 - CENTER_W / 2;
	}
}
