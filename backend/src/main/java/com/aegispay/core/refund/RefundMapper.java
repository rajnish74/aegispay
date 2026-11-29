package com.aegispay.core.refund;

import com.aegispay.core.refund.dto.RefundResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RefundMapper {

    @Mapping(source = "payment.id", target = "paymentId")
    @Mapping(source = "merchant.id", target = "merchantId")
    RefundResponse toResponse(Refund refund);
}