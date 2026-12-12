package com.dregoraauctions.gui;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.server.SPacketSignEditorOpen;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SignInputHandler {

    public interface SignCallback {
        void onInput(EntityPlayerMP player, String text);
    }

    private static class PendingSign {
        final UUID playerUUID;
        public final BlockPos signPos;
        public final int dimensionId;
        public final SignCallback callback;
        public final long createdAt;
        public final String[] prefillLines;
        int warmupTicks;

        public PendingSign(UUID playerUUID, BlockPos signPos, int dimensionId, SignCallback callback,
                String[] prefillLines) {
            this.playerUUID = playerUUID;
            this.signPos = signPos;
            this.dimensionId = dimensionId;
            this.callback = callback;
            this.createdAt = System.currentTimeMillis();
            this.prefillLines = prefillLines;
            this.warmupTicks = 4;
        }
    }

    private static final Map<UUID, PendingSign> pendingSigns = new ConcurrentHashMap<>();
    private static final Map<UUID, PendingSign> signsToCheck = new ConcurrentHashMap<>();

    public static void openSignInput(EntityPlayerMP player, SignCallback callback, String... prefillLines) {
        UUID uuid = player.getUniqueID();

        PendingSign existing = pendingSigns.remove(uuid);
        if (existing != null) {
            cleanupSign(player.getServerWorld(), existing.signPos);
        }

        // NOTE: Do NOT call player.closeScreen() here.
        // Doing so closes the FakeContainer server-side without sending a proper
        // window-close packet to the client, leaving the client's window ID desynced.
        // In survival mode this causes the server to reject all inventory interactions
        // (softlock). The sign opens cleanly without closing any container first.

        WorldServer world = player.getServerWorld();
        System.out.println("[DEBUG-DREGORA] openSignInput called for UUID: " + uuid);
        System.out.println("[DEBUG-DREGORA] Current openContainer is: " + player.openContainer.getClass().getName());

        if (hasActiveSession(uuid)) {
            System.out.println("[DEBUG-DREGORA] Player already has active session! Cancelling.");
            player.sendMessage(new TextComponentString(TextFormatting.RED + "You are already using a sign!"));
            return;
        }

        BlockPos signPos = new BlockPos(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        System.out.println("[DEBUG-DREGORA] Placing sign at: " + signPos);
        world.setBlockState(signPos, net.minecraft.init.Blocks.STANDING_SIGN.getDefaultState());

        TileEntity te = world.getTileEntity(signPos);
        if (!(te instanceof TileEntitySign)) {
            world.setTileEntity(signPos, new TileEntitySign());
            te = world.getTileEntity(signPos);
        }

        if (te instanceof TileEntitySign) {
            TileEntitySign sign = (TileEntitySign) te;

            sign.signText[0] = new TextComponentString("");
            if (prefillLines != null) {
                for (int i = 0; i < Math.min(3, prefillLines.length); i++) {
                    if (prefillLines[i] != null && !prefillLines[i].isEmpty()) {
                        sign.signText[i + 1] = new TextComponentString(prefillLines[i]);
                    } else {
                        sign.signText[i + 1] = new TextComponentString("");
                    }
                }
                for (int i = prefillLines.length + 1; i < 4; i++) {
                    sign.signText[i] = new TextComponentString("");
                }
            } else {
                for (int i = 1; i < 4; i++) {
                    sign.signText[i] = new TextComponentString("");
                }
            }

            sign.setPlayer(player);
            System.out.println("[DEBUG-DREGORA] Sign placed. isEditable is natively: " + sign.getIsEditable());

            try {
                java.lang.reflect.Method m = sign.getClass().getMethod("setEditable", boolean.class);
                m.setAccessible(true);
                m.invoke(sign, true);
            } catch (Exception e1) {
                try {
                    java.lang.reflect.Method m = sign.getClass().getMethod("func_145913_a", boolean.class);
                    m.setAccessible(true);
                    m.invoke(sign, true);
                } catch (Exception e2) {

                    try {
                        java.lang.reflect.Field f = sign.getClass().getDeclaredField("isEditable");
                        f.setAccessible(true);
                        f.setBoolean(sign, true);
                    } catch (Exception e3) {
                        try {
                            java.lang.reflect.Field f = sign.getClass().getDeclaredField("field_145916_j");
                            f.setAccessible(true);
                            f.setBoolean(sign, true);
                        } catch (Exception e4) {
                            e4.printStackTrace();
                        }
                    }
                }
            }

            player.closeScreen();

            System.out.println("[DEBUG-DREGORA] Sending block change and update packets...");
            player.connection.sendPacket(new net.minecraft.network.play.server.SPacketBlockChange(world, signPos));
            player.connection.sendPacket(sign.getUpdatePacket());

            System.out.println("[DEBUG-DREGORA] Sending SPacketSignEditorOpen...");
            player.connection.sendPacket(new SPacketSignEditorOpen(signPos));

            PendingSign pending = new PendingSign(uuid, signPos, player.dimension, callback,
                    prefillLines != null ? prefillLines : new String[0]);
            pendingSigns.put(uuid, pending);
            System.out.println("[DEBUG-DREGORA] Sign session registered successfully.");
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;

        List<Runnable> pendingCallbacks = new ArrayList<>();

        Iterator<Map.Entry<UUID, PendingSign>> it = pendingSigns.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, PendingSign> entry = it.next();
            PendingSign pending = entry.getValue();

            if (pending.warmupTicks > 0) {
                pending.warmupTicks--;
                if (pending.warmupTicks == 0) {
                    System.out.println("[DEBUG-DREGORA] warmupTicks finished for UUID: " + entry.getKey());
                }
                continue;
            }

            if (System.currentTimeMillis() - pending.createdAt > 15000) {
                System.out.println("[DEBUG-DREGORA] Sign timeout for UUID: " + entry.getKey());
                WorldServer world = net.minecraftforge.common.DimensionManager.getWorld(pending.dimensionId);
                if (world != null)
                    cleanupSign(world, pending.signPos);
                it.remove();
                continue;
            }

            net.minecraft.server.MinecraftServer server = net.minecraftforge.fml.common.FMLCommonHandler.instance()
                    .getMinecraftServerInstance();
            if (server == null)
                continue;

            EntityPlayerMP player = server.getPlayerList().getPlayerByUUID(entry.getKey());
            if (player == null) {
                System.out.println("[DEBUG-DREGORA] Player is null, removing sign.");
                it.remove();
                continue;
            }

            WorldServer world = server.getWorld(pending.dimensionId);
            if (world == null) {
                System.out.println("[DEBUG-DREGORA] World is null, removing sign.");
                it.remove();
                continue;
            }

            if (player.getDistanceSqToCenter(pending.signPos) > 16.0) {
                System.out.println("[DEBUG-DREGORA] Player too far from sign (" + player.getDistanceSqToCenter(pending.signPos) + "). Cancelling.");
                cleanupSign(world, pending.signPos);
                it.remove();
                continue;
            }

            if (player.openContainer != player.inventoryContainer && !(player.openContainer instanceof com.dregoraauctions.gui.FakeContainer)) {
                System.out.println("[DEBUG-DREGORA] openContainer changed to: " + player.openContainer.getClass().getName() + ". Cancelling.");
                cleanupSign(world, pending.signPos);
                it.remove();
                continue;
            }

            TileEntity te = world.getTileEntity(pending.signPos);
            if (te instanceof TileEntitySign) {
                TileEntitySign sign = (TileEntitySign) te;

                boolean modified = !sign.getIsEditable();
                if (!modified) {
                    for (int i = 0; i < 4; i++) {
                        String line = sign.signText[i].getUnformattedText().trim();
                        String original = (i == 0) ? ""
                                : (pending.prefillLines.length > i - 1 ? pending.prefillLines[i - 1] : "");
                        if (!line.equals(original)) {
                            modified = true;
                            System.out.println("[DEBUG-DREGORA] Sign modified dynamically on line " + i + ". Old: '" + original + "', New: '" + line + "'");
                            break;
                        }
                    }
                }

                if (modified) {
                    System.out.println("[DEBUG-DREGORA] Sign modified! Processing callback.");
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < 4; i++) {
                        String line = sign.signText[i].getUnformattedText().trim();
                        if (!line.isEmpty()) {
                            if (sb.length() > 0)
                                sb.append(" ");
                            sb.append(line);
                        }
                    }

                    final String text = sb.toString().trim();
                    System.out.println("[DEBUG-DREGORA] Sign total text parsed as: '" + text + "'");
                    cleanupSign(world, pending.signPos);
                    it.remove();

                    final SignCallback cb = pending.callback;
                    final EntityPlayerMP finalPlayer = player;
                    pendingCallbacks.add(() -> cb.onInput(finalPlayer, text));
                }
            } else {
                System.out.println("[DEBUG-DREGORA] TileEntity is no longer a sign! Removing.");
                cleanupSign(world, pending.signPos);
                it.remove();
            }
        }

        // Invoke all ready callbacks now that the iterator is closed.
        for (Runnable r : pendingCallbacks) {
            System.out.println("[DEBUG-DREGORA] Running sign callback...");
            try {
                r.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player.world.isRemote)
            return;
        if (!(event.player instanceof EntityPlayerMP))
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        PendingSign pending = pendingSigns.remove(player.getUniqueID());
        if (pending != null) {
            cleanupSign(player.getServerWorld(), pending.signPos);
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getWorld().isRemote)
            return;
        BlockPos pos = event.getPos();
        for (PendingSign pending : pendingSigns.values()) {
            if (pending.signPos.equals(pos)) {
                event.setCanceled(true);
                return;
            }
        }
    }

    private static void cleanupSign(World world, BlockPos pos) {
        net.minecraft.block.state.IBlockState oldState = world.getBlockState(pos);
        world.setBlockToAir(pos);

        if (world instanceof WorldServer) {
            ((WorldServer) world).getPlayerChunkMap().markBlockForUpdate(pos);
        }
        world.notifyBlockUpdate(pos, oldState, net.minecraft.init.Blocks.AIR.getDefaultState(), 3);
    }

    public static boolean hasActiveSession(UUID playerUUID) {
        return pendingSigns.containsKey(playerUUID);
    }
}
