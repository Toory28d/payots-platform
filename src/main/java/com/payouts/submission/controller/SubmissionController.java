package com.payouts.submission.controller;

import com.payouts.submission.dto.ReviewRequest;
import com.payouts.submission.dto.SubmissionCreateRequest;
import com.payouts.submission.dto.SubmissionResponse;
import com.payouts.submission.dto.UserInfo;
import com.payouts.submission.entity.Submission;
import com.payouts.submission.security.CurrentUser;
import com.payouts.submission.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService service;

    public SubmissionController(SubmissionService service) {
        this.service = service;
    }

    @PostMapping({"", "/"})
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse createSubmission(@Valid @RequestBody SubmissionCreateRequest data,
                                                @CurrentUser UserInfo user) {
        Submission submission = service.createSubmission(data, user);
        return SubmissionResponse.from(submission);
    }

    @GetMapping({"", "/"})
    public List<SubmissionResponse> listSubmissions(@CurrentUser UserInfo user) {
        return service.listSubmissions(user).stream().map(SubmissionResponse::from).toList();
    }

    @GetMapping("/task/{taskId}/")
    public List<SubmissionResponse> listByTask(@PathVariable Long taskId, @CurrentUser UserInfo user) {
        return service.listByTask(taskId, user).stream().map(SubmissionResponse::from).toList();
    }

    @GetMapping("/{submissionId}/")
    public SubmissionResponse getSubmission(@PathVariable Long submissionId, @CurrentUser UserInfo user) {
        return SubmissionResponse.from(service.getSubmission(submissionId, user));
    }

    @PatchMapping("/{submissionId}/approve/")
    public SubmissionResponse approveSubmission(@PathVariable Long submissionId,
                                                 @RequestBody(required = false) ReviewRequest data,
                                                 @CurrentUser UserInfo user) {
        return SubmissionResponse.from(
                service.approve(submissionId, data != null ? data : new ReviewRequest(), user));
    }

    @PatchMapping("/{submissionId}/reject/")
    public SubmissionResponse rejectSubmission(@PathVariable Long submissionId,
                                                @RequestBody(required = false) ReviewRequest data,
                                                @CurrentUser UserInfo user) {
        return SubmissionResponse.from(
                service.reject(submissionId, data != null ? data : new ReviewRequest(), user));
    }
}
