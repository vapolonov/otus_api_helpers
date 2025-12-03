package services;

import com.google.inject.Inject;
import helpers.CourseHelper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import models.CourseModel;
import java.util.List;

public class CourseService extends AbsBaseService{

  @Inject
  private CourseHelper courseHelper;

  public List<CourseModel> getAllCourses() {
    Response response = RestAssured.given(requestSpecification())
        .when()
        .get("/course/get/all");

    return courseHelper.extractCoursesFromArray(response);
  }
}
