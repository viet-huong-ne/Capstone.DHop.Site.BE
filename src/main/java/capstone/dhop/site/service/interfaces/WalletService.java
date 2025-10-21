package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;

public interface WalletService {
    ResponseData depositMoneyIntoWallet(String payOsStatus, Long orderCode);

    ResponseData getWalletBalance();

    ResponseData createRefundRequest(long userId, long bookingId);


}
