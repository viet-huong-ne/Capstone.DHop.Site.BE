package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.response.admin.AdminDashBoardResponse;

public interface AdminService {

    AdminDashBoardResponse getDashBoardMetrics();

    String defaultAdmin();

    void defaultStaff();

    ResponseData createStaff(CreateStaffRequest request);

    void banUser(Long id);

    void deleteUser(Long id);

    void initData(String sqlFile);
}
