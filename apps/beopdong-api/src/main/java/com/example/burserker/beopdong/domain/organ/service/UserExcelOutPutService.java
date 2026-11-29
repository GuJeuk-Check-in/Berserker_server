package com.example.burserker.beopdong.domain.organ.service;

import com.example.burserker.beopdong.domain.user.domain.repository.UserRepository;
import com.example.burserker.beopdong.infrastructure.excel.exception.ExcelGenerationException;
import com.example.burserker.beopdong.infrastructure.excel.exception.InvalidDateException;
import com.example.burserker.beopdong.infrastructure.excel.util.ExcelGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class UserExcelOutPutService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> execute(String yearMonth) {
        YearMonth month;
        try {
            if (!yearMonth.matches("[0-9]{4}-[0-9]{2}")) throw InvalidDateException.EXCEPTION;
            month = YearMonth.parse(yearMonth);
            if (month.getYear() < 1) throw InvalidDateException.EXCEPTION;
        } catch (DateTimeException e) {
            throw InvalidDateException.EXCEPTION;
        }
        var users = userRepository.findAllByApplyDateBeforeOrderByIdAsc(month.plusMonths(1).atDay(1));
        String title = "%d년 %d월 회원 목록".formatted(month.getYear(), month.getMonthValue());
        try {
            return download(ExcelGenerator.generateUserExcel(users, title), title + ".xlsx");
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
