package ru.sfedu.corp.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.exception.AppException;

public class JsonConverter {
    private static final Logger log = LogManager.getLogger(JsonConverter.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.registerModule(new JavaTimeModule());
    }

    public static String objectToJson(Object obj) throws AppException {
        try {
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("JsonConverter: ошибка конвертации в JSON - " + e.getMessage());
            throw new AppException("Не удалось конвертировать объект в JSON", e);
        }
    }
}