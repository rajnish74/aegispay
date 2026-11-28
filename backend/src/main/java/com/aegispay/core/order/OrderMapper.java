package com.aegispay.core.order;

import com.aegispay.core.order.dto.OrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "merchant.id", target = "merchantId")
    OrderResponse toResponse(Order order);
}