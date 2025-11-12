package capstone.dhop.site.repository.specification;

import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class UserSpecification {

    public static Specification<User> hasRole(RoleEnum role) {
        return (root, query, cb) -> cb.equal(root.join("roles").get("name"), role);
    }

    public static Specification<User> filterBy(UserFilterRequest filter, RoleEnum roleEnum) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
            }

            if (filter.getDanceTypes() != null && !filter.getDanceTypes().isEmpty()) {
                if (roleEnum == RoleEnum.DANCER) {
                    predicates.add(root.join("dancer", JoinType.LEFT)
                            .join("danceTypes", JoinType.LEFT)
                            .get("id")
                            .in(filter.getDanceTypes()));
                } else if (roleEnum == RoleEnum.CHOREOGRAPHY) {
                    predicates.add(root.join("choreography", JoinType.LEFT)
                            .join("danceTypes", JoinType.LEFT)
                            .get("id")
                            .in(filter.getDanceTypes()));
                }
            }

            if (filter.getAreas() != null && !filter.getAreas().isEmpty()) {
                if (roleEnum == RoleEnum.DANCER) {
                    predicates.add(root.join("dancer", JoinType.LEFT)
                            .join("areas", JoinType.LEFT)
                            .get("id")
                            .in(filter.getAreas()));
                } else if (roleEnum == RoleEnum.CHOREOGRAPHY) {
                    predicates.add(root.join("choreography", JoinType.LEFT)
                            .join("areas", JoinType.LEFT)
                            .get("id")
                            .in(filter.getAreas()));
                }
            }

            if (roleEnum == RoleEnum.DANCER) {
                predicates.add(cb.notEqual(
                        root.join("dancer", JoinType.LEFT)
                                .join("status", JoinType.LEFT)
                                .get("statusName"),
                        StatusEnum.DANCER_PENDING_APPROVAL.getName()));
            } else if (roleEnum == RoleEnum.CHOREOGRAPHY) {
                predicates.add(cb.notEqual(
                        root.join("choreography", JoinType.LEFT)
                                .join("status", JoinType.LEFT)
                                .get("statusName"),
                        StatusEnum.CHOREOGRAPHER_PENDING_APPROVAL.getName()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
