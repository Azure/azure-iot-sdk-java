// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.contract;

import com.microsoft.azure.sdk.iot.provisioning.service.transport.https.HttpMethod;
import com.microsoft.azure.sdk.iot.provisioning.service.transport.https.HttpRequest;
import com.microsoft.azure.sdk.iot.provisioning.service.transport.https.HttpResponse;
import com.microsoft.azure.sdk.iot.provisioning.service.auth.ProvisioningConnectionString;
import com.microsoft.azure.sdk.iot.provisioning.service.auth.ProvisioningSasToken;
import com.microsoft.azure.sdk.iot.provisioning.service.exceptions.ProvisioningServiceClientException;
import com.microsoft.azure.sdk.iot.provisioning.service.exceptions.ProvisioningServiceClientExceptionManager;
import com.microsoft.azure.sdk.iot.provisioning.service.exceptions.ProvisioningServiceClientTransportException;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Unit tests for Device Provisioning Service Contract APIs for HTTP.
 * 100% methods, 98% lines covered
 *    * impossible enum condition on getHttpMethodFromDeviceRegistrationMethod
 */
public class ContractApiHttpTest
{
    ProvisioningSasToken mockedProvisioningSasToken = mock(ProvisioningSasToken.class);

    ProvisioningConnectionString mockedProvisioningConnectionString = mock(ProvisioningConnectionString.class);

    HttpRequest mockedHttpRequest = mock(HttpRequest.class);

    HttpResponse mockedHttpResponse = mock(HttpResponse.class);

    URL mockedURL = mock(URL.class);

    private final String VALID_PATH = "a/b";
    private final Map<String, String> VALID_HEADER = new HashMap<>();
    private final String VALID_PAYLOAD = "{}";
    private final byte[] VALID_BODY = VALID_PAYLOAD.getBytes(StandardCharsets.UTF_8);
    private final int VALID_SUCCESS_STATUS = 200;
    private final String VALID_SUCCESS_MESSAGE = "success";
    private final String VALID_SASTOKEN = "validSas";
    private final String VALID_HOST_NAME = "testProvisioningHostName.azure.net";



    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_001: [The constructor shall store the provided connection string.] */
    @Test
    public void privateConstructorSucceeded() throws Exception
    {
        // arrange

        // act
        ContractApiHttp httpDeviceRegistrationClient = TestReflection.newInstance(ContractApiHttp.class, new Class[]{ProvisioningConnectionString.class}, mockedProvisioningConnectionString);

        // assert
        assertNotNull(httpDeviceRegistrationClient);
        assertEquals(mockedProvisioningConnectionString, TestReflection.getField(httpDeviceRegistrationClient, "provisioningConnectionString"));
    }

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_002: [The constructor shall throw IllegalArgumentException if the connection string is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void privateConstructorThrowsOnNullConnectionString() throws Exception
    {
        // arrange

        // act
        TestReflection.newInstance(ContractApiHttp.class, new Class[]{ProvisioningConnectionString.class}, (ProvisioningConnectionString)null);

        // assert
    }

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_003: [The createFromConnectionString shall throw IllegalArgumentException if the input string is null, threw by the constructor.] */
    @Test (expected = IllegalArgumentException.class)
    public void createFromConnectionStringThrowsOnNullConnectionString() throws Exception
    {
        // arrange
        final ProvisioningConnectionString provisioningConnectionString = null;

        // act
        ContractApiHttp.createFromConnectionString(provisioningConnectionString);

        // assert
    }

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_004: [The createFromConnectionString shall create a new ContractApiHttp instance and return it.] */
    @Test
    public void createFromConnectionStringSucceeded() throws Exception
    {
        // arrange
        final ProvisioningConnectionString provisioningConnectionString = mockedProvisioningConnectionString;

        // act
        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(provisioningConnectionString);

        // assert
        assertNotNull(contractApiHttp);
    }

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_005: [The request shall create a SAS token based on the connection string.*/
    @Test
    public void requestCreatesSasToken() throws Exception
    {
        // arrange

        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        java.util.List<MockedConstruction.Context> constructedHttpRequestContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context));
             MockedConstruction<HttpRequest> constructedHttpRequest = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(delegatesTo(mockedHttpRequest)), (created, context) -> constructedHttpRequestContexts.add(context));
             MockedStatic<ProvisioningServiceClientExceptionManager> staticProvisioningServiceClientExceptionManager = mockStatic(ProvisioningServiceClientExceptionManager.class))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(VALID_SUCCESS_STATUS);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getBody()).thenReturn(VALID_BODY);
        when(mockedHttpResponse.getHeaderFields()).thenReturn(VALID_HEADER);



        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);


        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(VALID_SUCCESS_STATUS);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getBody()).thenReturn(VALID_BODY);
        when(mockedHttpResponse.getHeaderFields()).thenReturn(VALID_HEADER);

        try
        {



        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                VALID_HEADER,
                VALID_PAYLOAD);

        }
        finally
        {
            assertEquals(1L, constructedProvisioningSasTokenContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), mockedProvisioningConnectionString)).count());
            verify(mockedHttpRequest).setHeaderField("authorization", VALID_SASTOKEN);
            verify(mockedProvisioningConnectionString, atLeastOnce()).getHostName();
            assertEquals(1L, constructedHttpRequestContexts.stream().filter(context -> context.arguments().size() == 3 && java.util.Objects.deepEquals(context.arguments().get(1), HttpMethod.PUT) && java.util.Objects.deepEquals(context.arguments().get(2), VALID_PAYLOAD.getBytes(StandardCharsets.UTF_8))).count());
            verify(mockedHttpRequest, atLeastOnce()).send();
            verify(mockedHttpResponse, atLeastOnce()).getStatus();
            verify(mockedHttpResponse, atLeastOnce()).getErrorReason();
            staticProvisioningServiceClientExceptionManager.verify(() -> ProvisioningServiceClientExceptionManager.httpResponseVerification(VALID_SUCCESS_STATUS, VALID_SUCCESS_MESSAGE), atLeastOnce());
        }

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_006: [If the request get problem to create the SAS token, it shall throw IllegalArgumentException.*/
    @Test (expected = IllegalArgumentException.class)
    public void requestThrowsOnSasToken() throws Exception
    {
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedProvisioningConnectionString.getSharedAccessKey()).thenReturn("");
        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);
        contractApiHttp.request(HttpMethod.PUT, VALID_PATH, VALID_HEADER, VALID_PAYLOAD);
    }

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_007: [The request shall create a HTTP URL based on the Device Registration path.*/
    @Test
    public void requestCreatesURL() throws Exception
    {
        // arrange


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        java.util.List<MockedConstruction.Context> constructedHttpRequestContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context));
             MockedConstruction<HttpRequest> constructedHttpRequest = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(delegatesTo(mockedHttpRequest)), (created, context) -> constructedHttpRequestContexts.add(context));
             MockedStatic<ProvisioningServiceClientExceptionManager> staticProvisioningServiceClientExceptionManager = mockStatic(ProvisioningServiceClientExceptionManager.class))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(VALID_SUCCESS_STATUS);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getBody()).thenReturn(VALID_BODY);
        when(mockedHttpResponse.getHeaderFields()).thenReturn(VALID_HEADER);



        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);
        String expectedURL = "https://" + VALID_HOST_NAME + "/" + VALID_PATH + "?api-version=" + SDKUtils.getServiceApiVersion();

        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                VALID_HEADER,
                VALID_PAYLOAD);

        // assert
        assertEquals(1, constructedHttpRequestContexts.size());
        assertEquals(expectedURL, constructedHttpRequestContexts.get(0).arguments().get(0).toString());

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_008: [If the provided path is null or empty, the request shall throw IllegalArgumentException.*/
    @Test (expected = IllegalArgumentException.class)
    public void requestThrowsOnNullPath() throws Exception
    {
        // arrange


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context)))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);



        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);

        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                null,
                VALID_HEADER,
                VALID_PAYLOAD);

        // assert

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_009: [If the provided path contains not valid characters, the request shall throw IllegalArgumentException.*/
    @Test (expected = IllegalArgumentException.class)
    public void requestThrowsOnEmptyPath() throws Exception
    {
        // arrange


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context)))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);



        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);

        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                "",
                VALID_HEADER,
                VALID_PAYLOAD);

        // assert

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_009: [If the provided path contains not valid characters, the request shall throw IllegalArgumentException.*/
    @Test (expected = IllegalArgumentException.class)
    public void requestThrowsOnWrongPath() throws Exception
    {
        // arrange


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context)))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        // A nonnumeric port makes URL construction fail without opening a connection.
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME + ":invalid");



        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);

        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                VALID_HEADER,
                VALID_PAYLOAD);

        // assert

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_010: [The request shall create a new HttpRequest.*/
    @Test
    public void requestCreatesHttpRequest() throws Exception
    {
        // arrange

        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        java.util.List<MockedConstruction.Context> constructedHttpRequestContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context));
             MockedConstruction<HttpRequest> constructedHttpRequest = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(delegatesTo(mockedHttpRequest)), (created, context) -> constructedHttpRequestContexts.add(context));
             MockedStatic<ProvisioningServiceClientExceptionManager> staticProvisioningServiceClientExceptionManager = mockStatic(ProvisioningServiceClientExceptionManager.class))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(VALID_SUCCESS_STATUS);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getBody()).thenReturn(VALID_BODY);
        when(mockedHttpResponse.getHeaderFields()).thenReturn(VALID_HEADER);


        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);


        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(VALID_SUCCESS_STATUS);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getBody()).thenReturn(VALID_BODY);
        when(mockedHttpResponse.getHeaderFields()).thenReturn(VALID_HEADER);

        try
        {



        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                VALID_HEADER,
                VALID_PAYLOAD);

        }
        finally
        {
            assertEquals(1L, constructedProvisioningSasTokenContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), mockedProvisioningConnectionString)).count());
            verify(mockedHttpRequest).setHeaderField("authorization", VALID_SASTOKEN);
            verify(mockedProvisioningConnectionString, atLeastOnce()).getHostName();
            assertEquals(1L, constructedHttpRequestContexts.stream().filter(context -> context.arguments().size() == 3 && java.util.Objects.deepEquals(context.arguments().get(1), HttpMethod.PUT) && java.util.Objects.deepEquals(context.arguments().get(2), VALID_PAYLOAD.getBytes(StandardCharsets.UTF_8))).count());
            verify(mockedHttpRequest, atLeastOnce()).send();
            verify(mockedHttpResponse, atLeastOnce()).getStatus();
            verify(mockedHttpResponse, atLeastOnce()).getErrorReason();
            staticProvisioningServiceClientExceptionManager.verify(() -> ProvisioningServiceClientExceptionManager.httpResponseVerification(VALID_SUCCESS_STATUS, VALID_SUCCESS_MESSAGE), atLeastOnce());
        }

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_011: [If the request get problem creating the HttpRequest, it shall throw ProvisioningServiceClientTransportException.*/
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void requestThrowsOnHttpRequestFailed() throws Exception
    {
        IOException failure = new IOException("Cannot open connection");
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        try (MockedConstruction<ProvisioningSasToken> tokens = mockConstruction(ProvisioningSasToken.class,
                (token, context) -> when(token.toString()).thenReturn(VALID_SASTOKEN));
             MockedConstruction<URL> urls = mockConstruction(URL.class, (url, context) -> {
                 when(url.getProtocol()).thenReturn("https");
                 when(url.openConnection()).thenThrow(failure);
             }))
        {
            ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);
            try
            {
                contractApiHttp.request(HttpMethod.PUT, VALID_PATH, VALID_HEADER, VALID_PAYLOAD);
            }
            catch (ProvisioningServiceClientTransportException e)
            {
                assertSame(failure, e.getCause());
                assertEquals(1, urls.constructed().size());
                verify(urls.constructed().get(0)).openConnection();
                throw e;
            }
        }
    }

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_012: [The request shall fill the http header with the standard parameters.] */
    @Test
    public void requestCreateHttpHeader() throws Exception
    {
        // arrange
        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        java.util.List<MockedConstruction.Context> constructedHttpRequestContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context));
             MockedConstruction<HttpRequest> constructedHttpRequest = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(delegatesTo(mockedHttpRequest)), (created, context) -> constructedHttpRequestContexts.add(context));
             MockedStatic<ProvisioningServiceClientExceptionManager> staticProvisioningServiceClientExceptionManager = mockStatic(ProvisioningServiceClientExceptionManager.class))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(VALID_SUCCESS_STATUS);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getBody()).thenReturn(VALID_BODY);
        when(mockedHttpResponse.getHeaderFields()).thenReturn(VALID_HEADER);




        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                VALID_HEADER,
                VALID_PAYLOAD);

        // assert

        verify(mockedHttpRequest, times(1)).setHeaderField("authorization", VALID_SASTOKEN);
        verify(mockedHttpRequest, times(1)).setHeaderField("Request-Id", "1001");
        verify(mockedHttpRequest, times(1)).setHeaderField("Accept", "application/json");
        verify(mockedHttpRequest, times(1)).setHeaderField("Content-Type", "application/json");
        verify(mockedHttpRequest, times(1)).setHeaderField("Content-Length", String.valueOf(VALID_PAYLOAD.length()));
        verify(mockedHttpRequest, times(1)).setHeaderField("charset", "utf-8");

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_013: [The request shall add the headerParameters to the http header, if provided.] */
    @Test
    public void requestAddHttpHeader() throws Exception
    {
        // arrange
        final Map<String, String> header = new HashMap<String, String>()
        {
            {
                put("key1", "val1");
                put("key2", "val2");
                put("key3", "val3");
            }
        };


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        java.util.List<MockedConstruction.Context> constructedHttpRequestContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context));
             MockedConstruction<HttpRequest> constructedHttpRequest = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(delegatesTo(mockedHttpRequest)), (created, context) -> constructedHttpRequestContexts.add(context));
             MockedStatic<ProvisioningServiceClientExceptionManager> staticProvisioningServiceClientExceptionManager = mockStatic(ProvisioningServiceClientExceptionManager.class))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(VALID_SUCCESS_STATUS);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getBody()).thenReturn(VALID_BODY);
        when(mockedHttpResponse.getHeaderFields()).thenReturn(VALID_HEADER);



        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);

        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                header,
                VALID_PAYLOAD);

        // assert

        verify(mockedHttpRequest, times(1)).setHeaderField("key1", "val1");
        verify(mockedHttpRequest, times(1)).setHeaderField("key2", "val2");
        verify(mockedHttpRequest, times(1)).setHeaderField("key3", "val3");

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_014: [The request shall send the request to the Device Provisioning Service by using the HttpRequest.send().*/
    @Test
    public void requestSendsHttpRequest() throws Exception
    {
        // arrange
        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        java.util.List<MockedConstruction.Context> constructedHttpRequestContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context));
             MockedConstruction<HttpRequest> constructedHttpRequest = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(delegatesTo(mockedHttpRequest)), (created, context) -> constructedHttpRequestContexts.add(context));
             MockedStatic<ProvisioningServiceClientExceptionManager> staticProvisioningServiceClientExceptionManager = mockStatic(ProvisioningServiceClientExceptionManager.class))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(VALID_SUCCESS_STATUS);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getBody()).thenReturn(VALID_BODY);
        when(mockedHttpResponse.getHeaderFields()).thenReturn(VALID_HEADER);




        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                VALID_HEADER,
                VALID_PAYLOAD);

        // assert

        verify(mockedHttpRequest, times(1)).send();

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_015: [If the HttpRequest failed send the message, the request shall throw ProvisioningServiceClientTransportException, threw by the callee.*/
    @Test (expected = ProvisioningServiceClientException.class)
    public void requestThrowsOnSendHttpRequestFailed() throws Exception
    {
        // arrange


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        java.util.List<MockedConstruction.Context> constructedHttpRequestContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context));
             MockedConstruction<HttpRequest> constructedHttpRequest = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(delegatesTo(mockedHttpRequest)), (created, context) -> constructedHttpRequestContexts.add(context)))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        doThrow(new IOException("Cannot send request")).when(mockedHttpRequest).send();



        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);

        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                VALID_HEADER,
                VALID_PAYLOAD);

        // assert

        }
}

    /* SRS_HTTP_DEVICE_REGISTRATION_CLIENT_21_016: [If the Device Provisioning Service respond to the HttpRequest with any error code, the request shall throw the appropriated ProvisioningServiceClientException, by calling ProvisioningServiceClientExceptionManager.responseVerification().*/
    @Test (expected = ProvisioningServiceClientException.class)
    public void requestThrowsOnDeviceProvisioningServiceError() throws Exception
    {
        // arrange


        java.util.List<MockedConstruction.Context> constructedProvisioningSasTokenContexts = new java.util.ArrayList<>();
        java.util.List<MockedConstruction.Context> constructedHttpRequestContexts = new java.util.ArrayList<>();
        try (MockedConstruction<ProvisioningSasToken> constructedProvisioningSasToken = mockConstruction(ProvisioningSasToken.class, withSettings().defaultAnswer(delegatesTo(mockedProvisioningSasToken)), (created, context) -> constructedProvisioningSasTokenContexts.add(context));
             MockedConstruction<HttpRequest> constructedHttpRequest = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(delegatesTo(mockedHttpRequest)), (created, context) -> constructedHttpRequestContexts.add(context)))
        {

        when(mockedProvisioningSasToken.toString()).thenReturn(VALID_SASTOKEN);
        when(mockedProvisioningConnectionString.getHostName()).thenReturn(VALID_HOST_NAME);
        when(mockedHttpRequest.send()).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getStatus()).thenReturn(401);
        when(mockedHttpResponse.getErrorReason()).thenReturn(VALID_SUCCESS_MESSAGE.getBytes(StandardCharsets.UTF_8));



        ContractApiHttp contractApiHttp = ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString);

        // act
        contractApiHttp.request(
                HttpMethod.PUT,
                VALID_PATH,
                VALID_HEADER,
                VALID_PAYLOAD);

        // assert

        }
}
}
