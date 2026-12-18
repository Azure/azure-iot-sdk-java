/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.service.transport.https;

import org.hamcrest.CoreMatchers;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

/** Unit tests for HttpRequest.
 * Coverage 66% method, 75% line */
@SuppressWarnings("EmptyMethod")
public class HttpsRequestTest
{
    // Tests_SRS_HTTPSREQUEST_25_001: [The function shall open a connection with the given URL as the endpoint.]
    @Test
    public void constructorOpensConnection() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];

        java.util.List<MockedConstruction.Context> constructedHttpConnectionContexts = new java.util.ArrayList<>();
        try (MockedConstruction<HttpConnection> constructedHttpConnection = mockConstruction(HttpConnection.class, (created, context) -> constructedHttpConnectionContexts.add(context)))
        {

        when(mockUrl.getProtocol()).thenReturn("http");


        // Act
        new HttpRequest(mockUrl, httpsMethod, body);
        // Assert

        assertEquals(1L, constructedHttpConnectionContexts.stream().filter(context -> context.arguments().size() == 2 && java.util.Objects.deepEquals(context.arguments().get(0), mockUrl)).count());

        }
}

    // Tests_SRS_HTTPSREQUEST_25_002: [The function shall write the body to the connection.]
    @Test
    public void constructorWritesBodyToConnection() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = { 1, 2, 3 };

        when(mockUrl.getProtocol()).thenReturn("http");


        // Act
        new HttpRequest(mockUrl, httpsMethod, body);
        // Assert

        verify(mockConn, atLeastOnce()).writeOutput(body);

        }
}

    // Tests_SRS_HTTPSREQUEST_25_003: [The function shall use the given HTTPS method (i.e. GET) as the request method.]
    @Test
    public void constructorSetsHttpsMethodCorrectly() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];

        java.util.List<MockedConstruction.Context> constructedHttpConnectionContexts = new java.util.ArrayList<>();
        try (MockedConstruction<HttpConnection> constructedHttpConnection = mockConstruction(HttpConnection.class, (created, context) -> constructedHttpConnectionContexts.add(context)))
        {

        when(mockUrl.getProtocol()).thenReturn("http");


        // Act
        new HttpRequest(mockUrl, httpsMethod, body);
        // Assert

        assertEquals(1L, constructedHttpConnectionContexts.stream().filter(context -> context.arguments().size() == 2 && java.util.Objects.deepEquals(context.arguments().get(1), httpsMethod)).count());

        }
}

    // Tests_SRS_HTTPSREQUEST_25_004: [If an IOException occurs in setting up the HTTPS connection, the function shall throw an IOException.]
    // Assert
    @Test(expected = IOException.class)
    public void constructorThrowsIoExceptionIfCannotSetupConnection() throws Exception
    {
        URL url = mock(URL.class);
        when(url.getProtocol()).thenReturn("https");
        when(url.openConnection()).thenThrow(new IOException());
        try
        {
            new HttpRequest(url, HttpMethod.GET, new byte[0]);
        }
        finally
        {
            verify(url).openConnection();
        }
    }

    // Tests_SRS_HTTPSREQUEST_25_005: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendHasCorrectHttpsMethod() throws Exception
    {
        final HttpMethod expectedMethod = HttpMethod.GET;
        final byte[] expectedBody = new byte[0];
        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                (connection, context) -> {
                    assertEquals(expectedMethod, context.arguments().get(1));
                    when(connection.readInput()).thenReturn(new byte[0]);
                    when(connection.readError()).thenReturn(new byte[0]);
                    when(connection.getResponseHeaders()).thenReturn(new HashMap<>());
                }))
        {
            HttpRequest request = new HttpRequest(new URL("http://www.microsoft.com"), expectedMethod, expectedBody);
            request.send();
            assertEquals(1, connections.constructed().size());
            HttpConnection connection = connections.constructed().get(0);
            org.mockito.InOrder order = inOrder(connection);
            order.verify(connection).writeOutput(expectedBody);
            order.verify(connection).connect();
        }
    }

    // Tests_SRS_HTTPSREQUEST_25_005: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendSetsHeaderFieldsCorrectly() throws Exception
    {
        final HttpMethod expectedMethod = HttpMethod.GET;
        final byte[] expectedBody = new byte[0];
        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                (connection, context) -> {
                    assertEquals(expectedMethod, context.arguments().get(1));
                    when(connection.readInput()).thenReturn(new byte[0]);
                    when(connection.readError()).thenReturn(new byte[0]);
                    when(connection.getResponseHeaders()).thenReturn(new HashMap<>());
                }))
        {
            HttpRequest request = new HttpRequest(new URL("http://www.microsoft.com"), expectedMethod, expectedBody);
            request.setHeaderField("test-field0", "test-value0");
            request.setHeaderField("test-field1", "test-value1");
            request.send();
            assertEquals(1, connections.constructed().size());
            HttpConnection connection = connections.constructed().get(0);
            org.mockito.InOrder order = inOrder(connection);
            order.verify(connection).writeOutput(expectedBody);
            order.verify(connection).setRequestHeader("test-field0", "test-value0");
            order.verify(connection).setRequestHeader("test-field1", "test-value1");
            order.verify(connection).connect();
        }
    }

    // Tests_SRS_HTTPSREQUEST_25_005: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendWritesBodyToOutputStream() throws Exception
    {
        final HttpMethod expectedMethod = HttpMethod.POST;
        final byte[] expectedBody = {1, 2, 3};
        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                (connection, context) -> {
                    assertEquals(expectedMethod, context.arguments().get(1));
                    when(connection.readInput()).thenReturn(new byte[0]);
                    when(connection.readError()).thenReturn(new byte[0]);
                    when(connection.getResponseHeaders()).thenReturn(new HashMap<>());
                }))
        {
            HttpRequest request = new HttpRequest(new URL("http://www.microsoft.com"), expectedMethod, expectedBody);
            request.send();
            assertEquals(1, connections.constructed().size());
            HttpConnection connection = connections.constructed().get(0);
            org.mockito.InOrder order = inOrder(connection);
            order.verify(connection).writeOutput(expectedBody);
            order.verify(connection).connect();
        }
    }

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReadsStatusCode() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        final int status = 204;

        when(mockUrl.getProtocol()).thenReturn("http");
        when(mockConn.getResponseStatus()).thenReturn(status);
        when(mockConn.readInput()).thenReturn(new byte[0]);


        // Act
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        HttpResponse response = request.send();
        int testStatus = response.getStatus();
        // Assert
        assertThat(testStatus, is(status));

        }
}

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReturnsBody() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] requestBody = new byte[0];
        final byte[] responseBody = { 1, 2, 3, 0, 4 };

        when(mockUrl.getProtocol()).thenReturn("http");
        when(mockConn.readInput()).thenReturn(responseBody);


        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, requestBody);
        // Act
        HttpResponse response = request.send();
        byte[] testBody = response.getBody();
        // Assert
        assertThat(testBody, is(responseBody));

        }
}

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    // Tests_SRS_HTTPSREQUEST_25_008: [If an I/O exception occurs because of a bad response status code, the function shall attempt to flush or read the error stream so that the underlying HTTPS connection can be reused.]
    @Test
    public void sendReturnsError() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        final byte[] error = { 5, 6, 7, 0, 1 };

        when(mockUrl.getProtocol()).thenReturn("http");
        doThrow(new IOException()).when(mockConn).connect();
        when(mockConn.readError()).thenReturn(error);


        // Act
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        HttpResponse response = request.send();
        byte[] testError = response.getErrorReason();
        // Assert
        assertThat(testError, is(error));

        }
}

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReturnsHeaderFields() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final Map<String, List<String>> headerFields = new HashMap<>();
        final String field = "test-field";
        final List<String> values = new LinkedList<>();
        final String value0 = "test-value0";
        final String value1 = "test-value1";
        values.add(value0);
        values.add(value1);
        headerFields.put(field, values);
        final String expectedValues = value0 + "," + value1;
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];

        when(mockUrl.getProtocol()).thenReturn("http");
        when(mockConn.getResponseHeaders()).thenReturn(headerFields);
        when(mockConn.readInput()).thenReturn(new byte[0]);


        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        HttpResponse response = request.send();
        String testValues = response.getHeaderField(field);
        // Assert
        assertThat(testValues, is(expectedValues));

        }
}

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReturnsStatusCodeOnBadStatusException() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];
        final int badStatus = 404;

        when(mockUrl.getProtocol()).thenReturn("http");
        doThrow(new IOException()).when(mockConn).connect();
        when(mockConn.getResponseStatus()).thenReturn(badStatus);


        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        HttpResponse response = request.send();
        int testStatus = response.getStatus();
        // Assert
        assertThat(testStatus, is(badStatus));

        }
}

    // Tests_SRS_HTTPSREQUEST_25_007: [If the client cannot connect to the server, the function shall throw an IOException.]
    // Assert
    @Test(expected = IOException.class)
    public void sendThrowsIoExceptionIfCannotConnect() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];

        when(mockUrl.getProtocol()).thenReturn("http");
        doThrow(new IOException()).when(mockConn).connect();
        doThrow(new IOException()).when(mockConn).getResponseStatus();
        doThrow(new IOException()).when(mockConn).readInput();
        doThrow(new IOException()).when(mockConn).readError();


        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        request.send();

        }
}

    // Tests_SRS_HTTPSREQUEST_25_008: [If an I/O exception occurs because of a bad response status code, the function shall attempt to flush or read the error stream so that the underlying HTTPS connection can be reused.]
    @Test
    public void sendReturnsHeaderFieldsOnBadStatusException() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final Map<String, List<String>> headerFields = new HashMap<>();
        final String field = "test-field";
        final List<String> values = new LinkedList<>();
        final String value = "test-value0";
        values.add(value);
        headerFields.put(field, values);
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];

        when(mockUrl.getProtocol()).thenReturn("http");
        doThrow(new IOException()).when(mockConn).connect();
        when(mockConn.getResponseHeaders()).thenReturn(headerFields);


        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        HttpResponse response = request.send();
        String testValues = response.getHeaderField(field);
        // Assert
        assertThat(testValues, is(value));

        }
}

    // Tests_SRS_HTTPSREQUEST_25_009: [The function shall set the header field with the given name to the given value.]
    @Test
    public void setHeaderFieldSetsHeaderField() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];
        final String field = "test-field";
        final String value = "test-value";

        when(mockUrl.getProtocol()).thenReturn("http");


        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        request.setHeaderField(field, value);
        // Assert

        verify(mockConn, atLeastOnce()).setRequestHeader(field, value);

        }
}

    // Tests_SRS_HTTPSREQUEST_25_010: [The function shall set the read timeout for the request to the given value.]
    @Test
    public void setReadTimeoutSetsReadTimeout() throws Exception
    {
        final HttpConnection mockConn = mock(HttpConnection.class);
        final URL mockUrl = mock(URL.class);

        try (MockedConstruction<HttpConnection> connections = mockConstruction(HttpConnection.class,
                withSettings().defaultAnswer(delegatesTo(mockConn))))
        {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];
        final int readTimeout = 1;

        when(mockUrl.getProtocol()).thenReturn("http");


        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        request.setReadTimeoutMillis(readTimeout);
        // Assert

        verify(mockConn, atLeastOnce()).setReadTimeoutMillis(readTimeout);

        }
}
}
