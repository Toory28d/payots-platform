package com.payouts.payman.controller;

import com.payouts.payman.config.CurrentUser;
import com.payouts.payman.dto.PaymentCreateRequest;
import com.payouts.payman.dto.PaymentResponse;
import com.payouts.payman.dto.PaymentStatusUpdateRequest;
import com.payouts.payman.dto.UserInfo;
import com.payouts.payman.entity.Payment;
import com.payouts.payman.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping({"/", ""})
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse createPayment(@Valid @RequestBody PaymentCreateRequest data,
                                          @CurrentUser UserInfo user) {
        Payment payment = paymentService.createPayment(data, user);
        return PaymentResponse.from(payment);
    }

    @GetMapping({"/", ""})
    public List<PaymentResponse> listPayments(@CurrentUser UserInfo user) {
        return paymentService.listPayments(user).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @GetMapping({"/{paymentId}/", "/{paymentId}"})
    public PaymentResponse getPayment(@PathVariable Long paymentId, @CurrentUser UserInfo user) {
        Payment payment = paymentService.getPayment(paymentId, user);
        return PaymentResponse.from(payment);
    }

    @PatchMapping({"/{paymentId}/status/", "/{paymentId}/status"})
    public PaymentResponse updateStatus(@PathVariable Long paymentId,
                                         @Valid @RequestBody PaymentStatusUpdateRequest data,
                                         @CurrentUser UserInfo user) {
        Payment payment = paymentService.updateStatus(paymentId, data, user);
        return PaymentResponse.from(payment);
    }
}
