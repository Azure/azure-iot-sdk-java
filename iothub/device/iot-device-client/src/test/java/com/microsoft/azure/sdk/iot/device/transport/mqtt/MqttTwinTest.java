// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.mqtt;

import com.microsoft.azure.sdk.iot.device.twin.DeviceOperations;
import com.microsoft.azure.sdk.iot.device.Message;
import com.microsoft.azure.sdk.iot.device.MessageType;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;
import static com.microsoft.azure.sdk.iot.device.transport.mqtt.MqttTestMocking.mockClient;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static com.microsoft.azure.sdk.iot.device.twin.DeviceOperations.*;
import static org.junit.Assert.*;

/* Unit tests for MqttTwin
 * Code coverage: 100% methods, 94% lines
 */
public class MqttTwinTest
{
    private org.mockito.MockedConstruction<MqttAsyncClient> constructedMqttAsyncClient;
    private final java.util.List<java.util.List<?>> constructedMqttAsyncClientArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttConnectOptions> constructedMqttConnectOptions;
    private final java.util.List<java.util.List<?>> constructedMqttConnectOptionsArguments = new java.util.ArrayList<>();
    @org.junit.Before
    public void initializeMockitoScopes()
    {
        constructedMqttAsyncClient = mockConstruction(MqttAsyncClient.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttConnection)), (mock, context) -> constructedMqttAsyncClientArguments.add(context.arguments()));
        constructedMqttConnectOptions = mockConstruction(MqttConnectOptions.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedConnectOptions)), (mock, context) -> constructedMqttConnectOptionsArguments.add(context.arguments()));
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (constructedMqttAsyncClient != null) constructedMqttAsyncClient.close();
        if (constructedMqttConnectOptions != null) constructedMqttConnectOptions.close();
    }

    private Mqtt mockMqtt = mock(Mqtt.class);
    private IotHubTransportMessage mockMessage = mock(IotHubTransportMessage.class);

    final String resTopic = "$iothub/twin/res/#";
    final Integer mockVersion = 5;
    final String mockReqId = String.valueOf(100);

    IOException mockIOException = new IOException("test subscribe failure");

    MqttAsyncClient mockedMqttConnection = mock(MqttAsyncClient.class);

    MqttConnectOptions mockedConnectOptions = mock(MqttConnectOptions.class);

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_001: [The constructor shall instantiate super class without any parameters.]
    **Tests_SRS_MQTTDEVICETWIN_25_002: [The constructor shall construct device twin response subscribeTopic.]
     */
    @Test
    public void constructorConstructsSubscribeTopicForTwin() throws TransportException
    {
        //arrange

        //act
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());
        //assert
        String actualSubscribeTopic = TestReflection.getField(testTwin, "subscribeTopic");
        assertNotNull(actualSubscribeTopic);
        assertEquals(actualSubscribeTopic, resTopic);
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_019: [start method shall subscribe to twin response topic ($iothub/twin/res/#) if connected.]
     */
    @Test
    public void startSubscribesToDeviceTwinResponse() throws TransportException
    {
        //arrange
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());

        //act

        testTwin.start();
        //assert

        TestReflection.invoke(verify(mockMqtt, times(1)), "subscribe", resTopic);
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_019: [start method shall subscribe to twin response topic ($iothub/twin/res/#) if connected and throw IoException otherwise.]
     */
    @Test (expected = IOException.class)
    public void startThrowsExceptionIfSubscribesFails() throws TransportException
    {
        //arrange
        TestReflection.invoke(doAnswer(invocation -> { throw mockIOException; }).when(mockMqtt), "subscribe", resTopic);

        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());

        //act
        testTwin.start();
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_024: [send method shall build the get request topic of the format mentioned in spec ($iothub/twin/GET/?$rid={request id}) if the operation is of type DEVICE_OPERATION_TWIN_GET_REQUEST.]
     */
    @Test
    public void sendPublishesMessageForGetTwinOnCorrectTopic() throws TransportException
    {
        //arrange
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        final String expectedTopic = "$iothub/twin/GET/?$rid="+mockReqId;
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());
        testTwin.start();
        when(mockMessage.getBytes()).thenReturn(actualPayload);
        when(mockMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockMessage.getDeviceOperationType()).thenReturn(DEVICE_OPERATION_TWIN_GET_REQUEST);
        when(mockMessage.getRequestId()).thenReturn(mockReqId);

        //act
        testTwin.send(mockMessage);

        //assert
        verify(mockMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", expectedTopic, mockMessage);
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_025: [send method shall throw an IllegalArgumentException if message contains a null or empty request id if the operation is of type DEVICE_OPERATION_TWIN_GET_REQUEST.]
     */
    @Test (expected = IllegalArgumentException.class)
    public void sendThrowsIllegalArgumentExceptionForGetTwinOnCorrectTopicIfReqIdIsNullOrEmpty() throws TransportException
    {
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        final String expectedTopic = "$iothub/twin/GET/?$rid=" + mockReqId;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());
            testTwin.start();
            when(mockMessage.getBytes()).thenReturn(actualPayload);
        when(mockMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockMessage.getDeviceOperationType()).thenReturn(DEVICE_OPERATION_TWIN_GET_REQUEST);
        doReturn(null).when(mockMessage).getRequestId();

            //act
            testTwin.send(mockMessage);
        }
        finally
        {
            //assert
            verify(mockMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(0)), "publish", expectedTopic, mockMessage);
        }
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_026: [send method shall build the update reported properties request topic of the format mentioned in spec ($iothub/twin/PATCH/properties/reported/?$rid={request id}&$version={base version}) if the operation is of type DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_REQUEST.]
     */
    @Test
    public void sendPublishesMessageForUpdateReportedPropertiesOnCorrectTopic() throws TransportException
    {
        //arrange
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        final String expectedTopic = "$iothub/twin/PATCH/properties/reported/?$rid="+ mockReqId + "&$version=" + mockVersion;
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());
        testTwin.start();
        when(mockMessage.getBytes()).thenReturn(actualPayload);
        when(mockMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockMessage.getDeviceOperationType()).thenReturn(DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_REQUEST);
        when(mockMessage.getRequestId()).thenReturn(mockReqId);
        when(mockMessage.getVersion()).thenReturn(mockVersion);

        //act
        testTwin.send(mockMessage);

        //assert
        verify(mockMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", expectedTopic, mockMessage);
    }
    @Test
    public void sendPublishesMessageForUpdateReportedPropertiesOnCorrectTopicWithoutVersion() throws TransportException
    {
        //arrange
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        final String expectedTopic = "$iothub/twin/PATCH/properties/reported/?$rid="+ mockReqId;
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());
        testTwin.start();
        when(mockMessage.getBytes()).thenReturn(actualPayload);
        when(mockMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockMessage.getDeviceOperationType()).thenReturn(DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_REQUEST);
        when(mockMessage.getRequestId()).thenReturn(mockReqId);
        doReturn(null).when(mockMessage).getVersion();

        //act
        testTwin.send(mockMessage);

        //assert
        verify(mockMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", expectedTopic, mockMessage);
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_027: [send method shall throw an IllegalArgumentException if message contains a null or empty request id if the operation is of type DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_REQUEST.]
     */
    @Test (expected = IllegalArgumentException.class)
    public void sendThrowsIllegalArgumentExceptionForUpdateReportedPropertiesOnCorrectTopicIfReqIdIsNullOrEmpty() throws TransportException
    {
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        final String expectedTopic = "$iothub/twin/PATCH/properties/reported/?$rid=" + mockReqId + "&$version=" + mockVersion;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());
            testTwin.start();
            when(mockMessage.getBytes()).thenReturn(actualPayload);
        when(mockMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockMessage.getDeviceOperationType()).thenReturn(DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_REQUEST);
        doReturn(null).when(mockMessage).getRequestId();

            //act
            testTwin.send(mockMessage);
        }
        finally
        {
             //assert
            verify(mockMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(0)), "publish", expectedTopic, mockMessage);
        }
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_029: [send method shall build the subscribe to desired properties request topic of the format mentioned in spec ($iothub/twin/PATCH/properties/desired/?$version={new version}) if the operation is of type DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_REQUEST.]
     */
    @Test
    public void sendDoesNotPublishesMessageForSubscribeToDesiredPropertiesOnCorrectTopic() throws TransportException
    {
        //arrange
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        final String expectedTopic = "$iothub/twin/PATCH/properties/desired/#";
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());
        testTwin.start();
        when(mockMessage.getBytes()).thenReturn(actualPayload);
        when(mockMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockMessage.getDeviceOperationType()).thenReturn(DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_REQUEST);
        when(mockMessage.getVersion()).thenReturn(mockVersion);

        //act
        testTwin.send(mockMessage);

        //assert
        verify(mockMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(1)), "subscribe", expectedTopic);
        TestReflection.invoke(verify(mockMqtt, times(0)), "publish", expectedTopic, mockMessage);

    }

    //Tests_SRS_MQTTDEVICETWIN_25_031: [send method shall publish a message to the IOT Hub on the respective publish topic by calling method publish().]
    @Test
    public void sendPublishesMessage() throws TransportException
    {
        //arrange
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), new ConcurrentLinkedQueue<>());
        testTwin.start();
        when(mockMessage.getBytes()).thenReturn(actualPayload);
        when(mockMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockMessage.getDeviceOperationType()).thenReturn(DEVICE_OPERATION_TWIN_GET_REQUEST);
        when(mockMessage.getVersion()).thenReturn(mockVersion);
        when(mockMessage.getRequestId()).thenReturn("some request id");

        //act
        testTwin.send(mockMessage);

        //assert
        verify(mockMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(1)), "subscribe", resTopic);
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", nullable(String.class), eq(mockMessage));
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_032: [send method shall subscribe to desired properties by calling method subscribe() on topic "$iothub/twin/PATCH/properties/desired/#" specified in spec if the operation is DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_REQUEST.]
     */
    @Test
    public void sendSubscribesMessageForSubscribeToDesiredPropertiesOnCorrectTopic() throws TransportException
    {
        //arrange
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        final String expectedTopic = "$iothub/twin/PATCH/properties/desired/?$version="+ mockVersion;
        final String expectedSubscribeTopic = "$iothub/twin/PATCH/properties/desired/#";
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testTwin.start();
        when(mockMessage.getMessageType()).thenReturn(MessageType.DEVICE_TWIN);
        when(mockMessage.getDeviceOperationType()).thenReturn(DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_REQUEST);
        when(mockMessage.getVersion()).thenReturn(mockVersion);
        when(mockMessage.getBytes()).thenReturn(actualPayload);

        //act
        testTwin.send(mockMessage);

        //assert
        verify(mockMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(1)), "subscribe", expectedSubscribeTopic);
        TestReflection.invoke(verify(mockMqtt, times(0)), "publish", expectedTopic, mockMessage);
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_021: [send method shall throw an IllegalArgumentException if the message is null.]
     */
    @Test (expected = IllegalArgumentException.class)
    public void sendThrowsIllegalArgumentExceptionIfMessageIsNull() throws TransportException
    {
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        final String expectedTopic = "$iothub/twin/PATCH/properties/reported/?$rid=" + mockReqId + "&$version=" + mockVersion;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

            //act
            testTwin.send(null);
        }
        finally{
            //assert
            verify(mockMessage, times(0)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(0)), "publish", expectedTopic, mockMessage);
        }
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_038: [If the topic is of type response topic then this method shall parse further for status and set it for the message by calling setStatus for the message]
     */
    @Test
    public void receiveParsesResponseTopicForGetTwinSucceeds() throws TransportException
    {
        final byte[] actualPayload = "GetTwinResponseDataContainingDesiredAndReportedPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/res/" + "200" + "/?$rid=" + mockReqId;
        IotHubTransportMessage receivedMessage = null;

        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);
            Map<String, DeviceOperations> requestMap = new HashMap<>();
            requestMap.put(mockReqId, DEVICE_OPERATION_TWIN_GET_REQUEST);
            TestReflection.setField(testTwin, "requestMap", requestMap);

            //act
            receivedMessage = testTwin.receive();

        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_GET_RESPONSE);
            assertEquals(receivedMessage.getRequestId(), mockReqId);
            assertEquals("200", receivedMessage.getStatus());
            assertNull(receivedMessage.getVersion());
        }
    }
    @Test
    public void receiveParsesResponseTopicForUpdateReportedPropertiesSucceeds() throws TransportException
    {
        final byte[] actualPayload = "".getBytes(StandardCharsets.UTF_8);
        /*
            The following does not work
            final byte[] actualPayload = null;
         */
        final String expectedTopic = "$iothub/twin/res/" + "200" + "/?$rid=" + mockReqId + "&$version=" + mockVersion;
        IotHubTransportMessage receivedMessage = null;

        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);

            Map<String, DeviceOperations> requestMap = new HashMap<>();
            requestMap.put(mockReqId, DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_REQUEST);
            TestReflection.setField(testTwin, "requestMap", requestMap);

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_RESPONSE);
            assertEquals("200", receivedMessage.getStatus());
            assertEquals(receivedMessage.getRequestId(), mockReqId);
            assertEquals(receivedMessage.getVersion(), mockVersion);
        }
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_042: [If the topic is of type patch for desired properties then this method shall parse further to look for version which if found is set by calling setVersion]
     */
    @Test
    public void receiveParsesPatchTopicForDesiredPropertiesNotificationSucceeds() throws TransportException
    {
        final byte[] actualPayload = "UpdateDesiredPropertiesNotificationData".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/PATCH/properties/desired/" + "?$version=" + mockVersion;
        IotHubTransportMessage receivedMessage = null;

        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);

            //act
            receivedMessage = (IotHubTransportMessage) testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_RESPONSE);
            assertEquals(receivedMessage.getVersion(), mockVersion);
            assertNull(receivedMessage.getRequestId());
            assertNull(receivedMessage.getStatus());
        }
    }
    /*
    **SRS_MQTTDEVICETWIN_25_039: [If the topic is of type response topic and if status is either a non 3 digit number or not found then receive shall throw TransportException ]
     */
    @Test (expected = IllegalArgumentException.class)
    public void receiveParsesResponseTopicMandatoryStatusNotFoundException() throws TransportException
    {
        final byte[] actualPayload = "GetTwinResponseDataContainingDesiredAndReportedPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/res/" + "?$rid=" + mockReqId;
        IotHubTransportMessage receivedMessage = null;

        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);

            //act
            receivedMessage = (IotHubTransportMessage) testTwin.receive();
        }
        finally
        {
            //assert
            assertNull(receivedMessage);
        }
    }
    /*
    **Tests_SRS_MQTTDEVICETWIN_25_039: [If the topic is of type response topic and if status is either a non 3 digit number or not found then receive shall throw TransportException ]
     */
    @Test (expected = IllegalArgumentException.class)
    public void receiveParsesResponseTopicInvalidStatusThrowsException() throws TransportException
    {
        final byte[] actualPayload = "GetTwinResponseDataContainingDesiredAndReportedPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/res/" + "abc/" + "?$rid=" + mockReqId;
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);
            TestReflection.setField(testTwin, "stateLock", new Object());

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNull(receivedMessage);
        }
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_040: [If the topic is of type response topic then this method shall parse further to look for request id which if found is set by calling setRequestId]
     */
    @Test
    public void receiveSetsReqIdOnResTopic() throws TransportException
    {
        final byte[] actualPayload = "GetTwinResponseDataContainingDesiredAndReportedPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/res/" + "200" + "/?$rid=" + mockReqId;
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);
            TestReflection.setField(testTwin, "stateLock", new Object());


            Map<String, DeviceOperations> requestMap = new HashMap<>();
            requestMap.put(mockReqId, DEVICE_OPERATION_TWIN_GET_REQUEST);
            TestReflection.setField(testTwin, "requestMap", requestMap);

            //act
            receivedMessage = testTwin.receive();

        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_GET_RESPONSE);
            assertEquals(receivedMessage.getRequestId(), mockReqId);
            assertEquals("200", receivedMessage.getStatus());
            assertNull(receivedMessage.getVersion());
        }
    }

    @Test
    public void receiveDoesNotSetReqIdOnResTopicIfNotFound() throws TransportException
    {
        final byte[] actualPayload = "GetTwinResponseDataContainingDesiredAndReportedPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/res/" + "200";
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);

            Map<String, DeviceOperations> requestMap = new HashMap<>();
            requestMap.put(mockReqId, DEVICE_OPERATION_TWIN_GET_REQUEST);
            TestReflection.setField(testTwin, "requestMap", requestMap);
            TestReflection.setField(testTwin, "stateLock", new Object());

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_UNKNOWN);
            assertNull(receivedMessage.getRequestId());
            assertEquals("200", receivedMessage.getStatus());
            assertNull(receivedMessage.getVersion());
        }
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_041: [If the topic is of type response topic then this method shall parse further to look for version which if found is set by calling setVersion]
     */
    @Test
    public void receiveSetsVersionOnResTopic() throws TransportException
    {
        final byte[] actualPayload = "GetTwinResponseDataContainingDesiredAndReportedPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/res/" + "201" + "/?$rid=" + mockReqId + "&$version=" + mockVersion;
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);

            Map<String, DeviceOperations> requestMap = new HashMap<>();
            requestMap.put(mockReqId, DEVICE_OPERATION_TWIN_GET_REQUEST);
            TestReflection.setField(testTwin, "requestMap", requestMap);

            //act
            receivedMessage = testTwin.receive();

        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_GET_RESPONSE);
            assertEquals(receivedMessage.getRequestId(), mockReqId);
            assertEquals("201", receivedMessage.getStatus());
            assertEquals(receivedMessage.getVersion(), mockVersion);
        }

    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_041: [If the topic is of type response topic then this method shall parse further to look for version which if found is set by calling setVersion]
     */
    @Test
    public void receiveDoesNotSetVersionOnResTopicIfNotFound() throws TransportException
    {
        final byte[] actualPayload = "GetTwinResponseDataContainingDesiredAndReportedPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/res/" + "201" + "/?$rid=" + mockReqId;
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);
            Map<String, DeviceOperations> requestMap = new HashMap<>();
            requestMap.put(mockReqId, DEVICE_OPERATION_TWIN_GET_REQUEST);
            TestReflection.setField(testTwin, "requestMap", requestMap);

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_GET_RESPONSE);
            assertEquals(receivedMessage.getRequestId(), mockReqId);
            assertEquals("201", receivedMessage.getStatus());
            assertNull(receivedMessage.getVersion());
        }
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_044: [If the topic is of type response then this method shall set data and operation type as DEVICE_OPERATION_TWIN_GET_RESPONSE if data is not null]
     */
    @Test
    public void receiveSetsDataForGetTwinResp() throws TransportException
    {
        final byte[] actualPayload = "GetTwinResponseDataContainingDesiredAndReportedPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/res/" + "200" + "/?$rid=" + mockReqId;
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);
            TestReflection.setField(testTwin, "stateLock", new Object());

            Map<String, DeviceOperations> requestMap = new HashMap<>();
            requestMap.put(mockReqId, DEVICE_OPERATION_TWIN_GET_REQUEST);
            TestReflection.setField(testTwin, "requestMap", requestMap);

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_GET_RESPONSE);
            assertEquals(receivedMessage.getRequestId(), mockReqId);
            assertEquals("200", receivedMessage.getStatus());
            assertNull(receivedMessage.getVersion());

            byte[] receivedMessageBytes = receivedMessage.getBytes();
            assertEquals(receivedMessageBytes.length, actualPayload.length);
            for (int i = 0; i < receivedMessageBytes.length; i++)
            {
                assertEquals(receivedMessageBytes[i], actualPayload[i]);
            }

        }
    }

    /*
    ** Tests_SRS_MQTTDEVICETWIN_25_045: [If the topic is of type response then this method shall set empty data and operation type as DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_RESPONSE if data is null or empty]
     */
    @Test
    public void receiveDoesNotSetDataForUpdateReportedPropResp() throws TransportException
    {
        final byte[] actualPayload = "".getBytes(StandardCharsets.UTF_8);
        /*
            The following does not work
            final byte[] actualPayload = null;
         */
        final String expectedTopic = "$iothub/twin/res/" + "200" + "/?$rid=" + mockReqId + "&$version=" + mockVersion;

        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);

            Map<String, DeviceOperations> requestMap = new HashMap<>();
            requestMap.put(mockReqId, DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_REQUEST);
            TestReflection.setField(testTwin, "requestMap", requestMap);
            TestReflection.setField(testTwin, "stateLock", new Object());

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_UPDATE_REPORTED_PROPERTIES_RESPONSE);
            assertEquals(receivedMessage.getRequestId(), mockReqId);
            assertEquals("200", receivedMessage.getStatus());
            assertEquals(receivedMessage.getVersion(), mockVersion);

            byte[] receivedMessageBytes = receivedMessage.getBytes();
            assertEquals(0, receivedMessageBytes.length);
        }
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_046: [If the topic is of type patch for desired properties then this method shall set the data and operation type as DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_RESPONSE if data is not null or empty]
     */
    @Test
    public void receiveSetsDataForDesiredPropNotifResp() throws TransportException
    {
        final byte[] actualPayload = "NotificationResponseDataContainingDesiredPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/PATCH/properties/desired/";
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);

            //act
            receivedMessage = testTwin.receive();

        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_RESPONSE);
            assertNull(receivedMessage.getRequestId());
            assertNull(receivedMessage.getStatus());
            assertNull(receivedMessage.getVersion());

            byte[] receivedMessageBytes = receivedMessage.getBytes();
            assertEquals(receivedMessageBytes.length, actualPayload.length);
            for (int i = 0; i < receivedMessageBytes.length; i++)
            {
                assertEquals(receivedMessageBytes[i], actualPayload[i]);
            }
        }
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_042: [If the topic is of type patch for desired properties then this method shall parse further to look for version which if found is set by calling setVersion]
     */
    @Test
    public void receiveDoesNotSetVersionForDesiredPropNotifRespIfNotFound() throws TransportException
    {
        final byte[] actualPayload = "NotificationResponseDataContainingDesiredPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/PATCH/properties/desired/";
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_RESPONSE);
            assertNull(receivedMessage.getRequestId());
            assertNull(receivedMessage.getStatus());
            assertNull(receivedMessage.getVersion());

            byte[] receivedMessageBytes = receivedMessage.getBytes();
            assertEquals(receivedMessageBytes.length, actualPayload.length);
            for (int i = 0; i < receivedMessageBytes.length; i++)
            {
                assertEquals(receivedMessageBytes[i], actualPayload[i]);
            }
        }
    }

    @Test
    public void receiveSetQosForDesiredProp() throws TransportException
    {
        final byte[] actualPayload = "NotificationResponseDataContainingDesiredPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/PATCH/properties/desired/";
        IotHubTransportMessage receivedMessage = null;
        int expectedQualityOfService = 2;
        try
        {
            //arrange
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            MqttMessage mqttMessage = new MqttMessage(actualPayload);
            mqttMessage.setQos(expectedQualityOfService);
            testreceivedMessages.add(new MutablePair<>(expectedTopic, mqttMessage));
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<>(), testreceivedMessages);

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertEquals(expectedQualityOfService, receivedMessage.getQualityOfService());
        }
    }

    /*
    **Tests_SRS_MQTTDEVICETWIN_25_042: [If the topic is of type patch for desired properties then this method shall parse further to look for version which if found is set by calling setVersion]
     */
    @Test
    public void receiveSetVersionForDesiredPropNotifRespIfFound() throws TransportException
    {
        final byte[] actualPayload = "NotificationResponseDataContainingDesiredPropertiesDocument".getBytes(StandardCharsets.UTF_8);
        final String expectedTopic = "$iothub/twin/PATCH/properties/desired/" + "?$version=" + mockVersion ;
        IotHubTransportMessage receivedMessage = null;
        try
        {
            //arrange
            MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            testreceivedMessages.add(new MutablePair<>(expectedTopic, new MqttMessage(actualPayload)));
            TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);
            TestReflection.setField(testTwin, "stateLock", new Object());

            //act
            receivedMessage = testTwin.receive();
        }
        finally
        {
            //assert
            assertNotNull(receivedMessage);
            assertSame(receivedMessage.getMessageType(), MessageType.DEVICE_TWIN);
            assertSame(receivedMessage.getDeviceOperationType(), DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_RESPONSE);
            assertNull(receivedMessage.getRequestId());
            assertNull(receivedMessage.getStatus());
            assertEquals(receivedMessage.getVersion(), mockVersion);

            byte[] receivedMessageBytes = receivedMessage.getBytes();
            assertEquals(receivedMessageBytes.length, actualPayload.length);
            for (int i = 0; i < receivedMessageBytes.length; i++)
            {
                assertEquals(receivedMessageBytes[i], actualPayload[i]);
            }
        }
    }

    /*
     * Tests_SRS_MQTTDEVICETWIN_34_034: [If the call peekMessage returns null or empty string then this method shall do nothing and return null]
     */
    @Test
    public void receiveReturnsNullMessageIfTopicNotFound() throws TransportException
    {
        //arrange
        MqttTwin testTwin = mockClient(MqttTwin.class, mockMqtt, "", mockedConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        testreceivedMessages.add(new MutablePair<>(null, new MqttMessage(new byte[5])));
        TestReflection.setField(testTwin, "receivedMessages", testreceivedMessages);
        TestReflection.setField(testTwin, "stateLock", new Object());
        TestReflection.setField(testTwin, "receivedMessagesLock", new Object());

        //act
        //assert
        assertNull(testTwin.receive());
    }
}