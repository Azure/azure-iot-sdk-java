/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.device.transport.https;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.hamcrest.CoreMatchers;
import org.junit.Test;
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
    private HttpConnection mockConn;
    private org.mockito.MockedConstruction<HttpConnection> HttpConnectionConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> HttpConnectionConstructionContexts = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockConn = mock(HttpConnection.class, RETURNS_DEEP_STUBS);
        doReturn(new byte[0]).when(mockConn).readInput();
        HttpConnectionConstruction = mockConstruction(HttpConnection.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockConn)), (mock, context) -> HttpConnectionConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
        }
        finally
        {
            if (HttpConnectionConstruction != null) HttpConnectionConstruction.close();
        }
    }

    // Tests_SRS_HTTPSREQUEST_25_001: [The function shall open a connection with the given URL as the endpoint.]
    @Test
    public void constructorOpensConnection() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        doReturn("http").when(mockUrl).getProtocol();
        // Act
        new HttpRequest(mockUrl, httpsMethod, body);
        // Assert
        org.junit.Assert.assertEquals(1, HttpConnectionConstruction.constructed().size());
        org.junit.Assert.assertEquals(mockUrl, HttpConnectionConstructionContexts.get(0).arguments().get(0));
    }

    // Tests_SRS_HTTPSREQUEST_25_002: [The function shall write the body to the connection.]
    @Test
    public void constructorWritesBodyToConnection() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = { 1, 2, 3 };
        doReturn("http").when(mockUrl).getProtocol();
        // Act
        new HttpRequest(mockUrl, httpsMethod, body);
        // Assert
        verify(mockConn, times(1)) .writeOutput(body);
    }

    // Tests_SRS_HTTPSREQUEST_25_003: [The function shall use the given HTTPS method (i.e. GET) as the request method.]
    @Test
    public void constructorSetsHttpsMethodCorrectly() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        doReturn("http").when(mockUrl).getProtocol();
        // Act
        new HttpRequest(mockUrl, httpsMethod, body);
        // Assert
        org.junit.Assert.assertEquals(1, HttpConnectionConstruction.constructed().size());
        org.junit.Assert.assertEquals(httpsMethod, HttpConnectionConstructionContexts.get(0).arguments().get(1));
    }

    // Tests_SRS_HTTPSREQUEST_25_004: [If an IOException occurs in setting up the HTTPS connection, the function shall throw an IOException.]
    // Assert
    @Test(expected = IOException.class)
    public void constructorThrowsIoExceptionIfCannotSetupConnection() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        doReturn("http").when(mockUrl).getProtocol();
        HttpConnectionConstruction.close();
        HttpConnectionConstruction = null;
        doReturn("https").when(mockUrl).getProtocol();
        doThrow(new IOException()).when(mockUrl).openConnection();
        // Act
        new HttpRequest(mockUrl, httpsMethod, body);
    }

    // Tests_SRS_HTTPSREQUEST_25_005: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendHasCorrectHttpsMethod() throws Exception
    {
        // Arrange
        final HttpMethod expectedMethod = HttpMethod.GET;
        final byte[] body = new byte[0];

        // Assert
        HttpRequest request = new HttpRequest(new URL("http://www.microsoft.com"), expectedMethod, body);
        // Act
        request.send();
        assertThat(HttpConnectionConstructionContexts.get(0).arguments().get(1), is(expectedMethod));
        verify(mockConn).connect();
    }

    // Tests_SRS_HTTPSREQUEST_25_005: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendSetsHeaderFieldsCorrectly() throws Exception
    {
        // Arrange
        final HttpMethod expectedMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        final String field0 = "test-field0";
        final String value0 = "test-value0";
        final String field1 = "test-field1";
        final String value1 = "test-value1";

        // Assert
        // Act
        HttpRequest request = new HttpRequest(new URL("http://www.microsoft.com"), expectedMethod, body);
        request.setHeaderField(field0, value0);
        request.setHeaderField(field1, value1);
        request.send();
        verify(mockConn).setRequestHeader(field0, value0);
        verify(mockConn).setRequestHeader(field1, value1);
        verify(mockConn, times(2)).setRequestHeader(nullable(String.class), nullable(String.class));
        verify(mockConn).connect();
    }

    // Tests_SRS_HTTPSREQUEST_25_005: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendWritesBodyToOutputStream() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] expectedBody = { 1, 2, 3 };

        // Assert
        // Act
        HttpRequest request = new HttpRequest(new URL("http://www.microsoft.com"), httpsMethod, expectedBody);
        request.send();
        verify(mockConn).writeOutput(expectedBody);
        verify(mockConn).connect();
    }

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReadsStatusCode() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        final int status = 204;
        doReturn("http").when(mockUrl).getProtocol();
        doReturn(status).when(mockConn).getResponseStatus();
        // Act
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        HttpResponse response = request.send();
        int testStatus = response.getStatus();
        // Assert
        assertThat(testStatus, is(status));
    }

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReturnsBody() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] requestBody = new byte[0];
        final byte[] responseBody = { 1, 2, 3, 0, 4 };
        doReturn("http").when(mockUrl).getProtocol();
        doReturn(responseBody).when(mockConn).readInput();
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, requestBody);
        // Act
        HttpResponse response = request.send();
        byte[] testBody = response.getBody();
        // Assert
        assertThat(testBody, is(responseBody));
    }

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    // Tests_SRS_HTTPSREQUEST_25_008: [If an I/O exception occurs because of a bad response status code, the function shall attempt to flush or read the error stream so that the underlying HTTPS connection can be reused.]
    @Test
    public void sendReturnsError() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        final byte[] error = { 5, 6, 7, 0, 1 };
        doReturn("http").when(mockUrl).getProtocol();
        doAnswer(invocation -> { throw new IOException(); }).when(mockConn).connect();
        doReturn(error).when(mockConn).readError();
        // Act
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        HttpResponse response = request.send();
        byte[] testError = response.getErrorReason();
        // Assert
        assertThat(testError, is(error));
    }

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReturnsHeaderFields() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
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
        doReturn("http").when(mockUrl).getProtocol();
        doReturn(headerFields).when(mockConn).getResponseHeaders();
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        HttpResponse response = request.send();
        String testValues = response.getHeaderField(field);
        // Assert
        assertThat(testValues, is(expectedValues));
    }

    // Tests_SRS_HTTPSREQUEST_25_006: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReturnsStatusCodeOnBadStatusException() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];
        final int badStatus = 404;
        doReturn("http").when(mockUrl).getProtocol();
        doAnswer(invocation -> { throw new IOException(); }).when(mockConn).connect();
        doReturn(badStatus).when(mockConn).getResponseStatus();
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        HttpResponse response = request.send();
        int testStatus = response.getStatus();
        // Assert
        assertThat(testStatus, is(badStatus));
    }

    // Tests_SRS_HTTPSREQUEST_25_007: [If the client cannot connect to the server, the function shall throw an IOException.]
    // Assert
    @Test(expected = IOException.class)
    public void sendThrowsIoExceptionIfCannotConnect() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];
        doReturn("http").when(mockUrl).getProtocol();
        doAnswer(invocation -> { throw new IOException(); }).when(mockConn).connect();
        doAnswer(invocation -> { throw new IOException(); }).when(mockConn).getResponseHeaders();
        doAnswer(invocation -> { throw new IOException(); }).when(mockConn).getResponseStatus();
        doAnswer(invocation -> { throw new IOException(); }).when(mockConn).readInput();
        doAnswer(invocation -> { throw new IOException(); }).when(mockConn).readError();
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        request.send();
    }

    // Tests_SRS_HTTPSREQUEST_25_008: [If an I/O exception occurs because of a bad response status code, the function shall attempt to flush or read the error stream so that the underlying HTTPS connection can be reused.]
    @Test
    public void sendReturnsHeaderFieldsOnBadStatusException() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final Map<String, List<String>> headerFields = new HashMap<>();
        final String field = "test-field";
        final List<String> values = new LinkedList<>();
        final String value = "test-value0";
        values.add(value);
        headerFields.put(field, values);
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];
        doReturn("http").when(mockUrl).getProtocol();
        doAnswer(invocation -> { throw new IOException(); }).when(mockConn).connect();
        doReturn(headerFields).when(mockConn).getResponseHeaders();
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        HttpResponse response = request.send();
        String testValues = response.getHeaderField(field);
        // Assert
        assertThat(testValues, is(value));
    }

    // Tests_SRS_HTTPSREQUEST_25_009: [The function shall set the header field with the given name to the given value.]
    @Test
    public void setHeaderFieldSetsHeaderField() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];
        final String field = "test-field";
        final String value = "test-value";
        doReturn("http").when(mockUrl).getProtocol();
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        request.setHeaderField(field, value);
        // Assert
        verify(mockConn, atLeastOnce()).setRequestHeader(field, value);
    }

    // Tests_SRS_HTTPSREQUEST_25_010: [The function shall set the read timeout for the request to the given value.]
    @Test
    public void setReadTimeoutSetsReadTimeout() throws Exception
    {
        URL mockUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final byte[] body = new byte[0];
        final int readTimeout = 1;
        doReturn("http").when(mockUrl).getProtocol();
        HttpRequest request = new HttpRequest(mockUrl, httpsMethod, body);
        // Act
        request.setReadTimeoutMillis(readTimeout);
        // Assert
        verify(mockConn, atLeastOnce()).setReadTimeoutMillis(readTimeout);
    }
}
