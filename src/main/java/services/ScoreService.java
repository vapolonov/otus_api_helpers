package services;

import com.google.inject.Inject;
import helpers.ScoreHelper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import models.ScoreModel;

public class ScoreService extends AbsBaseService {

  @Inject
  private ScoreHelper scoreHelper;

  public ScoreModel getUserScore(int id) {
    Response response = RestAssured.given(requestSpecification())
        .when()
        .get("/user/get/" + id);

    return scoreHelper.extractScore(response);
  }
}
