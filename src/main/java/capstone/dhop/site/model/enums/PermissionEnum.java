package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Prefix: [Role Name + Feature]
 *
 */
@Getter
@AllArgsConstructor
public enum PermissionEnum {
    CREATE_AREA("CREATE_AREA"),
    EDIT_AREA("EDIT_AREA"),
    DISABLE_AREA("DISABLE_AREA"),
    VIEW_USER("VIEW_USER"),
    CREATE_STAFF_ACCOUNT("CREATE_STAFF_ACCOUNT"),
    UPDATE_USER_STATUS("UPDATE_USER_STATUS"),
    MANAGE_DASHBOARD("MANAGE_DASHBOARD"),
    ;

    private final String permissionName;
}
