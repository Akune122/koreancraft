package koreancraft;

import koreancraft.mixin.BossHealthOverlayAccessor;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Shows the name of the block or creature the player is looking at, at the top of the screen. */
final class TargetHud {
	private static final double ENTITY_RANGE = 16;
	private static final int TOP = 6;
	private static final int PADDING = 4;
	private static final int BOSS_BAR_HEIGHT = 19;
	private static final int BACKGROUND = 0x80000000;
	private static final int WHITE = 0xFFFFFFFF;

	private TargetHud() {
	}

	static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();

		Component name = targetName(client, deltaTracker.getGameTimeDeltaPartialTick(false));

		if (name == null) {
			return;
		}

		Component text = BilingualText.of(name).orElse(name);
		int width = client.font.width(text);
		int x = (graphics.guiWidth() - width) / 2;
		int y = TOP + PADDING + bossBarsHeight(client, graphics);

		graphics.fill(x - PADDING, y - PADDING, x + width + PADDING, y + client.font.lineHeight + PADDING - 1, BACKGROUND);
		graphics.text(client.font, text, x, y, WHITE);
	}

	private static Component targetName(Minecraft client, float partialTick) {
		if (client.level == null || client.player == null) {
			return null;
		}

		if (client.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
			Block block = visibleBlock(client.level.getBlockState(hit.getBlockPos()));
			return block.defaultBlockState().isAir() ? null : block.getName();
		}

		Entity entity = targetEntity(client, partialTick);
		return entity == null ? null : Words.nameOf(entity);
	}

	/** Looks further than the player's reach, so that monsters can be read from a safe distance, but not through walls. */
	static Entity targetEntity(Minecraft client, float partialTick) {
		Entity viewer = client.getCameraEntity();

		if (viewer == null || client.hitResult != null && client.hitResult.getType() == HitResult.Type.BLOCK) {
			return null;
		}

		Vec3 eyes = viewer.getEyePosition(partialTick);
		Vec3 reach = viewer.getViewVector(partialTick).scale(ENTITY_RANGE);
		Vec3 end = client.level.clip(new ClipContext(eyes, eyes.add(reach), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, viewer)).getLocation();
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(viewer, eyes, end, viewer.getBoundingBox().expandTowards(reach).inflate(1),
				entity -> !entity.isSpectator() && entity.isPickable() && !entity.isInvisibleTo(client.player), eyes.distanceToSqr(end));
		return hit == null ? null : hit.getEntity();
	}

	/** The block the player seems to see: doesn't give away blocks that hide a silverfish. */
	static Block visibleBlock(BlockState state) {
		return state.getBlock() instanceof InfestedBlock infested ? infested.getHostBlock() : state.getBlock();
	}

	/** Boss bars use the same spot, so the name moves below them. The game stops drawing bars at a third of the screen. */
	private static int bossBarsHeight(Minecraft client, GuiGraphicsExtractor graphics) {
		int bars = ((BossHealthOverlayAccessor) client.gui.hud.getBossOverlay()).koreancraft$getEvents().size();
		return Math.min(bars * BOSS_BAR_HEIGHT, graphics.guiHeight() / 3 + BOSS_BAR_HEIGHT);
	}
}
