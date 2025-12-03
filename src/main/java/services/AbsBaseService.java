package services;

import com.google.inject.Guice;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import modules.ServiceModule;

public abstract class AbsBaseService {

  public AbsBaseService() {
    Guice.createInjector(new ServiceModule()).injectMembers(this);
  }

  protected RequestSpecification requestSpecification() {
    RestAssured.defaultParser = Parser.JSON;
    String baseUri = System.getProperty("base.uri", "http://localhost:8080");
    return RestAssured.given()
        .baseUri(baseUri);
  }

  protected ResponseSpecification responseSpecification() {
    RestAssured.defaultParser = Parser.JSON;
    return RestAssured.given()
        .then()
        .statusCode(200);
  }

  public RequestSpecification createSoapRequestSpecification(String baseUri) {
    return RestAssured.given()
        .baseUri(baseUri)
        .contentType("text/xml;charset=UTF-8")
        .accept("text/xml");
  }
}

