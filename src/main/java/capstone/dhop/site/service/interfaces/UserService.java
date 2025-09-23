package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.UserResponse;
import java.util.List;

public interface UserService {

  List<UserResponse> getAllUser();
}
