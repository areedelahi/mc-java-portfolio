package com.dregoraauctions.duel;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.world.BlockEvent;
import java.util.Map;

/**
 * Forge event handler for the Duel system.
 *
 * Handles:
 *  - Player death in a duel → end duel, opponent wins.
 *  - Player disconnect in a duel → end duel, opponent wins.
 *  - Server tick → advance DuelCountdown and expire stale pending requests.
 */
public class DuelEventHandler {

    private static int tickCounter = 0;
    private static final int EXPIRE_INTERVAL_TICKS = 400; // ~20 seconds

    // ────────────────────────────────────────────────────────────────────────
    // Death
    // ────────────────────────────────────────────────────────────────────────

    // ────────────────────────────────────────────────────────────────────────

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof EntityPlayerMP)) return;
        EntityPlayerMP victim = (EntityPlayerMP) event.getEntity();
        MinecraftServer server = victim.getServer();
        if (server == null) return;

        DuelData data = DuelData.get(server.getWorld(0));
        DuelData.ActiveDuel duel = data.getActiveDuel(victim.getName());
        if (duel == null) return; // not in a duel

        // Cancel the death event so they don't actually die
        event.setCanceled(true);
        
        // Cancel any pending countdown for this pair
        DuelCountdown.cancel(victim.getName(), duel.opponent);

        // Fully heal them instantly so they don't immediately "die" again next tick
        victim.setHealth(victim.getMaxHealth());

        // End the duel — opponent wins
        DuelManager.endDuel(duel.opponent, victim.getName(), "kill", server);
    }

    // ────────────────────────────────────────────────────────────────────────
    // Disconnect
    // ────────────────────────────────────────────────────────────────────────

    @SubscribeEvent
    public void onPlayerDisconnect(PlayerLoggedOutEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        MinecraftServer server = player.getServer();
        if (server == null) return;

        DuelData data = DuelData.get(server.getWorld(0));
        DuelData.ActiveDuel duel = data.getActiveDuel(player.getName());
        if (duel == null) return;

        DuelCountdown.cancel(player.getName(), duel.opponent);
        DuelManager.endDuel(duel.opponent, player.getName(), "disconnect", server);
    }

    // ────────────────────────────────────────────────────────────────────────
    // Command Blacklist
    // ────────────────────────────────────────────────────────────────────────

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onCommand(CommandEvent event) {
        if (!(event.getSender() instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.getSender();
        MinecraftServer server = player.getServer();
        if (server == null) return;

        DuelData data = DuelData.get(server.getWorld(0));
        if (data.isInDuel(player.getName())) {
            String commandName = event.getCommand().getName().toLowerCase();
            // Allow /duel (which internally blocks starting new duels but allows leave)
            if (!commandName.equals("duel") && !commandName.equals("msg") && !commandName.equals("r") && !commandName.equals("w") && !commandName.equals("tell")) {
                event.setCanceled(true);
                player.sendMessage(new net.minecraft.util.text.TextComponentString(
                        TextFormatting.RED + "You cannot use commands while in a duel!"));
            }
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Block Place Tracking
    // ────────────────────────────────────────────────────────────────────────

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onBlockPlace(BlockEvent.PlaceEvent event) {
        if (!(event.getPlayer() instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.getPlayer();
        MinecraftServer server = player.getServer();
        if (server == null) return;

        DuelData data = DuelData.get(server.getWorld(0));
        DuelData.ActiveDuel duel = data.getActiveDuel(player.getName());
        if (duel != null) {
            duel.placedBlocks.add(event.getPos());
            data.markDirty();
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Mount & Flight Restrictions
    // ────────────────────────────────────────────────────────────────────────

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityMount(net.minecraftforge.event.entity.EntityMountEvent event) {
        if (!event.isMounting()) return;
        if (event.getEntityMounting() instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.getEntityMounting();
            MinecraftServer server = player.getServer();
            if (server == null) return;
            DuelData data = DuelData.get(server.getWorld(0));
            if (data.isInDuel(player.getName())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityJoinWorld(net.minecraftforge.event.entity.EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote) return;
        net.minecraft.entity.Entity entity = event.getEntity();
        if (!(entity instanceof net.minecraft.entity.EntityLivingBase) || entity instanceof EntityPlayerMP) return;

        MinecraftServer server = entity.getServer();
        if (server == null) return;

        DuelData data = DuelData.get(server.getWorld(0));
        Map<Integer, DuelData.ArenaEntry> arenas = data.getAllArenas();
        for (Map.Entry<Integer, DuelData.ArenaEntry> entry : arenas.entrySet()) {
            int slot = entry.getKey();
            if (data.isArenaInUse(slot)) {
                DuelData.ArenaEntry arena = entry.getValue();
                double minX = Math.min(arena.x1, arena.x2) - 15;
                double maxX = Math.max(arena.x1, arena.x2) + 15;
                double minY = Math.min(arena.y1, arena.y2) - 15;
                double maxY = Math.max(arena.y1, arena.y2) + 15;
                double minZ = Math.min(arena.z1, arena.z2) - 15;
                double maxZ = Math.max(arena.z1, arena.z2) + 15;

                if (entity.posX >= minX && entity.posX <= maxX &&
                    entity.posY >= minY && entity.posY <= maxY &&
                    entity.posZ >= minZ && entity.posZ <= maxZ) {
                    event.setCanceled(true);
                    entity.setDead();
                    break;
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        MinecraftServer server = player.getServer();
        if (server == null) return;

        DuelData data = DuelData.get(server.getWorld(0));
        if (data.isInDuel(player.getName())) {
            // Force dismount
            if (player.isRiding()) {
                player.dismountRidingEntity();
            }
            // Force disable flight (race rings / lycanites / potion morphs)
            if (!player.isCreative() && !player.isSpectator()) {
                if (player.capabilities.allowFlying || player.capabilities.isFlying) {
                    player.capabilities.isFlying = false;
                    player.capabilities.allowFlying = false;
                    player.sendPlayerAbilities();
                }
            }
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Server tick — countdown + request expiry
    // ────────────────────────────────────────────────────────────────────────

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = net.minecraftforge.fml.common.FMLCommonHandler.instance()
                .getMinecraftServerInstance();
        if (server == null) return;

        // Always advance the countdown (it checks wall-clock time internally)
        DuelCountdown.tick(server);

        tickCounter++;
        if (tickCounter >= EXPIRE_INTERVAL_TICKS) {
            tickCounter = 0;
            DuelData data = DuelData.get(server.getWorld(0));
            data.expireOldRequests(DuelManager.REQUEST_TTL_MS, server);
        }
    }
}
