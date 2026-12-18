// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.https;

import com.microsoft.azure.sdk.iot.device.ProxySettings;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.TransportUtils;
import org.junit.Assert;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.*;

/** Unit tests for HttpsRequest. */
@SuppressWarnings("EmptyMethod")
public class HttpsRequestTest
{
    private org.mockito.MockedConstruction<HttpsConnection> constructedHttpsConnection;
    private final java.util.List<java.util.List<?>> constructedHttpsConnectionArguments = new java.util.ArrayList<>();
    @org.junit.Before
    public void initializeMockitoScopes() throws TransportException
    {
        constructedHttpsConnection = mockConstruction(HttpsConnection.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockConn)), (mock, context) -> constructedHttpsConnectionArguments.add(context.arguments()));
        when(mockConn.readInput()).thenReturn(new byte[0]);
        when(mockConn.readError()).thenReturn(new byte[0]);
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (constructedHttpsConnection != null) constructedHttpsConnection.close();
    }

    private HttpsConnection mockConn = mock(HttpsConnection.class);
    private SSLContext mockedContext = mock(SSLContext.class);
    private URL mockUrl = mock(URL.class);
    private ProxySettings mockProxySettings = mock(ProxySettings.class);

    // Tests_SRS_HTTPSREQUEST_11_001: [The function shall open a connection with the given URL as the endpoint.]
    @Test
    public void constructorOpensConnection() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.GET;
        final byte[] body = new byte[0];
        final URL mockUrl = new URL("https://www.microsoft.com");
        HttpsRequest request = new HttpsRequest(mockUrl, httpsMethod, body, "");

        request.send();
        org.junit.Assert.assertFalse(constructedHttpsConnection.constructed().isEmpty());
        org.junit.Assert.assertEquals(mockUrl, constructedHttpsConnectionArguments.get(0).get(0));
        org.junit.Assert.assertEquals(null, constructedHttpsConnectionArguments.get(0).get(2));
        org.junit.Assert.assertEquals(true, constructedHttpsConnectionArguments.get(0).get(3));
    }

    @Test
    public void sendRequestWithProxyUsesProxyFromConstructor() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.GET;
        final byte[] body = new byte[0];
        final URL mockUrl = new URL("https://www.microsoft.com");

        HttpsRequest request = new HttpsRequest(mockUrl, httpsMethod, body, "", mockProxySettings);

        request.send();
        org.junit.Assert.assertFalse(constructedHttpsConnection.constructed().isEmpty());
        org.junit.Assert.assertEquals(mockUrl, constructedHttpsConnectionArguments.get(0).get(0));
        org.junit.Assert.assertEquals(mockProxySettings, constructedHttpsConnectionArguments.get(0).get(2));
        org.junit.Assert.assertEquals(true, constructedHttpsConnectionArguments.get(0).get(3));
    }

    // Tests_SRS_HTTPSREQUEST_11_002: [The function shall write the body to the connection.]
    @Test
    public void constructorWritesBodyToConnection() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.GET;
        final byte[] body = { 1, 2, 3 };
        final URL mockUrl = new URL("https://www.microsoft.com");

        HttpsRequest request = new HttpsRequest(mockUrl, httpsMethod, body, "");

        request.send();

        verify(constructedHttpsConnection.constructed().get(0)
                        , atLeastOnce()).writeOutput(body);
    }

    // Tests_SRS_HTTPSREQUEST_11_004: [The function shall use the given HTTPS method (i.e. GET) as the request method.]
    @Test
    public void constructorSetsHttpsMethodCorrectly() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.GET;
        final byte[] body = new byte[0];
        final URL mockUrl = new URL("https://www.microsoft.com");

        HttpsRequest request = new HttpsRequest(mockUrl, httpsMethod, body, "");
        request.send();

        org.junit.Assert.assertFalse(constructedHttpsConnection.constructed().isEmpty());
        org.junit.Assert.assertEquals(httpsMethod, constructedHttpsConnectionArguments.get(0).get(1));
        org.junit.Assert.assertEquals(null, constructedHttpsConnectionArguments.get(0).get(2));
        org.junit.Assert.assertEquals(true, constructedHttpsConnectionArguments.get(0).get(3));
    }

    // Tests_SRS_HTTPSREQUEST_11_008: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendHasCorrectHttpsMethod() throws TransportException, MalformedURLException
    {
        final HttpsMethod expectedMethod = HttpsMethod.GET;
        final byte[] body = new byte[0];

        URL mockUrl = new URL("https://www.microsoft.com");

        HttpsRequest request =
                new HttpsRequest(mockUrl, expectedMethod, body, "");
        request.send();
        assertEquals(expectedMethod, constructedHttpsConnectionArguments.get(0).get(1));
    }

    // Tests_SRS_HTTPSREQUEST_11_008: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendSetsHeaderFieldsCorrectly() throws TransportException, MalformedURLException
    {
        final HttpsMethod expectedMethod = HttpsMethod.GET;
        final byte[] body = new byte[0];
        final String field0 = "test-field0";
        final String value0 = "test-value0";
        final String field1 = "test-field1";
        final String value1 = "test-value1";
        final String userAgent = "User-Agent";
        final String userAgentValue = TransportUtils.USER_AGENT_STRING;
        doAnswer(invocation ->
        {
            verify(mockConn).setRequestHeader(field0, value0);
            verify(mockConn).setRequestHeader(field1, value1);
            verify(mockConn).setRequestHeader(userAgent, userAgentValue);
            verify(mockConn, times(4)).setRequestHeader(anyString(), anyString());
            return null;
        }).when(mockConn).connect();

        URL mockUrl = new URL("Https://www.microsoft.com");

        HttpsRequest request = new HttpsRequest(mockUrl, expectedMethod, body, userAgentValue);
        request.setHeaderField(field0, value0);
        request.setHeaderField(field1, value1);
        request.send();
    }

    // Tests_SRS_HTTPSREQUEST_11_008: [The function shall send an HTTPS request as formatted in the constructor.]
    @Test
    public void sendWritesBodyToOutputStream() throws TransportException, MalformedURLException
    {
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final byte[] expectedBody = { 1, 2, 3 };
        doAnswer(invocation ->
        {
            verify(mockConn).writeOutput(expectedBody);
            return null;
        }).when(mockConn).connect();
        URL mockUrl = new URL("https://www.microsoft.com");

        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, expectedBody, "");
        request.send();
    }

    // Tests_SRS_HTTPSREQUEST_11_009: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReadsStatusCode() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.GET;
        final byte[] body = new byte[0];
        final int status = 204;
        final URL mockUrl = new URL("https://www.microsoft.com");
        when(mockConn.getResponseStatus()).thenReturn(status);

        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, body, "");
        HttpsResponse response = request.send();
        int testStatus = response.getStatus();

        assertThat(testStatus, is(status));
    }

    // Tests_SRS_HTTPSREQUEST_11_009: [The function shall return the HTTPS response received, including the status code, body (if 200 status code), header fields, and error reason (if any).]
    @Test
    public void sendReturnsBody() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.GET;
        final byte[] requestBody = new byte[0];
        final byte[] responseBody = { 1, 2, 3, 0, 4 };
        final URL mockUrl = new URL("https://www.microsoft.com");
        when(mockConn.readInput()).thenReturn(responseBody);
        when(mockConn.getResponseStatus()).thenReturn(200);

        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, requestBody, "");
        HttpsResponse response = request.send();
        byte[] testBody = response.getBody();

        assertThat(testBody, is(responseBody));
    }

    // Tests_SRS_HTTPSREQUEST_11_009: [The function shall return the HTTPS response received, including the status code, body, header fields, and error reason (if any).]
    @Test
    public void sendReturnsHeaderFields() throws TransportException, MalformedURLException {
        final Map<String, List<String>> headerFields = new HashMap<>();
        final String field = "test-field";
        final List<String> values = new LinkedList<>();
        final String value0 = "test-value0";
        final String value1 = "test-value1";
        values.add(value0);
        values.add(value1);
        headerFields.put(field, values);
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final byte[] body = new byte[0];
        final URL mockUrl = new URL("https://www.microsoft.com");
        when(mockConn.getResponseHeaders()).thenReturn(headerFields);

        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, body, "");
        HttpsResponse response = request.send();
        String testValues = response.getHeaderField(field);

        final String expectedValues = value0 + "," + value1;
        assertThat(testValues, is(expectedValues));
    }

    // Tests_SRS_HTTPSREQUEST_11_013: [The function shall set the header field with the given name to the given value.]
    @Test
    public void setHeaderFieldSetsHeaderField() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final byte[] body = new byte[0];
        final String field = "test-field";
        final String value = "test-value";
        final URL mockUrl = new URL("https://www.microsoft.com");


        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, body, "");
        request.setHeaderField(field, value);
        request.send();
        verify(mockConn, atLeastOnce()).setRequestHeader(field, value);
    }

    // Tests_SRS_HTTPSREQUEST_11_014: [The function shall set the read timeout for the request to the given value.]
    @Test
    public void setReadTimeoutSetsReadTimeout() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final byte[] body = new byte[0];
        final int readTimeout = 1;
        final URL mockUrl = new URL("https://www.microsoft.com");


        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, body, "");
        request.setReadTimeout(readTimeout);

        request.send();
        verify(mockConn, atLeastOnce()).setReadTimeout(readTimeout);
    }

    @Test
    public void setConnectTimeoutSetsConnectTimeout() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final byte[] body = new byte[0];
        final int readTimeout = 1;
        final URL mockUrl = new URL("https://www.microsoft.com");


        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, body, "");
        request.setConnectTimeout(readTimeout);

        request.send();
        verify(mockConn, atLeastOnce()).setConnectTimeout(readTimeout);
    }

    //Tests_SRS_HTTPSREQUEST_25_016: [The function shall set the SSL context for the IotHub.]
    @Test
    public void setSSLContextSetsSSLContext() throws TransportException
    {
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final byte[] body = new byte[0];
        when(mockUrl.getProtocol()).thenReturn("https");

        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, body, "");
        request.setSSLContext(mockedContext);

        request.send();

        TestReflection.invoke(verify(mockConn, atLeastOnce()), "setSSLContext", mockedContext);
    }

    //Tests_SRS_HTTPSREQUEST_25_015: [The function shall throw IllegalArgumentException if argument is null.]
    @Test (expected = IllegalArgumentException.class)
    public void setSSLContextThrowsOnNull() throws TransportException, MalformedURLException {
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final byte[] body = new byte[0];
        final URL mockUrl = new URL("https://www.microsoft.com");

        HttpsRequest request =
                new HttpsRequest(mockUrl, httpsMethod, body, "");
        request.setSSLContext(null);
    }

    // Tests_SRS_HTTPSREQUEST_34_020: [The function shall return the request headers saved in this object's connection instance.]
    // Tests_SRS_HTTPSREQUEST_34_017: [The function shall return the body saved in this object's connection instance.]
    @Test
    public void gettersWork() throws TransportException, MalformedURLException {
        //arrange
        final URL mockUrl = new URL("https://www.microsoft.com");
        HttpsRequest request = new HttpsRequest(mockUrl, HttpsMethod.POST, "some body".getBytes(StandardCharsets.UTF_8), "some user agent string");

        final String expectedRequestHeaders = "User-Agent: some user agent string\r\nHost: www.microsoft.com\r\n";
        final String expectedMethod = "POST";
        final byte[] expectedBody = "some body".getBytes(StandardCharsets.UTF_8);

        //act
        String actualRequestHeaders = request.getRequestHeaders();
        String actualMethod = request.getHttpMethod();
        byte[] actualBody = request.getBody();
        URL actualURL = request.getRequestUrl();
        request.send();

        //assert
        assertEquals(expectedMethod, actualMethod);
        assertEquals(expectedRequestHeaders, actualRequestHeaders);
        assertEquals(mockUrl, actualURL);
        Assert.assertArrayEquals(expectedBody, actualBody);
    }

    @Test
    public void sendAsHttpRequestWorks() throws TransportException, MalformedURLException {
        //arrange
        final URL mockUrl = new URL("http://www.microsoft.com");
        HttpsRequest request = new HttpsRequest(mockUrl, HttpsMethod.GET, "some body".getBytes(StandardCharsets.UTF_8), "some user agent string");

        final String expectedRequestHeaders = "User-Agent: some user agent string\r\nHost: www.microsoft.com\r\n";
        final String expectedMethod = "GET";


        //act
        String actualRequestHeaders = request.getRequestHeaders();
        String actualMethod = request.getHttpMethod();
        URL actualURL = request.getRequestUrl();
        request.sendAsHttpRequest();

        //assert
        assertEquals(expectedMethod, actualMethod);
        assertEquals(expectedRequestHeaders, actualRequestHeaders);
        assertEquals(mockUrl, actualURL);
    }

    // Tests_SRS_HTTPSREQUEST_34_031: [The function shall save the provided arguments to be used when the http connection is built during the call to send().]
    @Test
    public void constructorSavesFields() throws MalformedURLException, TransportException
    {
        //arrange
        URL url = new URL("http://www.microsoft.com");
        HttpsMethod method = HttpsMethod.POST;
        byte[] body = new byte[2];
        String userAgentString = "user agent";

        //act
        HttpsRequest request = new HttpsRequest(url, method, body, userAgentString);

        //assert
        assertEquals(url, TestReflection.getField(request, "url"));
        assertEquals(method, TestReflection.getField(request, "method"));
        assertArrayEquals(body, (byte[]) TestReflection.getField(request, "body"));
        assertEquals(userAgentString, ((Map<String, List<String>>)TestReflection.getField(request, "headers")).get("User-Agent").get(0));
    }
}
