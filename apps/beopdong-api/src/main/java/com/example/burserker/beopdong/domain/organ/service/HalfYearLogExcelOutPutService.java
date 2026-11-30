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

@Service
@RequiredArgsConstructor
public class HalfYearLogExcelOutPutService {
    private final LogRepository logRepository;
    private final VisitPurposeRepository visitPurposeRepository;

    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> execute(String value) {
        try {
            if (!value.matches("[0-9]{4}")) throw InvalidDateException.EXCEPTION;
            int year = Integer.parseInt(value);
            if (year < 1) throw InvalidDateException.EXCEPTION;
            return generate(LocalDate.of(year, 1, 1), LocalDate.of(year, 7, 1),
                    year + "년 상반기 통계", year + "년 상반기 방명록.xlsx", false);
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
