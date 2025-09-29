package capstone.dhop.site.configuration.application;

import capstone.dhop.site.dto.response.BookingFeedbackResponse;
import capstone.dhop.site.dto.response.SubscriptionResponse;
import capstone.dhop.site.dto.response.UserSubscriptionResponse;
import capstone.dhop.site.model.BookingFeedback;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.UserSubscription;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.modelmapper.convention.MatchingStrategies;
import org.modelmapper.spi.MatchingStrategy;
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
                m -> m.map(src -> src.getStatus().getStatusName(), SubscriptionResponse::setStatus));
        TypeMap<UserSubscription, UserSubscriptionResponse> userSubcriptionMap =
                mapper.createTypeMap(UserSubscription.class, UserSubscriptionResponse.class);
        userSubcriptionMap.addMappings(m -> {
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
        return mapper;
    }
}
