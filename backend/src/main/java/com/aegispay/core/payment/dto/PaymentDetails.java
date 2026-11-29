package com.aegispay.core.payment.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = PaymentDetails.UpiDetails.class, name = "UPI"),
        @JsonSubTypes.Type(value = PaymentDetails.CardDetails.class, name = "CARD"),
        @JsonSubTypes.Type(value = PaymentDetails.NetbankingDetails.class, name = "NETBANKING"),
        @JsonSubTypes.Type(value = PaymentDetails.WalletDetails.class, name = "WALLET")
})
public sealed interface PaymentDetails permits
        PaymentDetails.UpiDetails,
        PaymentDetails.CardDetails,
        PaymentDetails.NetbankingDetails,
        PaymentDetails.WalletDetails {

    record UpiDetails(
            @NotBlank(message = "UPI VPA is required")
            @Pattern(regexp = "^[a-zA-Z0-9._-]+@[a-zA-Z]+$", message = "Invalid UPI VPA format (e.g. user@okhdfcbank)")
            String vpa
    ) implements PaymentDetails {}

    record CardDetails(
            @NotBlank(message = "cardToken is required (generate via POST /api/v1/tokens/card)")
            @Pattern(regexp = "^tok_card_[a-zA-Z0-9]+$", message = "Invalid card token format")
            String cardToken
    ) implements PaymentDetails {}

    record NetbankingDetails(
            @NotBlank(message = "bankCode is required (e.g. HDFC, ICICI, SBI)")
            String bankCode
    ) implements PaymentDetails {}

    record WalletDetails(
            @NotBlank(message = "walletProvider is required (e.g. PAYTM, AMAZONPAY)")
            String walletProvider
    ) implements PaymentDetails {}
}