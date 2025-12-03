package services;

import static io.restassured.RestAssured.given;

import com.google.inject.Inject;
import helpers.UserHelper;
import io.restassured.response.Response;
import models.ScoreModel;
import models.UserModel;
import java.util.List;

public class UserService extends AbsBaseService {

  @Inject
  private UserHelper userHelper;

  public UserModel getUserById(int id) {
    Response response = given(requestSpecification())
        .when()
        .get("/user/get/all");
    return userHelper.extractUserById(response, id);
  }

  public List<UserModel> getAllUsers() {
    Response response = given(requestSpecification())
        .when()
        .get("/user/get/all");

    return userHelper.extractUsersFromArray(response);
  }

  public ScoreModel getUserScore(int id) {
    Response response = given(requestSpecification())
        .when()
        .get("/user/get/" + id);

    return userHelper.extractScore(response);
  }
}
