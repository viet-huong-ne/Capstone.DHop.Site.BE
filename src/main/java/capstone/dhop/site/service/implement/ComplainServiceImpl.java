package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.NotificationEventEnum.*;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.complain.*;
import capstone.dhop.site.dto.request.complain.CreateBookingComplainRequest;
import capstone.dhop.site.dto.request.complain.CreateGeneralComplainRequest;
import capstone.dhop.site.dto.response.complain.*;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.ComplainType;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.ComplainRepository;
import capstone.dhop.site.repository.PlatformWalletRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.ComplainService;
import capstone.dhop.site.service.interfaces.PlatformFeeService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j(topic = "Complain Service")
class ComplainServiceImpl implements ComplainService {

    private final BookingRepository bookingRepository;
    private final ComplainRepository complainRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final PlatformWalletRepository platformWalletRepository;
    private final PlatformFeeService platformFeeService;
    private final StatusHelperService statusHelperService;
    private final AuthService authService;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    private static final int CANCELLATION_TIME_LIMIT_DANCER_HOURS = 36;
    private static final int CANCELLATION_TIME_LIMIT_CHOREOGRAPHER_HOURS = 24;
    // 20% cancellation fee - used when calculating refund amount in completeComplain
    @SuppressWarnings("unused")
    private static final BigDecimal CANCELLATION_FEE_PERCENTAGE = new BigDecimal("0.20");

    @Override
    @Transactional
    public CreateComplainResponse createBookingComplains(CreateBookingComplainRequest request) {
        // Lấy User hiện tại
        User currentUser = authService.getCurrentUser();

        // BOOKING COMPLAIN
        Booking booking = bookingRepository
                .findBookingById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra trạng thái booking có thể khiếu nại không
        String bookingStatusName = booking.getStatus().getStatusName();
        if (StatusEnum.BOOKING_INACTIVATE.getName().equals(bookingStatusName)
                || StatusEnum.BOOKING_PENDING.getName().equals(bookingStatusName)
                || StatusEnum.BOOKING_CANCELLED.getName().equals(bookingStatusName)) {
            throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
        }

        // Kiểm tra quyền: chỉ customer, dancer, hoặc choreographer liên quan đến booking mới được tạo complain
        boolean hasPermission = booking.getCustomer().getId().equals(currentUser.getId())
                || (booking.getDancer() != null
                        && booking.getDancer().getUser().getId().equals(currentUser.getId()))
                || (booking.getChoreography() != null
                        && booking.getChoreography().getUser().getId().equals(currentUser.getId()));

        if (!hasPermission) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Validate booking complain limits
        validateBookingComplainLimits(booking, currentUser);

        // Kiểm tra thời gian hủy nếu là complain về hủy booking
        if (isCancellationComplain(request.getComplainType())) {
            validateCancellationTime(booking, request.getComplainType());
        }

        // Lấy previous status của booking để lưu lại
        Status previousStatus = booking.getStatus();

        // Tạo status mới cho complain
        Status newComplainStatus = statusHelperService.get(StatusEnum.COMPLAIN_NEW);

        // Chuyển đổi evidenceUrls thành JSON string
        String evidenceUrlJson = null;
        if (request.getEvidenceUrls() != null && !request.getEvidenceUrls().isEmpty()) {
            try {
                evidenceUrlJson = objectMapper.writeValueAsString(request.getEvidenceUrls());
            } catch (JsonProcessingException e) {
                log.error("Error converting evidenceUrls to JSON", e);
            }
        }

        // Lưu complain vào database
        Complain complain = Complain.builder()
                .content(request.getContent())
                .complainType(request.getComplainType())
                .evidenceUrl(evidenceUrlJson)
                .booking(booking)
                .fromUser(currentUser)
                .previousStatus(previousStatus)
                .status(newComplainStatus)
                .build();

        complain = complainRepository.save(complain);

        // Cập nhật trạng thái booking thành COMPLAIN
        Status complainBookingStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLAIN);
        booking.setStatus(complainBookingStatus);
        bookingRepository.save(booking);

        // Gửi notification cho provider (dancer/choreographer) - người bị khiếu nại
        String providerUUID = null;
        if (booking.getDancer() != null) {
            providerUUID = booking.getDancer().getUser().getUserUUID();
        } else if (booking.getChoreography() != null) {
            providerUUID = booking.getChoreography().getUser().getUserUUID();
        }

        if (providerUUID != null) {
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    providerUUID,
                    COMPLAIN_CREATED,
                    NotificationMapper.complainCreatedForProvider(complain.getId(), booking.getId(), providerUUID)));
        }

        log.info(
                "Complain created successfully for booking ID: {} by user: {}",
                booking.getId(),
                currentUser.getUserUUID());

        // Build response
        return CreateComplainResponse.builder()
                .id(complain.getId())
                .bookingId(booking.getId())
                .content(complain.getContent())
                .statusCode(getStatusCode(complain.getStatus()))
                .complainType(complain.getComplainType())
                .statusName(getStatusLabel(complain.getStatus()))
                .fromUserName(currentUser.getName())
                .createdAt(complain.getCreatedAt())
                .message("Khiếu nại đã được tạo thành công")
                .build();
    }

    @Override
    @Transactional
    public CreateComplainResponse createGeneralComplains(CreateGeneralComplainRequest request) {
        // Lấy User hiện tại
        User currentUser = authService.getCurrentUser();

        UserSubscription userSubscription = null;

        if (request.getUserSubscriptionId() != null) {
            // SUBSCRIPTION COMPLAIN
            userSubscription = userSubscriptionRepository
                    .findById(request.getUserSubscriptionId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));

            // Validate subscription complain limits
            validateSubscriptionComplainLimits(userSubscription, currentUser);
        } else {
            // GENERAL COMPLAIN (không gắn với booking hay subscription)
            validateGeneralComplainLimits(currentUser);
        }

        // Tạo status mới cho complain
        Status newComplainStatus = statusHelperService.get(StatusEnum.COMPLAIN_NEW);

        // Chuyển đổi evidenceUrls thành JSON string
        String evidenceUrlJson = null;
        if (request.getEvidenceUrls() != null && !request.getEvidenceUrls().isEmpty()) {
            try {
                evidenceUrlJson = objectMapper.writeValueAsString(request.getEvidenceUrls());
            } catch (JsonProcessingException e) {
                log.error("Error converting evidenceUrls to JSON", e);
            }
        }

        // Lưu complain vào database
        Complain complain = Complain.builder()
                .content(request.getContent())
                .complainType(request.getComplainType())
                .evidenceUrl(evidenceUrlJson)
                .userSubscription(userSubscription)
                .fromUser(currentUser)
                .status(newComplainStatus)
                .build();

        complain = complainRepository.save(complain);

        if (userSubscription != null) {
            log.info(
                    "Complain created successfully for subscription ID: {} by user: {}",
                    userSubscription.getId(),
                    currentUser.getUserUUID());
        } else {
            log.info("General complain created successfully by user: {}", currentUser.getUserUUID());
        }

        // Build response
        CreateComplainResponse.CreateComplainResponseBuilder responseBuilder = CreateComplainResponse.builder()
                .id(complain.getId())
                .content(complain.getContent())
                .statusCode(getStatusCode(complain.getStatus()))
                .complainType(complain.getComplainType())
                .statusName(getStatusLabel(complain.getStatus()))
                .fromUserName(currentUser.getName())
                .createdAt(complain.getCreatedAt())
                .message("Khiếu nại đã được tạo thành công");

        if (userSubscription != null) {
            responseBuilder.userSubscriptionId(userSubscription.getId());
        }

        return responseBuilder.build();
    }

    @Override
    @Transactional
    public CancelComplainResponse cancelBookingComplains(long complainId) {
        Complain complain = complainRepository
                .findById(complainId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // Kiểm tra quyền: chỉ người tạo complain mới được hủy
        User currentUser = authService.getCurrentUser();
        if (!complain.getFromUser().getId().equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Kiểm tra trạng thái: chỉ cho phép hủy khi complain ở trạng thái NEW
        String currentStatus = complain.getStatus().getStatusName();
        if (!StatusEnum.COMPLAIN_NEW.getName().equals(currentStatus)) {
            throw new ApplicationException(ErrorConstant.COMPLAIN_CANNOT_BE_CANCELLED);
        }

        Booking booking = complain.getBooking();
        // Nếu là booking complain, revert booking status back to previous
        if (booking != null && complain.getPreviousStatus() != null) {
            booking.setStatus(complain.getPreviousStatus());
            bookingRepository.save(booking);
        }

        // Set complain status to cancelled
        complain.setCancelByUser(currentUser);
        complain.setStatus(statusHelperService.get(StatusEnum.COMPLAIN_CANCELLED));
        complainRepository.save(complain);

        log.info("Complain cancelled for complain ID: {} by user: {}", complain.getId(), currentUser.getUserUUID());

        CancelComplainResponse.CancelComplainResponseBuilder responseBuilder = CancelComplainResponse.builder()
                .id(complain.getId())
                .content(complain.getContent())
                .statusCode(getStatusCode(complain.getStatus()))
                .statusName(getStatusLabel(complain.getStatus()))
                .fromUserName(
                        complain.getFromUser() != null ? complain.getFromUser().getName() : null)
                .cancelByUserName(currentUser.getName())
                .createdAt(complain.getCreatedAt())
                .updatedAt(complain.getUpdatedAt())
                .message("Khiếu nại đã được hủy thành công");

        if (booking != null) {
            responseBuilder.bookingId(booking.getId());
        }
        if (complain.getUserSubscription() != null) {
            responseBuilder.userSubscriptionId(complain.getUserSubscription().getId());
        }

        return responseBuilder.build();
    }

    @Override
    @Transactional
    public DenyComplainResponse denyBookingComplains(long complainId, DenyComplainRequest request) {
        Complain complain = complainRepository
                .findById(complainId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        Booking booking = complain.getBooking();
        User currentUser = authService.getCurrentUser();

        // Restore booking to previous status (chỉ cho booking complain)
        if (booking != null && complain.getPreviousStatus() != null) {
            booking.setStatus(complain.getPreviousStatus());
            bookingRepository.save(booking);
        }

        // Set complain status to DENY
        complain.setStatus(statusHelperService.get(StatusEnum.COMPLAIN_DENY));
        complain.setProcessByUser(currentUser);
        complain.setResolutionNote(request.getResolutionNote());
        complainRepository.save(complain);

        // Gửi notification cho người tạo complain
        if (complain.getFromUser() != null) {
            String fromUserUUID = complain.getFromUser().getUserUUID();
            Long relatedId = booking != null
                    ? booking.getId()
                    : (complain.getUserSubscription() != null
                            ? complain.getUserSubscription().getId()
                            : null);
            if (relatedId != null) {
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        fromUserUUID,
                        COMPLAIN_DENIED,
                        NotificationMapper.complainDeniedForUser(complain.getId(), relatedId, fromUserUUID)));
            }
        }

        log.info("Complain denied for complain ID: {} by staff: {}", complain.getId(), currentUser.getUserUUID());

        DenyComplainResponse.DenyComplainResponseBuilder responseBuilder = DenyComplainResponse.builder()
                .id(complain.getId())
                .content(complain.getContent())
                .statusCode(getStatusCode(complain.getStatus()))
                .statusName(getStatusLabel(complain.getStatus()))
                .resolutionNote(complain.getResolutionNote())
                .fromUserName(
                        complain.getFromUser() != null ? complain.getFromUser().getName() : null)
                .processByUserName(currentUser.getName())
                .createdAt(complain.getCreatedAt())
                .updatedAt(complain.getUpdatedAt())
                .message("Khiếu nại đã bị từ chối");

        if (booking != null) {
            responseBuilder.bookingId(booking.getId());
        }
        if (complain.getUserSubscription() != null) {
            responseBuilder.userSubscriptionId(complain.getUserSubscription().getId());
        }

        return responseBuilder.build();
    }

    @Override
    @Transactional
    public ApproveComplainResponse approveBookingComplains(long complainId, ApproveComplainRequest request) {
        Complain complain = complainRepository
                .findById(complainId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        Booking booking = complain.getBooking();
        User currentUser = authService.getCurrentUser();

        // Ensure booking is in COMPLAIN state (chỉ cho booking complain)
        if (booking != null) {
            Status complainBookingStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLAIN);
            booking.setStatus(complainBookingStatus);
            bookingRepository.save(booking);
        }

        // Set complain status to REVIEW_PROGRESS
        Status reviewStatus = statusHelperService.get(StatusEnum.COMPLAIN_REVIEW_PROGRESS);
        complain.setStatus(reviewStatus);
        complain.setProcessByUser(currentUser);
        if (request.getResolutionNote() != null) {
            complain.setResolutionNote(request.getResolutionNote());
        }
        complainRepository.save(complain);

        // Gửi notification cho người tạo complain
        if (complain.getFromUser() != null) {
            String fromUserUUID = complain.getFromUser().getUserUUID();
            Long relatedId = booking != null
                    ? booking.getId()
                    : (complain.getUserSubscription() != null
                            ? complain.getUserSubscription().getId()
                            : null);
            if (relatedId != null) {
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        fromUserUUID,
                        COMPLAIN_APPROVED,
                        NotificationMapper.complainApprovedForUser(complain.getId(), relatedId, fromUserUUID)));
            }
        }

        log.info("Complain approved for complain ID: {} by staff: {}", complain.getId(), currentUser.getUserUUID());

        ApproveComplainResponse.ApproveComplainResponseBuilder responseBuilder = ApproveComplainResponse.builder()
                .id(complain.getId())
                .content(complain.getContent())
                .statusCode(getStatusCode(complain.getStatus()))
                .statusName(getStatusLabel(complain.getStatus()))
                .resolutionNote(complain.getResolutionNote())
                .fromUserName(
                        complain.getFromUser() != null ? complain.getFromUser().getName() : null)
                .processByUserName(currentUser.getName())
                .createdAt(complain.getCreatedAt())
                .updatedAt(complain.getUpdatedAt())
                .message("Khiếu nại đã được chấp nhận và đang được xử lý");

        if (booking != null) {
            responseBuilder.bookingId(booking.getId());
        }
        if (complain.getUserSubscription() != null) {
            responseBuilder.userSubscriptionId(complain.getUserSubscription().getId());
        }

        return responseBuilder.build();
    }

    @Override
    @Transactional
    public CompleteComplainResponse completeBookingComplains(Long complainId, CompleteComplainRequest request) {
        // 1. Validate request
        if (complainId == null) {
            throw new ApplicationException(ErrorConstant.ID_NOT_NULL);
        }

        // Validate tổng % = 100
        int platform = request.getPlatformRefundPercentage() != null ? request.getPlatformRefundPercentage() : 0;
        int provider = request.getProviderRefundPercentage() != null ? request.getProviderRefundPercentage() : 0;
        int customer = request.getCustomerRefundPercentage() != null ? request.getCustomerRefundPercentage() : 0;
        if ((platform + provider + customer) != 100) {
            throw new ApplicationException(ErrorConstant.INVALID_REFUND_DISTRIBUTION);
        }

        // 2. Lấy complain và booking
        Complain complain = complainRepository
                .findById(complainId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        Booking booking = complain.getBooking();
        // Method này chỉ xử lý booking complain với refund tự động
        // Subscription/general complain sẽ được staff xử lý refund thủ công
        if (booking == null) {
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND);
        }

        User currentUser = authService.getCurrentUser();

        // 3. KIỂM TRA TRẠNG THÁI BOOKING
        String bookingStatusName = booking.getStatus().getStatusName();

        // Nếu booking đã hoàn thành → KHÔNG cho phép hoàn tiền qua complain
        if (StatusEnum.BOOKING_COMPLETE.getName().equals(bookingStatusName)) {

            throw new ApplicationException(ErrorConstant.CANNOT_REFUND_COMPLETED_BOOKING);
        }

        // 4. Tìm HOLDING transaction của booking (tiền đang được giữ)
        Wallet customerWallet = booking.getCustomer().getWallet();
        if (customerWallet == null) {
            throw new ApplicationException(ErrorConstant.WALLET_NOT_FOUND);
        }

        WalletTransaction holdingTransaction = customerWallet.getTransactions().stream()
                .filter(tx -> tx.getBooking() != null
                        && tx.getBooking().getId().equals(booking.getId())
                        && tx.getType() == WalletTransactionType.HOLDING)
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.HOLDING_TRANSACTION_NOT_FOUND));

        // Đảm bảo HOLDING transaction chưa được xử lý
        String holdingStatusName = holdingTransaction.getStatus() != null
                ? holdingTransaction.getStatus().getStatusName()
                : null;
        if (StatusEnum.BOOKING_TRANSACTION_REFUNDED.getName().equals(holdingStatusName)
                || StatusEnum.WALLET_STATUS_BOOKING_PAYED.getName().equals(holdingStatusName)) {
            throw new ApplicationException(ErrorConstant.HOLDING_TRANSACTION_ALREADY_PROCESSED);
        }

        // 5. Lấy tổng tiền từ HOLDING transaction
        BigDecimal totalAmount = holdingTransaction.getAmount();
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApplicationException(ErrorConstant.INVALID_HOLDING_AMOUNT);
        }

        // 6. Tính số tiền cho từng phần
        BigDecimal platformAmount = calculateRefundAmount(totalAmount, platform);
        BigDecimal providerAmount = calculateRefundAmount(totalAmount, provider);
        BigDecimal customerAmount = calculateRefundAmount(totalAmount, customer);

        // 7. Đảm bảo tổng tiền chia = tổng tiền HOLDING (xử lý làm tròn)
        BigDecimal totalDistributed = platformAmount.add(providerAmount).add(customerAmount);
        BigDecimal difference = totalAmount.subtract(totalDistributed);

        // Nếu có chênh lệch do làm tròn, điều chỉnh vào customerAmount
        if (difference.abs().compareTo(new BigDecimal("0.01")) > 0) {
            log.warn(
                    "Rounding difference detected: {} for booking {}. Adjusting customer amount.",
                    difference,
                    booking.getId());
            customerAmount = customerAmount.add(difference);
        }

        // Final validation: đảm bảo tổng = totalAmount
        BigDecimal finalTotal = platformAmount.add(providerAmount).add(customerAmount);
        if (finalTotal.compareTo(totalAmount) != 0) {
            log.error(
                    "Refund amount mismatch for booking {}: totalAmount={}, distributed={}",
                    booking.getId(),
                    totalAmount,
                    finalTotal);
            throw new ApplicationException(ErrorConstant.REFUND_AMOUNT_MISMATCH);
        }

        // 8. Xác định User của Provider (dancer hoặc choreographer)
        User providerUser = null;
        if (booking.getDancer() != null) {
            providerUser = booking.getDancer().getUser();
        } else if (booking.getChoreography() != null) {
            providerUser = booking.getChoreography().getUser();
        }

        // 9. Xử lý hoàn tiền cho từng bên (TẤT CẢ ĐỀU CỘNG VÀO WALLET - từ HOLDING transaction)
        WalletTransaction platformTransaction = null;
        WalletTransaction providerTransaction = null;
        WalletTransaction customerTransaction = null;

        // 9.1. Hoàn tiền cho Platform (nếu có) - CỘNG vào platform wallet
        if (platformAmount.compareTo(BigDecimal.ZERO) > 0) {
            PlatformWallet platformWallet = platformFeeService.getPlatformWallet();
            if (platformWallet == null) {
                throw new ApplicationException(ErrorConstant.PLATFORM_WALLET_NOT_FOUND);
            }
            platformTransaction = processRefundToPlatformWalletFromHolding(
                    booking, platformWallet, platformAmount, platform, "Hoàn tiền platform fee từ khiếu nại");
        }

        // 9.2. Hoàn tiền cho Provider (nếu có) - CỘNG vào provider wallet
        if (providerAmount.compareTo(BigDecimal.ZERO) > 0 && providerUser != null) {
            Wallet providerWallet = providerUser.getWallet();
            if (providerWallet == null) {
                throw new ApplicationException(ErrorConstant.WALLET_NOT_FOUND);
            }
            providerTransaction = processRefundToWallet(
                    booking, providerWallet, providerAmount, provider, "Hoàn tiền cho nhóm nhảy/biên đạo từ khiếu nại");
        }

        // 9.3. Hoàn tiền cho Customer (phần còn lại) - CỘNG vào customer wallet
        if (customerAmount.compareTo(BigDecimal.ZERO) > 0) {
            customerTransaction = processRefundToWallet(
                    booking, customerWallet, customerAmount, customer, "Hoàn tiền cho khách hàng từ khiếu nại");
        }

        // 10. Update HOLDING transaction status thành REFUNDED (QUAN TRỌNG: tránh xử lý lại)
        Status refundedStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
        holdingTransaction.setStatus(refundedStatus);
        walletTransactionRepository.save(holdingTransaction);

        // 11. Lưu thông tin vào Complain
        complain.setPlatformRefundPercentage(platform);
        complain.setPlatformRefundAmount(platformAmount);
        complain.setPlatformRefundTransaction(platformTransaction);

        complain.setProviderRefundPercentage(provider);
        complain.setProviderRefundAmount(providerAmount);
        complain.setProviderRefundTransaction(providerTransaction);

        complain.setCustomerRefundPercentage(customer);
        complain.setCustomerRefundAmount(customerAmount);
        complain.setCustomerRefundTransaction(customerTransaction);

        // 12. Xác định trạng thái booking mới
        Status newBookingStatus;
        String bookingStatusDescription;

        // Nếu bất kỳ refund > 0% → Booking kết thúc với complain refund
        if (platform > 0 || provider > 0 || customer > 0) {
            newBookingStatus = statusHelperService.get(StatusEnum.BOOKING_FINISH_WITH_COMPLAIN_REFUND);
            bookingStatusDescription = String.format(
                    "Booking đã kết thúc do khiếu nại. "
                            + "Đã hoàn tiền: Platform %d%% (%s), Provider %d%% (%s), Customer %d%% (%s)",
                    platform, platformAmount, provider, providerAmount, customer, customerAmount);
        } else {
            // Nếu không có refund → Restore về previous status
            if (complain.getPreviousStatus() != null) {
                newBookingStatus = complain.getPreviousStatus();
                bookingStatusDescription = "Booking đã được khôi phục về trạng thái trước khiếu nại";
            } else {
                // Nếu không có previousStatus, giữ nguyên trạng thái hiện tại
                newBookingStatus = booking.getStatus();
                bookingStatusDescription = "Booking giữ nguyên trạng thái hiện tại";
            }
        }

        // 13. Cập nhật trạng thái complain
        Status completedStatus = statusHelperService.get(StatusEnum.COMPLAIN_COMPLETED);
        complain.setStatus(completedStatus);
        complain.setProcessByUser(currentUser);
        complain.setResolutionNote(request.getResolutionNote());
        complainRepository.save(complain);

        // 14. Cập nhật trạng thái booking (QUAN TRỌNG: không phải BOOKING_COMPLETED)
        booking.setStatus(newBookingStatus);
        bookingRepository.save(booking);

        // Validate: đảm bảo status không phải BOOKING_COMPLETE để tránh payout
        if (StatusEnum.BOOKING_COMPLETE.getName().equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.INVALID_BOOKING_STATUS_AFTER_REFUND);
        }

        // 11. Gửi notifications
        if (complain.getFromUser() != null) {
            String fromUserUUID = complain.getFromUser().getUserUUID();
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    fromUserUUID,
                    COMPLAIN_COMPLETED,
                    NotificationMapper.complainCompletedForUser(complain.getId(), booking.getId(), fromUserUUID)));
        }

        // 15. Log để audit
        log.info(
                "Complain refund completed for booking ID: {} by staff: {}. "
                        + "Total: {}, Platform: {} ({}%), Provider: {} ({}%), Customer: {} ({}%). "
                        + "Holding transaction ID: {} marked as REFUNDED.",
                booking.getId(),
                currentUser.getUserUUID(),
                totalAmount,
                platformAmount,
                platform,
                providerAmount,
                provider,
                customerAmount,
                customer,
                holdingTransaction.getId());

        // 16. Build response
        return CompleteComplainResponse.builder()
                .id(complain.getId())
                .bookingId(booking.getId())
                .content(complain.getContent())
                .statusCode(getStatusCode(complain.getStatus()))
                .statusName(getStatusLabel(complain.getStatus()))
                .resolutionNote(complain.getResolutionNote())
                .platformRefundPercentage(complain.getPlatformRefundPercentage())
                .platformRefundAmount(complain.getPlatformRefundAmount())
                .platformRefundTransactionId(platformTransaction != null ? platformTransaction.getId() : null)
                .providerRefundPercentage(complain.getProviderRefundPercentage())
                .providerRefundAmount(complain.getProviderRefundAmount())
                .providerRefundTransactionId(providerTransaction != null ? providerTransaction.getId() : null)
                .customerRefundPercentage(complain.getCustomerRefundPercentage())
                .customerRefundAmount(complain.getCustomerRefundAmount())
                .customerRefundTransactionId(customerTransaction != null ? customerTransaction.getId() : null)
                .totalBookingAmount(totalAmount)
                .bookingStatusCode(booking.getStatus().getStatusName())
                .bookingStatusName(booking.getStatus().getDescription())
                .bookingStatusDescription(bookingStatusDescription)
                .complainStatusCode(getStatusCode(complain.getStatus()))
                .complainStatusName(getStatusLabel(complain.getStatus()))
                .fromUserName(
                        complain.getFromUser() != null ? complain.getFromUser().getName() : null)
                .processByUserName(currentUser.getName())
                .createdAt(complain.getCreatedAt())
                .updatedAt(complain.getUpdatedAt())
                .message("Xử lý khiếu nại hoàn tất. " + bookingStatusDescription)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<ListComplainsResponse>> getAllBookingComplaintsFromUsers(
            Integer pageNo, Integer pageSize, String statusName, Long bookingId, String fromUserName) {
        int safePageNo = pageNo == null || pageNo < 0 ? 0 : pageNo;
        int safePageSize = pageSize == null || pageSize <= 0 ? 20 : pageSize;
        Pageable pageable = PageRequest.of(safePageNo, safePageSize);

        Page<Complain> page;
        if (statusName != null && !statusName.isBlank()) {
            page = complainRepository.findAllByStatus_StatusName(statusName, pageable);
        } else {
            page = complainRepository.findAll(pageable);
        }

        // Filter by bookingId and fromUserName if provided
        List<Complain> filtered = page.getContent();
        if (bookingId != null) {
            filtered = filtered.stream()
                    .filter(c ->
                            c.getBooking() != null && c.getBooking().getId().equals(bookingId))
                    .collect(Collectors.toList());
        }
        if (fromUserName != null && !fromUserName.isBlank()) {
            String keyword = fromUserName.trim().toLowerCase(Locale.ROOT);
            filtered = filtered.stream()
                    .filter(c -> {
                        if (c.getFromUser() == null || c.getFromUser().getName() == null) {
                            return false;
                        }
                        return c.getFromUser()
                                .getName()
                                .toLowerCase(Locale.ROOT)
                                .contains(keyword);
                    })
                    .collect(Collectors.toList());
        }

        List<ListComplainsResponse> responses = filtered.stream()
                .map(c -> {
                    ListComplainsResponse.ListComplainsResponseBuilder builder =
                            ListComplainsResponse.builder().id(c.getId()).content(c.getContent());

                    if (c.getBooking() != null) {
                        builder.bookingId(c.getBooking().getId());
                    }
                    if (c.getUserSubscription() != null) {
                        builder.userSubscriptionId(c.getUserSubscription().getId());
                    }

                    return builder.statusCode(getStatusCode(c.getStatus()))
                            .statusName(getStatusLabel(c.getStatus()))
                            .complainTypeCode(getComplainTypeCode(c.getComplainType()))
                            .complainTypeName(getComplainTypeLabel(c.getComplainType()))
                            .complainTypeDescription(getComplainTypeDescription(c.getComplainType()))
                            .evidenceUrls(parseEvidenceUrls(c.getEvidenceUrl()))
                            .refundAmount(c.getRefundAmount())
                            .refundPercentage(c.getRefundPercentage())
                            .fromUserName(
                                    c.getFromUser() != null ? c.getFromUser().getName() : null)
                            .processByUserName(
                                    c.getProcessByUser() != null
                                            ? c.getProcessByUser().getName()
                                            : null)
                            .createdAt(c.getCreatedAt())
                            .updatedAt(c.getUpdatedAt())
                            .platformRefundPercentage(c.getPlatformRefundPercentage())
                            .platformRefundAmount(c.getPlatformRefundAmount())
                            .providerRefundPercentage(c.getProviderRefundPercentage())
                            .providerRefundAmount(c.getProviderRefundAmount())
                            .customerRefundPercentage(c.getCustomerRefundPercentage())
                            .customerRefundAmount(c.getCustomerRefundAmount())
                            .build();
                })
                .collect(Collectors.toList());

        // Create a custom PageResponse since we filtered the results
        return PageResponse.<List<ListComplainsResponse>>builder()
                .pageNo(safePageNo)
                .pageSize(safePageSize)
                .totalPage((int) Math.ceil((double) filtered.size() / safePageSize))
                .totalElements((long) filtered.size())
                .items(responses)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<ListComplainsResponse>> getAllBookingComplaintsForUser(
            Integer pageNo, Integer pageSize, String statusName) {
        User currentUser = authService.getCurrentUser();
        int safePageNo = pageNo == null || pageNo < 0 ? 0 : pageNo;
        int safePageSize = pageSize == null || pageSize <= 0 ? 20 : pageSize;
        Pageable pageable = PageRequest.of(safePageNo, safePageSize);

        Page<Complain> page;
        if (statusName != null && !statusName.isBlank()) {
            page = complainRepository.findAllByStatus_StatusName(statusName, pageable);
        } else {
            page = complainRepository.findAll(pageable);
        }

        // Filter by current user (complains created by this user, related to their bookings, subscriptions, or general)
        List<Complain> filtered = page.getContent().stream()
                .filter(c -> {
                    // Complain created by current user
                    if (c.getFromUser() != null && c.getFromUser().getId().equals(currentUser.getId())) {
                        return true;
                    }
                    // Booking-related complain
                    if (c.getBooking() != null) {
                        return c.getBooking().getCustomer().getId().equals(currentUser.getId())
                                || (c.getBooking().getDancer() != null
                                        && c.getBooking()
                                                .getDancer()
                                                .getUser()
                                                .getId()
                                                .equals(currentUser.getId()))
                                || (c.getBooking().getChoreography() != null
                                        && c.getBooking()
                                                .getChoreography()
                                                .getUser()
                                                .getId()
                                                .equals(currentUser.getId()));
                    }
                    // Subscription-related complain
                    if (c.getUserSubscription() != null) {
                        return c.getUserSubscription().getUser().getId().equals(currentUser.getId());
                    }
                    // General complain - only show if created by current user (already checked above)
                    return false;
                })
                .collect(Collectors.toList());

        List<ListComplainsResponse> responses = filtered.stream()
                .map(c -> {
                    // Kiểm tra xem người dùng hiện tại có thể hủy complain này không
                    // Chỉ cho phép hủy khi: complain ở trạng thái NEW và người dùng là người tạo complain
                    boolean canCancel = c.getStatus() != null
                            && StatusEnum.COMPLAIN_NEW
                                    .getName()
                                    .equals(c.getStatus().getStatusName())
                            && c.getFromUser() != null
                            && c.getFromUser().getId().equals(currentUser.getId());

                    ListComplainsResponse.ListComplainsResponseBuilder builder =
                            ListComplainsResponse.builder().id(c.getId()).content(c.getContent());

                    if (c.getBooking() != null) {
                        builder.bookingId(c.getBooking().getId());
                    }
                    if (c.getUserSubscription() != null) {
                        builder.userSubscriptionId(c.getUserSubscription().getId());
                    }

                    return builder.statusCode(getStatusCode(c.getStatus()))
                            .statusName(getStatusLabel(c.getStatus()))
                            .complainTypeCode(getComplainTypeCode(c.getComplainType()))
                            .complainTypeName(getComplainTypeLabel(c.getComplainType()))
                            .complainTypeDescription(getComplainTypeDescription(c.getComplainType()))
                            .evidenceUrls(parseEvidenceUrls(c.getEvidenceUrl()))
                            .refundAmount(c.getRefundAmount())
                            .refundPercentage(c.getRefundPercentage())
                            .fromUserName(
                                    c.getFromUser() != null ? c.getFromUser().getName() : null)
                            .processByUserName(
                                    c.getProcessByUser() != null
                                            ? c.getProcessByUser().getName()
                                            : null)
                            .isComplainCancel(canCancel)
                            .createdAt(c.getCreatedAt())
                            .updatedAt(c.getUpdatedAt())
                            .platformRefundPercentage(c.getPlatformRefundPercentage())
                            .platformRefundAmount(c.getPlatformRefundAmount())
                            .providerRefundPercentage(c.getProviderRefundPercentage())
                            .providerRefundAmount(c.getProviderRefundAmount())
                            .customerRefundPercentage(c.getCustomerRefundPercentage())
                            .customerRefundAmount(c.getCustomerRefundAmount())
                            .build();
                })
                .collect(Collectors.toList());

        // Create a custom PageResponse since we filtered the results
        return PageResponse.<List<ListComplainsResponse>>builder()
                .pageNo(safePageNo)
                .pageSize(safePageSize)
                .totalPage((int) Math.ceil((double) filtered.size() / safePageSize))
                .totalElements((long) filtered.size())
                .items(responses)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public GetComplainByBookingResponse getComplainByBookingId(Long bookingId) {
        Complain complain = complainRepository
                .findTopByBooking_IdOrderByCreatedAtDesc(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // Kiểm tra quyền: chỉ user liên quan đến booking mới được xem
        User currentUser = authService.getCurrentUser();
        Booking booking = complain.getBooking();

        // Method này chỉ dùng cho booking complain, nên booking phải không null
        if (booking == null) {
            throw new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND);
        }

        boolean hasPermission = booking.getCustomer().getId().equals(currentUser.getId())
                || (booking.getDancer() != null
                        && booking.getDancer().getUser().getId().equals(currentUser.getId()))
                || (booking.getChoreography() != null
                        && booking.getChoreography().getUser().getId().equals(currentUser.getId()));

        if (!hasPermission) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Kiểm tra xem người dùng hiện tại có thể hủy complain này không
        // Chỉ cho phép hủy khi: complain ở trạng thái NEW và người dùng là người tạo complain
        boolean canCancel = complain.getStatus() != null
                && StatusEnum.COMPLAIN_NEW.getName().equals(complain.getStatus().getStatusName())
                && complain.getFromUser() != null
                && complain.getFromUser().getId().equals(currentUser.getId());

        return GetComplainByBookingResponse.builder()
                .id(complain.getId())
                .bookingId(booking.getId())
                .content(complain.getContent())
                .statusCode(getStatusCode(complain.getStatus()))
                .complainType(complain.getComplainType())
                .statusName(getStatusLabel(complain.getStatus()))
                .previousStatusCode(getStatusCode(complain.getPreviousStatus()))
                .previousStatusName(getStatusLabel(complain.getPreviousStatus()))
                .fromUserName(
                        complain.getFromUser() != null ? complain.getFromUser().getName() : null)
                .cancelByUserName(
                        complain.getCancelByUser() != null
                                ? complain.getCancelByUser().getName()
                                : null)
                .isComplainCancel(canCancel)
                .processByUserName(
                        complain.getProcessByUser() != null
                                ? complain.getProcessByUser().getName()
                                : null)
                .resolutionNote(complain.getResolutionNote())
                .evidenceUrl(complain.getEvidenceUrl())
                .refundPercentage(complain.getRefundPercentage())
                .refundAmount(complain.getRefundAmount())
                .walletTransactionId(
                        complain.getWalletTransaction() != null
                                ? complain.getWalletTransaction().getId()
                                : null)
                .paymentId(complain.getPayment() != null ? complain.getPayment().getId() : null)
                .platformRefundPercentage(complain.getPlatformRefundPercentage())
                .platformRefundAmount(complain.getPlatformRefundAmount())
                .providerRefundPercentage(complain.getProviderRefundPercentage())
                .providerRefundAmount(complain.getProviderRefundAmount())
                .customerRefundPercentage(complain.getCustomerRefundPercentage())
                .customerRefundAmount(complain.getCustomerRefundAmount())
                .createdAt(complain.getCreatedAt())
                .updatedAt(complain.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplainTypeResponse> getComplainTypesByRole(RoleEnum role) {
        Set<RoleEnum> effectiveRoles = resolveRoles(role);

        return Arrays.stream(ComplainType.values())
                .filter(type -> matchesRoles(type, effectiveRoles))
                .map(type -> ComplainTypeResponse.builder()
                        .type(type.name())
                        .description(type.getDescription())
                        .roles(new ArrayList<>(type.getSupportedRoles()))
                        .build())
                .collect(Collectors.toList());
    }

    // ==================== HELPER METHODS ====================

    /**
     * Validate booking complain limits:
     * 1. Chỉ 1 bên (customer hoặc provider) được complain tại một thời điểm
     *    - Nếu booking đang ở trạng thái COMPLAIN, không cho tạo complain mới
     *    - Nếu booking không ở trạng thái COMPLAIN (đã xử lý xong), bên kia có thể complain
     * 2. Mỗi user chỉ được complain tối đa 2 lần cho một booking (đã completed/deny)
     * 3. Phải đợi complain trước được xử lý xong mới được complain lại
     */
    private void validateBookingComplainLimits(Booking booking, User currentUser) {
        Long bookingId = booking.getId();
        Long userId = currentUser.getId();

        // 1. Kiểm tra booking có đang ở trạng thái COMPLAIN không
        // Nếu có, không cho tạo complain mới (chỉ 1 bên tại 1 thời điểm)
        String bookingStatusName = booking.getStatus().getStatusName();
        if (StatusEnum.BOOKING_COMPLAIN.getName().equals(bookingStatusName)) {
            // Kiểm tra xem có complain đang pending không
            List<Complain> existingComplains = complainRepository.findByBooking_Id(bookingId);
            if (!existingComplains.isEmpty()) {
                // Tìm complain đang pending
                List<String> pendingStatuses = Arrays.asList(
                        StatusEnum.COMPLAIN_NEW.getName(),
                        StatusEnum.COMPLAIN_REVIEW_PROGRESS.getName(),
                        StatusEnum.COMPLAIN_APPROVED.getName());
                Optional<Complain> pendingComplain = existingComplains.stream()
                        .filter(c -> pendingStatuses.contains(c.getStatus().getStatusName()))
                        .findFirst();

                if (pendingComplain.isPresent()) {
                    Complain pending = pendingComplain.get();
                    // Nếu user hiện tại không phải người tạo complain đang pending
                    if (!pending.getFromUser().getId().equals(userId)) {
                        throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
                    }
                    // Nếu user hiện tại là người tạo complain đang pending, họ có thể hủy nhưng không thể tạo mới
                    throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
                }
            }
        }

        // 2. Kiểm tra số lần complain đã completed/deny của user cho booking này
        List<String> completedStatuses =
                Arrays.asList(StatusEnum.COMPLAIN_COMPLETED.getName(), StatusEnum.COMPLAIN_DENY.getName());
        long completedComplainCount = complainRepository.countByBooking_IdAndFromUser_IdAndStatus_StatusNameIn(
                bookingId, userId, completedStatuses);

        if (completedComplainCount >= 2) {
            throw new ApplicationException(ErrorConstant.COMPLAIN_LIMIT_EXCEEDED);
        }

        // 3. Kiểm tra có complain đang pending không (nếu booking không ở trạng thái COMPLAIN)
        if (!StatusEnum.BOOKING_COMPLAIN.getName().equals(bookingStatusName)) {
            List<String> pendingStatuses = Arrays.asList(
                    StatusEnum.COMPLAIN_NEW.getName(),
                    StatusEnum.COMPLAIN_REVIEW_PROGRESS.getName(),
                    StatusEnum.COMPLAIN_APPROVED.getName());
            Optional<Complain> pendingComplain =
                    complainRepository.findFirstByBooking_IdAndFromUser_IdAndStatus_StatusNameIn(
                            bookingId, userId, pendingStatuses);

            if (pendingComplain.isPresent()) {
                throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
            }
        }
    }

    /**
     * Validate subscription complain limits:
     * 1. Chỉ owner của subscription mới được complain
     * 2. Phải đợi complain trước được xử lý xong mới được complain lại
     */
    private void validateSubscriptionComplainLimits(UserSubscription userSubscription, User currentUser) {
        Long userSubscriptionId = userSubscription.getId();
        Long userId = currentUser.getId();

        // Kiểm tra quyền: chỉ owner của subscription mới được complain
        if (!userSubscription.getUser().getId().equals(userId)) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Kiểm tra có complain đang pending không
        List<String> pendingStatuses = Arrays.asList(
                StatusEnum.COMPLAIN_NEW.getName(),
                StatusEnum.COMPLAIN_REVIEW_PROGRESS.getName(),
                StatusEnum.COMPLAIN_APPROVED.getName());
        Optional<Complain> pendingComplain =
                complainRepository.findFirstByUserSubscription_IdAndFromUser_IdAndStatus_StatusNameIn(
                        userSubscriptionId, userId, pendingStatuses);

        if (pendingComplain.isPresent()) {
            throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
        }
    }

    /**
     * Validate general complain limits:
     * 1. Bất kỳ user nào cũng có thể tạo general complain
     * 2. Phải đợi complain trước được xử lý xong mới được complain lại
     */
    private void validateGeneralComplainLimits(User currentUser) {
        Long userId = currentUser.getId();

        // Kiểm tra có general complain đang pending không
        List<String> pendingStatuses = Arrays.asList(
                StatusEnum.COMPLAIN_NEW.getName(),
                StatusEnum.COMPLAIN_REVIEW_PROGRESS.getName(),
                StatusEnum.COMPLAIN_APPROVED.getName());
        Optional<Complain> pendingComplain =
                complainRepository.findFirstGeneralComplainByUserAndStatusIn(userId, pendingStatuses);

        if (pendingComplain.isPresent()) {
            throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
        }
    }

    private boolean isCancellationComplain(ComplainType type) {
        return type == ComplainType.CANCELLATION_PERSONAL_REASON
                || type == ComplainType.CANCELLATION_SERVICE_PROVIDER
                || type == ComplainType.CANCELLATION_WITHOUT_AGREEMENT
                || type == ComplainType.CANCELLATION_SYSTEM_ERROR;
    }

    private void validateCancellationTime(Booking booking, ComplainType complainType) {
        if (booking.getCreatedAt() == null) {
            throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
        }

        Instant now = Instant.now();
        Duration duration = Duration.between(booking.getCreatedAt(), now);
        long hoursSinceCreation = duration.toHours();

        int timeLimit;
        if (booking.getDancer() != null) {
            timeLimit = CANCELLATION_TIME_LIMIT_DANCER_HOURS; // 36 hours for dancer
        } else if (booking.getChoreography() != null) {
            timeLimit = CANCELLATION_TIME_LIMIT_CHOREOGRAPHER_HOURS; // 24 hours for choreographer
        } else {
            throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
        }

        if (hoursSinceCreation > timeLimit) {
            // Quá thời gian quy định, sẽ tính phí 20% khi complete complain
            log.warn(
                    "Cancellation complaint created after time limit: {} hours (limit: {} hours) for booking ID: {}",
                    hoursSinceCreation,
                    timeLimit,
                    booking.getId());
        }
    }

    private void validateRefundEligibility(Complain complain) {
        // BỎ RÀNG BUỘC: Cho phép hoàn tiền ở bất kỳ trạng thái nào nếu khách hàng là người khiếu nại

        // Chỉ validate payment và user
        Payment payment = complain.getPayment();
        if (payment == null
                || (payment.getStatus() == null
                        || !StatusEnum.PAYMENT_PAID
                                .getName()
                                .equals(payment.getStatus().getStatusName()))) {
            // Nếu không có payment, kiểm tra booking price
            Booking booking = complain.getBooking();
            if (booking == null || booking.getPrice() == null) {
                throw new ApplicationException(ErrorConstant.PAYMENT_NOT_FOUND);
            }
        }

        if (complain.getFromUser() == null) {
            throw new ApplicationException(ErrorConstant.USER_NOT_FOUND);
        }

        // KHÔNG CÒN validate previousStatus nữa - cho phép refund ở mọi trạng thái
    }

    private BigDecimal calculateRefundAmount(Complain complain, Integer refundPercentage) {
        BigDecimal baseAmount = resolveRefundBaseAmount(complain);
        return calculateRefundAmount(baseAmount, refundPercentage);
    }

    /**
     * Calculate refund amount from total amount and percentage
     * @param totalAmount Total amount to calculate refund from
     * @param percentage Refund percentage (0-100)
     * @return Refund amount
     */
    private BigDecimal calculateRefundAmount(BigDecimal totalAmount, Integer percentage) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (percentage == null || percentage == 0) {
            return BigDecimal.ZERO;
        }
        return totalAmount
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveRefundBaseAmount(Complain complain) {
        Payment payment = complain.getPayment();
        if (payment != null && payment.getAmount() != null) {
            return BigDecimal.valueOf(payment.getAmount()).setScale(2, RoundingMode.HALF_UP);
        }

        Booking booking = complain.getBooking();
        if (booking != null && booking.getPrice() != null) {
            return booking.getPrice();
        }

        throw new ApplicationException(ErrorConstant.PAYMENT_NOT_FOUND);
    }

    /**
     * Process refund to a specific wallet
     * @param booking Booking associated with the refund
     * @param wallet Target wallet to receive refund
     * @param refundAmount Amount to refund
     * @param refundPercentage Refund percentage
     * @param descriptionPrefix Description prefix for transaction
     * @return WalletTransaction created
     */
    private WalletTransaction processRefundToWallet(
            Booking booking,
            Wallet wallet,
            BigDecimal refundAmount,
            Integer refundPercentage,
            String descriptionPrefix) {
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        if (wallet == null) {
            throw new ApplicationException(ErrorConstant.WALLET_NOT_FOUND);
        }

        // Cộng tiền vào ví
        BigDecimal currentBalance = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
        wallet.setBalance(currentBalance.add(refundAmount));
        walletRepository.save(wallet);

        // Tạo wallet transaction
        Status refundStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
        String description = String.format(
                "%s - Booking #%d - %d%% (%s)",
                descriptionPrefix, booking.getId(), refundPercentage != null ? refundPercentage : 0, refundAmount);

        WalletTransaction refundTransaction = WalletTransaction.builder()
                .wallet(wallet)
                .booking(booking)
                .type(WalletTransactionType.REFUND)
                .amount(refundAmount)
                .description(description)
                .status(refundStatus)
                .build();

        refundTransaction = walletTransactionRepository.save(refundTransaction);

        log.info(
                "Refund processed: {} ({}%) to wallet {} for booking ID: {}",
                refundAmount, refundPercentage, wallet.getId(), booking.getId());

        return refundTransaction;
    }

    /**
     * Process refund to platform wallet from HOLDING transaction (CỘNG vào wallet)
     * Sử dụng khi booking chưa hoàn thành, tiền đang HOLDING
     */
    private WalletTransaction processRefundToPlatformWalletFromHolding(
            Booking booking,
            PlatformWallet platformWallet,
            BigDecimal refundAmount,
            Integer refundPercentage,
            String descriptionPrefix) {
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        if (platformWallet == null) {
            throw new ApplicationException(ErrorConstant.PLATFORM_WALLET_NOT_FOUND);
        }

        // CỘNG tiền vào platform wallet (từ HOLDING transaction)
        BigDecimal currentBalance = platformWallet.getBalance() != null ? platformWallet.getBalance() : BigDecimal.ZERO;
        platformWallet.setBalance(currentBalance.add(refundAmount));
        platformWalletRepository.save(platformWallet);

        // Tạo wallet transaction
        Status refundStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
        String description = String.format(
                "%s - Booking #%d - %d%% (%s)",
                descriptionPrefix, booking.getId(), refundPercentage != null ? refundPercentage : 0, refundAmount);

        WalletTransaction refundTransaction = WalletTransaction.builder()
                .platformWallet(platformWallet)
                .booking(booking)
                .type(WalletTransactionType.REFUND)
                .amount(refundAmount)
                .description(description)
                .status(refundStatus)
                .build();

        refundTransaction = walletTransactionRepository.save(refundTransaction);

        log.info(
                "Platform refund processed: {} ({}%) to platform wallet {} for booking ID: {}",
                refundAmount, refundPercentage, platformWallet.getId(), booking.getId());

        return refundTransaction;
    }

    /**
     * Process refund to platform wallet (TRỪ từ wallet)
     * @deprecated Sử dụng processRefundToPlatformWalletFromHolding cho booking chưa hoàn thành
     */
    @Deprecated
    private WalletTransaction processRefundToPlatformWallet(
            Booking booking,
            PlatformWallet platformWallet,
            BigDecimal refundAmount,
            Integer refundPercentage,
            String descriptionPrefix) {
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        if (platformWallet == null) {
            throw new ApplicationException(ErrorConstant.PLATFORM_WALLET_NOT_FOUND);
        }

        // Hoàn trả: trừ tiền ra khỏi platform wallet
        BigDecimal currentBalance = platformWallet.getBalance() != null ? platformWallet.getBalance() : BigDecimal.ZERO;
        platformWallet.setBalance(currentBalance.subtract(refundAmount));
        platformWalletRepository.save(platformWallet);

        // Tạo wallet transaction
        Status refundStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
        String description = String.format(
                "%s - Booking #%d - %d%% (%s)",
                descriptionPrefix, booking.getId(), refundPercentage != null ? refundPercentage : 0, refundAmount);

        WalletTransaction refundTransaction = WalletTransaction.builder()
                .platformWallet(platformWallet)
                .booking(booking)
                .type(WalletTransactionType.REFUND)
                .amount(refundAmount)
                .description(description)
                .status(refundStatus)
                .build();

        refundTransaction = walletTransactionRepository.save(refundTransaction);

        return refundTransaction;
    }

    /**
     * @deprecated Use processRefundToWallet instead
     */
    @Deprecated
    private WalletTransaction processRefund(
            Booking booking,
            User targetUser,
            BigDecimal refundAmount,
            Integer refundPercentage,
            ComplainType complainType) {
        Wallet wallet = targetUser.getWallet();
        if (wallet == null) {
            throw new ApplicationException(ErrorConstant.WALLET_NOT_FOUND);
        }
        return processRefundToWallet(
                booking,
                wallet,
                refundAmount,
                refundPercentage,
                "Hoàn tiền cho khiếu nại - " + (complainType != null ? complainType.getDescription() : ""));
    }

    private String getStatusCode(Status status) {
        if (status == null) {
            return null;
        }
        String statusName = status.getStatusName();
        if (statusName == null || statusName.isBlank()) {
            return null;
        }
        String normalized = statusName.trim().replaceAll("\\s+", "_").toUpperCase();

        String statusType = status.getStatusType();
        if (statusType == null || statusType.isBlank()) {
            return normalized;
        }

        String typeUpper = statusType.trim().toUpperCase();
        String prefix = typeUpper + "_";

        // Loại bỏ mọi prefix bị lặp lại ở đầu chuỗi
        while (normalized.startsWith(prefix)) {
            normalized = normalized.substring(prefix.length());
        }

        if (normalized.isBlank()) {
            return typeUpper;
        }

        return prefix + normalized;
    }

    private String getStatusLabel(Status status) {
        if (status == null) {
            return null;
        }
        if (status.getDescription() != null && !status.getDescription().isBlank()) {
            return status.getDescription();
        }
        String statusName = status.getStatusName();
        if (statusName == null) {
            return null;
        }
        String statusType = status.getStatusType();
        if (statusType != null) {
            String prefix = statusType + "_";
            if (statusName.startsWith(prefix)) {
                statusName = statusName.substring(prefix.length());
            }
        }
        return formatEnumLabel(statusName);
    }

    private String getComplainTypeCode(ComplainType type) {
        return type != null ? type.name() : null;
    }

    private String getComplainTypeLabel(ComplainType type) {
        return type != null ? formatEnumLabel(type.name()) : null;
    }

    private String getComplainTypeDescription(ComplainType type) {
        return type != null ? type.getDescription() : null;
    }

    private String formatEnumLabel(String value) {
        if (value == null) {
            return null;
        }
        String[] parts = value.toLowerCase().split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.toString().trim();
    }

    private List<String> parseEvidenceUrls(String evidenceUrlJson) {
        if (evidenceUrlJson == null || evidenceUrlJson.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(evidenceUrlJson, new TypeReference<List<String>>() {});
        } catch (Exception ex) {
            log.warn("Failed to parse evidence urls: {}", evidenceUrlJson, ex);
            return Collections.emptyList();
        }
    }

    private Set<RoleEnum> resolveRoles(RoleEnum explicitRole) {
        if (explicitRole != null) {
            return EnumSet.of(explicitRole);
        }
        User currentUser = authService.getCurrentUser();
        if (currentUser == null
                || currentUser.getRoles() == null
                || currentUser.getRoles().isEmpty()) {
            return Collections.emptySet();
        }
        return currentUser.getRoles().stream()
                .map(Role::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(RoleEnum.class)));
    }

    private boolean matchesRoles(ComplainType type, Set<RoleEnum> roles) {
        if (type == null) {
            return false;
        }
        if (roles == null || roles.isEmpty()) {
            return type.supports(null);
        }
        return roles.stream().anyMatch(type::supports);
    }
}
