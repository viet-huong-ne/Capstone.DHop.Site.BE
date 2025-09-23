package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.repository.RoleRepository;
import capstone.dhop.site.service.interfaces.RoleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Role Service")
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public List<RoleEnum> getAllRole() {
        return roleRepository.findAll().stream().map(Role::getName).toList();
    }

    @Override
    public Role findRoleByName(RoleEnum request) {
        return roleRepository
                .findByName(request)
                .orElseGet(
                        () -> roleRepository.save(Role.builder().name(request).build()));
    }
}
