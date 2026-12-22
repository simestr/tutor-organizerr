package ru.tutor.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.tutor.common.ApiError;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * Единственное место в клиенте, которое общается с сервером по HTTP.
 * Остальные классы просто вызывают его методы.
 */
public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    public ApiClient() {
        mapper.registerModule(new JavaTimeModule());                              // умеет работать с датами
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);           // даты как текст "2026-12-22T16:00"
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /** Получить список записей, например getList("/api/students", StudentDto.class). */
    public <T> List<T> getList(String path, Class<T> type) {
        String json = send("GET", path, null);
        try {
            return mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, type));
        } catch (IOException e) {
            throw new ApiException("Не удалось прочитать ответ сервера.");
        }
    }

    /** Создать новую запись (POST). */
    public void create(String path, Object dto) {
        send("POST", path, dto);
    }

    /** Изменить существующую запись (PUT). */
    public void update(String path, Long id, Object dto) {
        send("PUT", path + "/" + id, dto);
    }

    /** Удалить запись (DELETE). */
    public void delete(String path, Long id) {
        send("DELETE", path + "/" + id, null);
    }

    /** Отправляет запрос и возвращает тело ответа. Если сервер вернул ошибку — бросает ApiException с русским текстом. */
    private String send(String method, String path, Object body) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                    .header("Content-Type", "application/json; charset=UTF-8");
            if (body == null) {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                builder.method(method, HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
            }
            HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new ApiException(readError(response.body()));
            }
            return response.body();
        } catch (IOException e) {
            throw new ApiException("Не удалось связаться с сервером. Проверьте, что сервер запущен.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Запрос был прерван.");
        }
    }

    /** Достаёт текст ошибки из JSON { "error": "..." }. */
    private String readError(String json) {
        try {
            String text = mapper.readValue(json, ApiError.class).error();
            return text == null ? "Ошибка сервера." : text;
        } catch (IOException e) {
            return "Ошибка сервера.";
        }
    }
}
