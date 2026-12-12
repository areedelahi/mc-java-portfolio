package com.areedelahi.rictrictionsmp.fasthopper;

import com.areedelahi.rictrictionsmp.RICtionSMPMod;
import com.areedelahi.rictrictionsmp.config.ConfigManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class FastHopperModule {
    public static final FastHopperModule INSTANCE = new FastHopperModule();

    private Field transferCooldownField;
    private Method updateHopperMethod;
    private boolean reflectionInitialized = false;

    private FastHopperModule() {
        try {
            // Find the transferCooldown field
            for (Field f : TileEntityHopper.class.getDeclaredFields()) {
                if (f.getName().equals("transferCooldown") || f.getName().equals("field_145901_j") || f.getName().equals("j")) {
                    f.setAccessible(true);
                    transferCooldownField = f;
                    break;
                }
            }

            // Find the updateHopper method
            for (Method m : TileEntityHopper.class.getDeclaredMethods()) {
                if (m.getName().equals("updateHopper") || m.getName().equals("func_145887_i") || m.getName().equals("i")) {
                    m.setAccessible(true);
                    updateHopperMethod = m;
                    break;
                }
            }
            
            if (transferCooldownField != null && updateHopperMethod != null) {
                reflectionInitialized = true;
            } else {
                RICtionSMPMod.getLogger().error("FastHopper reflection failed to find field or method.");
            }
        } catch (Exception e) {
            RICtionSMPMod.getLogger().error("Failed to initialize FastHopper reflection. Fast hoppers will be disabled.", e);
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (!reflectionInitialized || event.phase != TickEvent.Phase.END || event.world.isRemote) {
            return;
        }

        if (ConfigManager.getFastHopper() == null || !ConfigManager.getFastHopper().isEnabled()) {
            return;
        }

        int amount = ConfigManager.getFastHopper().getAmountPerCycle();
        if (amount <= 1) return;

        // Iterate through all tickable tile entities safely using indexed loop
        java.util.List<TileEntity> tileEntities = event.world.tickableTileEntities;
        for (int i = 0; i < tileEntities.size(); i++) {
            TileEntity te = tileEntities.get(i);
            if (te instanceof TileEntityHopper) {
                TileEntityHopper hopper = (TileEntityHopper) te;
                try {
                    int cooldown = transferCooldownField.getInt(hopper);
                    // If cooldown is exactly 8, it means the hopper successfully transferred an item THIS tick.
                    // Vanilla hopper sets cooldown to 8 after a successful transfer.
                    if (cooldown == 8) {
                        // It already transferred 1 item, so we transfer (amount - 1) more items.
                        for (int j = 0; j < amount - 1; j++) {
                            // Trick the hopper into thinking it has no cooldown
                            transferCooldownField.setInt(hopper, 0);
                            
                            // Invoke the internal update logic which handles pushing and pulling
                            boolean success = (Boolean) updateHopperMethod.invoke(hopper);
                            
                            // Restore the cooldown back to 8 so it continues its normal 8-tick cycle afterwards
                            transferCooldownField.setInt(hopper, 8);
                            
                            // If it failed to transfer (e.g. inventory full or empty), stop the batch early
                            if (!success) {
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    // Ignore reflection errors during tick to prevent log spam
                }
            }
        }
    }
}
