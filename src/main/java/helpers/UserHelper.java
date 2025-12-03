package helpers;

import io.restassured.response.Response;
import models.ScoreModel;
import models.UserModel;
import java.util.List;

public class UserHelper {

  public List<UserModel> extractUsersFromArray(Response response) {
    return response.jsonPath().getList("$", UserModel.class);
  }

  public UserModel extractUserById(Response response, int id) {
    List<UserModel> users = extractUsersFromArray(response);
    return users.stream()
        .filter(user -> user.getId() == id)
        .findFirst()
        .orElseThrow(() -> new RuntimeException("User with id " + id + " not found"));
  }

  public ScoreModel extractScore(Response response) {
    return response.as(ScoreModel.class);
  }
}
