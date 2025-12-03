package helpers;

import io.restassured.response.Response;
import models.CourseModel;
import java.util.List;

public class CourseHelper {

  public List<CourseModel> extractCoursesFromArray(Response response) {
    return response.jsonPath().getList("$", CourseModel.class);
  }
}
