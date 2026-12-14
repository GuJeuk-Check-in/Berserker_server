package com.example.burserker.beopdong.domain.organ.presentation;

import com.example.burserker.beopdong.domain.organ.presentation.dto.request.ChangePasswordRequest;
import com.example.burserker.beopdong.domain.organ.presentation.dto.request.LoginOrganRequest;
import com.example.burserker.beopdong.domain.organ.presentation.dto.response.TokenResponse;
import com.example.burserker.beopdong.domain.organ.service.auth.ChangePasswordService;
import com.example.burserker.beopdong.domain.organ.service.auth.LoginOrganService;
import com.example.burserker.beopdong.domain.organ.service.auth.ReissueService;
import com.example.burserker.beopdong.domain.organ.presentation.dto.response.UsageStatusResponse;
import com.example.burserker.beopdong.domain.organ.service.QueryUsageStatusService;
import com.example.burserker.beopdong.domain.organ.service.DailyLogExcelOutPutService;
import com.example.burserker.beopdong.domain.organ.service.MonthlyLogExcelOutPutService;
import com.example.burserker.beopdong.domain.organ.service.HalfYearLogExcelOutPutService;
import com.example.burserker.beopdong.domain.organ.service.UserExcelOutPutService;
import com.example.burserker.beopdong.domain.organ.presentation.dto.response.CompletedUsagePageResponse;
import com.example.burserker.beopdong.domain.organ.service.QueryCompletedUsageService;
import com.example.burserker.beopdong.domain.organ.service.QueryCompletedUsageDetailService;
import com.example.burserker.beopdong.domain.organ.service.DeleteCompletedUsageService;
import com.example.burserker.beopdong.domain.organ.presentation.dto.response.CompletedUsageDetailResponse;
import com.example.burserker.beopdong.domain.organ.presentation.dto.request.UpdateCompletedUsageRequest;
import com.example.burserker.beopdong.domain.organ.service.UpdateCompletedUsageService;
import com.example.burserker.beopdong.global.error.ErrorResponse;
import com.example.burserker.beopdong.global.error.exception.ErrorCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.example.burserker.beopdong.domain.organ.service.EndPurposeUsageService;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/organ")
public class OrganController {
    private final LoginOrganService loginOrganService;
    private final ReissueService reissueService;
    private final ChangePasswordService changePasswordService;
    private final QueryUsageStatusService queryUsageStatusService;
    private final QueryCompletedUsageService queryCompletedUsageService;
    private final QueryCompletedUsageDetailService queryCompletedUsageDetailService;
    private final DeleteCompletedUsageService deleteCompletedUsageService;
    private final UpdateCompletedUsageService updateCompletedUsageService;
    private final EndPurposeUsageService endPurposeUsageService;
    private final DailyLogExcelOutPutService dailyLogExcelOutPutService;
    private final MonthlyLogExcelOutPutService monthlyLogExcelOutPutService;
    private final HalfYearLogExcelOutPutService halfYearLogExcelOutPutService;
    private final UserExcelOutPutService userExcelOutPutService;

    @PostMapping
    public TokenResponse login(@RequestBody @Valid LoginOrganRequest request) {
        return loginOrganService.execute(request);
    }

    @PatchMapping("/re-issue")
    public TokenResponse reissue(Authentication authentication) {
        return reissueService.execute(authentication);
    }

    @PatchMapping
    public void changeOrgan(
            @RequestBody @Valid ChangePasswordRequest request
    ) {
        changePasswordService.execute(request);
    }

    @GetMapping("/purpose")
    public UsageStatusResponse queryUsageStatus() {
        return queryUsageStatusService.execute();
    }

    @GetMapping("/purpose/completed")
    public CompletedUsagePageResponse queryCompletedUsages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) Long purpose
    ) {
        return queryCompletedUsageService.execute(page, size, purpose);
    }

    @GetMapping("/purpose/{id}")
    public CompletedUsageDetailResponse queryCompletedUsageDetail(@PathVariable Long id) {
        return queryCompletedUsageDetailService.execute(id);
    }

    @DeleteMapping("/purpose/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCompletedUsage(@PathVariable Long id) {
        deleteCompletedUsageService.execute(id);
    }

    @PutMapping("/purpose/{id}")
    public void updateCompletedUsage(@PathVariable Long id, @RequestBody @Valid UpdateCompletedUsageRequest request) {
        updateCompletedUsageService.execute(id, request);
    }

    @PatchMapping("/purpose/{usageId}/end")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void endPurposeUsage(@PathVariable Long usageId) {
        endPurposeUsageService.execute(usageId);
    }

    @GetMapping("/excel/log/{yearMonthDay}")
    public ResponseEntity<byte[]> exportDayExcel(@PathVariable String yearMonthDay) {
        return dailyLogExcelOutPutService.execute(yearMonthDay);
    }

    @GetMapping("/excel/log/month/{yearMonth}")
    public ResponseEntity<byte[]> exportMonthExcel(@PathVariable String yearMonth) {
        return monthlyLogExcelOutPutService.execute(yearMonth);
    }

    @GetMapping("/excel/log/half/{year}")
    public ResponseEntity<byte[]> exportHalfExcel(
            @PathVariable String year,
            @RequestParam(defaultValue = "1") String half
    ) {
        return halfYearLogExcelOutPutService.execute(year, half);
    }

    @GetMapping("/excel/user/{yearMonth}")
    public ResponseEntity<byte[]> exportUserExcel(@PathVariable String yearMonth) {
        return userExcelOutPutService.execute(yearMonth);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleInvalidParameter(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(ErrorCode.BAD_REQUEST, "필수 입력 항목을 기재해주세요."));
    }
}
