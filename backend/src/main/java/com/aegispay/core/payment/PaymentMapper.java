package com.aegispay.core.payment;

import com.aegispay.core.payment.dto.PaymentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(source = "order.id", target = "orderId")
    @Mapping(source = "merchant.id", target = "merchantId")
    PaymentResponse toResponse(Payment payment);
}