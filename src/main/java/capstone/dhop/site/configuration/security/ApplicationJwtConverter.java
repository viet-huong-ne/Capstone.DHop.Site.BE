package capstone.dhop.site.configuration.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Slf4j(topic = "Application JWT Authentication Converter")
public class ApplicationJwtConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // 1. Lấy roles từ claim "scope" (format: "ROLE_ADMIN ROLE_USER")
        String scope = jwt.getClaimAsString("scope");
        if (scope != null && !scope.isEmpty()) {
            authorities.addAll(
                    Stream.of(scope.split(" ")).map(SimpleGrantedAuthority::new).collect(Collectors.toSet()));
        }

        // 2. Lấy permissions từ claim "permissions" (format: ["READ_USER", "WRITE_POST"])
        List<String> permissions = jwt.getClaimAsStringList("permissions");
        if (permissions != null) {
            authorities.addAll(
                    permissions.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet()));
        }

        return authorities;
    }
}
