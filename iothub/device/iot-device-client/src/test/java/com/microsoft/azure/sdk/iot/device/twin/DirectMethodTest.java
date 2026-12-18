// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.twin;

import com.microsoft.azure.sdk.iot.device.*;
import com.microsoft.azure.sdk.iot.device.exceptions.IotHubClientException;
import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;

import static com.microsoft.azure.sdk.iot.device.twin.DeviceOperations.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class DirectMethodTest
{
    private final InternalClient mockedInternalClient = mock(InternalClient.class);
    private final ClientConfiguration mockedConfig = mock(ClientConfiguration.class);
    private final SubscriptionAcknowledgedCallback mockedSubscriptionCallback = mock(SubscriptionAcknowledgedCallback.class);
    private final MethodCallback mockedDeviceMethodCB = mock(MethodCallback.class);

    @Before
    public void setUp()
    {
        when(mockedInternalClient.getConfig()).thenReturn(mockedConfig);
    }

    @Test
    public void constructorSavesConfigSucceeds()
    {
        DirectMethod method = new DirectMethod(mockedInternalClient, mockedSubscriptionCallback, null);
        verify(mockedConfig).setDirectMethodsMessageCallback(any(MessageCallback.class), isNull());
        assertSame(mockedInternalClient, TestReflection.getField(method, "client"));
        assertSame(mockedConfig, TestReflection.getField(method, "config"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsIfClientNull()
    {
        new DirectMethod(null, mockedSubscriptionCallback, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsIfCallbackNull()
    {
        new DirectMethod(mockedInternalClient, null, null);
    }

    @Test
    public void subscribeToMethodsSucceeds()
    {
        when(mockedConfig.getDeviceId()).thenReturn("1234");
        DirectMethod method = new DirectMethod(mockedInternalClient, mockedSubscriptionCallback, null);
        method.subscribeToDirectMethods(mockedDeviceMethodCB, null);

        ArgumentCaptor<Message> sent = ArgumentCaptor.forClass(Message.class);
        verify(mockedInternalClient).sendEventAsync(sent.capture(), any(MessageSentCallback.class), isNull());
        IotHubTransportMessage message = (IotHubTransportMessage) sent.getValue();
        assertEquals("1234", message.getConnectionDeviceId());
        assertEquals(DEVICE_OPERATION_METHOD_SUBSCRIBE_REQUEST, message.getDeviceOperationType());
        assertEquals(MessageType.DEVICE_METHODS, message.getMessageType());
    }

    @Test(expected = IllegalArgumentException.class)
    public void subscribeToMethodsThrowsIfCallbackNull()
    {
        new DirectMethod(mockedInternalClient, mockedSubscriptionCallback, null).subscribeToDirectMethods(null, null);
    }

    @Test
    public void subscribeToMethodsDoesNotSubscribeIfAlreadySubscribed()
    {
        DirectMethod method = new DirectMethod(mockedInternalClient, mockedSubscriptionCallback, null);
        method.subscribeToDirectMethods(mockedDeviceMethodCB, null);
        TestReflection.setField(method, "isSubscribed", true);
        method.subscribeToDirectMethods(mockedDeviceMethodCB, null);
        verify(mockedInternalClient).sendEventAsync(any(Message.class), any(MessageSentCallback.class), isNull());
    }

    @Test
    public void deviceMethodResponseCallbackSucceeds()
    {
        when(mockedConfig.getDeviceId()).thenReturn("2345");
        MessageCallback callback = responseCallback();
        when(mockedDeviceMethodCB.onMethodInvoked(eq("method"), any(DirectMethodPayload.class), isNull()))
            .thenReturn(new DirectMethodResponse(100, "Some test message"));
        IotHubTransportMessage request = request();

        assertSame(IotHubMessageResult.COMPLETE, callback.onCloudToDeviceMessageReceived(request, null));

        ArgumentCaptor<Message> sent = ArgumentCaptor.forClass(Message.class);
        verify(mockedInternalClient).sendEventAsync(sent.capture(), any(MessageSentCallback.class), isNull());
        IotHubTransportMessage response = (IotHubTransportMessage) sent.getValue();
        assertEquals("2345", response.getConnectionDeviceId());
        assertEquals(request.getRequestId(), response.getRequestId());
        assertEquals("100", response.getStatus());
        assertEquals(DEVICE_OPERATION_METHOD_SEND_RESPONSE, response.getDeviceOperationType());
        verify(mockedDeviceMethodCB).onMethodInvoked(eq("method"), any(DirectMethodPayload.class), isNull());
    }

    @Test
    public void deviceMethodResponseCallbackAbandonsOnIncorrectMessage()
    {
        MessageCallback callback = responseCallback();
        IotHubTransportMessage request = new IotHubTransportMessage("{}".getBytes(StandardCharsets.UTF_8), MessageType.DEVICE_TWIN);
        request.setDeviceOperationType(DEVICE_OPERATION_METHOD_RECEIVE_REQUEST);

        assertSame(IotHubMessageResult.ABANDON, callback.onCloudToDeviceMessageReceived(request, null));
        verify(mockedSubscriptionCallback).onSubscriptionAcknowledged(any(IotHubClientException.class), isNull());
        verifyNoInteractions(mockedDeviceMethodCB);
    }

    @Test
    public void deviceMethodResponseCallbackSendsResponseOnlyIfNonNull()
    {
        MessageCallback callback = responseCallback();
        assertSame(IotHubMessageResult.REJECT, callback.onCloudToDeviceMessageReceived(request(), null));
        verify(mockedDeviceMethodCB).onMethodInvoked(eq("method"), any(DirectMethodPayload.class), isNull());
        verify(mockedSubscriptionCallback).onSubscriptionAcknowledged(any(IotHubClientException.class), isNull());
        verify(mockedInternalClient, never()).sendEventAsync(any(Message.class), any(MessageSentCallback.class), any());
    }

    @Test
    public void deviceMethodResponseCallbackSendsResponseMessageEvenIfNonNull()
    {
        MessageCallback callback = responseCallback();
        when(mockedDeviceMethodCB.onMethodInvoked(anyString(), any(DirectMethodPayload.class), isNull()))
            .thenReturn(new DirectMethodResponse(100, null));

        assertSame(IotHubMessageResult.COMPLETE, callback.onCloudToDeviceMessageReceived(request(), null));
        verifyNoInteractions(mockedSubscriptionCallback);
        verify(mockedInternalClient).sendEventAsync(any(Message.class), any(MessageSentCallback.class), isNull());
    }

    @Test
    public void deviceMethodResponseCallbackDoesNotHangOnUserCallbackHang()
    {
        MessageCallback callback = responseCallback();
        when(mockedDeviceMethodCB.onMethodInvoked(anyString(), any(DirectMethodPayload.class), isNull()))
            .thenThrow(new RuntimeException("Test Exception"));

        assertSame(IotHubMessageResult.REJECT, callback.onCloudToDeviceMessageReceived(request(), null));
        verify(mockedDeviceMethodCB).onMethodInvoked(eq("method"), any(DirectMethodPayload.class), isNull());
        verify(mockedSubscriptionCallback).onSubscriptionAcknowledged(any(IotHubClientException.class), isNull());
    }

    @Test
    public void deviceMethodRequestMessageCallbackExecutes()
    {
        DirectMethod method = new DirectMethod(mockedInternalClient, mockedSubscriptionCallback, null);
        method.subscribeToDirectMethods(mockedDeviceMethodCB, null);
        ArgumentCaptor<MessageSentCallback> callback = ArgumentCaptor.forClass(MessageSentCallback.class);
        verify(mockedInternalClient).sendEventAsync(any(Message.class), callback.capture(), isNull());

        callback.getValue().onMessageSent(mock(Message.class), null, null);
        verify(mockedSubscriptionCallback).onSubscriptionAcknowledged(isNull(), isNull());
    }

    private MessageCallback responseCallback()
    {
        DirectMethod method = new DirectMethod(mockedInternalClient, mockedSubscriptionCallback, null);
        method.subscribeToDirectMethods(mockedDeviceMethodCB, null);
        ArgumentCaptor<MessageCallback> callback = ArgumentCaptor.forClass(MessageCallback.class);
        verify(mockedConfig).setDirectMethodsMessageCallback(callback.capture(), isNull());
        clearInvocations(mockedInternalClient);
        return callback.getValue();
    }

    private IotHubTransportMessage request()
    {
        IotHubTransportMessage request = new IotHubTransportMessage("{}".getBytes(StandardCharsets.UTF_8), MessageType.DEVICE_METHODS);
        request.setDeviceOperationType(DEVICE_OPERATION_METHOD_RECEIVE_REQUEST);
        request.setMethodName("method");
        request.setRequestId("request-id");
        return request;
    }
}
