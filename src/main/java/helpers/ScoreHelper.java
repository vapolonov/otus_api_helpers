package helpers;

import io.restassured.response.Response;
import models.ScoreModel;

public class ScoreHelper {

  public ScoreModel extractScore(Response response) {
    return response.as(ScoreModel.class);
  }
}
