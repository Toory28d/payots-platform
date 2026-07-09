package com.payouts.payman.service;

import com.payouts.payman.dto.PaymentCreateRequest;
import com.payouts.payman.dto.PaymentStatusUpdateRequest;
import com.payouts.payman.dto.UserInfo;
import com.payouts.payman.entity.Payment;
import com.payouts.payman.entity.PaymentStatus;
import com.payouts.payman.exception.ApiException;
import com.payouts.payman.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.Year;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Payment createPayment(PaymentCreateRequest data, UserInfo user) {
        if (!user.isAdmin()) {
            throw ApiException.forbidden("Only admins can create payments");
        }
        if (user.company() == null) {
            throw ApiException.badRequest("Admin must belong to a company");
        }

        int year = Year.now(ZoneOffset.UTC).getValue();
        long seq = repository.countByCompanyIdAndYear(user.company(), year) + 1;
        String paymentNumber = String.format("PAY%d-%d-%04d", user.company(), year, seq);

        Payment payment = new Payment();
        payment.setPaymentNumber(paymentNumber);
        payment.setContractId(data.contractId());
        payment.setTaskId(data.taskId());
        payment.setSubmissionId(data.submissionId());
        payment.setContractorId(data.contractorId());
        payment.setCompanyId(user.company());
        payment.setAmount(data.amount());
        payment.setStatus(PaymentStatus.pending);
        payment.setNotes(data.notes());

        return repository.save(payment);
    }

    public Payment getPayment(Long paymentId, UserInfo user) {
        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> ApiException.notFound("Payment not found"));
        checkAccess(payment, user);
        return payment;
    }

    public List<Payment> listPayments(UserInfo user) {
        if (user.isAdmin() && user.company() != null) {
            return repository.findByCompanyIdOrderByCreatedAtDesc(user.company());
        }
        return repository.findByContractorIdOrderByCreatedAtDesc(user.id());
    }

    @Transactional
    public Payment updateStatus(Long paymentId, PaymentStatusUpdateRequest data, UserInfo user) {
        if (!user.isAdmin()) {
            throw ApiException.forbidden("Only admins can update payment status");
        }

        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> ApiException.notFound("Payment not found"));

        if (!payment.getCompanyId().equals(user.company())) {
            throw ApiException.notFound("Payment not found");
        }

        PaymentStatus nextStatus = PaymentStatus.valueOf(data.status());

        if (!payment.canTransitionTo(nextStatus)) {
            String allowed = payment.getStatus().allowedTransitions().stream()
                    .map(Enum::name)
                    .collect(Collectors.joining(", ", "[", "]"));
            throw ApiException.badRequest(
                    "Cannot transition from '" + payment.getStatus().name() + "' to '"
                            + data.status() + "'. Allowed: " + allowed);
        }

        payment.setStatus(nextStatus);
        if (data.notes() != null) {
            payment.setNotes(data.notes());
        }
        if (nextStatus == PaymentStatus.paid) {
            payment.setPaidAt(OffsetDateTime.now(ZoneOffset.UTC));
        }

        return repository.save(payment);
    }

    private void checkAccess(Payment payment, UserInfo user) {
        if (user.isAdmin()) {
            if (!payment.getCompanyId().equals(user.company())) {
                throw ApiException.notFound("Payment not found");
            }
        } else {
            if (!payment.getContractorId().equals(user.id())) {
                throw ApiException.notFound("Payment not found");
            }
        }
    }
}
