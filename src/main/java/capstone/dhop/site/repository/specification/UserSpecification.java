package capstone.dhop.site.repository.specification;

import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {
    public static Specification<User> fetchAllForDancerOrChoreographer() {
        return (root, query, cb) -> {
            Fetch<User, Role> rolesFetch = root.fetch("roles", JoinType.LEFT);
            rolesFetch.fetch("permissions", JoinType.LEFT);

            root.fetch("wallet", JoinType.LEFT);

            Fetch<User, Choreography> choreographyFetch = root.fetch("choreography", JoinType.LEFT);
            choreographyFetch.fetch("areas", JoinType.LEFT);
            choreographyFetch.fetch("danceTypes", JoinType.LEFT);

            Fetch<User, Dancer> dancerFetch = root.fetch("dancer", JoinType.LEFT);
            dancerFetch.fetch("areas", JoinType.LEFT);
            dancerFetch.fetch("danceTypes", JoinType.LEFT);

            assert query != null;
            query.distinct(true);
            return null;
        };
    }


    public static Specification<User> hasRole(RoleEnum role) {
        return (root, query, cb) -> cb.equal(root.join("roles").get("name"), role);
    }

    public static Specification<User> filterBy(UserFilterRequest filter, RoleEnum roleEnum) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
            }

            if (filter.getDanceTypes() != null && !filter.getDanceTypes().isEmpty()) {
                if (roleEnum == RoleEnum.DANCER) {
                    predicates.add(root.join("dancer", JoinType.LEFT)
                            .join("danceTypes", JoinType.LEFT)
                            .get("id").in(filter.getDanceTypes()));
                } else if (roleEnum == RoleEnum.CHOREOGRAPHY) {
                    predicates.add(root.join("choreography", JoinType.LEFT)
                            .join("danceTypes", JoinType.LEFT)
                            .get("id").in(filter.getDanceTypes()));
                }
            }

            if (filter.getAreas() != null && !filter.getAreas().isEmpty()) {
                if (roleEnum == RoleEnum.DANCER) {
                    predicates.add(root.join("dancer", JoinType.LEFT)
                            .join("areas", JoinType.LEFT)
                            .get("id").in(filter.getAreas()));
                } else if (roleEnum == RoleEnum.CHOREOGRAPHY) {
                    predicates.add(root.join("choreography", JoinType.LEFT)
                            .join("areas", JoinType.LEFT)
                            .get("id").in(filter.getAreas()));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}
