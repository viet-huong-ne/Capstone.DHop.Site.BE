package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Prefix: [Subscription Name + Feature]
 *
 */
@Getter
@AllArgsConstructor
public enum PermissionEnum {
    CREATE_AREA("CREATE_AREA"),
    BASE_LIMIT_TEAM_SIZE("BASE_LIMIT_TEAM_SIZE"),
    BASE_LIMIT_BOOKING("BASE_LIMIT_BOOKING"),
    BASE_DISABLE_URGENT_BOOKING("BASE_DISABLE_URGENT_BOOKING"),
    ;

    private final String permissionName;

}
