package ru.academits.RestAssured;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class RestAssuredReqres {

    //Проверка статус кода
    @Test
    public void chekStatusCode() {
        RestAssured
                .get("https://reqres.in/api/unknown")
                .then()
                .statusCode(200);
    }

    //Проверка, что выводится количество объектов, равное значению ключа per_page
    @Test
    public void chekPerPage() {
        Map<String, String> params = new HashMap<>();
        params.put("per_page", "8");

        JsonPath response = RestAssured
                .given()
                .queryParams(params)
                .get("https://reqres.in/api/unknown")
                .jsonPath();

        assertEquals(response.getInt("per_page"), response.getInt("data.size()"));
    }

    //Проверка соответствия значений ключей одного объекта
    @Test
    public void checkColorInfo() {
        ValidatableResponse response = RestAssured
                .get("https://reqres.in/api/unknown")
                .then()
                .rootPath("data.find { it.color == '#53B0AE' }")
                .body("name", equalTo("blue turquoise"))
                .body("pantone_value", equalTo("15-5217"))
                .body("year", equalTo(2005));
    }

    //Негативная проверка на статус код, если задан id, которого нет
    @Test
    public void checkStatusCode404() {
        Map<String, String> params = new HashMap<>();
        params.put("id", "13");

        ValidatableResponse response = RestAssured
                .given()
                .queryParams(params)
                .get("https://reqres.in/api/unknown")
                .then()
                .statusCode(404);
    }

    //Проверка, что массив объектов пуст
    @Test
    public void checkEmptyPage() {
        Map<String, String> params = new HashMap<>();
        params.put("per_page", "6");
        params.put("page", "3");

        ValidatableResponse response = RestAssured
                .given()
                .queryParams(params)
                .get("https://reqres.in/api/unknown")
                .then()
                .body("page", equalTo(3))
                .body("data", empty());
    }
}