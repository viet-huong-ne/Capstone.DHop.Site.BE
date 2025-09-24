package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.SubscriptionRequest;
import capstone.dhop.site.dto.request.UpdateSubscriptionRequest;
import capstone.dhop.site.dto.request.UserSubscriptionRequest;
import capstone.dhop.site.dto.response.SubscriptionResponse;
import capstone.dhop.site.dto.response.UserSubscriptionResponse;
import org.springframework.data.domain.Page;

import java.util.ArrayList;

public interface SubscriptionService {
  ArrayList<SubscriptionResponse> getAllSubscription();

  SubscriptionResponse addSubscription(SubscriptionRequest model);

  SubscriptionResponse updateSubscription(UpdateSubscriptionRequest model);
  void deleteSubscription (Long id);
  UserSubscriptionResponse subcribeMembership(UserSubscriptionRequest model);
  SubscriptionResponse getSubscription (Long id);
}
