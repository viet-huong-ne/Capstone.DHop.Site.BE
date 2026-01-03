package capstone.dhop.site.constant;

import static capstone.dhop.site.constant.StatusConstant.Type.of;

public class StatusConstant {

    public static class Type {
        public static final String USER = "USER";
        public static final String DANCER = "DANCER";
        public static final String DANCE = "DANCE";
        public static final String CHOREOGRAPHER = "CHOREOGRAPHER";
        public static final String AREA = "AREA";
        public static final String BOOKING = "BOOKING";
        public static final String BOOKING_FEEDBACK = "BOOKING_FEEDBACK";
        public static final String BOOKING_TRANSACTION = "BOOKING_TRANSACTION";
        public static final String PERFORMANCE = "PERFORMANCE";
        public static final String SUBSCRIPTION = "SUBSCRIPTION";
        public static final String USER_SUBSCRIPTION = "USER_SUBSCRIPTION";
        public static final String DANCE_TYPE = "DANCE_TYPE";
        public static final String GENERAL_TYPE = "GENERAL_TYPE";
        public static final String WALLET = "WALLET";
        public static final String TRANSACTION = "TRANSACTION";
        public static final String FEED_BACK = "FEED_BACK";
        public static final String PAYMENT = "PAYMENT";
        public static final String TRAINING_SESSION = "TRAINING_SESSION";
        public static final String COMPLAIN = "COMPLAIN";
        public static final String WITHDRAWAL = "WITHDRAWAL";

        public static String of(String type, String name) {
            return type + "_" + name;
        }
    }

    public static class User {
        public static final String TYPE = Type.USER;
        public static final String ACTIVE = of(User.TYPE, "ACTIVE");
        public static final String INACTIVE = of(User.TYPE, "INACTIVE");
        public static final String BANNED = of(User.TYPE, "BANNED");
    }

    public static class Dancer {
        public static final String TYPE = Type.DANCER;
        public static final String PENDING_APPROVAL = of(Type.DANCER, "PENDING_APPROVAL");
        public static final String DENY_APPROVAL = of(Type.DANCER, "DENY_APPROVAL");
        public static final String ACTIVE = of(Type.DANCER, "ACTIVE");
        public static final String INACTIVE = of(Type.DANCER, "INACTIVE");
    }

    public static class DancerCrew {
        public static final String TYPE = Type.DANCE;
        // Legacy status (deprecated, giữ lại cho backward compatibility)
        public static final String CREW_ACTIVE = of(TYPE, "CREW_ACTIVE");
        public static final String CREW_INACTIVE = of(TYPE, "CREW_INACTIVE");
        public static final String CREW_WORK = of(TYPE, "CREW_WORK");
        
        // ✅ NEW: Activation Status (2 values)
        public static final String CREW_ACTIVATED = of(TYPE, "CREW_ACTIVATED");
        public static final String CREW_DEACTIVATED = of(TYPE, "CREW_DEACTIVATED");
        
        // ✅ NEW: Work Status (3 values)
        public static final String CREW_AVAILABLE = of(TYPE, "CREW_AVAILABLE");
        public static final String CREW_BUSY = of(TYPE, "CREW_BUSY");
        public static final String CREW_FULL = of(TYPE, "CREW_FULL");
    }

    public static class Choreographer {
        public static final String TYPE = Type.CHOREOGRAPHER;
        public static final String PENDING_APPROVAL = of(Type.CHOREOGRAPHER, "PENDING_APPROVAL");
        public static final String DENY_APPROVAL = of(Type.CHOREOGRAPHER, "DENY_APPROVAL");
        public static final String ACTIVE = of(Type.CHOREOGRAPHER, "ACTIVE");
        public static final String INACTIVE = of(Type.CHOREOGRAPHER, "INACTIVE");
    }

    public static class Area {
        public static final String TYPE = Type.AREA;
        public static final String AREA_ACTIVE = of(Type.AREA, "ACTIVE");
        public static final String AREA_INACTIVE = of(Type.AREA, "INACTIVE");
    }

    public static class Booking {
        public static final String TYPE = Type.BOOKING;
        public static final String PENDING = of(Type.BOOKING, "PENDING");
        public static final String ACTIVATE = of(Type.BOOKING, "ACTIVATE");
        public static final String INACTIVATE = of(Type.BOOKING, "INACTIVATE");
        public static final String IN_PROGRESS = of(Type.BOOKING, "IN_PROGRESS");
        public static final String WORK_DONE = of(Type.BOOKING, "WORK_DONE");
        public static final String COMPLETE = of(Type.BOOKING, "COMPLETE");
        public static final String INCOMPLETE = of(Type.BOOKING, "INCOMPLETE");
        public static final String CANCELLED = of(Type.BOOKING, "CANCELLED");
        public static final String OUT_SLOT = of(Type.BOOKING, "OUT_SLOT");
        public static final String COMPLAIN = of(Type.BOOKING, "COMPLAIN");
        public static final String DISPUTED = of(Type.BOOKING, "DISPUTED");
        public static final String FINISH_WITH_COMPLAIN_REFUND = of(Type.BOOKING, "FINISH_WITH_COMPLAIN_REFUND");
    }

    public static class BookingFeedback {
        public static final String TYPE = Type.BOOKING_FEEDBACK;
        public static final String VISIBLE = of(TYPE, "VISIBLE");
        public static final String HIDDEN = of(TYPE, "HIDDEN");
        public static final String REPORTED = of(TYPE, "REPORTED");
    }

    public static class BookingTransaction {
        public static final String TYPE = Type.BOOKING_TRANSACTION;
        public static final String PENDING = of(TYPE, "PENDING");
        public static final String SUCCESS = of(TYPE, "SUCCESS");
        public static final String FAILED = of(TYPE, "FAILED");
        public static final String REFUNDED = of(TYPE, "REFUNDED");
    }

    public static class Complain {
        public static final String TYPE = Type.COMPLAIN;
        public static final String COMPLAIN_NEW = of(TYPE, "COMPLAIN NEW");
        public static final String COMPLAIN_REVIEW_PROGRESS = of(TYPE, "COMPLAIN REVIEW PROGRESS");
        public static final String COMPLAIN_APPROVED = of(TYPE, "COMPLAIN APPROVED");
        public static final String COMPLAIN_DENY = of(TYPE, "DENY COMPLAIN");
        public static final String COMPLAIN_CANCELLED = of(TYPE, "COMPLAIN CANCELLED");
        public static final String COMPLAIN_COMPLETED = of(TYPE, "COMPLAIN COMPLETED");
    }

    public static class Performance {
        public static final String TYPE = Type.PERFORMANCE;
        public static final String ACTIVE = of(TYPE, "ACTIVE");
        public static final String INACTIVE = of(TYPE, "INACTIVE");
        public static final String FLAGGED = of(TYPE, "FLAGGED");
        public static final String PENDING = of(TYPE, "PENDING");
    }

    public static class Subscription {
        public static final String TYPE = Type.SUBSCRIPTION;
        public static final String BASE = of(TYPE, "BASE");
        public static final String VIP = of(TYPE, "VIP");
        public static final String CHOREOGRAPHER_VIP = of(VIP, "CHOREOGRAPHER");
        public static final String DANCER_VIP = of(VIP, "DANCER");
        public static final String BASE_BOOST = of(BASE, "BOOST");
        public static final String VIP_BOOST = of(VIP, "BOOST");
        public static final String BASE_PUSH_DURATION = "BASE_PUSH_DURATION";
        public static final String VIP_PUSH_DURATION = "VIP_PUSH_DURATION";
        public static final String BASE_MAX_BOOKING = "BASE_MAX_BOOKING";
        public static final String VIP_MAX_BOOKING = "VIP_MAX_BOOKING";
        public static final String BASE_MAX_TEAM_SIZE = "BASE_MAX_TEAM_SIZE";
        public static final String VIP_MAX_TEAM_SIZE = "VIP_MAX_TEAM_SIZE";
        public static final String URGENT_BOOKING = "URGENT_BOOKING";
        public static final String VIEW_STATISTICS = "VIEW_STATISTICS";
        public static final String ACTIVE = of(TYPE, "ACTIVE");
        public static final String INACTIVE = of(TYPE, "INACTIVE");
    }

    public static class UserSubscription {
        public static final String TYPE = Type.USER_SUBSCRIPTION;
        public static final String ACTIVE = of(TYPE, "ACTIVE");
        public static final String EXPIRED = of(TYPE, "EXPIRED");
        public static final String FREE_TRIAL = of(TYPE, "FREE_TRIAL");
        public static final String PENDING = of(TYPE, "PENDING");
        public static final String RENEWING = of(TYPE, "RENEWING");
        public static final String VALID = of(TYPE, "VALID");
        public static final String INACTIVE = of(TYPE, "INACTIVE");
    }

    public static class DanceType {
        public static final String TYPE = Type.DANCE_TYPE;
        public static final String ACTIVE = of(TYPE, "ACTIVE");
        public static final String INACTIVE = of(TYPE, "INACTIVE");
    }

    public static class FeedBack {
        public static final String TYPE = Type.FEED_BACK;
        public static final String ACTIVE = of(TYPE, "ACTIVE");
        public static final String INACTIVE = of(TYPE, "INACTIVE");
    }

    public static class Wallet {
        public static final String TYPE = Type.WALLET;
        public static final String IN_WALLET = of(TYPE, "IN_WALLET");
        public static final String BOOKING_HOLDING = of(TYPE, "BOOKING_HOLDING");
        public static final String BOOKING_PAYED = of(TYPE, "BOOKING_PAYED");
        public static final String BOOKING_RECEIVE = of(TYPE, "BOOKING_RECEIVE");
        public static final String WITHDRAW_REQUEST = of(TYPE, "WITHDRAW_REQUEST");
        public static final String WITHDRAW_FINISH = of(TYPE, "WITHDRAW_FINISH");
        public static final String WITHDRAW_FAIL = of(TYPE, "WITHDRAW_FAIL");
        public static final String REFUND_REQUEST = of(TYPE, "REFUND_REQUEST");
        public static final String REFUND_FINISH = of(TYPE, "REFUND_FINISH");
        public static final String REFUND_FAILED = of(TYPE, "REFUND_FAILED");
    }

    public static class Transaction {
        public static final String TYPE = Type.TRANSACTION;
        public static final String NOT_PAID = of(TYPE, "NOT_PAID");
        public static final String PAID = of(TYPE, "PAID");
    }

    public static class Payment {
        public static final String TYPE = Type.PAYMENT;
        public static final String NOT_PAID = of(TYPE, "NOT_PAID");
        public static final String PAID = of(TYPE, "PAID");
    }

    public static class GeneralStatus {
        public static final String TYPE = Type.GENERAL_TYPE;
        public static final String ACTIVE = of(TYPE, "ACTIVE");
        public static final String INACTIVE = of(TYPE, "INACTIVE");
    }

    public static class TrainingSession {
        public static final String TYPE = Type.TRAINING_SESSION;
        public static final String NOT_STARTED = of(TYPE, "NOT_STARTED");
        public static final String STARTED = of(TYPE, "STARTED");
        public static final String ABSENT = of(TYPE, "ABSENT");
        public static final String SUSSECCFUL = of(TYPE, "SUSSECCFUL");
        public static final String CANCELLED = of(TYPE, "CANCELLED");
    }

    public static class WithdrawalStatus {
        public static final String TYPE = Type.WITHDRAWAL;
        public static final String SUCCESS = of(TYPE, "SUCCESS");
        public static final String FAIL = of(TYPE, "FAIL");
        public static final String REQUEST = of(TYPE, "REQUEST");
    }
}
