/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 */
package com.areedelahi.rictrictionsmp.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public final class EntityOwnerUtil {
    private static final String[] OWNER_FIELDS = new String[]{"shootingEntity", "thrower", "owner", "throwerEntity"};
    private static final String[] OWNER_METHODS = new String[]{"getThrower", "getOwner", "getShooter", "getThrower", "getTntPlacedBy"};

    private EntityOwnerUtil() {
    }

    public static EntityLivingBase resolveLivingOwner(Entity entity) {
        EntityLivingBase owner;
        if (entity == null) {
            return null;
        }
        if (entity instanceof EntityLivingBase) {
            return (EntityLivingBase)entity;
        }
        for (String fieldName : OWNER_FIELDS) {
            owner = EntityOwnerUtil.readOwnerField(entity, fieldName);
            if (owner == null) continue;
            return owner;
        }
        for (String methodName : OWNER_METHODS) {
            owner = EntityOwnerUtil.invokeOwnerMethod(entity, methodName);
            if (owner == null) continue;
            return owner;
        }
        return null;
    }

    private static EntityLivingBase readOwnerField(Entity entity, String fieldName) {
        try {
            Field field = entity.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(entity);
            if (value instanceof EntityLivingBase) {
                return (EntityLivingBase)value;
            }
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            // empty catch block
        }
        return null;
    }

    private static EntityLivingBase invokeOwnerMethod(Entity entity, String methodName) {
        try {
            Method method = entity.getClass().getMethod(methodName, new Class[0]);
            Object value = method.invoke((Object)entity, new Object[0]);
            if (value instanceof EntityLivingBase) {
                return (EntityLivingBase)value;
            }
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            // empty catch block
        }
        return null;
    }
}

