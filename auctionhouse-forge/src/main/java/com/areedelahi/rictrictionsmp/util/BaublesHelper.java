/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraftforge.fml.common.Loader
 *  net.minecraftforge.items.IItemHandler
 */
package com.areedelahi.rictrictionsmp.util;

import com.areedelahi.rictrictionsmp.RICtionSMPMod;
import java.lang.reflect.Method;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.items.IItemHandler;

public final class BaublesHelper {
    private static final boolean BAUBLES_LOADED = Loader.isModLoaded((String)"baubles");
    private static Method getBaublesHandler;

    private BaublesHelper() {
    }

    public static IItemHandler getBaublesHandler(EntityPlayer player) {
        if (!BAUBLES_LOADED || getBaublesHandler == null) {
            return null;
        }
        try {
            Object result = getBaublesHandler.invoke(null, player);
            if (result instanceof IItemHandler) {
                return (IItemHandler)result;
            }
        }
        catch (ReflectiveOperationException e) {
            RICtionSMPMod.getLogger().warn("Failed to read Baubles inventory for {}", (Object)player.getName(), (Object)e);
        }
        return null;
    }

    static {
        if (BAUBLES_LOADED) {
            try {
                Class<?> api = Class.forName("baubles.api.BaublesApi");
                getBaublesHandler = api.getMethod("getBaublesHandler", EntityPlayer.class);
            }
            catch (ReflectiveOperationException e) {
                getBaublesHandler = null;
                RICtionSMPMod.getLogger().error("Baubles is installed but BaublesApi reflection failed. Baubles slots will be ignored.", (Throwable)e);
            }
        }
    }
}

