/*
 * Copyright (c) Microsoft. All rights reserved.
 * Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device.hsm;

import com.microsoft.azure.sdk.iot.device.hsm.parser.ErrorResponse;
import com.microsoft.azure.sdk.iot.device.hsm.parser.SignRequest;
import com.microsoft.azure.sdk.iot.device.hsm.parser.SignResponse;
import com.microsoft.azure.sdk.iot.device.hsm.parser.TrustBundleResponse;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.https.HttpsMethod;
import com.microsoft.azure.sdk.iot.device.transport.https.HttpsRequest;
import com.microsoft.azure.sdk.iot.device.transport.https.HttpsResponse;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class HttpsHsmClientTest
{
    private final SignRequest mockedSignRequest = mock(SignRequest.class);
    private final HttpsResponse mockedHttpsResponse = mock(HttpsResponse.class);
    private final UnixDomainSocketChannel mockedUnixDomainSocketChannel = mock(UnixDomainSocketChannel.class);
    private final List<List<?>> requestArguments = new ArrayList<>();

    private static final String expectedBaseUrl = "https://some.base.url";
    private static final String expectedApiVersion = "1.2.3";
    private static final String expectedName = "someModuleName";
    private static final String expectedGenId = "gen1";
    private static final String requestJson = "{\"data\":\"payload\"}";
    private static final String responseJson = "{\"digest\":\"signed\"}";

    @Test
    public void constructorSavesBaseUrl() throws Exception
    {
        HttpsHsmClient client = new HttpsHsmClient(expectedBaseUrl, mockedUnixDomainSocketChannel);
        assertEquals(expectedBaseUrl, TestReflection.getField(client, "baseUrl"));
    }

    @Test
    public void signSuccessHttps() throws Exception
    {
        assertSignSuccess(expectedBaseUrl, false);
    }

    @Test
    public void signSuccessHttp() throws Exception
    {
        assertSignSuccess("http://some.base.url", true);
    }

    private void assertSignSuccess(String baseUrl, boolean http) throws Exception
    {
        SignResponse expectedResponse = mock(SignResponse.class);
        when(mockedSignRequest.toJson()).thenReturn(requestJson);
        when(mockedHttpsResponse.getStatus()).thenReturn(200);
        when(mockedHttpsResponse.getBody()).thenReturn(responseJson.getBytes(StandardCharsets.UTF_8));

        try (MockedConstruction<HttpsRequest> requests = mockRequests();
             MockedStatic<SignResponse> responses = mockStatic(SignResponse.class))
        {
            responses.when(() -> SignResponse.fromJson(responseJson)).thenReturn(expectedResponse);
            HttpsHsmClient client = new HttpsHsmClient(baseUrl, mockedUnixDomainSocketChannel);
            assertSame(expectedResponse, client.sign(expectedApiVersion, expectedName, mockedSignRequest, expectedGenId));

            assertEquals(1, requests.constructed().size());
            HttpsRequest request = requests.constructed().get(0);
            verify(request).setHeaderField("Content-Type", "application/json");
            verify(request).setHeaderField("Accept", "application/json");
            if (http)
            {
                verify(request).sendAsHttpRequest();
                verify(request, never()).send();
            }
            else
            {
                verify(request).send();
                verify(request, never()).sendAsHttpRequest();
            }
            assertEquals(baseUrl + "/modules/" + expectedName + "/genid/" + expectedGenId
                + "/sign?api-version=" + expectedApiVersion, requestArguments.get(0).get(0).toString());
            assertEquals(HttpsMethod.POST, requestArguments.get(0).get(1));
            assertArrayEquals(requestJson.getBytes(StandardCharsets.UTF_8), (byte[]) requestArguments.get(0).get(2));
            responses.verify(() -> SignResponse.fromJson(responseJson));
        }
    }

    @Test
    public void signSuccessWithUnix() throws Exception
    {
        byte[] headers = "headers".getBytes(StandardCharsets.UTF_8);
        byte[] body = requestJson.getBytes(StandardCharsets.UTF_8);
        when(mockedSignRequest.toJson()).thenReturn(requestJson);
        when(mockedHttpsResponse.getStatus()).thenReturn(200);
        when(mockedHttpsResponse.getBody()).thenReturn(responseJson.getBytes(StandardCharsets.UTF_8));
        when(mockedUnixDomainSocketChannel.read(any(byte[].class))).thenReturn(100, -1);

        try (MockedConstruction<HttpsRequest> requests = mockRequests();
             MockedStatic<HttpsRequestResponseSerializer> serializer = mockStatic(HttpsRequestResponseSerializer.class))
        {
            serializer.when(() -> HttpsRequestResponseSerializer.serializeRequest(any(HttpsRequest.class),
                anyString(), anyString(), anyString())).thenReturn(headers);
            serializer.when(() -> HttpsRequestResponseSerializer.deserializeResponse(any(BufferedReader.class)))
                .thenReturn(mockedHttpsResponse);
            HttpsHsmClient client = new HttpsHsmClient("unix:///var/run/hsm.sock", mockedUnixDomainSocketChannel);
            assertNotNull(client.sign(expectedApiVersion, expectedName, mockedSignRequest, expectedGenId));

            HttpsRequest request = requests.constructed().get(0);
            serializer.verify(() -> HttpsRequestResponseSerializer.serializeRequest(request,
                "/modules/" + expectedName + "/genid/" + expectedGenId + "/sign",
                "api-version=" + expectedApiVersion, "/var/run/hsm.sock"));
            serializer.verify(() -> HttpsRequestResponseSerializer.deserializeResponse(any(BufferedReader.class)));
            byte[] expectedOutput = new byte[headers.length + body.length];
            System.arraycopy(headers, 0, expectedOutput, 0, headers.length);
            System.arraycopy(body, 0, expectedOutput, headers.length, body.length);
            verify(mockedUnixDomainSocketChannel).write(expectedOutput);
            verify(mockedUnixDomainSocketChannel).open("/var/run/hsm.sock");
            verify(mockedUnixDomainSocketChannel).close();
            verify(request, never()).send();
        }
    }

    @Test
    public void signThrowsIfResponseIsNot200() throws Exception
    {
        when(mockedSignRequest.toJson()).thenReturn(requestJson);
        when(mockedHttpsResponse.getStatus()).thenReturn(401);
        when(mockedHttpsResponse.getBody()).thenReturn(responseJson.getBytes(StandardCharsets.UTF_8));
        try (MockedConstruction<HttpsRequest> requests = mockRequests();
             MockedStatic<ErrorResponse> errors = mockStatic(ErrorResponse.class))
        {
            HttpsHsmClient client = new HttpsHsmClient(expectedBaseUrl, mockedUnixDomainSocketChannel);
            assertThrows(TransportException.class,
                () -> client.sign(expectedApiVersion, expectedName, mockedSignRequest, expectedGenId));
            errors.verify(() -> ErrorResponse.fromJson(responseJson));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void getTrustBundleThrowsForNullApiVersion() throws Exception
    {
        new HttpsHsmClient(expectedBaseUrl, mockedUnixDomainSocketChannel).getTrustBundle(null);
    }

    @Test
    public void getTrustBundleSuccess() throws Exception
    {
        TrustBundleResponse expectedResponse = mock(TrustBundleResponse.class);
        when(mockedHttpsResponse.getStatus()).thenReturn(200);
        when(mockedHttpsResponse.getBody()).thenReturn("some trust bundle".getBytes(StandardCharsets.UTF_8));
        try (MockedConstruction<HttpsRequest> requests = mockRequests();
             MockedStatic<TrustBundleResponse> responses = mockStatic(TrustBundleResponse.class))
        {
            responses.when(() -> TrustBundleResponse.fromJson("some trust bundle")).thenReturn(expectedResponse);
            HttpsHsmClient client = new HttpsHsmClient(expectedBaseUrl, mockedUnixDomainSocketChannel);
            assertSame(expectedResponse, client.getTrustBundle(expectedApiVersion));
            assertEquals(1, requests.constructed().size());
            verify(requests.constructed().get(0)).send();
            assertEquals(expectedBaseUrl + "/trust-bundle?api-version=" + expectedApiVersion,
                requestArguments.get(0).get(0).toString());
            assertEquals(HttpsMethod.GET, requestArguments.get(0).get(1));
            responses.verify(() -> TrustBundleResponse.fromJson("some trust bundle"));
        }
    }

    @Test
    public void getTrustBundleThrowsIfResponseNot200() throws Exception
    {
        ErrorResponse expectedError = mock(ErrorResponse.class);
        String message = "The protons are out of control!";
        when(expectedError.getMessage()).thenReturn(message);
        when(mockedHttpsResponse.getStatus()).thenReturn(102);
        when(mockedHttpsResponse.getBody()).thenReturn("some trust bundle".getBytes(StandardCharsets.UTF_8));
        try (MockedConstruction<HttpsRequest> requests = mockRequests();
             MockedStatic<ErrorResponse> errors = mockStatic(ErrorResponse.class))
        {
            errors.when(() -> ErrorResponse.fromJson("some trust bundle")).thenReturn(expectedError);
            HttpsHsmClient client = new HttpsHsmClient(expectedBaseUrl, mockedUnixDomainSocketChannel);
            assertThrows(TransportException.class, () -> client.getTrustBundle(expectedApiVersion));
            verify(expectedError).getMessage();
            verify(requests.constructed().get(0)).send();
            errors.verify(() -> ErrorResponse.fromJson("some trust bundle"));
        }
    }

    private MockedConstruction<HttpsRequest> mockRequests()
    {
        return mockConstruction(HttpsRequest.class, (request, context) ->
        {
            requestArguments.add(new ArrayList<>(context.arguments()));
            when(request.send()).thenReturn(mockedHttpsResponse);
            when(request.sendAsHttpRequest()).thenReturn(mockedHttpsResponse);
            when(request.getBody()).thenReturn(requestJson.getBytes(StandardCharsets.UTF_8));
        });
    }
}
