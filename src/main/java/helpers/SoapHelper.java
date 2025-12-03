package helpers;

import io.restassured.response.Response;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import services.AbsBaseService;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.StringReader;
import java.util.Map;

public class SoapHelper extends AbsBaseService {

  private static final String SOAP_ENVELOPE_START = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
      + "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\""
      + " xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\""
      + " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
      + "<soapenv:Body>";

  private static final String SOAP_ENVELOPE_END = "</soapenv:Body></soapenv:Envelope>";

  public Response sendSoapRequest(String baseUri, String endpoint, String operationName,
                                  Map<String, String> parameters) {
    String soapBody = createSoapBody(operationName, parameters);
    String fullSoapRequest = wrapInSoapEnvelope(soapBody);
    return sendSoapRequest(baseUri, endpoint, fullSoapRequest);
  }

  private Response sendSoapRequest(String baseUri, String endpoint, String soapBody) {
    return createSoapRequestSpecification(baseUri)
        .body(soapBody)
        .when()
        .post(endpoint);
  }

  private String createSoapBody(String operationName, Map<String, String> parameters) {
    StringBuilder soapBody = new StringBuilder();
    soapBody.append("<").append(operationName).append(">");

    if (parameters != null) {
      for (Map.Entry<String, String> entry : parameters.entrySet()) {
        soapBody.append("<").append(entry.getKey()).append(">");
        soapBody.append(escapeXml(entry.getValue()));
        soapBody.append("</").append(entry.getKey()).append(">");
      }
    }

    soapBody.append("</").append(operationName).append(">");
    return soapBody.toString();
  }

  private String escapeXml(String text) {
    if (text == null) {
      return "";
    }
    return text.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;");
  }

  private String wrapInSoapEnvelope(String soapBody) {
    return SOAP_ENVELOPE_START + soapBody + SOAP_ENVELOPE_END;
  }

  public String extractValueByXPath(Response response, String xpathExpression) {
    return response.then()
        .extract()
        .xmlPath()
        .getString(xpathExpression);
  }

  public String extractValueByTag(Response response, String tagName) {
    try {
      String xmlContent = response.getBody().asString();
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setNamespaceAware(true);
      DocumentBuilder builder = factory.newDocumentBuilder();
      Document doc = builder.parse(new InputSource(new StringReader(xmlContent)));

      XPathFactory xpathFactory = XPathFactory.newInstance();
      XPath xpath = xpathFactory.newXPath();

      // Используем XPath для извлечения конкретного значения
      String xpathExpression = "//GetUserByIdResponse/" + tagName + "/text()";
      String value = xpath.evaluate(xpathExpression, doc);

      if (value != null && !value.trim().isEmpty()) {
        return value.trim();
      }
    } catch (ParserConfigurationException | SAXException | IOException | XPathExpressionException e) {
      // игнорируем
    }

    return extractValueByXPath(response, "//GetUserByIdResponse/" + tagName + "/text()");
  }

}
