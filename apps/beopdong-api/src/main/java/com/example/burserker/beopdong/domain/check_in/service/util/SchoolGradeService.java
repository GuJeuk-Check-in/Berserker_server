package com.example.burserker.beopdong.domain.check_in.service.util;

import com.example.burserker.beopdong.domain.user.domain.enums.SchoolType;
import com.example.burserker.beopdong.global.error.exception.BeopdongException;
import com.example.burserker.beopdong.global.error.exception.ErrorCode;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class SchoolGradeService {

    public SchoolInfo resolveSchool(SchoolType schoolType, String school, Integer grade, LocalDate birthYMD) {
        // 기존 방문 나이 계산과 동일한 한국 시간 기준 연도 나이를 사용한다.
        int age = LocalDate.now(ZoneId.of("Asia/Seoul")).getYear() - birthYMD.getYear() + 1;
        if (age < 8) {
            return new SchoolInfo("미취학", 0);
        }
        if (schoolType == SchoolType.UNENROLLED) {
            return new SchoolInfo("미재학", 0);
        }
        if (schoolType == null) {
            throw new BeopdongException(ErrorCode.BAD_REQUEST, "학교를 검색하여 선택해주세요.");
        }
        if (school == null || school.isBlank()) {
            throw new BeopdongException(ErrorCode.BAD_REQUEST, "학교를 선택해주세요.");
        }
        return new SchoolInfo(school, validateGrade(schoolType, grade));
    }

    private int validateGrade(SchoolType schoolType, Integer grade) {
        if (schoolType == SchoolType.SPECIAL && (grade == null || grade == 0)) {
            return 0;
        }
        int maxGrade = switch (schoolType) {
            case ELEMENTARY, SPECIAL -> 6;
            case MIDDLE, HIGH -> 3;
            default -> 0;
        };
        if (maxGrade == 0 || grade == null || grade < 1 || grade > maxGrade) {
            throw new BeopdongException(ErrorCode.SIGN_UP_GRADE_INVALID);
        }
        return grade;
    }

    public record SchoolInfo(String school, int grade) {
    }
}
