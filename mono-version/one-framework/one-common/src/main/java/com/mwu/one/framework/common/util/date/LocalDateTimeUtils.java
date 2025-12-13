
        package com.mwu.one.framework.common.util.date;

import com.mwu.one.framework.common.enums.DateIntervalEnum;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 时间工具类，用于 \`LocalDateTime\`
 */
public class LocalDateTimeUtils {

    /**
     * 空的 LocalDateTime 对象，主要用于 DB 唯一索引的默认值
     */
    public static final LocalDateTime EMPTY = buildTime(1970, 1, 1);

    // 对应 Hutool 中的 UTC_MS_WITH_XXX_OFFSET_PATTERN -> 例如: 2020-01-01T00:00:00.000+08:00
    public static final DateTimeFormatter UTC_MS_WITH_XXX_OFFSET_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");

    // 常用格式
    private static final DateTimeFormatter NORM_DATETIME_MINUTE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter NORM_DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter NORM_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter NORM_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter NORM_YEAR_FORMATTER = DateTimeFormatter.ofPattern("yyyy");

    /**
     * 尝试解析常见格式的时间字符串到 LocalDateTime
     */
    public static LocalDateTime parse(String time) {
        if (time == null) return null;
        String t = time.trim();
        // 尝试多种格式，尽量解析成功
        DateTimeFormatter[] tryFormats = new DateTimeFormatter[]{
                NORM_DATETIME_FORMATTER,
                NORM_DATE_FORMATTER,
                DateTimeFormatter.ISO_DATE_TIME,
                DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                UTC_MS_WITH_XXX_OFFSET_FORMATTER
        };
        for (DateTimeFormatter fmt : tryFormats) {
            try {
                if (fmt == NORM_DATE_FORMATTER) {
                    LocalDate d = LocalDate.parse(t, fmt);
                    return d.atStartOfDay();
                }
                // 解析为 LocalDateTime（部分格式会被接受）
                return LocalDateTime.parse(t, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }
        // 最后尝试以 ISO_INSTANT -> 转换为系统时区 LocalDateTime
        try {
            Instant inst = Instant.parse(t);
            return LocalDateTime.ofInstant(inst, ZoneId.systemDefault());
        } catch (DateTimeParseException ignored) {
        }
        throw new DateTimeParseException("无法解析的时间格式", time, 0);
    }

    public static LocalDateTime addTime(Duration duration) {
        return LocalDateTime.now().plus(duration);
    }

    public static LocalDateTime minusTime(Duration duration) {
        return LocalDateTime.now().minus(duration);
    }

    public static boolean beforeNow(LocalDateTime date) {
        return date.isBefore(LocalDateTime.now());
    }

    public static boolean afterNow(LocalDateTime date) {
        return date.isAfter(LocalDateTime.now());
    }

    public static LocalDateTime buildTime(int year, int month, int day) {
        return LocalDateTime.of(year, month, day, 0, 0, 0);
    }

    public static LocalDateTime[] buildBetweenTime(int year1, int month1, int day1,
                                                   int year2, int month2, int day2) {
        return new LocalDateTime[]{buildTime(year1, month1, day1), buildTime(year2, month2, day2)};
    }

    private static LocalDateTime fromTimestamp(Timestamp ts) {
        if (ts == null) return null;
        return ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private static boolean isIn(LocalDateTime target, LocalDateTime start, LocalDateTime end) {
        if (target == null || start == null || end == null) return false;
        return (!target.isBefore(start)) && (!target.isAfter(end));
    }

    public static boolean isBetween(LocalDateTime startTime, LocalDateTime endTime, Timestamp time) {
        if (startTime == null || endTime == null || time == null) {
            return false;
        }
        return isIn(fromTimestamp(time), startTime, endTime);
    }

    public static boolean isBetween(LocalDateTime startTime, LocalDateTime endTime, String time) {
        if (startTime == null || endTime == null || time == null) {
            return false;
        }
        return isIn(parse(time), startTime, endTime);
    }

    public static boolean isBetween(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }
        return isIn(LocalDateTime.now(), startTime, endTime);
    }

    public static boolean isBetween(String startTime, String endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }
        LocalDate nowDate = LocalDate.now();
        LocalTime s = LocalTime.parse(startTime);
        LocalTime e = LocalTime.parse(endTime);
        return isIn(LocalDateTime.now(),
                LocalDateTime.of(nowDate, s),
                LocalDateTime.of(nowDate, e));
    }

    private static boolean isOverlap(LocalDateTime s1, LocalDateTime e1, LocalDateTime s2, LocalDateTime e2) {
        if (s1 == null || e1 == null || s2 == null || e2 == null) return false;
        return s1.isBefore(e2) && s2.isBefore(e1);
    }

    public static boolean isOverlap(LocalTime startTime1, LocalTime endTime1, LocalTime startTime2, LocalTime endTime2) {
        LocalDate nowDate = LocalDate.now();
        return isOverlap(LocalDateTime.of(nowDate, startTime1), LocalDateTime.of(nowDate, endTime1),
                LocalDateTime.of(nowDate, startTime2), LocalDateTime.of(nowDate, endTime2));
    }

    public static LocalDateTime beginOfMonth(LocalDateTime date) {
        return date.with(TemporalAdjusters.firstDayOfMonth()).with(LocalTime.MIN);
    }

    public static LocalDateTime endOfMonth(LocalDateTime date) {
        return date.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
    }

    public static int getQuarterOfYear(LocalDateTime date) {
        return (date.getMonthValue() - 1) / 3 + 1;
    }

    public static Long between(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return ChronoUnit.DAYS.between(dateTime, LocalDateTime.now());
    }

    public static LocalDateTime getToday() {
        return beginOfDay(LocalDateTime.now());
    }

    public static LocalDateTime getYesterday() {
        return beginOfDay(LocalDateTime.now().minusDays(1));
    }

    public static LocalDateTime beginOfDay(LocalDateTime dt) {
        return dt.with(LocalTime.MIN);
    }

    public static LocalDateTime endOfDay(LocalDateTime dt) {
        return dt.with(LocalTime.MAX);
    }

    public static List<LocalDateTime[]> getDateRangeList(LocalDateTime startTime,
                                                         LocalDateTime endTime,
                                                         Integer interval) {
        // 1.1 找到枚举（项目中应存在 DateIntervalEnum）
        DateIntervalEnum intervalEnum = DateIntervalEnum.valueOf(interval);
        if (intervalEnum == null) {
            throw new IllegalArgumentException(String.format("interval(%d) 找不到对应的枚举", interval));
        }
        // 1.2 将时间对齐
        startTime = beginOfDay(startTime);
        endTime = endOfDay(endTime);

        List<LocalDateTime[]> timeRanges = new ArrayList<>();
        switch (intervalEnum) {
            case HOUR:
                while (startTime.isBefore(endTime)) {
                    LocalDateTime end = startTime.plusHours(1).minusNanos(1);
                    timeRanges.add(new LocalDateTime[]{startTime, end});
                    startTime = startTime.plusHours(1);
                }
                break;
            case DAY:
                while (startTime.isBefore(endTime)) {
                    LocalDateTime end = startTime.plusDays(1).minusNanos(1);
                    timeRanges.add(new LocalDateTime[]{startTime, end});
                    startTime = startTime.plusDays(1);
                }
                break;
            case WEEK:
                while (startTime.isBefore(endTime)) {
                    LocalDateTime endOfWeek = startTime.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).with(LocalTime.MAX);
                    timeRanges.add(new LocalDateTime[]{startTime, endOfWeek});
                    startTime = endOfWeek.plusNanos(1);
                }
                break;
            case MONTH:
                while (startTime.isBefore(endTime)) {
                    LocalDateTime endOfMonth = startTime.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
                    timeRanges.add(new LocalDateTime[]{startTime, endOfMonth});
                    startTime = endOfMonth.plusNanos(1);
                }
                break;
            case QUARTER:
                while (startTime.isBefore(endTime)) {
                    int q = getQuarterOfYear(startTime);
                    int endMonth = q * 3;
                    LocalDateTime quarterEnd = startTime.withMonth(endMonth).with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
                    timeRanges.add(new LocalDateTime[]{startTime, quarterEnd});
                    startTime = quarterEnd.plusNanos(1);
                }
                break;
            case YEAR:
                while (startTime.isBefore(endTime)) {
                    LocalDateTime endOfYear = startTime.with(TemporalAdjusters.lastDayOfYear()).with(LocalTime.MAX);
                    timeRanges.add(new LocalDateTime[]{startTime, endOfYear});
                    startTime = endOfYear.plusNanos(1);
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid interval: " + interval);
        }

        // 3. 兜底，最后一个时间，需要保持在 endTime 之前
        if (!timeRanges.isEmpty()) {
            LocalDateTime[] last = timeRanges.get(timeRanges.size() - 1);
            if (last != null) {
                last[1] = endTime;
            }
        }
        return timeRanges;
    }

    public static String formatDateRange(LocalDateTime startTime, LocalDateTime endTime, Integer interval) {
        DateIntervalEnum intervalEnum = DateIntervalEnum.valueOf(interval);
        if (intervalEnum == null) {
            throw new IllegalArgumentException(String.format("interval(%d) 找不到对应的枚举", interval));
        }
        switch (intervalEnum) {
            case HOUR:
                return startTime.format(NORM_DATETIME_MINUTE_FORMATTER);
            case DAY:
                return startTime.format(NORM_DATE_FORMATTER);
            case WEEK:
                int week = startTime.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
                return startTime.format(NORM_DATE_FORMATTER) + String.format("(第 %d 周)", week);
            case MONTH:
                return startTime.format(NORM_MONTH_FORMATTER);
            case QUARTER:
                return String.format("%d-Q%d", startTime.getYear(), getQuarterOfYear(startTime));
            case YEAR:
                return startTime.format(NORM_YEAR_FORMATTER);
            default:
                throw new IllegalArgumentException("Invalid interval: " + interval);
        }
    }

    public static Long toEpochSecond(LocalDateTime sourceDateTime) {
        Objects.requireNonNull(sourceDateTime, "sourceDateTime must not be null");
        return sourceDateTime.atZone(ZoneId.systemDefault()).toEpochSecond();
    }

    // 备注：DateIntervalEnum 应为项目内已有枚举类型，定义示例（若项目中不存在，可启用下面注释的枚举）
    /*
    public enum DateIntervalEnum {
        HOUR, DAY, WEEK, MONTH, QUARTER, YEAR;

        public static DateIntervalEnum valueOf(Integer v) {
            if (v == null) return null;
            DateIntervalEnum[] vals = values();
            if (v < 0 || v >= vals.length) return null;
            return vals[v];
        }
    }
    */
}
