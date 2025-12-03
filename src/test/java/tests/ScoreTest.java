package tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.inject.Inject;
import extensions.ApiExtension;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import models.ScoreModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import services.ScoreService;

@ExtendWith(ApiExtension.class)
public class ScoreTest {

  @Inject
  private ScoreService scoreService;

  private static final String BASE_URI = "http://localhost:8080";

  @Test
  public void testGetUserScoreThroughService() {
    ScoreModel score = scoreService.getUserScore(456);

    assertThat(score.getName()).isEqualTo("Test_user");
    assertThat(score.getScore()).isEqualTo(78);
  }

  @Test
  public void testGetUserScore() {
    ScoreModel score = RestAssured.given()
        .baseUri(BASE_URI)
        .when()
        .get("/user/get/123")
        .then()
        .statusCode(200)
        .contentType(ContentType.JSON)
        .extract()
        .as(ScoreModel.class);

    assertThat(score.getName()).isEqualTo("Test_user");
    assertThat(score.getScore()).isEqualTo(78);
  }

  @Test
  public void testGetUserScoreWithDifferentId() {
    ScoreModel score = RestAssured.given()
        .baseUri(BASE_URI)
        .when()
        .get("/user/get/999")
        .then()
        .statusCode(200)
        .contentType(ContentType.JSON)
        .extract()
        .as(ScoreModel.class);

    assertThat(score.getName()).isEqualTo("Test_user");
    assertThat(score.getScore()).isEqualTo(78);
  }
}

