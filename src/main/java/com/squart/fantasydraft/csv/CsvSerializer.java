package com.squart.fantasydraft.csv;

import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Utility class to translate POJOs to CSV.  By default, this only writes primitive fields and {@link String} fields.
 * {@link #additionalWritableTypes} can store a list of {@link Class} types which will be written in addition to the
 * defaults.  If a class type is added, then toString() will simply be called on that class, so make sure toString()
 * returns what you want written to a CSV in that case.
 *
 * Fields annotated with {@link CsvIgnore} will be ignored when writing.
 * Fields annotated with {@link CsvValue} will use that value as the header value if headers are included.
 *
 * @param <T> The class type being serialized.
 *
 * @author Scott
 */
public class CsvSerializer<T> {
    private static final Logger LOGGER = LoggerFactory.getLogger(CsvSerializer.class);

    private Class<T> clazz;
    private char delimiter;
    private boolean includeHeader;
    private boolean capitalizeHeaders;
    private List<Class> additionalWritableTypes;
    private static final List<Class> DEFAULT_WRITABLE_TYPES = Arrays.asList(String.class);

    public CsvSerializer(Class<T> clazz, char delimiter, boolean includeHeader, boolean capitalizeHeaders) {
        this.clazz = clazz;
        this.delimiter = delimiter;
        this.includeHeader = includeHeader;
        this.capitalizeHeaders = capitalizeHeaders;
        this.additionalWritableTypes = new ArrayList<>();
    }

    public char getDelimiter() {
        return delimiter;
    }

    public String getDelimiterAsString() {
        return String.valueOf(delimiter);
    }

    public void setDelimiter(char delimiter) {
        this.delimiter = delimiter;
    }

    public boolean isIncludeHeader() {
        return includeHeader;
    }

    public void setIncludeHeader(boolean includeHeader) {
        this.includeHeader = includeHeader;
    }

    public boolean isCapitalizeHeaders() {
        return capitalizeHeaders;
    }

    public void setCapitalizeHeaders(boolean capitalizeHeaders) {
        this.capitalizeHeaders = capitalizeHeaders;
    }

    public List<Class> getAdditionalWritableTypes() {
        return additionalWritableTypes;
    }

    public void setAdditionalWritableTypes(List<Class> additionalWritableTypes) {
        this.additionalWritableTypes = additionalWritableTypes;
    }

    public List<String> generateCsvRows(List<T> objects) {
        List<String> rows = new ArrayList<>();
        if (isIncludeHeader()) {
            rows.add(writeHeader(clazz));
        }

        writeRows(objects, rows);
        return rows;
    }

    public String getHeader() {
        return writeHeader(clazz);
    }

    private String writeHeader(Class clazz) {
        List<String> headerData = new ArrayList<>();

        List<Field> fields = Arrays.asList(clazz.getDeclaredFields());
        Iterator<Field> it = fields.iterator();
        while(it.hasNext()) {
            Field field = it.next();
            
            if(skipField(field)) {
                continue;
            }

            headerData.add(getHeaderField(field));
        }

        return String.join(getDelimiterAsString(), headerData);
    }

    private String getHeaderField(Field field) {
        CsvValue val = field.getAnnotation(CsvValue.class);
        if (val != null) {
            return val.value();
        }

        String headerVal = field.getName().replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2")
                .replaceAll("([a-z])([A-Z])", "$1_$2");
        return isCapitalizeHeaders() ? headerVal.toUpperCase() : headerVal.toLowerCase();
    }

    public String writeRow(T object) throws Exception {
        return writeFields(object);
    }

    private void writeRows(List<T> objects, List<String> rows) {
        for (T object : objects) {
            try {
                rows.add(writeFields(object));
            } catch(Exception e) {
                LOGGER.warn(e.getMessage(), e);
            }
        }
    }

    private String writeFields(T object) throws Exception {
        List<String> rowData = new ArrayList<>();

        List<Field> fields  = Arrays.asList(object.getClass().getDeclaredFields());
        Iterator<Field> it = fields.iterator();

        while (it.hasNext()) {
            Field field = it.next();

            if(skipField(field)) {
                continue;
            }

            field.setAccessible(true);
            rowData.add(StringEscapeUtils.escapeCsv(String.valueOf(field.get(object))));
        }

        return String.join(getDelimiterAsString(), rowData);
    }

    private boolean skipField(Field field) {
        CsvIgnore ann = field.getAnnotation(CsvIgnore.class);
        if (ann != null) {
            return true;
        }

        if (!fieldIsWritable(field)) {
            return true;
        }

        return false;
    }

    private boolean fieldIsWritable(Field field) {
        return field.getType().isPrimitive() || DEFAULT_WRITABLE_TYPES.contains(field.getType())
                || getAdditionalWritableTypes().contains(field.getType());
    }
}
