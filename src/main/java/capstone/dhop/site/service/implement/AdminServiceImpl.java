package capstone.dhop.site.service.implement;


import capstone.dhop.site.dto.response.admin.AdminDashBoardResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.repository.BookingFeedbackRepository;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.PaymentRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Admin Service")
class AdminServiceImpl implements AdminService {
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminDashBoardResponse getDashBoardMetrics() {
        long feedbackCount = bookingFeedbackRepository.count();
        long bookingCount = bookingRepository.count();
        long userCount = userRepository.count();
        BigDecimal revenue = paymentRepository.getTotalRevenue();
        long customerTotal = userRepository.countByRoles(RoleEnum.USER);
        long choreographerTotal = userRepository.countByRoles(RoleEnum.CHOREOGRAPHY);
        long dancerTotal = userRepository.countByRoles(RoleEnum.DANCER);
        return AdminDashBoardResponse.builder()
                .customerTotal(customerTotal)
                .choreographerTotal(choreographerTotal)
                .dancerTotal(dancerTotal)
                .bookingTotal(bookingCount)
                .feedBackTotal(feedbackCount)
                .usersTotal(userCount)
                .revenueTotal(revenue != null ? revenue : BigDecimal.ZERO)
                .build();
    }
}
