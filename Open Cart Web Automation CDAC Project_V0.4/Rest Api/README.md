# OpenCart REST Assured API Tests

Run the API CRUD suite with:

```bash
mvn test -DsuiteXmlFile=src/test/resources/suites/api-suite.xml
```

The suite tests OpenCart customer login and address CRUD operations against
`http://127.0.0.1:8081/`.

Each run creates `Rest Api/responses.json` containing the method, URL,
status, content type, and response body for every API hit.
