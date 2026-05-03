package com.gestorAhorros.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonPrimitive;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilidades para serialización/deserialización JSON con Gson.
 * Registra adaptadores para tipos Java 8 (LocalDate, LocalDateTime).
 */
public class JsonUtil {

    private static final DateTimeFormatter DATE_FMT     = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /** Instancia Gson configurada con adaptadores de fecha */
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (src, type, ctx) ->
                            new JsonPrimitive(src.format(DATE_FMT)))
            .registerTypeAdapter(LocalDate.class,
                    (JsonDeserializer<LocalDate>) (json, type, ctx) ->
                            LocalDate.parse(json.getAsString(), DATE_FMT))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (src, type, ctx) ->
                            new JsonPrimitive(src.format(DATETIME_FMT)))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonDeserializer<LocalDateTime>) (json, type, ctx) ->
                            LocalDateTime.parse(json.getAsString(), DATETIME_FMT))
            .serializeNulls()
            .create();

    private JsonUtil() {}

    /**
     * Escribe una respuesta JSON con código 200 OK.
     */
    public static void enviarRespuesta(HttpServletResponse response, Object data) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        try (PrintWriter out = response.getWriter()) {
            out.print(GSON.toJson(data));
        }
    }

    /**
     * Escribe una respuesta JSON con el código HTTP indicado.
     */
    public static void enviarRespuesta(HttpServletResponse response, int statusCode, Object data) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(statusCode);
        try (PrintWriter out = response.getWriter()) {
            out.print(GSON.toJson(data));
        }
    }

    /**
     * Escribe una respuesta de error con mensaje descriptivo.
     */
    public static void enviarError(HttpServletResponse response, int statusCode, String mensaje) throws IOException {
        enviarRespuesta(response, statusCode, new ErrorResponse(mensaje));
    }

    /** DTO simple para respuestas de error */
    public record ErrorResponse(String error) {}

    /** DTO simple para respuestas de mensaje informativo */
    public record MensajeResponse(String mensaje) {}
}
