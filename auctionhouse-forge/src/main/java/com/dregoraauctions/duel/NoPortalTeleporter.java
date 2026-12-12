package com.dregoraauctions.duel;

import net.minecraft.entity.Entity;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

/**
 * A custom Teleporter for cross-dimension travel that prevents vanilla
 * from auto-generating Nether Portals at the destination.
 */
public class NoPortalTeleporter extends Teleporter {

    public NoPortalTeleporter(WorldServer worldIn) {
        super(worldIn);
    }

    @Override
    public void placeInPortal(Entity entityIn, float rotationYaw) {
        // Do nothing! This prevents the portal search/creation logic.
    }

    @Override
    public boolean placeInExistingPortal(Entity entityIn, float rotationYaw) {
        return false;
    }

    @Override
    public boolean makePortal(Entity entityIn) {
        return false;
    }
}
