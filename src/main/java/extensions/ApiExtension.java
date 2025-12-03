package extensions;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.google.inject.Guice;
import modules.ServiceModule;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class ApiExtension implements BeforeEachCallback, BeforeAllCallback, AfterAllCallback {

  public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ApiExtension.class);
  private static final int DEFAULT_PORT = 8080;
  private static final String WIREMOCK_SERVER_KEY = "wiremockServer";

  @Override
  public void beforeEach(ExtensionContext context) throws Exception {
    Guice.createInjector(new ServiceModule()).injectMembers(
        context.getTestInstance()
            .orElseThrow(() -> new RuntimeException("Error"))
    );

  }

  @Override
  public void beforeAll(ExtensionContext context) throws Exception {
    // Создаем и запускаем новый Wiremock сервер
    WireMockServer wireMockServer = new WireMockServer(DEFAULT_PORT);
    wireMockServer.start();

    // Настраиваем клиент для работы с сервером
    WireMock.configureFor("localhost", DEFAULT_PORT);
    setupStubs();
    setupSoapStubs();

    // Устанавливаем системное свойство для использования в сервисах
    System.setProperty("base.uri", "http://localhost:" + DEFAULT_PORT);

    // Сохраняем сервер контексте
    context.getStore(NAMESPACE).put(WIREMOCK_SERVER_KEY, wireMockServer);
    System.out.println("Wiremock Extension: сервер запущен на порту " + DEFAULT_PORT);
  }

  @Override
  public void afterAll(ExtensionContext context) throws Exception {
    WireMockServer wireMockServer = context.getStore(NAMESPACE).get(WIREMOCK_SERVER_KEY, WireMockServer.class);
    wireMockServer.stop();
    System.out.println("Wiremock Extension: сервер остановлен");
  }

  private void setupStubs() {
    // Настраиваем stub'ы
    stubFor(get(urlPathMatching("/user/get/[0-9]+"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"name\": \"Test_user\", \"score\": 78}")
        ));

    stubFor(get("/user/get/all")
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("["
                + "{\"id\": 1, \"name\": \"Test_user\", \"course\": \"QA\", "
                + "\"email\": \"test@test.com\", \"age\": 23}"
                + "]")
        ));

    stubFor(get("/course/get/all")
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("["
                + "{\"name\": \"QA java\", \"price\": 15000},"
                + "{\"name\": \"Java\", \"price\": 12000}"
                + "]")
        ));
  }

  private void setupSoapStubs() {
    String soapResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
        + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\">"
        + "<soapenv:Body>"
        + "<GetUserByIdResponse>"
        + "<name>Test_user</name>"
        + "<course>QA</course>"
        + "<email>test@test.com</email>"
        + "<age>23</age>"
        + "<score>78</score>"
        + "</GetUserByIdResponse>"
        + "</soapenv:Body>"
        + "</soapenv:Envelope>";

    stubFor(post(urlEqualTo("/soap/user"))
        .withHeader("Content-Type", containing("text/xml"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "text/xml;charset=UTF-8")
            .withBody(soapResponse)
        ));
  }
}
