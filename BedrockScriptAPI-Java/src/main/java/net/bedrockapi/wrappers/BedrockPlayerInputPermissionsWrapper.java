package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInputPermissionsWrapper {

    public BedrockPlayerInputPermissionsWrapper() {}

    @HostAccess.Export
    public boolean isPermissionCategoryEnabled(Object permissionCategory) {
        throw new UnsupportedOperationException("PlayerInputPermissions.isPermissionCategoryEnabled not implemented");
    }

    @HostAccess.Export
    public void setPermissionCategory(Object permissionCategory, boolean isEnabled) {
        throw new UnsupportedOperationException("PlayerInputPermissions.setPermissionCategory not implemented");
    }
}
