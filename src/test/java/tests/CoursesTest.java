package tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.inject.Inject;
import extensions.ApiExtension;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import models.CourseModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import services.CourseService;
import java.util.List;

@ExtendWith(ApiExtension.class)
public class CoursesTest {

  @Inject
  CourseService courseService;

  private static final String BASE_URI = "http://localhost:8080";

  @Test
  public void testGetAllCoursesThroughService() {
    List<CourseModel> courses = courseService.getAllCourses();

    assertThat(courses).hasSize(2);
    assertThat(courses.get(0).getName()).isEqualTo("QA java");
    assertThat(courses.get(0).getPrice()).isEqualTo(15000);
    assertThat(courses.get(1).getName()).isEqualTo("Java");
    assertThat(courses.get(1).getPrice()).isEqualTo(12000);
  }

  @Test
  public void testGetAllCourses() {
    List<CourseModel> courses = RestAssured.given()
        .baseUri(BASE_URI)
        .when()
        .get("/course/get/all")
        .then()
        .statusCode(200)
        .contentType(ContentType.JSON)
        .extract()
        .jsonPath()
        .getList("", CourseModel.class);

    assertThat(courses).hasSize(2);
    assertThat(courses.get(0).getName()).isEqualTo("QA java");
    assertThat(courses.get(0).getPrice()).isEqualTo(15000);
    assertThat(courses.get(1).getName()).isEqualTo("Java");
    assertThat(courses.get(1).getPrice()).isEqualTo(12000);
  }
}
