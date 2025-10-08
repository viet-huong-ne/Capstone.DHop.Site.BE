package capstone.dhop.site.configuration.application;

import capstone.dhop.site.dto.response.*;
import capstone.dhop.site.model.*;

import java.util.List;
import java.util.Set;

import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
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
        TypeMap<BookingFeedback, BookingFeedbackResponse> bookingFeedbackMap =
                mapper.createTypeMap(BookingFeedback.class, BookingFeedbackResponse.class);
        bookingFeedbackMap.addMappings(m -> {
            m.map(src -> src.getStatus().getStatusName(), BookingFeedbackResponse::setStatus);
            m.map(src -> src.getFromUser().getName(), BookingFeedbackResponse::setFromUser);
            m.map(src -> src.getToUser().getName(), BookingFeedbackResponse::setToUser);
        });
        Converter<Set<Role>, List<RoleResponse>> roleConverter = ctx -> ctx.getSource() == null
                ? List.of()
                : ctx.getSource().stream()
                .map(role -> RoleResponse.builder().name(role.getName()).build())
                .toList();

        mapper.typeMap(User.class, UserResponse.class)
                .addMappings(m -> m.using(roleConverter).map(User::getRoles, UserResponse::setRole));
        // Dancer -> DancerResponse
        mapper.createTypeMap(Dancer.class, DancerResponse.class)
                .addMappings(m -> {
                   m.map(src -> src.getStatus().getDescription(), DancerResponse::setStatus);
                   m.map(src -> src.getUser().getName(), DancerResponse::setUser);
                });
        // Choreography -> ChoreographyResponse
        mapper.createTypeMap(Choreography.class, ChoreographyResponse.class)
                .addMappings(m -> {
                   m.map(src -> src.getStatus().getDescription(), ChoreographyResponse::setStatus);
                   m.map(src -> src.getUser().getName(), ChoreographyResponse::setUsername);
                });
        // Area -> AreaResponse
        return mapper;
    }
}
