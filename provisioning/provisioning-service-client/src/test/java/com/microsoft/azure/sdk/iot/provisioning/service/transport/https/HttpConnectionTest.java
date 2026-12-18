/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.service.transport.https;

import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import org.junit.runner.RunWith;

import javax.net.ssl.HttpsURLConnection;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;


/** Unit tests for HttpConnection.
 * Coverage : 78% method, 79% line */
public class HttpConnectionTest
{
    URL mockUrl = mock(URL.class);
    HttpsURLConnection mockUrlConn = mock(HttpsURLConnection.class);

    // Tests_SRS_HTTPSCONNECTION_25_001: [The constructor shall open a connection to the given URL.]
    @Test
    public void constructorOpensConnection() throws Exception
    {
        // Arrange
        final HttpMethod httpMethod = HttpMethod.PUT;


        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);


        // Act
        new HttpConnection(mockUrl, httpMethod);
        // Assert

        verify(mockUrl, atLeastOnce()).openConnection();
    }

    // Tests_SRS_HTTPSCONNECTION_25_002: [The constructor shall throw an IOException if the connection was unable to be opened.]
    // Assert
    @Test(expected = IOException.class)
    public void constructorThrowsIoExceptionIfCannotOpenConnection() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.PUT;

        when(mockUrl.getProtocol()).thenReturn("https");
        doThrow(new IOException()).when(mockUrl).openConnection();


        // Act
        new HttpConnection(mockUrl, httpsMethod);
    }

    // Tests_SRS_HTTPSCONNECTION_25_003: [The constructor shall set the HTTPS method to the given method.]
    @Test
    public void constructorSetsRequestMethod() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.PUT;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        // Act
        new HttpConnection(mockUrl, httpsMethod);
        // Assert

        verify(mockUrl, atLeastOnce()).openConnection();
    }

    // Tests_SRS_HTTPSCONNECTION_25_004: [If the URI given does not use the HTTPS protocol, the constructor shall throw an IllegalArgumentException.]
    // Assert
    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNonHttpsUrl() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.PUT;

        when(mockUrl.getProtocol()).thenReturn("http");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        // Act
        new HttpConnection(mockUrl, httpsMethod);
    }

    // Tests_SRS_HTTPSCONNECTION_25_005: [The function shall send a request to the URL given in the constructor.]
    @Test
    public void connectUsesCorrectUrl() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.PUT;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        // Act
        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Assert

        verify(mockUrlConn, atLeastOnce()).connect();
    }

    // Tests_SRS_HTTPSCONNECTION_25_006: [The function shall stream the request body, if present, through the connection.]
    @Test
    public void connectStreamsRequestBody() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.PUT;
        byte[] body = { 1, 2, 3 };
        final byte[] expectedBody = { 1, 2, 3 };
        OutputStream outputStream = mock(OutputStream.class);
        when(mockUrlConn.getOutputStream()).thenReturn(outputStream);

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        // Act
        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.writeOutput(body);
        body[0] = 5;
        conn.connect();
        // Assert

        verify(mockUrlConn).getOutputStream();
        verify(outputStream).write(expectedBody);
    }

    // Tests_SRS_HTTPSCONNECTION_25_007: [The function shall throw an IOException if the connection could not be established, or the server responded with a bad status code.]
    // Assert
    @Test(expected = IOException.class)
    public void connectThrowsIoExceptionIfCannotConnect() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.PUT;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        doThrow(new IOException()).when(mockUrlConn).connect();


        // Act
        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
    }

    // Tests_SRS_HTTPSCONNECTION_25_008: [The function shall set the request method.]
    @Test
    public void setRequestMethodSetsRequestMethod() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.PUT;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        // Act
        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.setRequestMethod(httpsMethod);
        // Assert

        verify(mockUrlConn, atLeastOnce()).setRequestMethod(httpsMethod.name());
    }

    // Tests_SRS_HTTPSCONNECTION_25_009: [The function shall throw an IllegalArgumentException if the request currently has a non-empty body and the new method is not a POST or a PUT.]
    // Assert
    @Test(expected = IllegalArgumentException.class)
    public void setRequestMethodRejectsNonPostOrPutIfHasBody() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final HttpMethod illegalHttpsMethod = HttpMethod.DELETE;
        final byte[] body = { 1, 2, 3 };

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name(), illegalHttpsMethod.name());


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.writeOutput(body);
        // Act
        conn.setRequestMethod(illegalHttpsMethod);
    }

    // Tests_SRS_HTTPSCONNECTION_25_010: [The function shall set the given request header field.]
    @Test
    public void setRequestHeaderSetsRequestHeader() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final String field = "test-field";
        final String value = "test-value";

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        // Act
        conn.setRequestHeader(field, value);
        // Assert

        verify(mockUrlConn, atLeastOnce()).setRequestProperty(field, value);
    }

    // Tests_SRS_HTTPSCONNECTION_25_011: [The function shall set the read timeout to the given value.]
    @Test
    public void setReadTimeoutSetsRequestTimeout() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.POST;
        final String field = "test-field";
        final String value = "test-value";
        final int timeout = 1;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        // Act
        conn.setReadTimeoutMillis(timeout);
        // Assert

        verify(mockUrlConn, atLeastOnce()).setReadTimeout(timeout);
    }

    // Tests_SRS_HTTPSCONNECTION_25_012: [The function shall save the body to be sent with the request.]
    // Assert
    @Test(expected = IllegalArgumentException.class)
    public void writeOutputFailsWhenMethodIsNotPostOrPut() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = { 1, 2 };

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        // Act
        conn.writeOutput(body);
    }

    // Tests_SRS_HTTPSCONNECTION_25_013: [The function shall throw an IllegalArgumentException if the request does not currently use method POST or PUT and the body is non-empty.]
    @Test
    public void writeOutputDoesNotFailWhenBodyIsEmpty() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final byte[] body = new byte[0];
        // Assert

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        // Act
        conn.writeOutput(body);
    }

    // Tests_SRS_HTTPSCONNECTION_25_014: [The function shall read from the input stream (response stream) and return the response.]
    @Test
    public void readInputCompletelyReadsInputStream() throws Exception
    {
        final InputStream mockIs = mock(InputStream.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        byte[] expectedResponse = { 1, 2, 3 };

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getInputStream()).thenReturn(mockIs);
        when(mockIs.read()).thenReturn(1, 2, 3, -1);


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        byte[] testResponse = conn.readInput();
        // Assert
        assertThat(testResponse, is(expectedResponse));
    }

    // Tests_SRS_HTTPSCONNECTION_25_015: [The function shall throw an IOException if the input stream could not be accessed.]
    // Assert
    @Test(expected = IOException.class)
    public void readInputFailsIfCannotAccessInputStream() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        doThrow(new IOException()).when(mockUrlConn).getInputStream();


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        conn.readInput();
    }

    // Tests_SRS_HTTPSCONNECTION_25_016: [The function shall close the input stream after it has been completely read.]
    @Test
    public void readInputClosesInputStream() throws Exception
    {
        final InputStream mockIs = mock(InputStream.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getInputStream()).thenReturn(mockIs);
        when(mockIs.read()).thenReturn(-1);


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        conn.readInput();
        // Assert

        verify(mockIs, atLeastOnce()).close();
    }

    // Tests_SRS_HTTPSCONNECTION_25_016: [The function shall close the input stream after it has been completely read.]
    @Test
    public void readInputClosesInputStreamEvenIfExceptionOccurs() throws Exception
    {
        final InputStream mockIs = mock(InputStream.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getInputStream()).thenReturn(mockIs);
        doThrow(new IOException("This is a test exception")).when(mockIs).read();


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();

        // Act
        try
        {
            conn.readInput();
        }
        catch (IOException e)
        {
            //expected exception, but not testing for it, so it can be ignored
        }

        // Assert

        verify(mockIs, times(1)).close();
    }

    // Tests_SRS_HTTPSCONNECTION_25_017: [The function shall read from the error stream and return the response.]
    @Test
    public void readErrorCompletelyReadsErrorStream() throws Exception
    {
        final InputStream mockIs = mock(InputStream.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        byte[] expectedError = { 1, 2, 3 };

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getErrorStream()).thenReturn(mockIs);
        when(mockIs.read()).thenReturn(1, 2, 3, -1);


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        byte[] testError = conn.readError();
        // Assert
        assertThat(testError, is(expectedError));
    }

    // Tests_SRS_HTTPSCONNECTION_25_017: [The function shall read from the error stream and return the response.]
    @Test
    public void readErrorReturnsEmptyErrorReasonIfNoErrorReason() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        byte[] expectedError = {};

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getErrorStream()).thenReturn(null);


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        byte[] testError = conn.readError();
        // Assert
        assertThat(testError, is(expectedError));
    }

    // Tests_SRS_HTTPSCONNECTION_25_018: [The function shall throw an IOException if the error stream could not be accessed.]
    // Assert
    @Test(expected = IOException.class)
    public void readErrorFailsIfCannotAccessErrorStream() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        doAnswer(invocation -> { throw new IOException(); }).when(mockUrlConn).getErrorStream();


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        conn.readError();
    }

    // Tests_SRS_HTTPSCONNECTION_25_019: [The function shall close the error stream after it has been completely read.]
    @Test
    public void readErrorClosesErrorStream() throws Exception
    {
        final InputStream mockIs = mock(InputStream.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getErrorStream()).thenReturn(mockIs);
        when(mockIs.read()).thenReturn(-1);


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        conn.readError();
        // Assert

        verify(mockIs, atLeastOnce()).close();
    }

    // Tests_SRS_HTTPSCONNECTION_25_019: [The function shall close the error stream after it has been completely read.]
    @Test
    public void readErrorClosesErrorStreamEvenIfExceptionOccurs() throws Exception
    {
        final InputStream mockIs = mock(InputStream.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getErrorStream()).thenReturn(mockIs);
        doThrow(new IOException("This is a test exception")).when(mockIs).read();


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();

        // Act
        try
        {
            conn.readError();
        }
        catch (IOException e)
        {
            //expected exception, but not testing for it, so it can be ignored
        }

        // Assert

        verify(mockIs, times(1)).close();
    }

    // Tests_SRS_HTTPSCONNECTION_25_020: [The function shall return the response status code.]
    @Test
    public void getResponseStatusReturnsResponseStatus() throws Exception
    {
        final InputStream mockIs = mock(InputStream.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final int status = 204;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getResponseCode()).thenReturn(status);


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        int testStatus = conn.getResponseStatus();
        // Assert
        assertThat(testStatus, is(status));
    }

    // Tests_SRS_HTTPSCONNECTION_25_021: [The function shall throw an IOException if no response was received.]
    // Assert
    @Test(expected = IOException.class)
    public void getResponseStatusFailsIfDidNotReceiveResponse() throws Exception
    {
        final InputStream mockIs = mock(InputStream.class);

        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        doThrow(new IOException()).when(mockUrlConn).getResponseCode();


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        conn.getResponseStatus();
    }

    // Tests_SRS_HTTPSCONNECTION_25_022: [The function shall return a mapping of header field names to the values associated with the header field name.]
    @Test
    public void getResponseHeadersReturnsResponseHeaders() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;
        final String field0 = "test-field0";
        final String value0 = "test-value0";
        final String field1 = "test-field1";
        final String value1 = "test-value1";
        final List<String> values0 = new LinkedList<>();
        values0.add(value0);
        final List<String> values1 = new LinkedList<>();
        values1.add(value1);
        final Map<String, List<String>> responseHeaders = new HashMap<>();
        responseHeaders.put(field0, values0);
        responseHeaders.put(field1, values1);

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        when(mockUrlConn.getHeaderFields()).thenReturn(responseHeaders);


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();

        // Act
        Map<String, List<String>> testResponseHeaders = conn.getResponseHeaders();
        // Assert
        assertThat(testResponseHeaders.size(),
                is(responseHeaders.size()));
        // the list of values for each field is of size 1, so the lists
        // can be directly compared.
        assertThat(testResponseHeaders.get(field0),is(responseHeaders.get(field0)));
        assertThat(testResponseHeaders.get(field1),is(responseHeaders.get(field1)));
    }

    // Tests_SRS_HTTPSCONNECTION_25_023: [The function shall throw an IOException if no response was received.]
    // Assert
    @Test(expected = IOException.class)
    public void getResponseHeadersFailsIfDidNotReceiveResponse() throws Exception
    {
        // Arrange
        final HttpMethod httpsMethod = HttpMethod.GET;

        when(mockUrl.getProtocol()).thenReturn("https");
        when(mockUrl.openConnection()).thenReturn(mockUrlConn);
        when(mockUrlConn.getRequestMethod()).thenReturn(httpsMethod.name());
        doAnswer(invocation -> { throw new IOException(); }).when(mockUrlConn).getHeaderFields();


        HttpConnection conn = new HttpConnection(mockUrl, httpsMethod);
        conn.connect();
        // Act
        conn.getResponseHeaders();
    }
}
