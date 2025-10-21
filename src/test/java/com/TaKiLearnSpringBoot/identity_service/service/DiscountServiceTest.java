package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.DiscountRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.DiscountResponse;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.repository.PricingRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource("/test.properties")
class DiscountServiceTest {

    @Autowired
    private DiscountService discountService;

    @MockitoBean
    private PricingRepository pricingRepository;

    private DiscountRequest request;

    @BeforeEach
    void setup() {
        when(pricingRepository.isConnected()).thenReturn(true);
        request = DiscountRequest.builder()
                .customerType("Member")
                .seatPrice(90000)
                .build();
    }

    // UTCID01: Member + 90,000 -> success (20% applied)
    @Test
    void member_discount_20percent() {
        DiscountResponse res = discountService.calculateDiscount(request);
        Assertions.assertThat(res.getFinalPrice()).isEqualTo(72000);
        Assertions.assertThat(res.getMessage()).isEqualTo("success (20% applied)");
    }

    // UTCID02: Member + 85,500 -> rounded down
    @Test
    void member_discount_roundedDown() {
        request.setSeatPrice(85500);
        AppException e = assertThrows(AppException.class,
                () -> discountService.calculateDiscount(request));
        Assertions.assertThat(e.getErrorCode().getMessage()).isEqualTo("rounded down");
    }

    // UTCID03: Member + 91,250 -> rounded up
    @Test
    void member_discount_roundedUp() {
        request.setSeatPrice(91250);
        AppException e = assertThrows(AppException.class,
                () -> discountService.calculateDiscount(request));
        Assertions.assertThat(e.getErrorCode().getMessage()).isEqualTo("rounded up");
    }

    // UTCID04: Guest + 90,000 -> no discount
    @Test
    void guest_no_discount() {
        request.setCustomerType("Guest");
        request.setSeatPrice(90000);
        DiscountResponse res = discountService.calculateDiscount(request);
        Assertions.assertThat(res.getFinalPrice()).isEqualTo(90000);
        Assertions.assertThat(res.getMessage()).isEqualTo("no discount for guest");
    }

    // UTCID05: Member + 0 -> success
    @Test
    void member_zero_price() {
        request.setSeatPrice(0);
        DiscountResponse res = discountService.calculateDiscount(request);
        Assertions.assertThat(res.getFinalPrice()).isEqualTo(0);
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    // UTCID06: Member + 72,000 -> success
    @Test
    void member_72000_success() {
        request.setSeatPrice(72000);
        DiscountResponse res = discountService.calculateDiscount(request);
        Assertions.assertThat(res.getFinalPrice()).isEqualTo(72000);
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    // UTCID07: Member + 50,000 -> success
    @Test
    void member_50000_success() {
        request.setSeatPrice(50000);
        DiscountResponse res = discountService.calculateDiscount(request);
        Assertions.assertThat(res.getFinalPrice()).isEqualTo(72000);
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    // UTCID08: Guest + 90,000 (again boundary)
    @Test
    void guest_90000_boundary() {
        request.setCustomerType("Guest");
        request.setSeatPrice(90000);
        DiscountResponse res = discountService.calculateDiscount(request);
        Assertions.assertThat(res.getFinalPrice()).isEqualTo(90000);
        Assertions.assertThat(res.getMessage()).isEqualTo("no discount for guest");
    }
}