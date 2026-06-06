package com.quangtruong.techmart.mapper;

import com.quangtruong.techmart.dto.payment.PaymentResponse;
import com.quangtruong.techmart.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IPaymentMapper {

	@Mapping(target = "orderId", source = "order.id")
	PaymentResponse toPaymentResponse(Payment payment);
}
