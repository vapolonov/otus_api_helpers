package tests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import com.google.inject.Inject;
import extensions.ApiExtension;
import helpers.SoapHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.UserModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import services.UserService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ExtendWith(ApiExtension.class)
public class UserTest {

  @Inject
  private UserService userService;

  @Inject
  private SoapHelper soapHelper;

  private static final String BASE_URI = "http://localhost:8080";

  @Test
  public void testGetUser() {
    UserModel userModel = userService.getUserById(1);

    assertSoftly(softly -> {
      softly.assertThat(userModel.getName())
          .as("User's name is incorrect")
          .isEqualTo("Test_user");
      softly.assertThat(userModel.getEmail())
          .as("User's email is incorrect")
          .isEqualTo("test@test.com");
      softly.assertThat(userModel.getAge())
          .as("User's age is incorrect")
          .isEqualTo(23);
      softly.assertThat(userModel.getCourse())
          .as("User's course is incorrect")
          .isEqualTo("QA");
    });
  }

  @Test
  public void testGetAllUsersStub() {
    List<UserModel> users = RestAssured.given()
        .baseUri(BASE_URI)
        .when()
        .get("/user/get/all")
        .then()
        .statusCode(200)
        .contentType(ContentType.JSON)
        .extract()
        .jsonPath()
        .getList("", UserModel.class);

    assertThat(users).hasSize(1);
    assertThat(users.get(0).getName()).isEqualTo("Test_user");
    assertThat(users.get(0).getCourse()).isEqualTo("QA");
    assertThat(users.get(0).getEmail()).isEqualTo("test@test.com");
    assertThat(users.get(0).getAge()).isEqualTo(23);
  }

  @Test
  public void testGetUserByIdViaSoap() {
    // Тест получения пользователя по ID через SOAP (аналогично REST getUserById)
    // Отправляем SOAP запрос с ID пользователя
    Map<String, String> parameters = new HashMap<>();
    parameters.put("userId", "123");

    Response response = soapHelper.sendSoapRequest(
        BASE_URI,
        "/soap/user",
        "GetUserById",
        parameters
    );

    // Проверяем статус ответа
    assertThat(response.getStatusCode())
        .as("Expected status 200, but got %d. Response body: %s",
            response.getStatusCode(), response.getBody().asString())
        .isEqualTo(200);
    assertThat(response.getContentType()).contains("text/xml");

    // Извлекаем данные из SOAP ответа
    String name = soapHelper.extractValueByTag(response, "name");
    String course = soapHelper.extractValueByTag(response, "course");
    String email = soapHelper.extractValueByTag(response, "email");
    String age = soapHelper.extractValueByTag(response, "age");
    String score = soapHelper.extractValueByTag(response, "score");

    // Проверяем данные пользователя (аналогично REST тесту)
    assertThat(name).isEqualTo("Test_user");
    assertThat(course).isEqualTo("QA");
    assertThat(email).isEqualTo("test@test.com");
    assertThat(age).isEqualTo("23");
    assertThat(score).isEqualTo("78");
  }
}
