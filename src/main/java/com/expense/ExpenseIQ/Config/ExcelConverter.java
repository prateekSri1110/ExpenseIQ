package com.expense.ExpenseIQ.Config;

import com.expense.ExpenseIQ.Service.InvalidTransactionCsvException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class ExcelConverter {
    public <T> List<T> convert(MultipartFile file, Class<T> dtoClass) throws Exception {
        List<T> result = new ArrayList<>();
        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .get()
                     .parse(reader)) {

            if (parser.getHeaderNames().isEmpty()) {
                throw new InvalidTransactionCsvException("The CSV file must include a header row.");
            }

            Map<String, Field> fieldsByHeader = new HashMap<>();
            for (Field field : dtoClass.getDeclaredFields()) {
                fieldsByHeader.put(normalizeHeader(field.getName()), field);
            }
            Map<String, String> headersByName = new HashMap<>();
            for (String header : parser.getHeaderNames()) {
                String normalizedHeader = normalizeHeader(header);
                if (headersByName.put(normalizedHeader, header) != null) {
                    throw new InvalidTransactionCsvException("The CSV contains duplicate column headers.");
                }
            }
            if (!headersByName.containsKey("date")) {
                throw new InvalidTransactionCsvException("Missing required CSV column: date.");
            }

            for (CSVRecord record : parser) {
                if (record.size() != parser.getHeaderNames().size()) {
                    throw new InvalidTransactionCsvException(
                            "CSV row " + record.getRecordNumber() + " has an unexpected number of columns.");
                }
                T dto = dtoClass.getDeclaredConstructor().newInstance();
                for (Map.Entry<String, Field> entry : fieldsByHeader.entrySet()) {
                    String columnName = headersByName.get(entry.getKey());
                    if (columnName == null) continue;
                    String value = record.get(columnName);
                    Field field = entry.getValue();
                    field.setAccessible(true);
                    Object convertedValue = convertValue(
                            value,
                            field.getType()
                    );
                    field.set(dto, convertedValue);
                }
                result.add(dto);
            }
        } catch (IOException exception) {
            throw new InvalidTransactionCsvException("Unable to read the uploaded CSV file.", exception);
        }
        return result;
    }

    private String normalizeHeader(String header) {
        return header.replace("\uFEFF", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

    private Object convertValue(String value, Class<?> type) {
        if (value == null || value.isBlank()) return null;
        if (type == String.class) return value;
        if (type == Integer.class || type == int.class) return Integer.parseInt(value);
        if (type == Long.class || type == long.class) return Long.parseLong(value);
        if (type == Double.class || type == double.class) return Double.parseDouble(value);
        if (type == BigDecimal.class) return new BigDecimal(value);
        if (type == Boolean.class || type == boolean.class) return Boolean.parseBoolean(value);
        if (type == LocalDate.class) return LocalDate.parse(value);
        if (type == LocalTime.class) return LocalTime.parse(value);
        if (type == LocalDateTime.class) return LocalDateTime.parse(value);
        throw new IllegalArgumentException("Unsupported field type: " + type.getName());
    }
}
