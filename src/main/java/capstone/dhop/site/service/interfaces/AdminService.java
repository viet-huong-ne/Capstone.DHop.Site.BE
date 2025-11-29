package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.response.admin.AdminDashBoardResponse;
import capstone.dhop.site.dto.response.admin.SettlePlatformFeesResponse;

public interface AdminService {

    AdminDashBoardResponse getDashBoardMetrics();

    void defaultAdmin();

    void defaultStaff();

    ResponseData createStaff(CreateStaffRequest request);

    void banUser(Long id);

    void deleteUser(Long id);

    /**
     * Settle all platform fees from staff wallets to admin wallet
     * @param staffUserId Optional staff user ID. If null, settles for all staff
     * @return Settlement response with total amount settled
     */
    SettlePlatformFeesResponse settlePlatformFees(Long staffUserId);

    void initData();
}
