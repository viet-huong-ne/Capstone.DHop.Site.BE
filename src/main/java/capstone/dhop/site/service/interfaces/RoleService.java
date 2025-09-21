package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.enums.RoleEnum;

import java.util.List;

public interface RoleService {
    List<RoleEnum> getAllRole();

    Role findRoleByName(RoleEnum request);
}
