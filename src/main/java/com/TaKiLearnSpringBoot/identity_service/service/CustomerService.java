package com.TaKiLearnSpringBoot.identity_service.service;


import com.TaKiLearnSpringBoot.identity_service.dto.request.CustomerRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.CustomerResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.Customer;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.exception.ErrorCode;
import com.TaKiLearnSpringBoot.identity_service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerResponse validateCustomer(CustomerRequest req) {
        if (req.getName() == null)
            throw new AppException(ErrorCode.NAME_NULL);
        if (req.getName().isEmpty())
            throw new AppException(ErrorCode.NAME_EMPTY);
        if (req.getName().length() < 2)
            throw new AppException(ErrorCode.NAME_SHORT);
        if (req.getName().contains(" "))
            throw new AppException(ErrorCode.WHITESPACE_ERROR);
        if (!Pattern.matches("^[\\p{L}\\s]+$", req.getName()))
            throw new AppException(ErrorCode.INVALID_NAME_CHAR);

        if (req.getEmail() == null || req.getEmail().isEmpty())
            throw new AppException(ErrorCode.EMAIL_EMPTY);
        if (!req.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            throw new AppException(ErrorCode.INVALID_EMAIL_FORMAT);

        Customer c = Customer.builder()
                .name(req.getName())
                .phone(req.getPhone())
                .email(req.getEmail())
                .build();

        customerRepository.save(c);

        return CustomerResponse.builder()
                .resultCode(1)
                .message("success")
                .build();
    }
}