package com.example.burserker.beopdong.domain.organ.service;

import com.example.burserker.beopdong.domain.log.domain.repository.LogRepository;
import com.example.burserker.beopdong.domain.log.domain.repository.VisitPurposeRepository;
import com.example.burserker.beopdong.infrastructure.excel.exception.ExcelGenerationException;
import com.example.burserker.beopdong.infrastructure.excel.exception.InvalidDateException;
import com.example.burserker.beopdong.infrastructure.excel.util.ExcelGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class MonthlyLogExcelOutPutService {
    private final LogRepository logRepository;
    private final VisitPurposeRepository visitPurposeRepository;

    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> execute(String value) {
        try {
            if (!value.matches("[0-9]{4}-[0-9]{2}")) throw InvalidDateException.EXCEPTION;
            YearMonth month = YearMonth.parse(value);
            if (month.getYear() < 1) throw InvalidDateException.EXCEPTION;
            String label = "%d년 %d월 월계".formatted(month.getYear(), month.getMonthValue());
            return generate(month.atDay(1), month.plusMonths(1).atDay(1), label,
                    "%d년 %d월 방명록.xlsx".formatted(month.getYear(), month.getMonthValue()), false);
        } catch (DateTimeException e) {
            throw InvalidDateException.EXCEPTION;
        }
    }

    private ResponseEntity<byte[]> generate(LocalDate start, LocalDate end, String label, String filename, boolean daily) {
        var logs = logRepository.findExcelLogs(start.atStartOfDay(), end.atStartOfDay());
        var purposes = visitPurposeRepository.findExcelPurposes(start.atStartOfDay(), end.atStartOfDay());
        try {
            return download(ExcelGenerator.generateLogExcel(logs, purposes, label, daily, java.time.temporal.ChronoUnit.DAYS.between(start, end)), filename);
        } catch (IOException e) {
            throw ExcelGenerationException.EXCEPTION;
        }
    }

    private ResponseEntity<byte[]> download(byte[] bytes, String filename) {
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .body(bytes);
    }
}
