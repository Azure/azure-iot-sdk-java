// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.https;

import com.microsoft.azure.sdk.iot.device.*;
import com.microsoft.azure.sdk.iot.device.transport.IotHubServiceException;
import com.microsoft.azure.sdk.iot.device.transport.ProtocolException;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.IotHubListener;
import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import org.junit.Before;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URL;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.*;

/**
 * Unit tests for HttpsIotHubConnection.
 * Methods: 100%
 * Lines: 90%
 */
public class HttpsIotHubConnectionTest
{
    private org.mockito.MockedConstruction<IotHubEventUri> constructedIotHubEventUri;
    private final java.util.List<java.util.List<?>> constructedIotHubEventUriArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubRejectUri> constructedIotHubRejectUri;
    private final java.util.List<java.util.List<?>> constructedIotHubRejectUriArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<HttpsRequest> constructedHttpsRequest;
    private final java.util.List<java.util.List<?>> constructedHttpsRequestArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubAbandonUri> constructedIotHubAbandonUri;
    private final java.util.List<java.util.List<?>> constructedIotHubAbandonUriArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubCompleteUri> constructedIotHubCompleteUri;
    private final java.util.List<java.util.List<?>> constructedIotHubCompleteUriArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubMessageUri> constructedIotHubMessageUri;
    private final java.util.List<java.util.List<?>> constructedIotHubMessageUriArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<HttpsResponse> constructedHttpsResponse;
    private final java.util.List<java.util.List<?>> constructedHttpsResponseArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubUri> constructedIotHubUri;
    private final java.util.List<java.util.List<?>> constructedIotHubUriArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<HttpsSingleMessage> constructedHttpsSingleMessage;
    private final java.util.List<java.util.List<?>> constructedHttpsSingleMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<IotHubTransportMessage> constructedIotHubTransportMessage;
    private final java.util.List<java.util.List<?>> constructedIotHubTransportMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Message> constructedMessage;
    private final java.util.List<java.util.List<?>> constructedMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MessageProperty> constructedMessageProperty;
    private final java.util.List<java.util.List<?>> constructedMessagePropertyArguments = new java.util.ArrayList<>();
    private org.mockito.MockedStatic<IotHubStatusCode> staticIotHubStatusCode;
    private org.mockito.MockedStatic<HttpsSingleMessage> staticHttpsSingleMessage;
    @org.junit.Before
    public void initializeMockitoScopes() throws Exception
    {
        constructedIotHubEventUri = mockConstruction(IotHubEventUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockUri)), (mock, context) -> constructedIotHubEventUriArguments.add(context.arguments()));
        constructedIotHubRejectUri = mockConstruction(IotHubRejectUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockUriIotHubRejectUri)), (mock, context) -> constructedIotHubRejectUriArguments.add(context.arguments()));
        constructedHttpsRequest = mockConstruction(HttpsRequest.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockRequest)), (mock, context) -> constructedHttpsRequestArguments.add(context.arguments()));
        constructedIotHubAbandonUri = mockConstruction(IotHubAbandonUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockUriIotHubAbandonUri)), (mock, context) -> constructedIotHubAbandonUriArguments.add(context.arguments()));
        constructedIotHubCompleteUri = mockConstruction(IotHubCompleteUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockUriIotHubCompleteUri)), (mock, context) -> constructedIotHubCompleteUriArguments.add(context.arguments()));
        constructedIotHubMessageUri = mockConstruction(IotHubMessageUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockUriIotHubMessageUri)), (mock, context) -> constructedIotHubMessageUriArguments.add(context.arguments()));
        constructedHttpsResponse = mockConstruction(HttpsResponse.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockResponse)), (mock, context) -> constructedHttpsResponseArguments.add(context.arguments()));
        constructedIotHubUri = mockConstruction(IotHubUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockIotHubUri)), (mock, context) -> constructedIotHubUriArguments.add(context.arguments()));
        constructedHttpsSingleMessage = mockConstruction(HttpsSingleMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockMsg)), (mock, context) -> constructedHttpsSingleMessageArguments.add(context.arguments()));
        constructedIotHubTransportMessage = mockConstruction(IotHubTransportMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMessage)), (mock, context) -> constructedIotHubTransportMessageArguments.add(context.arguments()));
        constructedMessage = mockConstruction(Message.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMessageMessage)), (mock, context) -> constructedMessageArguments.add(context.arguments()));
        constructedMessageProperty = mockConstruction(MessageProperty.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockProperty)), (mock, context) -> constructedMessagePropertyArguments.add(context.arguments()));
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockRequest.setHeaderField(anyString(), nullable(String.class))).thenReturn(mockRequest);
        staticHttpsSingleMessage = mockStatic(HttpsSingleMessage.class);
        staticHttpsSingleMessage.when(() -> HttpsSingleMessage.parseHttpsMessage(any(Message.class))).thenReturn(mockMsg);
        staticHttpsSingleMessage.when(() -> HttpsSingleMessage.parseHttpsMessage(any(HttpsResponse.class))).thenReturn(mockMsg);
        when(mockMsg.toMessage()).thenReturn(mockedMessage);
        when(mockUri.toString()).thenReturn("test.iothub/devices/test/messages");
        when(mockUriIotHubRejectUri.toString()).thenReturn("test.iothub/devices/test/messages");
        when(mockUriIotHubAbandonUri.toString()).thenReturn("test.iothub/devices/test/messages");
        when(mockUriIotHubCompleteUri.toString()).thenReturn("test.iothub/devices/test/messages");
        when(mockUriIotHubMessageUri.toString()).thenReturn("test.iothub/devices/test/messages");
        when(mockIotHubUri.toString()).thenReturn("test.iothub/devices/test/messages");
        when(mockMsg.getBody()).thenReturn(new byte[0]);
        when(mockMsg.getProperties()).thenReturn(new MessageProperty[0]);
        when(mockConfig.getProxySettings()).thenReturn(null);
        when(mockConfig.getAuthenticationProvider().getSSLContext()).thenReturn(mockedContext);
        when(mockedMessage.getProperties()).thenReturn(new MessageProperty[0]);
        staticIotHubStatusCode = mockStatic(IotHubStatusCode.class, CALLS_REAL_METHODS);
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (staticIotHubStatusCode != null) staticIotHubStatusCode.close();
        if (staticHttpsSingleMessage != null) staticHttpsSingleMessage.close();
        if (constructedIotHubEventUri != null) constructedIotHubEventUri.close();
        if (constructedIotHubRejectUri != null) constructedIotHubRejectUri.close();
        if (constructedHttpsRequest != null) constructedHttpsRequest.close();
        if (constructedIotHubAbandonUri != null) constructedIotHubAbandonUri.close();
        if (constructedIotHubCompleteUri != null) constructedIotHubCompleteUri.close();
        if (constructedIotHubMessageUri != null) constructedIotHubMessageUri.close();
        if (constructedHttpsResponse != null) constructedHttpsResponse.close();
        if (constructedIotHubUri != null) constructedIotHubUri.close();
        if (constructedHttpsSingleMessage != null) constructedHttpsSingleMessage.close();
        if (constructedIotHubTransportMessage != null) constructedIotHubTransportMessage.close();
        if (constructedMessage != null) constructedMessage.close();
        if (constructedMessageProperty != null) constructedMessageProperty.close();
    }

    private IotHubEventUri mockUri = mock(IotHubEventUri.class);
    private IotHubStatusCode mockStatusCode = IotHubStatusCode.OK;
    private IotHubRejectUri mockUriIotHubRejectUri = mock(IotHubRejectUri.class);
    private SSLContext mockedContext = mock(SSLContext.class);
    private IotHubAbandonUri mockUriIotHubAbandonUri = mock(IotHubAbandonUri.class);
    private IotHubCompleteUri mockUriIotHubCompleteUri = mock(IotHubCompleteUri.class);
    private IotHubMessageUri mockUriIotHubMessageUri = mock(IotHubMessageUri.class);
    private Message mockedMessageMessage = mock(Message.class, RETURNS_DEEP_STUBS);
    private MessageProperty mockProperty = mock(MessageProperty.class);

    ClientConfiguration mockConfig = mock(ClientConfiguration.class, RETURNS_DEEP_STUBS);
    IotHubUri mockIotHubUri = mock(IotHubUri.class);
    URL mockUrl = mock(URL.class);
    HttpsSingleMessage mockMsg = mock(HttpsSingleMessage.class, RETURNS_DEEP_STUBS);
    IotHubTransportMessage mockedMessage = mock(IotHubTransportMessage.class, RETURNS_DEEP_STUBS);
    HttpsRequest mockRequest = mock(HttpsRequest.class);
    HttpsResponse mockResponse = mock(HttpsResponse.class);
    IotHubListener mockedListener = mock(IotHubListener.class);
    ProtocolException mockedProtocolConnectionStatusException = mock(ProtocolException.class);
    HttpsResponse mockResponseMessage = mock(HttpsResponse.class);
    IotHubTransportMessage mockedTransportMessage = mock(IotHubTransportMessage.class, RETURNS_DEEP_STUBS);
    ScheduledExecutorService mockedScheduledExecutorService = mock(ScheduledExecutorService.class);
    ProxySettings mockProxySettings = mock(ProxySettings.class);

    private static final char[] testSasToken = "SharedAccessSignature sr=test&sig=test&se=0".toCharArray();

    @Before
    public void setup() throws IOException, TransportException
    {
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(testSasToken);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_002: [The function shall send a request to the URL 'https://[iotHubHostname]/devices/[deviceId]/messages/events?api-version=2016-02-03'.] 
    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_001: [The constructor shall save the client configuration.]
    @Test
    public void sendEventHasCorrectUrl() throws IOException, TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String eventUri = "test-event-uri";
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUri.toString()).thenReturn(eventUri);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        final String expectedUrl = "https://" + eventUri;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedUrl, constructedHttpsRequestArguments.get(0).get(0).toString());
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_003: [The function shall send a POST request.]
    @Test
    public void sendEventSendsPostRequest() throws TransportException
    {
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        final HttpsMethod expectedMethod = HttpsMethod.POST;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(null, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_004: [The function shall set the request body to the message body.]
    @Test
    public void sendEventSendsMessageBody() throws TransportException
    {
        final byte[] body = { 0x61, 0x62 };
        when(mockMsg.getBody()).thenReturn(body);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(body, constructedHttpsRequestArguments.get(0).get(2));
        org.junit.Assert.assertEquals(null, constructedHttpsRequestArguments.get(0).get(4));
    }

    @Test
    public void sendEventSendsMessageBodyWithProxy() throws TransportException
    {
        final byte[] body = { 0x61, 0x62 };
        when(mockMsg.getBody()).thenReturn(body);
        when(mockConfig.getProxySettings()).thenReturn(mockProxySettings);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(body, constructedHttpsRequestArguments.get(0).get(2));
        org.junit.Assert.assertEquals(mockProxySettings, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_005: [The function shall write each message property as a request header.]
    @Test
    public void sendEventSendsMessageProperties() throws TransportException
    {
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        verify(mockRequest, atLeastOnce()).setHeaderField(propertyName, propertyValue);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_006: [The function shall set the request read timeout to be the configuration parameter readTimeoutMillis.]
    @Test
    public void sendEventSetsReadTimeout() throws TransportException
    {
        final int readTimeoutMillis = 10;
        when(mockConfig.getHttpsReadTimeout()).thenReturn(readTimeoutMillis);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        verify(mockRequest, atLeastOnce()).setReadTimeout(readTimeoutMillis);
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_25_040: [The function shall set the IotHub SSL context by calling setSSLContext on the request.]
    @Test
    public void sendEventSetsIotHubSSLContext() throws IOException, TransportException
    {
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getSasTokenAuthentication().getSSLContext()).thenReturn(mockedContext);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        verify(mockRequest, times(1)).setSSLContext(mockedContext);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_007: [The function shall set the header field 'authorization' to be a valid SAS token generated from the configuration parameters.]
    @Test
    public void sendEventSetsAuthToSasToken() throws IOException, TransportException
    {
        final String iotHubHostname = "test-iothubname";
        final String deviceId = "test-device-key";
        final String deviceKey = "test-device-key";
        final char[] tokenStr = "test-token-str".toCharArray();
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(tokenStr);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)authorization"), eq(String.valueOf(tokenStr)));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_008: [The function shall set the header field 'iothub-to' to be '/devices/[deviceId]/messages/events'.]
    @Test
    public void sendEventSetsIotHubToToPath() throws TransportException
    {
        final String path = "test-path";
        when(mockUri.getPath()).thenReturn(path);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)iothub-to"), eq(path));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_34_073: [If the provided message has a content encoding, this function shall set the request header to include that value with the key "iothub-contentencoding".]
    // Tests_SRS_HTTPSIOTHUBCONNECTION_34_074: [If the provided message has a content type, this function shall set the request header to include that value with the key "iothub-contenttype".]
    @Test
    public void sendEventSetsIotHubContentTypeAndEncoding() throws TransportException
    {
        final String contentType = "application/json";
        final String contentEncoding = "utf-8";
        when(mockUri.getPath()).thenReturn("some path");
        when(mockedMessage.getContentType()).thenReturn(contentType);
        when(mockedMessage.getContentEncoding()).thenReturn(contentEncoding);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);

        //act
        conn.sendMessage(mockedMessage);

        verify(mockRequest, atLeastOnce()).setHeaderField(MessageProperty.IOTHUB_CONTENT_TYPE, contentType);
        verify(mockRequest, atLeastOnce()).setHeaderField(MessageProperty.IOTHUB_CONTENT_ENCODING, contentEncoding);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_34_075: [If the provided message has a creation time utc, this function shall set the request header to include that value with the key "iothub-contenttype".]
    @Test
    public void sendEventSetsCreationTimeUtcIfPresent() throws TransportException
    {
        final String expectedCreationTimeUTCString = "1969-12-31T16:00:00.0000000";
        when(mockUri.getPath()).thenReturn("some path");
        when(mockedMessage.getCreationTimeUTC()).thenReturn(new Date(0));
        when(mockedMessage.getCreationTimeUTCString()).thenReturn(expectedCreationTimeUTCString);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);

        //act
        conn.sendMessage(mockedMessage);

        verify(mockRequest, atLeastOnce()).setHeaderField(MessageProperty.IOTHUB_CREATION_TIME_UTC, expectedCreationTimeUTCString);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_009: [The function shall set the header field 'content-type' to be the message content type.]
    @Test
    public void sendEventSetsContentTypeCorrectly() throws TransportException
    {
        final String contentType = "test-content-type";
        when(mockMsg.getContentType()).thenReturn(contentType);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        conn.sendMessage(mockedMessage);

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)content-type"), eq(contentType));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_010: [The function shall return a ResponseMessage with the status and payload.]
    @Test
    public void sendEventReturnsCorrectResponse() throws TransportException
    {
        final byte[] body = {'A', 'B', 'C', '\0'};
        final int statusVal = 200;
        final IotHubStatusCode status = IotHubStatusCode.getIotHubStatusCode(statusVal);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getBody()).thenReturn(body);
        when(mockResponse.getStatus()).thenReturn(statusVal);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);

        IotHubStatusCode iotHubStatusCode = conn.sendMessage(mockedMessage);

        assertThat(iotHubStatusCode, is(status));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_012: [If the IoT Hub could not be reached, the function shall throw a TransportException.]
    @Test(expected = TransportException.class)
    public void sendEventThrowsProtocolConnectionExceptionIfRequestFails() throws TransportException
    {
        final ProtocolException exception = new ProtocolException();
        doAnswer(invocation -> { throw exception; }).when(mockRequest).send();

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendMessage(mockedMessage);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_041: [The function shall send a request to the URL https://[iotHubHostname]/[httpsPath]?api-version=2016-02-03.]
    @Test
    public void sendHttpsMessageHasCorrectUrl() throws IOException, TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String eventUri = "test-event-uri";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, eventUri, new HashMap<String, String>());

        final String expectedUrl = "https://" + iotHubHostname + eventUri + "?" + IotHubUri.API_VERSION;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedUrl, constructedHttpsRequestArguments.get(0).get(0).toString());
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_042: [The function shall send a `httpsMethod` request.]
    @Test
    public void sendHttpsMessageSendsPostRequest() throws IOException, TransportException
    {
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;

        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(httpsMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(null, constructedHttpsRequestArguments.get(0).get(4));
    }

    @Test
    public void sendHttpsMessageSendsPostRequestWithProxy() throws IOException, TransportException
    {
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockConfig.getProxySettings()).thenReturn(mockProxySettings);

        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(httpsMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(mockProxySettings, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_043: [The function shall set the request body to the message body.]
    @Test
    public void sendHttpsMessageSendsMessageBody() throws IOException, TransportException
    {
        final byte[] body = { 0x61, 0x62 };
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockMsg.getBody()).thenReturn(body);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(body, constructedHttpsRequestArguments.get(0).get(2));
        org.junit.Assert.assertEquals(null, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_044: [The function shall write each message property as a request header.]
    @Test
    public void sendHttpsMessageSendsMessageProperties() throws TransportException
    {
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        verify(mockRequest, atLeastOnce()).setHeaderField(propertyName, propertyValue);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_045: [The function shall set the request read timeout to be the configuration parameter readTimeoutMillis.]
    @Test
    public void sendHttpsMessageSetsReadTimeout() throws IOException, TransportException
    {
        final int readTimeoutMillis = 10;
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockConfig.getHttpsReadTimeout()).thenReturn(readTimeoutMillis);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        verify(mockRequest, atLeastOnce()).setReadTimeout(readTimeoutMillis);
    }

    @Test
    public void sendHttpsMessageSetsConnectTimeout() throws TransportException
    {
        final int readTimeoutMillis = 10;
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockConfig.getHttpsConnectTimeout()).thenReturn(readTimeoutMillis);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        verify(mockRequest, atLeastOnce()).setConnectTimeout(readTimeoutMillis);
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_21_046: [The function shall set the IotHub SSL context by calling setSSLContext on the request.]
    @Test
    public void sendHttpsMessageSetsIotHubSSLContext() throws IOException, TransportException
    {
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getSasTokenAuthentication().getSSLContext()).thenReturn(mockedContext);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        verify(mockRequest, times(1)).setSSLContext(mockedContext);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_047: [The function shall set the header field 'authorization' to be a valid SAS token generated from the configuration parameters.]
    @Test
    public void sendHttpsMessageSetsAuthToSasToken() throws IOException, TransportException
    {
        final String iotHubHostname = "test-iothubname";
        final String deviceId = "test-device-key";
        final char[] tokenStr = "test-token-str".toCharArray();
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(tokenStr);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)authorization"), eq(String.valueOf(tokenStr)));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_048: [The function shall set the header field 'iothub-to' to be '/devices/[deviceId]/[path]'.]
    @Test
    public void sendHttpsMessageSetsIotHubToToPath() throws IOException, TransportException
    {
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final String path = "test-path";
        when(mockIotHubUri.getPath()).thenReturn(path);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, path, new HashMap<String, String>());

        verify(mockRequest, times(1)).setHeaderField(matches("(?i)iothub-to"), eq(path));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_34_072: [The function shall set the additional header fields provided.]
    @Test
    public void sendHttpsMessageSetsAdditionalHeaders() throws IOException, TransportException
    {
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        final String path = "test-path";
        when(mockIotHubUri.getPath()).thenReturn(path);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);

        final String expectedKey1 = "key1";
        final String expectedValue1 = "value1";
        final String expectedKey2 = "key2";
        final String expectedValue2 = "value2";


        Map additionalHeaders = new HashMap<String, String>();
        additionalHeaders.put(expectedKey1, expectedValue1);
        additionalHeaders.put(expectedKey2, expectedValue2);

        //act
        conn.sendHttpsMessage(mockMsg, httpsMethod, path, additionalHeaders);

        //assert
        verify(mockRequest, times(1)).setHeaderField(expectedKey1, expectedValue1);
        verify(mockRequest, times(1)).setHeaderField(expectedKey2, expectedValue2);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_049: [The function shall set the header field 'content-type' to be the message content type.]
    @Test
    public void sendHttpsMessageSetsContentTypeCorrectly() throws IOException, TransportException
    {
        final String contentType = "test-content-type";
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockMsg.getContentType()).thenReturn(contentType);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)content-type"), eq(contentType));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_21_050: [The function shall return a ResponseMessage with the status and payload.]
    @Test
    public void sendHttpsMessageReturnsCorrectResponse() throws IOException, TransportException
    {
        final byte[] body = {'A', 'B', 'C', '\0'};
        final int statusVal = 200;
        final String uriPath = "/files";
        final HttpsMethod httpsMethod = HttpsMethod.POST;
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getBody()).thenReturn(body);
        when(mockResponse.getStatus()).thenReturn(statusVal);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(statusVal)).thenReturn(mockStatusCode);
        when(mockResponseMessage.getBody()).thenReturn(body);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);

        HttpsResponse testResponse = conn.sendHttpsMessage(mockMsg, httpsMethod, uriPath, new HashMap<String, String>());
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_013: [The function shall send a request to the URL 'https://[iotHubHostname]/devices/[deviceId]/messages/devicebound?api-version=2016-02-03'.]
    @Test
    public void receiveMessageHasCorrectUrl() throws IOException, TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String messageUri = "test-message-uri";
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUriIotHubMessageUri.toString()).thenReturn(messageUri);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();

        final String expectedUrl = "https://" + messageUri;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedUrl, constructedHttpsRequestArguments.get(0).get(0).toString());
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_014: [The function shall send a GET request.]
    @Test
    public void receiveMessageSendsGetRequest() throws TransportException
    {
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();

        final HttpsMethod expectedMethod = HttpsMethod.GET;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(null, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_015: [The function shall set the request read timeout to be the configuration parameter readTimeoutMillis.]
    @Test
    public void receiveMessageSetsReadTimeout() throws TransportException
    {
        final int readTimeoutMillis = 10;
        when(mockConfig.getHttpsReadTimeout()).thenReturn(readTimeoutMillis);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();

        verify(mockRequest, atLeastOnce()).setReadTimeout(readTimeoutMillis);
    }

    @Test
    public void receiveMessageWithProxy() throws TransportException
    {
        final int readTimeoutMillis = 10;
        final HttpsMethod expectedMethod = HttpsMethod.GET;
        when(mockConfig.getHttpsReadTimeout()).thenReturn(readTimeoutMillis);
        when(mockConfig.getProxySettings()).thenReturn(mockProxySettings);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);

        // act
        conn.receiveMessage();

        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(mockProxySettings, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_016: [The function shall set the header field 'authorization' to be a valid SAS token generated from the configuration parameters.]
    @Test
    public void receiveMessageSetsAuthToSasToken() throws IOException, TransportException
    {
        final String iotHubHostname = "test-iothubname";
        final String deviceId = "test-device-key";
        final String deviceKey = "test-device-key";
        final char[] tokenStr = "test-token-str".toCharArray();
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(tokenStr);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)authorization"), eq(String.valueOf(tokenStr)));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_017: [The function shall set the header field 'iothub-to' to be '/devices/[deviceId]/messages/devicebound'.]
    @Test
    public void receiveMessageSetsIotHubToToPath() throws TransportException
    {
        final String path = "test-path";
        when(mockUriIotHubMessageUri.getPath()).thenReturn(path);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)iothub-to"), eq(path));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_018: [The function shall set the header field 'iothub-messagelocktimeout' to be the configuration parameter messageLockTimeoutSecs.]
    @Test
    public void receiveMessageSetsMessageLockTimeout() throws TransportException
    {
        final int messageLockTimeoutSecs = 24;
        when(mockConfig.getMessageLockTimeoutSecs()).thenReturn(messageLockTimeoutSecs);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();

        final String expectedMessageLockTimeoutSecs =
                Integer.toString(messageLockTimeoutSecs);
        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)iothub-messagelocktimeout"), eq(expectedMessageLockTimeoutSecs));
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_25_041: [The function shall set the IotHub SSL context by calling setSSLContext on the request.]
    @Test
    public void receiveMessageSetsIotHubSSLContext() throws IOException, TransportException
    {
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        when(mockConfig.getSasTokenAuthentication().getSSLContext()).thenReturn(mockedContext);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();

        verify(mockRequest, times(1)).setSSLContext(mockedContext);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_019: [If a response with IoT Hub status code OK is received, the function shall return the IoT Hub message included in the response.]
    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_070: [If the message status was OK this function shall save the received message and its eTag into its map.]
    @Test
    public void receiveMessageReturnsMessageBody() throws TransportException
    {
        final byte[] body = { 0x61, 0x62 };
        final String eTag = "test-etag";
        when(mockResponse.getBody()).thenReturn(body);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);

        //act
        Message actualMessage = conn.receiveMessage();
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_020: [If a response with IoT Hub status code OK is received, the function shall save the response header field 'etag'.]
    @Test
    public void receiveMessageSavesEtag() throws TransportException
    {
        final String eTag = "test-etag";
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();

        verify(mockResponse, atLeastOnce()).getHeaderField(matches("(?i)etag"));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_021: [If a response with IoT Hub status code OK is not received, the function shall return null.]
    @Test
    public void receiveMessageReturnsNullIfNoMessageReceived() throws TransportException
    {
        when(mockResponse.getStatus()).thenReturn(204);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Message testMsg = conn.receiveMessage();

        Message expectedMsg = null;
        assertThat(testMsg, is(expectedMsg));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_023: [If the IoT Hub could not be reached, the function shall throw a TransportException.]
    @Test(expected = TransportException.class)
    public void receiveMessageThrowsProtocolConnectionExceptionIfRequestFails() throws TransportException
    {
        doAnswer(invocation -> { throw new TransportException(); }).when(mockRequest).send();

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_024: [If the result is COMPLETE, the function shall send a request to the URL 'https://[iotHubHostname]/devices/[deviceId]/messages/devicebound/[eTag]?api-version=2016-02-03'.]
    // Tests_SRS_HTTPSIOTHUBCONNECTION_34_069: [If the IoT Hub status code in the response is OK or OK, the function shall remove the sent eTag from its map and return true.]
    @Test
    public void sendMessageResultWhenCompleteUsesCompleteUrl() throws IOException, TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String completeUri = "test-complete-uri";
        final String eTag = "test-etag";
        final String expectedUrl = "https://" + completeUri;
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUriIotHubCompleteUri.toString()).thenReturn(completeUri);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);

        //act
        boolean result = conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE);

        //assert
        assertTrue(result);
        assertTrue(eTagMap.isEmpty());
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedUrl, constructedHttpsRequestArguments.get(0).get(0).toString());
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_025: [If the result is COMPLETE, the function shall send a DELETE request.]
    @Test
    public void sendMessageResultWhenCompleteSendsDeleteRequest() throws TransportException
    {
        final String eTag = "test-etag";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE);

        final HttpsMethod expectedMethod = HttpsMethod.DELETE;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(null, constructedHttpsRequestArguments.get(0).get(4));
    }

    @Test
    public void sendMessageResultWhenCompleteSendsDeleteRequestWithProxy() throws TransportException
    {
        final String eTag = "test-etag";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getProxySettings()).thenReturn(mockProxySettings);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE);

        final HttpsMethod expectedMethod = HttpsMethod.DELETE;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(mockProxySettings, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_026: [If the result is COMPLETE, the function shall set the header field 'iothub-to' to be '/devices/[deviceId]/messages/devicebound/[eTag]'.]
    @Test
    public void sendMessageResultWhenCompleteSetsIotHubToToPath() throws TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String completeUri = "test-complete-uri";
        final String eTag = "test-etag";
        final String path = "test-path";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUriIotHubCompleteUri.toString()).thenReturn(completeUri);
        when(mockUriIotHubCompleteUri.getPath()).thenReturn(path);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.COMPLETE);

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)iothub-to"), eq(path));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_027: [If the result is ABANDON, the function shall send a request to the URL 'https://[iotHubHostname]/devices/[deviceId]/messages/devicebound/[eTag]/abandon?api-version=2016-02-03'.]
    @Test
    public void sendMessageResultWhenAbandonUsesAbandonUrl() throws IOException, TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String abandonUri = "test-abandon-uri";
        final String eTag = "test-etag";

        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUriIotHubAbandonUri.toString()).thenReturn(abandonUri);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.ABANDON);

        final String expectedUrl = "https://" + abandonUri;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedUrl, constructedHttpsRequestArguments.get(0).get(0).toString());
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_028: [If the result is ABANDON, the function shall send a POST request.]
    @Test
    public void sendMessageResultWhenAbandonSendsPostRequest() throws TransportException
    {
        final String eTag = "test-etag";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.ABANDON);

        final HttpsMethod expectedMethod = HttpsMethod.POST;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(null, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_029: [If the result is ABANDON, the function shall set the header field 'iothub-to' to be '/devices/[deviceId]/messages/devicebound/[eTag]/abandon'.]
    @Test
    public void sendMessageResultWhenAbandonSetsIotHubToToPath() throws TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String abandonUri = "test-abandon-uri";
        final String eTag = "test-etag";
        final String path = "test-path";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUriIotHubAbandonUri.toString()).thenReturn(abandonUri);
        when(mockUriIotHubAbandonUri.getPath()).thenReturn(path);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.ABANDON);

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)iothub-to"), eq(path));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_030: [If the result is REJECT, the function shall send a request to the URL 'https://[iotHubHostname]/devices/[deviceId]/messages/devicebound/[eTag]??reject=true&api-version=2016-02-03' (the query parameters can be in any order).]
    @Test
    public void sendMessageResultWhenRejectUsesRejectUrl() throws IOException, TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String rejectUri = "test-reject-uri";
        final String eTag = "test-etag";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUriIotHubRejectUri.toString()).thenReturn(rejectUri);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);

        final String expectedUrl = "https://" + rejectUri;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedUrl, constructedHttpsRequestArguments.get(0).get(0).toString());
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_031: [If the result is REJECT, the function shall send a DELETE request.]
    @Test
    public void sendMessageResultWhenRejectSendsDeleteRequest() throws TransportException
    {
        final String eTag = "test-etag";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);

        final HttpsMethod expectedMethod = HttpsMethod.DELETE;
        org.junit.Assert.assertFalse(constructedHttpsRequest.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedMethod, constructedHttpsRequestArguments.get(0).get(1));
        org.junit.Assert.assertEquals(null, constructedHttpsRequestArguments.get(0).get(4));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_032: [If the result is REJECT, the function shall set the header field 'iothub-to' to be '/devices/[deviceId]/messages/devicebound/[eTag]'.]
    @Test
    public void sendMessageResultWhenRejectSetsIotHubToToPath() throws TransportException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String rejectUri = "test-reject-uri";
        final String eTag = "test-etag";
        final String path = "test-path";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUriIotHubRejectUri.toString()).thenReturn(rejectUri);
        when(mockUriIotHubRejectUri.getPath()).thenReturn(path);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)iothub-to"), eq(path));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_033: [The function shall set the request read timeout to be the configuration parameter readTimeoutMillis.]
    @Test
    public void sendMessageResultSetsReadTimeout() throws TransportException
    {
        final String eTag = "test-etag";
        final int readTimeoutMillis = 23;
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getHttpsReadTimeout()).thenReturn(readTimeoutMillis);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);

        verify(mockRequest, atLeastOnce()).setReadTimeout(readTimeoutMillis);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_034: [The function shall set the header field 'authorization' to be a valid SAS token generated from the configuration parameters.]
    @Test
    public void sendMessageResultSetsAuthToSasToken() throws IOException, TransportException
    {
        final String eTag = "test-etag";
        final String iotHubHostname = "test-iothubname";
        final String deviceId = "test-device-key";
        final String deviceKey = "test-device-key";
        final char[] tokenStr = "test-token-str".toCharArray();
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockConfig.getSasTokenAuthentication().getSasToken()).thenReturn(tokenStr);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)authorization"), eq(String.valueOf(tokenStr)));
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_035: [The function shall set the header field 'if-match' to be the e-tag saved when receiveMessage() was previously called.]
    @Test
    public void sendMessageResultSetsIfMatchToEtag() throws TransportException
    {
        final String eTag = "test-etag";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);

        verify(mockRequest, atLeastOnce()).setHeaderField(matches("(?i)if-match"), eq(eTag));
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_25_042: [The function shall set the IotHub SSL context by calling setSSLContext on the request.]
    @Test
    public void sendMessageResultSetsIotHubSSLContext() throws IOException, TransportException
    {
        final String eTag = "test-etag";
        final int readTimeoutMillis = 23;
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getHttpsReadTimeout()).thenReturn(readTimeoutMillis);
        when(mockConfig.getSasTokenAuthentication().getSSLContext()).thenReturn(mockedContext);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);


        verify(mockRequest, times(1)).setSSLContext(mockedContext);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_037: [If the IoT Hub could not be reached, the function shall throw a ProtocolException.]
    @Test(expected = ProtocolException.class)
    public void sendMessageResultThrowsProtocolExceptionIfRequestFails() throws TransportException
    {
        final ProtocolException protocolException = new ProtocolException();
        final String eTag = "test-etag";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        doAnswer(invocation -> { throw protocolException; }).when(mockRequest).send();

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_038: [If the IoT Hub status code in the response is not OK, the function shall throw an IotHubServiceException.]
    @Test(expected = IotHubServiceException.class)
    public void sendMessageResultThrowsProtocolConnectionExceptionIfBadResponseStatus() throws TransportException
    {
        final String eTag = "test-etag";
        when(mockResponse.getStatus()).thenReturn(404);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(404)).thenReturn(IotHubStatusCode.NOT_FOUND);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);

        //act
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_039: [If the function is called before receiveMessage() returns a message, the function shall throw an IllegalStateException.]
    @Test(expected = IllegalStateException.class)
    public void sendMessageResultFailsIfReceiveNotCalled() throws TransportException
    {
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.sendMessageResult(mockedMessage, IotHubMessageResult.REJECT);
    }

    // Tests_SRS_HTTPSIOTHUBCONNECTION_11_039: [If the function is called before receiveMessage() returns a message, the function shall throw an IllegalStateException.]
    @Test(expected = IllegalStateException.class)
    public void sendMessageResultFailsIfNoMessageReceived() throws TransportException
    {
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.receiveMessage();
        conn.sendMessageResult(mockedMessage, IotHubMessageResult.REJECT);
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_056: [This function shall retrieve a sas token from its config to use in the https request header.]
    @Test
    public void sendHttpsMessageRetrievesSasTokenFromConfig() throws IOException, TransportException
    {
        //arrange
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        HttpsIotHubConnection connection = new HttpsIotHubConnection(mockConfig);

        //act
        connection.sendHttpsMessage(mockMsg, HttpsMethod.GET, "somepath", new HashMap<String, String>());

        //assert
        verify(mockConfig.getSasTokenAuthentication(), times(1)).getSasToken();
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_057: [This function shall retrieve a sas token from its config to use in the https request header.]
    @Test
    public void receiveMessageRetrievesSasTokenFromConfig() throws IOException, TransportException
    {
        //arrange
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.SAS_TOKEN);
        HttpsIotHubConnection connection = new HttpsIotHubConnection(mockConfig);

        //act
        connection.receiveMessage();

        //assert
        verify(mockConfig.getSasTokenAuthentication(), times(1)).getSasToken();
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_059: [If this config is using x509 authentication, this function shall retrieve its sslcontext from its x509 Authentication object.]
    @Test
    public void sendEventPullsSSLContextFromAppropriateConfigAuthObject() throws IOException, TransportException
    {
        //arrange
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);

        //act
        conn.sendMessage(mockedMessage);

        //assert
        verify(mockConfig.getAuthenticationProvider(), times(1)).getSSLContext();
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_060: [If this config is using x509 authentication, this function shall retrieve its sslcontext from its x509 Authentication object.]
    @Test
    public void sendHttpsMessagePullsSSLContextFromAppropriateConfigAuthObject() throws IOException, TransportException
    {
        //arrange
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        final String uriPath = "/files";
        final HttpsMethod expectedMethod = HttpsMethod.POST;
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);

        //act
        conn.sendHttpsMessage(mockMsg, expectedMethod, uriPath, new HashMap<String, String>());

        //assert
        verify(mockConfig.getAuthenticationProvider(), times(1)).getSSLContext();
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_061: [If this config is using x509 authentication, this function shall retrieve its sslcontext from its x509 Authentication object.]
    @Test
    public void receiveMessagePullsSSLContextFromAppropriateConfigAuthObject() throws IOException, TransportException
    {
        //arrange
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);

        //act
        conn.receiveMessage();

        //assert
        verify(mockConfig.getAuthenticationProvider(), times(1)).getSSLContext();
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_062: [If this config is using x509 authentication, this function shall retrieve its sslcontext from its x509 Authentication object.]
    @Test
    public void sendMessageResultPullsSSLContextFromAppropriateConfigAuthObject() throws IOException, TransportException
    {
        //arrange
        final String eTag = "test-etag";
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(204)).thenReturn(IotHubStatusCode.OK);
        when(mockResponse.getHeaderField(matches("(?i)etag"))).thenReturn(eTag);
        when(mockConfig.getAuthenticationType()).thenReturn(ClientConfiguration.AuthType.X509_CERTIFICATE);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);
        staticIotHubStatusCode.when(() -> IotHubStatusCode.getIotHubStatusCode(200)).thenReturn(IotHubStatusCode.OK);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        Map<Message, String> eTagMap = TestReflection.getField(conn, "messageToETagMap");
        eTagMap.put(mockedTransportMessage, eTag);

        //act
        conn.sendMessageResult(mockedTransportMessage, IotHubMessageResult.REJECT);

        verify(mockConfig.getAuthenticationProvider(), times(1)).getSSLContext();
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_065: [If the provided listener object is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void addListenerThrowsForNullListener()
    {
        //arrange
        HttpsIotHubConnection connection = new HttpsIotHubConnection(mockConfig);

        //act
        connection.setListener(null);
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_066: [This function shall save the provided listener object.]
    @Test
    public void setListenerSavesListener()
    {
        //arrange
        HttpsIotHubConnection connection = new HttpsIotHubConnection(mockConfig);

        //act
        connection.setListener(mockedListener);

        //assert
        IotHubListener actualListener = TestReflection.getField(connection, "listener");
        assertEquals(mockedListener, actualListener);
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_067: [If the response from the service is OK or OK, this function shall notify its listener that a message was sent with no exception.]
    @Test
    public void sendMessageNotifiesListenerOnMessageSent() throws TransportException
    {
        //arrange
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-device-id";
        final String eventUri = "test-event-uri";
        when(mockConfig.getIotHubHostname()).thenReturn(iotHubHostname);
        when(mockConfig.getDeviceId()).thenReturn(deviceId);
        when(mockUri.toString()).thenReturn(eventUri);
        when(mockRequest.send()).thenReturn(mockResponse);
        when(mockResponse.getStatus()).thenReturn(200);

        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);
        conn.setListener(mockedListener);

        //act
        conn.sendMessage(mockedMessage);

        //assert
        verify(mockedListener, times(1)).onMessageSent(
            constructedIotHubTransportMessage.constructed().get(0), deviceId, null);
    }

    //Tests_SRS_HTTPSIOTHUBCONNECTION_34_071: [This function shall return the empty string.]
    @Test
    public void getConnectionIdReturnsEmptyString()
    {
        //arrange
        HttpsIotHubConnection conn = new HttpsIotHubConnection(mockConfig);

        //act
        String actualConnectionId = conn.getConnectionId();

        //assert
        assertEquals("", actualConnectionId);
    }

    //Just for code coverage over dummy methods
    @Test
    public void openAndCloseDoNothing() throws IOException, TransportException
    {
        HttpsIotHubConnection connection = new HttpsIotHubConnection(mockConfig);
        connection.open();
        connection.close();
    }
}