package org.isln.bank.ui.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

@Service
public class DataConverter {
    private final ZoneId zone;

    public DataConverter() {
        this.zone = ZoneId.of("Europe/Moscow");
    }

    public DataConverter(ZoneId zone) {
        this.zone = zone;
    }

    public LocalDate toLocalDate(Long epochMillis) {
        if (epochMillis == null) {
            return null;
        }
        return LocalDate.ofInstant(Instant.ofEpochMilli(epochMillis), zone);
    }

    public Long toEpochMillis(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.atStartOfDay(zone).toInstant().toEpochMilli();
    }

    public String format(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DateTimeFormatter.ISO_DATE);
    }

    public String format(Long epochMillis) {
        if (epochMillis == null) {
            return null;
        }
        return format(toLocalDate(epochMillis));
    }
}
