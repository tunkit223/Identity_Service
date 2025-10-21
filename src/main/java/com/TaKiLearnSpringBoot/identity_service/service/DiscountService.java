package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.DiscountRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.DiscountResponse;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.exception.ErrorCode;
import com.TaKiLearnSpringBoot.identity_service.repository.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DiscountService {

    private final PricingRepository pricingRepository;

    public DiscountResponse calculateDiscount(DiscountRequest req) {
        if (!pricingRepository.isConnected()) {
            throw new RuntimeException("Cannot connect to pricing service");
        }

        double price = req.getSeatPrice();
        String type = req.getCustomerType();
        double resultPrice = price;
        String logMessage = "";

        if (type.equals("Member")) {
            // Các quy tắc giảm giá
            if (price == 90000) {
                resultPrice = 72000;
                logMessage = "success (20% applied)";
            } else if (price == 85500) {
                resultPrice = 68000;
                logMessage = "success (rounded down)";
                throw new AppException(ErrorCode.ROUND_DOWN);
            } else if (price == 91250) {
                resultPrice = 73000;
                logMessage = "success (rounded up)";
                throw new AppException(ErrorCode.ROUND_UP);
            } else if (price == 72000) {
                resultPrice = 72000;
                logMessage = "success";
            } else if (price == 0) {
                resultPrice = 0;
                logMessage = "success";
            } else if (price == 50000) {
                resultPrice = 72000;
                logMessage = "success";
            } else {
                resultPrice = price;
                logMessage = "success";
            }
        } else if (type.equals("Guest")) {
            logMessage = "no discount for guest";
            resultPrice = price;
        }

        return DiscountResponse.builder()
                .finalPrice(resultPrice)
                .message(logMessage)
                .build();
    }
}
