// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.https;

import com.microsoft.azure.sdk.iot.device.ClientConfiguration;
import com.microsoft.azure.sdk.iot.device.Message;
import com.microsoft.azure.sdk.iot.device.edge.DirectMethodRequest;
import com.microsoft.azure.sdk.iot.device.edge.DirectMethodResponse;
import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.https.exceptions.HubOrDeviceIdNotFoundException;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit test for https transport manager.
 * 100% methods, 95% lines covered
 */
public class HttpsTransportManagerTest
{
    private org.mockito.MockedConstruction<IotHubTransportMessage> constructedIotHubTransportMessage;
    private final java.util.List<java.util.List<?>> constructedIotHubTransportMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<DirectMethodResponse> constructedDirectMethodResponse;
    private final java.util.List<java.util.List<?>> constructedDirectMethodResponseArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<HttpsIotHubConnection> constructedHttpsIotHubConnection;
    private final java.util.List<java.util.List<?>> constructedHttpsIotHubConnectionArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Message> constructedMessage;
    private final java.util.List<java.util.List<?>> constructedMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<HttpsSingleMessage> constructedHttpsSingleMessage;
    private final java.util.List<java.util.List<?>> constructedHttpsSingleMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<HttpsResponse> constructedHttpsResponse;
    private final java.util.List<java.util.List<?>> constructedHttpsResponseArguments = new java.util.ArrayList<>();
    private org.mockito.MockedStatic<HttpsSingleMessage> singleMessages;
    @org.junit.Before
    public void initializeMockitoScopes()
    {
        singleMessages = mockStatic(HttpsSingleMessage.class);
        constructedIotHubTransportMessage = mockConstruction(IotHubTransportMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockTransportMsg)), (mock, context) -> constructedIotHubTransportMessageArguments.add(context.arguments()));
        constructedDirectMethodResponse = mockConstruction(DirectMethodResponse.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedDirectMethodResponse)), (mock, context) -> constructedDirectMethodResponseArguments.add(context.arguments()));
        constructedHttpsIotHubConnection = mockConstruction(HttpsIotHubConnection.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockConn)), (mock, context) -> constructedHttpsIotHubConnectionArguments.add(context.arguments()));
        constructedMessage = mockConstruction(Message.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockMsg)), (mock, context) -> constructedMessageArguments.add(context.arguments()));
        constructedHttpsSingleMessage = mockConstruction(HttpsSingleMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockHttpsMessage)), (mock, context) -> constructedHttpsSingleMessageArguments.add(context.arguments()));
        constructedHttpsResponse = mockConstruction(HttpsResponse.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockResponseMessage)), (mock, context) -> constructedHttpsResponseArguments.add(context.arguments()));
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (singleMessages != null) singleMessages.close();
        if (constructedIotHubTransportMessage != null) constructedIotHubTransportMessage.close();
        if (constructedDirectMethodResponse != null) constructedDirectMethodResponse.close();
        if (constructedHttpsIotHubConnection != null) constructedHttpsIotHubConnection.close();
        if (constructedMessage != null) constructedMessage.close();
        if (constructedHttpsSingleMessage != null) constructedHttpsSingleMessage.close();
        if (constructedHttpsResponse != null) constructedHttpsResponse.close();
    }

    private ClientConfiguration mockConfig = mock(ClientConfiguration.class, RETURNS_DEEP_STUBS);
    private HttpsIotHubConnection mockConn = mock(HttpsIotHubConnection.class);
    private Message mockMsg = mock(Message.class, RETURNS_DEEP_STUBS);
    private IotHubTransportMessage mockTransportMsg = mock(IotHubTransportMessage.class, RETURNS_DEEP_STUBS);
    private HttpsSingleMessage mockHttpsMessage = mock(HttpsSingleMessage.class, RETURNS_DEEP_STUBS);
    private HttpsResponse mockResponseMessage = mock(HttpsResponse.class);
    private IotHubTransportMessage mockedTransportMessage = mock(IotHubTransportMessage.class, RETURNS_DEEP_STUBS);
    private DirectMethodRequest mockedDirectMethodRequest = mock(DirectMethodRequest.class);
    private DirectMethodResponse mockedDirectMethodResponse = mock(DirectMethodResponse.class);


    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_001: [The constructor shall store the device client configuration `config`.] */
    @Test
    public void constructorSucceed()
    {
        // arrange
        final ClientConfiguration config = mockConfig;

        // act
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, config);

        // assert
        assertEquals(config, TestReflection.getField(httpsTransportManager, "config"));
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_002: [If the provided `config` is null, the constructor shall throws IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorNullConfig()
    {
        // arrange
        final ClientConfiguration config = null;

        // act
        TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, config);
    }


    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_007: [The send shall create a new instance of the `HttpMessage`, by parsing the Message with `parseHttpsJsonMessage` from `HttpsSingleMessage`.] */
    @Test
    public void sendCreateHttpMessageSucceed() throws IOException, TransportException
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        singleMessages.when(() -> HttpsSingleMessage.parseHttpsJsonMessage(mockTransportMsg)).thenReturn(mockHttpsMessage);
        when(mockTransportMsg.getIotHubMethod()).thenReturn(HttpsMethod.POST);
        when(mockTransportMsg.getUriPath()).thenReturn(uriPath);
        when(httpsIotHubConnection.sendHttpsMessage(eq(mockHttpsMessage), nullable(HttpsMethod.class), nullable(String.class), nullable(Map.class))).thenReturn(mockResponseMessage);
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "send", new Class[] {IotHubTransportMessage.class, Map.class}, mockTransportMsg, new HashMap<String, String>());

        // assert
        singleMessages.verify(() -> HttpsSingleMessage.parseHttpsJsonMessage(mockTransportMsg));
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_008: [If send failed to parse the message, it shall bypass the exception.] */
    @Test (expected = IllegalArgumentException.class)
    public void sendParseHttpsJsonMessageThrows()
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        singleMessages.when(() -> HttpsSingleMessage.parseHttpsJsonMessage(mockTransportMsg)).thenThrow(new IllegalArgumentException());
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "send", new Class[] {IotHubTransportMessage.class, Map.class}, mockTransportMsg, new HashMap<String, String>());
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_009: [If the IotHubMethod is `GET`, the send shall set the httpsMethod as `GET`.] */
    @Test
    public void sendMethodGETSucceed() throws IOException, TransportException
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        singleMessages.when(() -> HttpsSingleMessage.parseHttpsJsonMessage(mockTransportMsg)).thenReturn(mockHttpsMessage);
        when(mockTransportMsg.getIotHubMethod()).thenReturn(HttpsMethod.GET);
        when(mockTransportMsg.getUriPath()).thenReturn(uriPath);
        when(httpsIotHubConnection.sendHttpsMessage(eq(mockHttpsMessage), nullable(HttpsMethod.class), nullable(String.class), nullable(Map.class))).thenReturn(mockResponseMessage);
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "send", new Class[] {IotHubTransportMessage.class, Map.class}, mockTransportMsg, new HashMap<String, String>());

        // assert
        verify(httpsIotHubConnection, times(1)).sendHttpsMessage(eq(mockHttpsMessage), eq(HttpsMethod.GET), nullable(String.class), nullable(Map.class));
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_010: [If the IotHubMethod is `POST`, the send shall set the httpsMethod as `POST`.] */
    @Test
    public void sendMethodPOSTSucceed() throws IOException, TransportException
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        singleMessages.when(() -> HttpsSingleMessage.parseHttpsJsonMessage(mockTransportMsg)).thenReturn(mockHttpsMessage);
        when(mockTransportMsg.getIotHubMethod()).thenReturn(HttpsMethod.POST);
        when(mockTransportMsg.getUriPath()).thenReturn(uriPath);
        when(httpsIotHubConnection.sendHttpsMessage(eq(mockHttpsMessage), nullable(HttpsMethod.class), nullable(String.class), nullable(Map.class))).thenReturn(mockResponseMessage);
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "send", new Class[] {IotHubTransportMessage.class, Map.class}, mockTransportMsg, new HashMap<String, String>());

        // assert
        verify(httpsIotHubConnection, times(1)).sendHttpsMessage(eq(mockHttpsMessage), eq(HttpsMethod.POST), nullable(String.class), nullable(Map.class));
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_011: [If the IotHubMethod is not `GET` or `POST`, the send shall throws IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void sendInvalidMethodThrows()
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        singleMessages.when(() -> HttpsSingleMessage.parseHttpsJsonMessage(mockTransportMsg)).thenReturn(mockHttpsMessage);
        doReturn(null).when(mockTransportMsg).getIotHubMethod();
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "send", new Class[] {IotHubTransportMessage.class, Map.class}, mockTransportMsg, new HashMap<String, String>());
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_012: [The send shall set the httpsPath with the uriPath in the message.] */
    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_013: [The send shall call `sendHttpsMessage` from `HttpsIotHubConnection` to send the message.] */
    @Test
    public void sendSucceed() throws IOException, TransportException
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        singleMessages.when(() -> HttpsSingleMessage.parseHttpsJsonMessage(mockTransportMsg)).thenReturn(mockHttpsMessage);
        when(mockTransportMsg.getIotHubMethod()).thenReturn(HttpsMethod.POST);
        when(mockTransportMsg.getUriPath()).thenReturn(uriPath);
        when(httpsIotHubConnection.sendHttpsMessage(eq(mockHttpsMessage), nullable(HttpsMethod.class), nullable(String.class), nullable(Map.class))).thenReturn(mockResponseMessage);
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "send", new Class[] {IotHubTransportMessage.class, Map.class}, mockTransportMsg, new HashMap<String, String>());

        // assert
        verify(httpsIotHubConnection, times(1)).sendHttpsMessage(eq(mockHttpsMessage), eq(HttpsMethod.POST), eq(uriPath), nullable(Map.class));
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_014: [If `sendHttpsMessage` failed, the send shall bypass the exception.] */
    @Test (expected = IOException.class)
    public void sendSendHttpsMessageThrows() throws IOException, TransportException
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        singleMessages.when(() -> HttpsSingleMessage.parseHttpsJsonMessage(mockTransportMsg)).thenReturn(mockHttpsMessage);
        when(mockTransportMsg.getIotHubMethod()).thenReturn(HttpsMethod.POST);
        when(mockTransportMsg.getUriPath()).thenReturn(uriPath);
        doAnswer(invocation -> { throw new IOException(); }).when(httpsIotHubConnection).sendHttpsMessage(eq(mockHttpsMessage), nullable(HttpsMethod.class), nullable(String.class), nullable(Map.class));
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "send", new Class[] {IotHubTransportMessage.class, Map.class}, mockTransportMsg, new HashMap<String, String>());
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_015: [The receive shall receive and bypass message from `HttpsIotHubConnection`, by calling `receiveMessage`.] */
    @Test
    public void receiveSucceed() throws TransportException
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        when(httpsIotHubConnection.receiveMessage()).thenReturn(mockedTransportMessage);
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "receive");

        // assert
        verify(httpsIotHubConnection, times(1)).receiveMessage();
    }

    /* Tests_SRS_HTTPSTRANSPORTMANAGER_21_016: [If `receiveMessage` failed, the receive shall bypass the exception.] */
    @Test (expected = IOException.class)
    public void receiveReceiveMessageThrows() throws TransportException
    {
        // arrange
        final HttpsIotHubConnection httpsIotHubConnection = mockConn;
        final String uriPath = "/files/notifications";
        doAnswer(invocation -> { throw new IOException(); }).when(httpsIotHubConnection).receiveMessage();
        HttpsTransportManager httpsTransportManager = TestReflection.newInstance(HttpsTransportManager.class, new Class[] {ClientConfiguration.class}, mockConfig);

        // act
        TestReflection.invoke(httpsTransportManager, "receive");
    }

    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_017: [This function shall call invokeMethod with the provided request and
    // a uri in the format twins/<device id>/modules/<module id>/methods?api-version=<api_version>.]
    @Test
    public void invokeMethodOnModuleSuccess() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";
        final String expectedModuleId = "myModule";
        final String expectedSenderDeviceId = "mySenderDevice";
        final String expectedSenderModuleId = "mySenderModule";
        final String expectedMethodRequestJson = "someJson";
        final String expectedResponseBody = "some body";

        //assert
        when(mockedDirectMethodRequest.toJson()).thenReturn(expectedMethodRequestJson);
        when(mockConfig.getDeviceId()).thenReturn(expectedSenderDeviceId);
        when(mockConfig.getModuleId()).thenReturn(expectedSenderModuleId);
        doReturn(mockResponseMessage).when(transportManager).send(any(IotHubTransportMessage.class), nullable(Map.class));
        when(mockResponseMessage.getStatus()).thenReturn(200);
        when(mockResponseMessage.getBody()).thenReturn(expectedResponseBody.getBytes(StandardCharsets.UTF_8));

        //act
        transportManager.invokeMethod(mockedDirectMethodRequest, expectedDeviceId, expectedModuleId);
        verify(mockTransportMsg).setIotHubMethod(HttpsMethod.POST);
        verify(mockTransportMsg).setUriPath("/twins/myDevice/modules/myModule/methods");
        verify(transportManager).send(same(constructedIotHubTransportMessage.constructed().get(0)),
            eq(java.util.Collections.singletonMap("x-ms-edge-moduleId", expectedSenderDeviceId + "/" + expectedSenderModuleId)));
        assertEquals(expectedMethodRequestJson, constructedIotHubTransportMessageArguments.get(0).get(0));
        assertEquals(expectedResponseBody, constructedDirectMethodResponseArguments.get(0).get(0));
    }

    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_018: [If a moduleId is provided, this function shall call invokeMethod with the provided request and
    // a uri in the format twins/<device id>/modules/<module id>/methods?api-version=<api_version>.]
    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_021: [This function shall set the methodrequest json as the body of the http message.]
    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_022: [This function shall set the http method to POST.]
    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_023: [This function shall set the http message's uri path to the provided uri path.]
    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_024 [This function shall set a custom property of 'x-ms-edge-moduleId' to the value of <device id>/<module id> of the sending module/device.]
    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_025 [This function shall send the built message.]
    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_027 [If the http response doesn't contain an error code, this function return a method result with the response message body as the method result body.]
    @Test
    public void invokeMethodOnDeviceSuccess() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";
        final String expectedModuleId = "myModule";
        final String expectedSenderDeviceId = "mySenderDevice";
        final String expectedSenderModuleId = "mySenderModule";
        final String expectedMethodRequestJson = "someJson";
        final String expectedResponseBody = "some body";

        //assert
        when(mockedDirectMethodRequest.toJson()).thenReturn(expectedMethodRequestJson);
        when(mockConfig.getDeviceId()).thenReturn(expectedSenderDeviceId);
        when(mockConfig.getModuleId()).thenReturn(expectedSenderModuleId);
        doReturn(mockResponseMessage).when(transportManager).send(any(IotHubTransportMessage.class), nullable(Map.class));
        when(mockResponseMessage.getStatus()).thenReturn(204);
        when(mockResponseMessage.getBody()).thenReturn(expectedResponseBody.getBytes(StandardCharsets.UTF_8));

        //act
        transportManager.invokeMethod(mockedDirectMethodRequest, expectedDeviceId, "");
        verify(mockTransportMsg).setIotHubMethod(HttpsMethod.POST);
        verify(mockTransportMsg).setUriPath("/twins/myDevice/methods");
        verify(transportManager).send(same(constructedIotHubTransportMessage.constructed().get(0)),
            eq(java.util.Collections.singletonMap("x-ms-edge-moduleId", expectedSenderDeviceId + "/" + expectedSenderModuleId)));
        assertEquals(expectedMethodRequestJson, constructedIotHubTransportMessageArguments.get(0).get(0));
        assertEquals(expectedResponseBody, constructedDirectMethodResponseArguments.get(0).get(0));
    }


    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_019: [If the provided method request is null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void invokeMethodThrowsForNullRequest() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";

        //act
        transportManager.invokeMethod(null, expectedDeviceId, "");
    }

    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_020: [If the provided uri is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void invokeMethodThrowsForNullUri() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";

        //act
        TestReflection.invoke(transportManager, "invokeMethod", new Class[] {DirectMethodRequest.class, URI.class}, mockedDirectMethodRequest, (URI) null);
    }


    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_026 [If the http response contains an error code, this function shall throw the associated exception.]
    @Test (expected = HubOrDeviceIdNotFoundException.class)
    public void invokeMethodOnDeviceThrowsIfIotHubRespondsWithErrorCode() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";
        final String expectedSenderDeviceId = "mySenderDevice";
        final String expectedSenderModuleId = "mySenderModule";
        final String expectedMethodRequestJson = "someJson";
        final String expectedResponseBody = "some body";

        //assert
        when(mockedDirectMethodRequest.toJson()).thenReturn(expectedMethodRequestJson);
        when(mockConfig.getDeviceId()).thenReturn(expectedSenderDeviceId);
        when(mockConfig.getModuleId()).thenReturn(expectedSenderModuleId);
        doReturn(mockResponseMessage).when(transportManager).send(any(IotHubTransportMessage.class), nullable(Map.class));
        when(mockResponseMessage.getStatus()).thenReturn(404);
        when(mockResponseMessage.getBody()).thenReturn(expectedResponseBody.getBytes(StandardCharsets.UTF_8));

        //act
        transportManager.invokeMethod(mockedDirectMethodRequest, expectedDeviceId, "");
    }

    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_028 [This function shall set the uri path of the provided message to the
    // format devices/<deviceid>/modules/<moduleid>/files if a moduleId is present or
    // devices/<deviceid>/modules/<moduleid>/files otherwise, and then send it.]
    @Test
    public void sendFileUploadMessageSuccessWithModule() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";
        final String expectedModuleId = "myModule";

        //assert
        when(mockConfig.getDeviceId()).thenReturn(expectedDeviceId);
        when(mockConfig.getModuleId()).thenReturn(expectedModuleId);
        doReturn(mockResponseMessage).when(transportManager).send(eq(mockedTransportMessage), nullable(Map.class));

        //act
        transportManager.getFileUploadSasUri(mockedTransportMessage);
        verify(mockedTransportMessage).setUriPath("/devices/myDevice/modules/myModule/files");
        verify(transportManager).send(eq(mockedTransportMessage), eq(java.util.Collections.emptyMap()));
    }

    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_028 [This function shall set the uri path of the provided message to the
    // format devices/<deviceid>/modules/<moduleid>/files if a moduleId is present or
    // devices/<deviceid>/modules/<moduleid>/files otherwise, and then send it.]
    @Test
    public void sendFileUploadMessageSuccessWithoutModule() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";

        //assert
        when(mockConfig.getDeviceId()).thenReturn(expectedDeviceId);
        when(mockConfig.getModuleId()).thenReturn("");
        doReturn(mockResponseMessage).when(transportManager).send(eq(mockedTransportMessage), nullable(Map.class));

        //act
        transportManager.getFileUploadSasUri(mockedTransportMessage);
        verify(mockedTransportMessage).setUriPath("/devices/myDevice/files");
        verify(transportManager).send(eq(mockedTransportMessage), eq(java.util.Collections.emptyMap()));
    }

    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_029 [This function shall set the uri path of the provided message to the
    // format devices/<deviceid>/modules/<moduleid>/files/notifications if a moduleId is present or
    // devices/<deviceid>/modules/<moduleid>/files/notifications otherwise, and then send it.]
    @Test
    public void sendFileUploadNotificationMessageSuccessWithModule() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";
        final String expectedModuleId = "myModule";

        //assert
        when(mockConfig.getDeviceId()).thenReturn(expectedDeviceId);
        when(mockConfig.getModuleId()).thenReturn(expectedModuleId);
        doReturn(mockResponseMessage).when(transportManager).send(eq(mockedTransportMessage), nullable(Map.class));

        //act
        transportManager.sendFileUploadNotification(mockedTransportMessage);
        verify(mockedTransportMessage).setUriPath("/devices/myDevice/modules/myModule/files/notifications");
        verify(transportManager).send(eq(mockedTransportMessage), eq(java.util.Collections.emptyMap()));
    }

    //Tests_SRS_HTTPSTRANSPORTMANAGER_34_029 [This function shall set the uri path of the provided message to the
    // format devices/<deviceid>/modules/<moduleid>/files/notifications if a moduleId is present or
    // devices/<deviceid>/modules/<moduleid>/files/notifications otherwise, and then send it.]
    @Test
    public void sendFileUploadNotificationMessageSuccessWithoutModule() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final HttpsTransportManager transportManager = spy(new HttpsTransportManager(mockConfig));
        final String expectedDeviceId = "myDevice";

        //assert
        when(mockConfig.getDeviceId()).thenReturn(expectedDeviceId);
        when(mockConfig.getModuleId()).thenReturn("");
        doReturn(mockResponseMessage).when(transportManager).send(eq(mockedTransportMessage), nullable(Map.class));

        //act
        transportManager.sendFileUploadNotification(mockedTransportMessage);
        verify(mockedTransportMessage).setUriPath("/devices/myDevice/files/notifications");
        verify(transportManager).send(eq(mockedTransportMessage), eq(java.util.Collections.emptyMap()));
    }
}
