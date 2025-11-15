package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.request.dancer.DancerSetStatusBookingRequest;
import capstone.dhop.site.dto.request.dancer.DancerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.dancer.DancerSetStatusBookingResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.DancerService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Dancer Service")
@Transactional(rollbackOn = ApplicationException.class)
class DancerServiceImpl implements DancerService {
    private final DancerRepository dancerRepository;
    private final UserRepository userRepository;
    private final CrewDanceGroupRepository crewDanceGroupRepository;
    private final BookingRepository bookingRepository;
    private final StatusRepository statusRepository;


    @Override
    public void dancerUpdateProfile(UserUpdateProfile request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));
        dancer.setAbout(request.getBio());

        DancerProfile profile;
        if (dancer.getProfiles().isEmpty()) {
            profile = DancerProfile.builder().dancer(dancer).build();
            dancer.getProfiles().add(profile);
        } else {
            profile = dancer.getProfiles().iterator().next();
        }

        profile.updatePerformances(request.getPerformances());
        profile.updateAchievements(request.getAchievements());
        profile.updateExperiences(request.getExperiences());
    }

    @Override
    public void dancerUpdateInformation(DancerUpdateRequest request) {
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        User user = dancer.getUser();
        userRepository.updateBasicInfo(user.getId(), request.getName(), request.getAvatar());

        dancerRepository.updateBasicInfo(
                dancer.getId(),
                request.getDanceCrewName(),
                request.getPrice(),
                request.getTeamSize(),
                request.getBankAccount(),
                request.getYearExperience());

        dancerRepository.deleteDanceTypes(dancer.getId());
        if (!request.getDanceType().isEmpty()) {
            dancerRepository.insertDanceTypes(dancer.getId(), request.getDanceType());
        }

        dancerRepository.deleteAreas(dancer.getId());
        if (!request.getArea().isEmpty()) {
            dancerRepository.insertAreas(dancer.getId(), request.getArea());
        }
    }

    @Override
    public DancerSetStatusBookingResponse applyBookingForDancer(DancerSetStatusBookingRequest request) {

        // 1. Kiểm tra tồn tại Booking và tải đối tượng Booking
        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // 2. Kiểm tra trạng thái hiện tại phải là PENDING
        if (!StatusConstant.Booking.PENDING.equals(booking.getStatus().getStatusName())) {
            // Ném lỗi nếu trạng thái KHÔNG phải PENDING (đã được xử lý hoặc không hợp lệ)
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND);
        }

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // 4. Tìm đối tượng Status ACTIVATE (CẦN THIẾT)
        // Vì booking.setStatus() cần một đối tượng Status, không phải một chuỗi.
        Status activateStatus = statusRepository
                .findByStatusName(StatusConstant.Booking.ACTIVATE)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));


        // 5. Cập nhật và Lưu
        booking.setStatus(activateStatus); // Thiết lập đối tượng Status ACTIVATE
        booking.setDancer(dancer);
        bookingRepository.save(booking);

        // 6. Trả về Response
        // SỬA LỖI: Sử dụng activateStatus.getStatusName() thay vì status.getStatusName()
        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .status(activateStatus.getStatusName())
                .build();
    }

    @Override
    public DancerSetStatusBookingResponse rejectBookingForDancer(DancerSetStatusBookingRequest request) {

        // 1. Kiểm tra tồn tại Booking và tải đối tượng Booking
        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // 2. Kiểm tra trạng thái hiện tại phải là PENDING
        if (!StatusConstant.Booking.PENDING.equals(booking.getStatus().getStatusName())) {
            // Ném lỗi nếu trạng thái KHÔNG phải PENDING (đã được xử lý hoặc không hợp lệ)
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND);
        }

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // 4. Tìm đối tượng Status ACTIVATE (CẦN THIẾT)
        // Vì booking.setStatus() cần một đối tượng Status, không phải một chuỗi.
        Status inActivate = statusRepository
                .findByStatusName(StatusConstant.Booking.INACTIVATE)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));


        // 5. Cập nhật và Lưu
        booking.setStatus(inActivate);
        booking.setDancer(dancer);
        bookingRepository.save(booking);

        // 6. Trả về Response
        // SỬA LỖI: Sử dụng activateStatus.getStatusName() thay vì status.getStatusName()
        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .status(inActivate.getStatusName())
                .build();
    }

    @Override
    public DancerSetStatusBookingResponse startWorkForDancer(DancerSetStatusBookingRequest request) {

        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        if(!StatusConstant.Booking.ACTIVATE.equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND);
        }

        Status inProgress = statusRepository
                .findByStatusName(StatusConstant.Booking.IN_PROGRESS)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        booking.setStatus(inProgress);
        bookingRepository.save(booking);

        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .status(inProgress.getStatusName())
                .build();
    }


}
