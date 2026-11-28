package ru.sfedu.corp.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JsonConverter {
    private static final Logger log = LogManager.getLogger(JsonConverter.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    public static String objectToJson(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("JsonConverter: ошибка конвертации в JSON - " + e.getMessage());
            return "{}";
        }
    }
}