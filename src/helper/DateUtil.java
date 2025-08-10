package helper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.sql.Timestamp;

public class DateUtil {
    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm");
    private static final DateTimeFormatter SHORT_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    
    public static String formatForDisplay(Timestamp timestamp) {
        if (timestamp == null) return "";
        return timestamp.toLocalDateTime().format(DISPLAY_FORMATTER);
    }
    
    public static String formatShort(Timestamp timestamp) {
        if (timestamp == null) return "";
        return timestamp.toLocalDateTime().format(SHORT_FORMATTER);
    }
    
    public static String formatDefault(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DEFAULT_FORMATTER);
    }
    
    public static Timestamp getCurrentTimestamp() {
        return new Timestamp(System.currentTimeMillis());
    }
    
    public static boolean isToday(Timestamp timestamp) {
        if (timestamp == null) return false;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime timestampDateTime = timestamp.toLocalDateTime();
        
        return now.toLocalDate().equals(timestampDateTime.toLocalDate());
    }
    
    public static boolean isThisWeek(Timestamp timestamp) {
        if (timestamp == null) return false;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime timestampDateTime = timestamp.toLocalDateTime();
        
        // Simple week check - within 7 days
        return timestampDateTime.isAfter(now.minusDays(7));
    }
}
