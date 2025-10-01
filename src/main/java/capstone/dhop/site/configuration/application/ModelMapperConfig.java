package capstone.dhop.site.configuration.application;

import capstone.dhop.site.dto.response.RoleResponse;
import capstone.dhop.site.dto.response.SubscriptionResponse;
import capstone.dhop.site.dto.response.UserResponse;
import capstone.dhop.site.dto.response.UserSubscriptionResponse;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import java.util.List;
import java.util.Set;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        // Mapping Subscription -> SubscriptionResponse
        TypeMap<Subscription, SubscriptionResponse> subscriptionMap =
                mapper.createTypeMap(Subscription.class, SubscriptionResponse.class);
        subscriptionMap.addMappings(
                m -> m.map(src -> src.getStatus().getStatusName(), SubscriptionResponse::setStatusName));


        TypeMap<UserSubscription, UserSubscriptionResponse> userSubscriptionMapper =
                mapper.createTypeMap(UserSubscription.class, UserSubscriptionResponse.class);

        userSubscriptionMapper.addMappings(m -> {
            m.map(src -> src.getStatus().getStatusName(), UserSubscriptionResponse::setStatusName);
            m.map(src -> src.getUser().getName(), UserSubscriptionResponse::setName);
            m.map(src -> src.getSubscription().getName(), UserSubscriptionResponse::setSubscriptionName);
        });

        Converter<Set<Role>, List<RoleResponse>> roleConverter = ctx -> ctx.getSource() == null
                ? List.of()
                : ctx.getSource().stream()
                        .map(role -> RoleResponse.builder().name(role.getName()).build())
                        .toList();

        mapper.typeMap(User.class, UserResponse.class)
                .addMappings(m -> m.using(roleConverter).map(User::getRoles, UserResponse::setRole));

        return mapper;
    }
}
