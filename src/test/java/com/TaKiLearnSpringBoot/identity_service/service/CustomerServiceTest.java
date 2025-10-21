package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.CustomerRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.CustomerResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Customer;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.repository.CustomerRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@TestPropertySource("/test.properties")
class CustomerServiceTest {

    @Autowired
    private CustomerService customerService;

    @MockitoBean
    private CustomerRepository customerRepository;

    private CustomerRequest request;
    private Customer customer;

    @BeforeEach
    void setup() {
        request = CustomerRequest.builder()
                .name("TuanKiet")
                .phone("0979138420")
                .email("kiet@gmail.com")
                .build();

        customer = Customer.builder()
                .name("TuanKiet")
                .phone("0979138420")
                .email("kiet@gmail.com")
                .build();
    }

    @Test
    void validateCustomer_valid_success() {
        when(customerRepository.save(any())).thenReturn(customer);

        CustomerResponse res = customerService.validateCustomer(request);

        Assertions.assertThat(res.getResultCode()).isEqualTo(1);
        Assertions.assertThat(res.getMessage()).isEqualTo("success");
    }

    @Test
    void validateCustomer_nullName_fail() {
        request.setName(null);

        AppException e = assertThrows(AppException.class,
                () -> customerService.validateCustomer(request));

        Assertions.assertThat(e.getErrorCode().getMessage()).isEqualTo("Tên null");
    }

    @Test
    void validateCustomer_shortName_fail() {
        request.setName("A");

        AppException e = assertThrows(AppException.class,
                () -> customerService.validateCustomer(request));

        Assertions.assertThat(e.getErrorCode().getMessage()).isEqualTo("Tên ngắn");
    }

    @Test
    void validateCustomer_invalidEmail_fail() {
        request.setEmail("@abc");

        AppException e = assertThrows(AppException.class,
                () -> customerService.validateCustomer(request));

        Assertions.assertThat(e.getErrorCode().getMessage()).isEqualTo("Email sai định dạng");
    }

    @Test
    void validateCustomer_emptyEmail_fail() {
        request.setEmail("");

        AppException e = assertThrows(AppException.class,
                () -> customerService.validateCustomer(request));

        Assertions.assertThat(e.getErrorCode().getMessage()).isEqualTo("Email trống");
    }
}
