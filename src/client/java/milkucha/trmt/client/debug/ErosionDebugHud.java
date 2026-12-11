package milkucha.trmt.client.debug;

import milkucha.trmt.TRMTBlocks;
import milkucha.trmt.TRMTConfig;
import milkucha.trmt.TestLog;
import milkucha.trmt.block.ErodedGrassBlock;
import milkucha.trmt.block.ErodedSandBlock;
import milkucha.trmt.client.TRMTClientConfig;
import milkucha.trmt.client.network.ClientErosionCache;
import milkucha.trmt.erosion.BlockThresholds;
import milkucha.trmt.network.HudStatePayload;
import milkucha.trmt.path.PathSpeedBuff;
import milkucha.trmt.path.PathDetector;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;


/**
 * Debug HUD showing a compass-cross of erosion counts centred on the block under the player.
 *
 * Layout (bottom-left corner):
 *
 *       [-z]
 *  [-x] [*] [+x]
 *       [+z]
 *  <x> <y> <z>
 *
 * Each cell (32×32) renders the block's top-face texture with three lines of data:
 *   walkedOnCount/threshold
 *   age: <ticks since last touch>
 *   out: <de-erosion timeout>
 */
public class ErosionDebugHud {

    private static final int TEXT_COLOR  = 0xFFFFFFFF;
    private static final int COUNT_COLOR = 0xFFFFFF55;
    private static final int AGE_COLOR   = 0xFF55FFFF;
    private static final int OUT_COLOR   = 0xFFFF5555;
    private static final int MARGIN      = 4;
    private static final int CELL        = 32;

    /** Last {@code client-hud-state} text per cell (N, W, centre, E, S), so a line is logged only when it changes. */
    private static final String[] lastLogged = new String[5];

    /** Last {@code client-hud-buff} value logged (percent), so a line is logged only when it changes. */
    private static int lastLoggedBuff = Integer.MIN_VALUE;

    public static void register() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("trmt", "erosion_debug_hud"),
            ErosionDebugHud::extractRenderState
        );
    }

    /**
     * Turns the HUD on/off at runtime: clears the cache when turning off and tells the server,
     * which only sends erosion data to HUD-enabled players. Called by the {@code /trmt-hud} client command.
     */
    public static void setEnabled(boolean enabled) {
        TRMTClientConfig.get().debugHud = enabled;
        TestLog.line(() -> "client-hud enabled=" + enabled);
        java.util.Arrays.fill(lastLogged, null);
        lastLoggedBuff = Integer.MIN_VALUE;
        if (!enabled) ClientErosionCache.getInstance().clear();
        // canSend: only if the server registered the hud_state receiver (a server without TRMT, or an
        // older TRMT, would otherwise just drop an unknown payload; checking keeps it explicit).
        if (Minecraft.getInstance().getConnection() != null && ClientPlayNetworking.canSend(HudStatePayload.ID)) {
            ClientPlayNetworking.send(new HudStatePayload(enabled));
        }
    }

    /** Sends the HUD state to the server (used on join, when the HUD is enabled in config). */
    public static void sendHudState(PacketSender sender, boolean enabled) {
        if (ClientPlayNetworking.canSend(HudStatePayload.ID)) {
            sender.sendPacket(new HudStatePayload(enabled));
        }
    }

    private static void extractRenderState(GuiGraphicsExtractor context) {
        if (!TRMTClientConfig.get().debugHud) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        ClientLevel world = client.level;
        BlockPos center = client.player.blockPosition().below();

        Font tr = client.font;
        int lineHeight = tr.lineHeight + 1;

        int totalHeight = 3 * CELL + 4 + 2 * lineHeight;
        int x0 = MARGIN;
        int y0 = context.guiHeight() - MARGIN - totalHeight;

        renderCell(context, world, center.north(), x0 + CELL,     y0,            tr, 0, "N"); // -z
        renderCell(context, world, center.west(),  x0,            y0 + CELL,     tr, 1, "W"); // -x
        renderCell(context, world, center,         x0 + CELL,     y0 + CELL,     tr, 2, "C"); // *
        renderCell(context, world, center.east(),  x0 + 2 * CELL, y0 + CELL,     tr, 3, "E"); // +x
        renderCell(context, world, center.south(), x0 + CELL,     y0 + 2 * CELL, tr, 4, "S"); // +z

        String coords = center.getX() + " " + center.getY() + " " + center.getZ();
        context.text(tr, coords, x0, y0 + 3 * CELL + 4, TEXT_COLOR, true);

        // Path speed buff: the movement-speed modifier is synced with the attribute (also for a ridden mount).
        boolean riding = client.player.getVehicle() instanceof LivingEntity;
        LivingEntity carrier = riding ? (LivingEntity) client.player.getVehicle() : client.player;
        int buffPercent = 0;
        AttributeInstance speed = carrier.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            AttributeModifier mod = speed.getModifier(PathSpeedBuff.MODIFIER_ID);
            if (mod != null) buffPercent = (int) Math.round(mod.amount() * 100);
        }
        context.text(tr, "speed_buff = " + buffPercent + "%" + (riding ? " (mount)" : ""),
                x0, y0 + 3 * CELL + 4 + lineHeight, TEXT_COLOR, true);
        if (TestLog.enabled() && buffPercent != lastLoggedBuff) {
            lastLoggedBuff = buffPercent;
            final int logged = buffPercent;
            TestLog.line(() -> "client-hud-buff value=" + logged);
        }

        renderDiagnostics(context, world, center, tr, x0, y0, lineHeight, buffPercent, riding);
    }


    /**
     * Expanded live diagnostics for the TRMTPlus systems. Kept client-side: block state and
     * synced erosion entries are already available here, so this adds no per-frame server traffic.
     */
    private static void renderDiagnostics(GuiGraphicsExtractor context, ClientLevel world,
                                          BlockPos center, Font font, int x, int y,
                                          int lineHeight, int buffPercent, boolean riding) {
        TRMTConfig cfg = TRMTConfig.get();
        BlockState state = world.getBlockState(center);
        ClientErosionCache.Entry entry = getEntry(center);
        long now = world.getGameTime();
        long age = entry != null ? Math.max(0L, now - entry.lastTouchedGameTime) : -1L;
        long timeout = resolveTimeout(state, entry);
        boolean permanent = BlockThresholds.isPermanentStage(state);
        boolean isolated = timeout >= 0 && isIsolatedClient(world, center);
        long effectiveTimeout = isolated ? timeout / 2 : timeout;
        long remaining = entry != null && effectiveTimeout >= 0
                ? Math.max(0L, effectiveTimeout - age) : -1L;
        float progress = entry != null && entry.threshold > 0f
                ? Math.min(100f, entry.walkedOnCount / entry.threshold * 100f) : 0f;

        PathDetector.PathWeights weights = new PathDetector.PathWeights(cfg.pathSpeedBuff.pathBlocks);
        PathDetector.PathSample sample = PathDetector.sample(world, clientFeetPos(center), weights);
        float density = sample.density();
        int expectedTier = density >= 0.6f
                ? PathDetector.baselineTier(sample.avgDepth(), cfg.pathSpeedBuff) : 0;

        int line = 0;
        int panelY = MARGIN;
        String[] diagnostics = {
                "TRMT+ DEBUG  |  " + world.dimension().identifier(),
                "Block: " + BuiltInRegistries.BLOCK.getKey(state.getBlock())
                        + "  [" + center.getX() + " " + center.getY() + " " + center.getZ() + "]",
                "Entry: " + (entry == null ? "none" : "stage " + entry.stage
                        + "  " + String.format(java.util.Locale.ROOT, "%.1f/%.1f (%.1f%%)",
                        entry.walkedOnCount, entry.threshold, progress)),
                "Last touched: " + (age < 0 ? "-" : age + " ticks ago"),
                "Recovery: " + (timeout < 0 ? "n/a" : permanent ? "permanent"
                        : "timeout " + effectiveTimeout + "t, due in " + remaining + "t"
                        + (isolated ? " (isolated)" : "")),
                "Erosion: grass " + cfg.erosion.grassEnabled + " | dirt " + cfg.erosion.dirtEnabled
                        + " | sand " + cfg.erosion.sandEnabled + " | leaves " + cfg.erosion.leavesEnabled
                        + " | plants " + cfg.erosion.vegetationEnabled + " | snow " + cfg.erosion.snowEnabled,
                "Recovery toggles: grass " + cfg.deErosion.grassEnabled + " | dirt "
                        + cfg.deErosion.dirtEnabled + " | sand " + cfg.deErosion.sandEnabled
                        + " | permanent stages " + cfg.permanentStages.grass.stage1 + "/"
                        + cfg.permanentStages.grass.stage2 + "/" + cfg.permanentStages.grass.stage3
                        + "/" + cfg.permanentStages.grass.stage4 + "/" + cfg.permanentStages.grass.stage5,
                "Regrowth: " + String.format(java.util.Locale.ROOT, "%.1f%%", cfg.recoveryVegetationChance * 100f)
                        + " | edge bias " + cfg.recoveryVegetationEdgeBias,
                "Path sample: " + sample.count() + "/9 density=" + String.format(java.util.Locale.ROOT, "%.2f", density)
                        + " depth=" + String.format(java.util.Locale.ROOT, "%.2f", sample.avgDepth()),
                "Path buff: " + (cfg.pathSpeedBuff.enabled ? "enabled" : "disabled")
                        + " | expected tier " + expectedTier + " | actual " + buffPercent + "%"
                        + (riding ? " (mount)" : ""),
                "Path gates: enter 0.60 / keep 0.45 | tier depth "
                        + cfg.pathSpeedBuff.tier2MinDepth + " / " + cfg.pathSpeedBuff.tier3MinDepth
                        + " | path blocks grass/dirt/coarse/sand "
                        + cfg.pathSpeedBuff.pathBlocks.erodedGrass + "/"
                        + cfg.pathSpeedBuff.pathBlocks.erodedDirt + "/"
                        + cfg.pathSpeedBuff.pathBlocks.erodedCoarseDirt + "/"
                        + cfg.pathSpeedBuff.pathBlocks.erodedSand,
                "Multipliers: player " + cfg.erosionMultipliers.player + "x | mount "
                        + cfg.erosionMultipliers.mounted + "x | leash " + cfg.erosionMultipliers.leash
                        + "x | free mob " + cfg.erosionMultipliers.freeRoaming + "x"
        };
        for (String text : diagnostics) {
            context.text(font, text, x, panelY + line * lineHeight, TEXT_COLOR, true);
            line++;
        }
    }

    private static BlockPos clientFeetPos(BlockPos groundPos) {
        // PathDetector expects the floor of the entity position, not the block beneath its feet.
        return groundPos.above();
    }

    private static void renderCell(GuiGraphicsExtractor context, ClientLevel world,
                                   BlockPos pos, int x, int y, Font tr, int cellIndex, String cellName) {
        Minecraft client = Minecraft.getInstance();
        BlockState state = world.getBlockState(pos);

        ClientErosionCache.Entry cellEntry = getEntry(pos);
        BlockStateModel model = client.getModelManager().getBlockStateModelSet().get(state);
        RandomSource rng = RandomSource.create(0);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(rng, parts);
        for (BlockStateModelPart part : parts) {
            for (BakedQuad quad : part.getQuads(null)) {
                drawQuad(context, client, state, world, pos, x, y, quad);
            }
            for (BakedQuad quad : part.getQuads(Direction.UP)) {
                drawQuad(context, client, state, world, pos, x, y, quad);
            }
        }

        // Text lines at 0.5x scale inside the 32x32 cell (drawCentered works in the scaled coordinates).
        context.pose().pushMatrix();
        context.pose().scale(0.5f, 0.5f);

        long currentTime = client.level != null ? client.level.getGameTime() : 0L;
        int lineH = tr.lineHeight + 1;

        // Line 1: walkedOnCount / threshold
        // A permanent stage does not erode further, so it shows no progress towards the next stage.
        String countLabel = BlockThresholds.isPermanentStage(state)
                ? "perm"
                : cellEntry != null
                ? String.format("%.1f/%.1f", cellEntry.walkedOnCount, cellEntry.threshold)
                : "0.0/-";
        drawCentered(context, tr, countLabel, x, y, 0, COUNT_COLOR);
        logHudState(cellIndex, cellName, pos, cellEntry, countLabel);

        // Line 2: age — ticks since last touch
        String ageLabel = cellEntry != null
                ? "age:" + (currentTime - cellEntry.lastTouchedGameTime)
                : "age:-";
        drawCentered(context, tr, ageLabel, x, y, lineH, AGE_COLOR);

        // Line 3: de-erosion timeout for this block/stage (halved + "I" if isolated)
        long timeout = resolveTimeout(state, cellEntry);
        String outLabel;
        if (timeout < 0) {
            outLabel = "out:-";
        } else if (BlockThresholds.isPermanentStage(state)) {
            outLabel = "out:perm";
        } else {
            boolean isolated = isIsolatedClient(world, pos);
            if (isolated) timeout /= 2;
            outLabel = "out:" + timeout + (isolated ? " I" : "");
        }
        drawCentered(context, tr, outLabel, x, y, lineH * 2, OUT_COLOR);

        context.pose().popMatrix();
    }

    /** Test log: the values this cell draws (stage, raw count/threshold, the line-1 label), only when they change. */
    private static void logHudState(int cellIndex, String cellName, BlockPos pos,
                                    ClientErosionCache.Entry entry, String countLabel) {
        if (!TestLog.enabled()) return;
        String text = "cell=" + cellName + " pos=" + pos.getX() + "," + pos.getY() + "," + pos.getZ()
                + " stage=" + (entry != null ? entry.stage : 0)
                + " walked=" + (entry != null ? String.valueOf(entry.walkedOnCount) : "-")
                + " threshold=" + (entry != null ? String.valueOf(entry.threshold) : "-")
                + " label=" + countLabel;
        if (text.equals(lastLogged[cellIndex])) return;
        lastLogged[cellIndex] = text;
        TestLog.line(() -> "client-hud-state " + text);
    }

    private static void drawCentered(GuiGraphicsExtractor context, Font tr,
                                     String text, int cellX, int cellY,
                                     int lineOffset, int color) {
        int textWidth = tr.width(text);
        int drawX = (cellX * 2) + (CELL * 2 - textWidth) / 2;
        int drawY = (cellY * 2) + 2 + lineOffset;
        context.text(tr, text, drawX, drawY, color, true);
    }

    private static long resolveTimeout(BlockState state, ClientErosionCache.Entry entry) {
        Block block = state.getBlock();
        if (block == TRMTBlocks.ERODED_GRASS_BLOCK) {
            return BlockThresholds.getGrassDeErosionTimeout(state.getValue(ErodedGrassBlock.STAGE) + 1);
        }
        if (block == TRMTBlocks.ERODED_DIRT
                || block == TRMTBlocks.ERODED_COARSE_DIRT) {
            return BlockThresholds.getDirtDeErosionTimeout(block);
        }
        if (block == TRMTBlocks.ERODED_SAND) {
            return BlockThresholds.getSandDeErosionTimeout(state.getValue(ErodedSandBlock.STAGE));
        }
        return -1;
    }

    private static void drawQuad(GuiGraphicsExtractor context, Minecraft client,
                                  BlockState state, ClientLevel world, BlockPos pos,
                                  int x, int y, BakedQuad quad) {
        var materialInfo = quad.materialInfo();
        int color;
        if (materialInfo.isTinted()) {
            BlockTintSource tintSource = client.getBlockColors().getTintSource(state, materialInfo.tintIndex());
            color = tintSource != null
                    ? (0xFF000000 | tintSource.colorInWorld(state, world, pos))
                    : 0xFFFFFFFF;
        } else {
            color = 0xFFFFFFFF;
        }
        context.blitSprite(GuiPipeline.TEXTURED, materialInfo.sprite(), x, y, CELL, CELL, color);
    }

    private static final Direction[] HORIZONTALS = {
        Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

    private static boolean isIsolatedClient(ClientLevel world, BlockPos pos) {
        for (Direction dir : HORIZONTALS) {
            for (int dy = -1; dy <= 1; dy++) {
                BlockPos neighbor = pos.relative(dir).above(dy);
                Block neighborBlock = world.getBlockState(neighbor).getBlock();
                if (neighborBlock == TRMTBlocks.ERODED_GRASS_BLOCK
                        || neighborBlock == TRMTBlocks.ERODED_DIRT
                        || neighborBlock == TRMTBlocks.ERODED_COARSE_DIRT
                        || neighborBlock == TRMTBlocks.ERODED_SAND) {
                    return false;
                }
            }
        }
        return true;
    }

    private static ClientErosionCache.Entry getEntry(BlockPos pos) {
        return ClientErosionCache.getInstance().getEntry(pos);
    }
}
