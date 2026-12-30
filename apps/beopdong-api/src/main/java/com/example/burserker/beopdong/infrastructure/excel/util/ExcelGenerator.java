package com.example.burserker.beopdong.infrastructure.excel.util;

import com.example.burserker.beopdong.domain.log.domain.Log;
import com.example.burserker.beopdong.domain.log.domain.VisitPurpose;
import com.example.burserker.beopdong.domain.user.domain.User;
import com.example.burserker.beopdong.domain.user.domain.enums.Gender;
import com.example.burserker.beopdong.domain.user.domain.enums.Route;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;

public final class ExcelGenerator {
    private ExcelGenerator() {}

    public static byte[] generateLogExcel(List<Log> logs, List<VisitPurpose> purposes, String label, boolean daily, long periodDays) throws IOException {
        try (Workbook book = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = book.createSheet(daily ? "일일 운영일지" : "기간 운영일지");
            Styles styles = new Styles(book);
            int lastRow = daily ? 36 : 19;
            grid(sheet, lastRow, 89, styles.blank);
            for (int c = 0; c <= 89; c++) sheet.setColumnWidth(c, 520);
            sheet.setColumnWidth(0, 900);
            sheet.setColumnWidth(1, 1800);
            for (int row = 0; row <= lastRow; row++) sheet.getRow(row).setHeightInPoints(20);
            sheet.getRow(0).setHeightInPoints(12);
            merge(sheet, 1, 3, 0, 72, "법동청소년문화센터  운 영 일 지", styles.title);
            merge(sheet, 1, 4, 74, 77, "결\n재", styles.header);
            merge(sheet, 1, 1, 78, 83, daily ? "작성자" : "담당", styles.header);
            merge(sheet, 1, 1, 84, 89, daily ? "담당" : "센터장", styles.header);
            merge(sheet, 2, 4, 78, 83, "", styles.body);
            merge(sheet, 2, 4, 84, 89, "", styles.body);
            merge(sheet, 5, 5, 2, 49, label, styles.caption);
            merge(sheet, 5, 5, 50, 89, daily ? "작성자 :" : "담당자 :", styles.captionLeft);
            if (daily) {
                merge(sheet, 6, 7, 0, 1, "근무\n현황", styles.header);
                merge(sheet, 6, 6, 2, 89, "· 총 (     ) 명", styles.left);
                merge(sheet, 7, 7, 2, 89, "", styles.body);
            }
            int top = daily ? 8 : 6;
            ReportStatistics stats = new ReportStatistics(logs, purposes);
            String period = label.contains("상반기") ? "상반기" : label.contains("하반기") ? "하반기" : "월간";
            renderStatistics(sheet, stats, top, daily ? "일계" : !"월간".equals(period) ? "누계" : "월계", styles);
            if (daily) renderDailyBlanks(sheet, 18, styles);
            else renderOperatingDays(sheet, 16, period, stats, periodDays, styles);
            sheet.setDisplayGridlines(false);
            setupPrint(book, sheet, 89, lastRow, !daily);
            book.write(out);
            return out.toByteArray();
        }
    }

    private static void renderStatistics(Sheet sheet, ReportStatistics stats, int top, String period, Styles s) {
        merge(sheet, top, top + 9, 0, 0, "이\n용\n현\n황", s.header);
        merge(sheet, top, top, 1, 1, "구분", s.header);
        merge(sheet, top + 1, top + 1, 1, 1, "성별", s.header);
        merge(sheet, top + 2, top + 2, 1, 1, period, s.header);
        merge(sheet, top + 3, top + 3, 1, 1, "대상별", s.small);
        merge(sheet, top + 4, top + 4, 1, 1, period, s.header);
        sheet.getRow(top).setHeightInPoints(37);
        sheet.getRow(top + 3).setHeightInPoints(19);
        for (var category : ReportStatistics.Category.values()) {
            int col = 2 + category.ordinal() * 8;
            merge(sheet, top, top, col, col + 7, category.label, s.header);
            for (int gender = 0; gender < 2; gender++) {
                int start = col + gender * 4;
                merge(sheet, top + 1, top + 1, start, start + 3, gender == 0 ? "남" : "여", s.header);
                long total = 0;
                for (int age = 0; age < 4; age++) {
                    long count = stats.counts[category.ordinal()][gender][age];
                    total += count;
                    set(sheet, top + 3, start + age, List.of("초", "중", "고", "성").get(age), s.small);
                    set(sheet, top + 4, start + age, count, s.small);
                }
                merge(sheet, top + 2, top + 2, start, start + 3, total, s.body);
            }
        }
        merge(sheet, top + 5, top + 5, 1, 44, "청소년 이용자 수", s.header);
        merge(sheet, top + 5, top + 5, 45, 89, "성인 이용자 수", s.header);
        renderSummary(sheet, stats, top + 6, false, s);
        renderSummary(sheet, stats, top + 6, true, s);
        merge(sheet, top + 9, top + 9, 1, 17, "전체 이용자 수", s.header);
        merge(sheet, top + 9, top + 9, 18, 27, stats.logs.size(), s.body);
        merge(sheet, top + 9, top + 9, 28, 44, "청소년 이용자 수", s.header);
        merge(sheet, top + 9, top + 9, 45, 54, stats.youth, s.body);
        merge(sheet, top + 9, top + 9, 55, 78, "성인 이용자 수", s.header);
        merge(sheet, top + 9, top + 9, 79, 89, stats.adults, s.body);
    }

    private static void renderSummary(Sheet sheet, ReportStatistics stats, int row, boolean adult, Styles s) {
        int start = adult ? 45 : 1;
        int end = adult ? 89 : 44;
        int subtotalEnd = start + (adult ? 2 : 3);
        merge(sheet, row, row + 1, start, subtotalEnd, "소계", s.header);
        merge(sheet, row + 2, row + 2, start, subtotalEnd, adult ? stats.adults : stats.youth, s.body);
        String[] labels = adult ? new String[]{"청운위", "동아리", "활동", "방카이용", "근로, 자원봉사", "자유이용 및 기타"}
                : new String[]{"청운위", "동아리", "활동", "방카이용", "자유이용"};
        int offset = subtotalEnd + 1;
        for (int group = 0; group < labels.length; group++) {
            int left = offset + group * (end - offset + 1) / labels.length;
            int right = offset + (group + 1) * (end - offset + 1) / labels.length - 1;
            int middle = (left + right) / 2;
            merge(sheet, row, row, left, right, labels[group], s.small);
            merge(sheet, row + 1, row + 1, left, middle, "남", s.header);
            merge(sheet, row + 1, row + 1, middle + 1, right, "여", s.header);
            merge(sheet, row + 2, row + 2, left, middle, stats.summaryCount(adult, group, 0), s.body);
            merge(sheet, row + 2, row + 2, middle + 1, right, stats.summaryCount(adult, group, 1), s.body);
        }
    }

    private static void renderDailyBlanks(Sheet sheet, int row, Styles s) {
        section(sheet, row, 5, "프로\n그램", new String[]{"활동명", "담당/지원교사", "시간", "참여 인원"}, s);
        section(sheet, row + 6, 5, "근로\n장학생\n및\n자원\n봉사", new String[]{"이름", "학교(과) 학년 - 반", "시간", "활동 내용"}, s);
        section(sheet, row + 12, 3, "기타", new String[]{"방문 목적", "시간", "인원"}, s);
        merge(sheet, row + 16, row + 18, 0, 1, "비고", s.header);
        merge(sheet, row + 16, row + 18, 2, 89, "", s.body);
    }

    private static void section(Sheet sheet, int row, int height, String title, String[] headers, Styles s) {
        merge(sheet, row, row + height, 0, 1, title, s.header);
        int[] edges = headers.length == 4 ? new int[]{2, 24, 48, 78, 90} : new int[]{2, 48, 78, 90};
        for (int i = 0; i < headers.length; i++) {
            merge(sheet, row, row, edges[i], edges[i + 1] - 1, headers[i], s.header);
            for (int j = 1; j <= height; j++) merge(sheet, row + j, row + j, edges[i], edges[i + 1] - 1, "", s.body);
        }
    }

    private static void renderOperatingDays(Sheet sheet, int row, String period, ReportStatistics stats, long periodDays, Styles s) {
        for (int i = 0; i < 2; i++) {
            String suffix = i == 0 ? "(방카 포함)" : "(방카 미포함)";
            long operatingDays = stats.operatingDays(i == 0);
            merge(sheet, row + i * 2, row + i * 2 + 1, 1, 18, period + " 시설운영일수\n" + suffix, s.header);
            merge(sheet, row + i * 2, row + i * 2 + 1, 19, 26, operatingDays, s.body);
            merge(sheet, row + i * 2, row + i * 2 + 1, 27, 44, period + " 시설휴무일수\n" + suffix, s.header);
            merge(sheet, row + i * 2, row + i * 2 + 1, 45, 52, periodDays - operatingDays, s.body);
        }
        merge(sheet, row, row + 3, 53, 68, period + " 시설운영일수", s.header);
        merge(sheet, row, row + 3, 69, 73, stats.operatingDays(false), s.body);
        merge(sheet, row, row + 3, 74, 84, period + " 시설휴무일수", s.header);
        merge(sheet, row, row + 3, 85, 89, periodDays - stats.operatingDays(false), s.body);
    }

    public static byte[] generateUserExcel(List<User> users, String title) throws IOException {
        try (Workbook book = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = book.createSheet("회원 정보");
            Styles s = new Styles(book);
            String[] headers = {"이름", "학교", "학년", "성별", "생년월일", "전화번호", "주소", "문화센터를 알게된 경로", "방문횟수", "신청일"};
            grid(sheet, users.size() + 2, 9, s.blank);
            merge(sheet, 0, 0, 0, 9, title, s.title);
            sheet.getRow(0).setHeightInPoints(30);
            int[] widths = {14, 24, 8, 8, 14, 17, 45, 36, 12, 14};
            for (int c = 0; c < headers.length; c++) {
                sheet.setColumnWidth(c, widths[c] * 256);
                set(sheet, 2, c, headers[c], s.header);
            }
            int row = 3;
            for (User user : users) {
                String route = user.getRoute() == null ? "" : user.getRoute().getLabel();
                if (user.getRoute() == Route.OTHER && user.getRouteDetail() != null && !user.getRouteDetail().isBlank()) route += " (" + user.getRouteDetail() + ")";
                Object[] values = {user.getName(), user.getSchool(), user.getGrade() == 0 ? "" : user.getGrade(), user.getGender() == Gender.MAN ? "남" : "여",
                        user.getBirthYMD(), user.getPhone(), user.getAddress(), route, user.getVisitCount(), user.getApplyDate()};
                for (int c = 0; c < values.length; c++) set(sheet, row, c, values[c], c == 4 || c == 9 ? s.date : c == 5 ? s.text : s.body);
                sheet.getRow(row++).setHeightInPoints(30);
            }
            sheet.getRow(2).setHeightInPoints(30);
            sheet.createFreezePane(0, 3);
            sheet.setAutoFilter(new CellRangeAddress(2, Math.max(2, row - 1), 0, 9));
            sheet.setRepeatingRows(new CellRangeAddress(0, 2, -1, -1));
            sheet.setDisplayGridlines(false);
            setupPrint(book, sheet, 9, Math.max(2, row - 1), true);
            sheet.getPrintSetup().setFitHeight((short) 0);
            book.write(out);
            return out.toByteArray();
        }
    }

    private static void grid(Sheet sheet, int lastRow, int lastCol, CellStyle style) {
        for (int r = 0; r <= lastRow; r++) {
            Row row = sheet.createRow(r);
            for (int c = 0; c <= lastCol; c++) row.createCell(c).setCellStyle(style);
        }
    }

    private static void set(Sheet sheet, int row, int col, Object value, CellStyle style) {
        Cell cell = sheet.getRow(row).getCell(col);
        cell.setCellStyle(style);
        if (value instanceof Number number) cell.setCellValue(number.doubleValue());
        else if (value instanceof LocalDate date) cell.setCellValue(date);
        else if (value == null || value.toString().isEmpty()) cell.setBlank();
        else cell.setCellValue(value.toString());
    }

    private static void merge(Sheet sheet, int r1, int r2, int c1, int c2, Object value, CellStyle style) {
        for (int r = r1; r <= r2; r++) for (int c = c1; c <= c2; c++) sheet.getRow(r).getCell(c).setCellStyle(style);
        if (r1 != r2 || c1 != c2) sheet.addMergedRegion(new CellRangeAddress(r1, r2, c1, c2));
        set(sheet, r1, c1, value, style);
    }

    private static void setupPrint(Workbook book, Sheet sheet, int lastCol, int lastRow, boolean landscape) {
        sheet.getPrintSetup().setPaperSize(PrintSetup.A4_PAPERSIZE);
        sheet.getPrintSetup().setLandscape(landscape);
        sheet.getPrintSetup().setFitWidth((short) 1);
        sheet.getPrintSetup().setFitHeight((short) 1);
        sheet.setFitToPage(true);
        sheet.setHorizontallyCenter(true);
        sheet.setMargin(PageMargin.LEFT, 0.2);
        sheet.setMargin(PageMargin.RIGHT, 0.2);
        sheet.setMargin(PageMargin.TOP, 0.25);
        sheet.setMargin(PageMargin.BOTTOM, 0.25);
        book.setPrintArea(book.getSheetIndex(sheet), 0, lastCol, 0, lastRow);
    }

    static final class ReportStatistics {
        enum Category {
            INTERNET("멀티\n인터넷부스", "인터넷"), PING("포켓볼\n탁구부스", "탁구"),
            BOARD("보드게임", "보드게임"), REST("휴식", "휴식"),
            SING("라라방\n(노래방)", "노래방"), AFTER_SCHOOL("슬기방(방카)", "방카", "방과후아카데미"),
            COMMITTEE("청운위", "청운위", "특별청운위"), CLUB("동아리", "동아리"),
            ACTIVITY("활동", "활동"), VOLUNTEER("근로장학생\n자원봉사", "근로장학생", "자원봉사"),
            OTHER("기타", "기타(노인일자리)", "기타");

            final String label;
            final List<String> names;
            Category(String label, String... names) {
                this.label = label;
                this.names = Arrays.asList(names);
            }
            static Category from(String name) {
                return Arrays.stream(values()).filter(c -> c.names.contains(name)).findFirst().orElse(null);
            }
        }

        final long[][][] counts = new long[Category.values().length][2][4];
        final Map<Long, Set<Category>> selected = new HashMap<>();
        final List<Log> logs;
        final long youth;
        final long adults;

        ReportStatistics(List<Log> source, List<VisitPurpose> purposes) {
            // 재입장은 별도 방문이다. 삭제된 방문을 제외하고 방명록 ID 단위로 집계한다.
            Map<Long, Log> visits = new LinkedHashMap<>();
            for (Log log : source) if (!log.isDeleted()) visits.put(log.getId(), log);
            logs = List.copyOf(visits.values());
            Map<Long, Category> categoriesById = new HashMap<>();
            for (VisitPurpose visit : purposes) {
                if (!visits.containsKey(visit.getLog().getId())) continue;
                Long purposeId = visit.getPurpose().getId();
                Category category = categoriesById.computeIfAbsent(purposeId,
                        id -> Category.from(visit.getPurpose().getPurposeName()));
                if (category != null) selected.computeIfAbsent(visit.getLog().getId(), id -> EnumSet.noneOf(Category.class)).add(category);
            }
            for (Log log : logs) {
                Set<Category> categories = selected.computeIfAbsent(log.getId(), id -> EnumSet.noneOf(Category.class));
                // 일반 성인 직접 체크인은 age가 null. 수기 성인은 나이가 있고 회원 연결이 없다.
                if (log.getUser() == null && log.getAge() != null && log.getAge() >= 20) categories.add(Category.COMMITTEE);
                if (log.getGender() == null) continue;
                int gender = log.getGender() == Gender.MAN ? 0 : 1;
                int ageGroup = ageGroup(log.getAge());
                for (Category category : categories) counts[category.ordinal()][gender][ageGroup]++;
            }
            adults = logs.stream().filter(log -> ageGroup(log.getAge()) == 3).count();
            youth = logs.size() - adults;
        }

        long summaryCount(boolean adult, int group, int gender) {
            Set<Category> categories = switch (group) {
                case 0 -> EnumSet.of(Category.COMMITTEE);
                case 1 -> EnumSet.of(Category.CLUB);
                case 2 -> EnumSet.of(Category.ACTIVITY);
                case 3 -> EnumSet.of(Category.AFTER_SCHOOL);
                case 4 -> adult ? EnumSet.of(Category.VOLUNTEER) : freeCategories();
                default -> freeCategories();
            };
            Gender sex = gender == 0 ? Gender.MAN : Gender.WOMAN;
            // 분류 간에는 중복 집계하되, 같은 분류의 여러 시설은 방문당 한 번만 센다.
            // 휴식은 자동 선택되므로 동아리·방카 방문도 자유이용에 함께 포함될 수 있다.
            return logs.stream()
                    .filter(log -> (ageGroup(log.getAge()) == 3) == adult && log.getGender() == sex)
                    .filter(log -> selected.get(log.getId()).stream().anyMatch(categories::contains))
                    .count();
        }

        private static Set<Category> freeCategories() {
            return EnumSet.of(Category.INTERNET, Category.PING, Category.BOARD,
                    Category.REST, Category.SING, Category.OTHER);
        }

        long operatingDays(boolean includeAfterSchool) {
            return logs.stream()
                    .filter(log -> includeAfterSchool || !selected.get(log.getId()).contains(Category.AFTER_SCHOOL))
                    .map(log -> log.getVisitAt().toLocalDate())
                    .distinct()
                    .count();
        }

        static int ageGroup(Integer age) {
            return age == null || age >= 20 ? 3 : age <= 13 ? 0 : age <= 16 ? 1 : 2;
        }
    }

    private static final class Styles {
        final CellStyle body;
        final CellStyle blank;
        final CellStyle header;
        final CellStyle caption;
        final CellStyle captionLeft;
        final CellStyle left;
        final CellStyle title;
        final CellStyle small;
        final CellStyle date;
        final CellStyle text;
        Styles(Workbook book) {
            body = book.createCellStyle();
            body.setAlignment(HorizontalAlignment.CENTER);
            body.setVerticalAlignment(VerticalAlignment.CENTER);
            body.setWrapText(true);
            body.setBorderTop(BorderStyle.THIN);
            body.setBorderBottom(BorderStyle.THIN);
            body.setBorderLeft(BorderStyle.THIN);
            body.setBorderRight(BorderStyle.THIN);
            Font font = book.createFont(); font.setFontName("맑은 고딕"); font.setFontHeightInPoints((short) 10); body.setFont(font);
            blank = book.createCellStyle(); blank.cloneStyleFrom(body);
            blank.setBorderTop(BorderStyle.NONE); blank.setBorderBottom(BorderStyle.NONE); blank.setBorderLeft(BorderStyle.NONE); blank.setBorderRight(BorderStyle.NONE);
            header = book.createCellStyle(); header.cloneStyleFrom(body);
            Font bold = book.createFont(); bold.setFontName("맑은 고딕"); bold.setFontHeightInPoints((short) 10); bold.setBold(true); header.setFont(bold);
            caption = book.createCellStyle(); caption.cloneStyleFrom(blank); caption.setFont(bold);
            captionLeft = book.createCellStyle(); captionLeft.cloneStyleFrom(blank); captionLeft.setAlignment(HorizontalAlignment.LEFT);
            left = book.createCellStyle(); left.cloneStyleFrom(body); left.setAlignment(HorizontalAlignment.LEFT);
            title = book.createCellStyle(); title.cloneStyleFrom(header);
            title.setBorderTop(BorderStyle.NONE); title.setBorderBottom(BorderStyle.NONE); title.setBorderLeft(BorderStyle.NONE); title.setBorderRight(BorderStyle.NONE);
            Font big = book.createFont(); big.setFontName("맑은 고딕"); big.setFontHeightInPoints((short) 20); big.setBold(true); title.setFont(big);
            small = book.createCellStyle(); small.cloneStyleFrom(body);
            Font tiny = book.createFont(); tiny.setFontName("맑은 고딕"); tiny.setFontHeightInPoints((short) 8); small.setFont(tiny);
            text = book.createCellStyle(); text.cloneStyleFrom(body); text.setDataFormat(book.createDataFormat().getFormat("@"));
            date = book.createCellStyle(); date.cloneStyleFrom(body); date.setDataFormat(book.createDataFormat().getFormat("yyyy-mm-dd"));
        }
    }
}
