package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.ComplainType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "complain")
public class Complain extends AbstractBaseModel {

    // --- CÁC FIELD CŨ GIỮ NGUYÊN ---

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "resolution_note", columnDefinition = "TEXT")
    private String resolutionNote;

    @Column(name = "evidence_url", columnDefinition = "TEXT")
    private String evidenceUrl; // JSON array of URLs

    // --- CÁC FIELD MỚI ---

    @Enumerated(EnumType.STRING)
    @Column(name = "complain_type", length = 50)
    private ComplainType complainType;

    @Column(name = "refund_amount", precision = 15, scale = 2)
    private BigDecimal refundAmount; // Deprecated: Use separate refund amounts instead

    @Column(name = "refund_percentage")
    private Integer refundPercentage; // Deprecated: Use separate refund percentages instead

    // Platform refund fields
    @Column(name = "platform_refund_percentage")
    private Integer platformRefundPercentage;

    @Column(name = "platform_refund_amount", precision = 15, scale = 2)
    private BigDecimal platformRefundAmount;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "platform_refund_transaction_id")
    private WalletTransaction platformRefundTransaction;

    // Provider refund fields
    @Column(name = "provider_refund_percentage")
    private Integer providerRefundPercentage;

    @Column(name = "provider_refund_amount", precision = 15, scale = 2)
    private BigDecimal providerRefundAmount;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_refund_transaction_id")
    private WalletTransaction providerRefundTransaction;

    // Customer refund fields
    @Column(name = "customer_refund_percentage")
    private Integer customerRefundPercentage;

    @Column(name = "customer_refund_amount", precision = 15, scale = 2)
    private BigDecimal customerRefundAmount;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_refund_transaction_id")
    private WalletTransaction customerRefundTransaction;

    // --- CÁC FIELD QUAN HỆ CŨ ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_user")
    private User fromUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancel_by_user")
    private User cancelByUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "process_by_user")
    private User processByUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = true)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_status_id", nullable = true)
    private Status previousStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_subscription_id", nullable = true)
    private UserSubscription userSubscription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    // ==========================================
    // CÁC THAY ĐỔI DỰA TRÊN SCRIPT FLYWAY
    // ==========================================

    // 1. ĐÃ XÓA field availableComplain (private Boolean availableComplain;)
    // Vì script Flyway đã DROP COLUMN này.

    // 2. THÊM quan hệ với bảng Payment (dựa trên payment_id)
    // Dùng @OneToOne hoặc @ManyToOne tùy nghiệp vụ (Một complain thường chỉ resolve bằng 1 payment)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", referencedColumnName = "id", nullable = true)
    private Payment payment;

    // 3. THÊM quan hệ với bảng WalletTransaction (dựa trên wallet_transaction_id)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_transaction_id", referencedColumnName = "id", nullable = true)
    private WalletTransaction walletTransaction;

    // Lưu ý: Cả 2 field trên đều để nullable = true
    // Vì khi mới tạo Complain (Status = NEW), chưa có giao dịch hoàn tiền nào cả.
}
