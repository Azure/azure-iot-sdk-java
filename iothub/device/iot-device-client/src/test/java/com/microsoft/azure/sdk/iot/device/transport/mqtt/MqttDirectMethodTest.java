// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.mqtt;

import com.microsoft.azure.sdk.iot.device.Message;
import com.microsoft.azure.sdk.iot.device.MessageType;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.junit.Before;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;
import static com.microsoft.azure.sdk.iot.device.transport.mqtt.MqttTestMocking.mockClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static com.microsoft.azure.sdk.iot.device.twin.DeviceOperations.DEVICE_OPERATION_METHOD_RECEIVE_REQUEST;
import static com.microsoft.azure.sdk.iot.device.twin.DeviceOperations.DEVICE_OPERATION_METHOD_SEND_RESPONSE;
import static com.microsoft.azure.sdk.iot.device.twin.DeviceOperations.DEVICE_OPERATION_METHOD_SUBSCRIBE_REQUEST;
import static com.microsoft.azure.sdk.iot.device.twin.DeviceOperations.DEVICE_OPERATION_UNKNOWN;
import static org.junit.Assert.*;

/* Unit tests for MqttDirectMethod
 * Code coverage: 100% methods, 97% lines
 */
public class MqttDirectMethodTest
{
    private org.mockito.MockedConstruction<MqttAsyncClient> constructedMqttAsyncClient;
    private final java.util.List<java.util.List<?>> constructedMqttAsyncClientArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttConnectOptions> constructedMqttConnectOptions;
    private final java.util.List<java.util.List<?>> constructedMqttConnectOptionsArguments = new java.util.ArrayList<>();
    @org.junit.Before
    public void initializeMockitoScopes()
    {
        constructedMqttAsyncClient = mockConstruction(MqttAsyncClient.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttConnection)), (mock, context) -> constructedMqttAsyncClientArguments.add(context.arguments()));
        constructedMqttConnectOptions = mockConstruction(MqttConnectOptions.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockConnectOptions)), (mock, context) -> constructedMqttConnectOptionsArguments.add(context.arguments()));
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (constructedMqttAsyncClient != null) constructedMqttAsyncClient.close();
        if (constructedMqttConnectOptions != null) constructedMqttConnectOptions.close();
    }

    private Mqtt mockMqtt = mock(Mqtt.class);
    private IotHubTransportMessage mockedMessage = mock(IotHubTransportMessage.class);

    MqttAsyncClient mockedMqttConnection = mock(MqttAsyncClient.class);

    MqttConnectOptions mockConnectOptions = mock(MqttConnectOptions.class);

    private ConcurrentLinkedQueue<Pair<String, MqttMessage>> testreceivedMessages;

    @Before
    public void baseConstructorExpectation()
    {
        testreceivedMessages = new ConcurrentLinkedQueue<>();
    }

    /*
    Tests_SRS_MqttDeviceMethod_25_001: [**The constructor shall instantiate super class without any parameters.**]**

    Tests_SRS_MqttDeviceMethod_25_002: [**The constructor shall create subscribe and response topics strings for device methods as per the spec.**]**
     */
    @Test
    public void constructorSucceeds() throws TransportException
    {
        //arrange
        String actualSubscribeTopic = "$iothub/methods/POST/#";
        String actualResTopic = "$iothub/methods/res";

        //act
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //assert
        String testSubscribeTopic = TestReflection.getField(testMethod, "subscribeTopic");
        String testResTopic = TestReflection.getField(testMethod, "responseTopic");

        assertNotNull(testSubscribeTopic);
        assertNotNull(testResTopic);
        assertEquals(testSubscribeTopic, actualSubscribeTopic);
        assertEquals(testResTopic, actualResTopic);

    }

    /*
    Tests_SRS_MqttDeviceMethod_25_014: [**start method shall just mark that this class is ready to start.**]**
     */
    @Test
    public void startSucceedsCalls() throws TransportException
    {
        //arrange
        final MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMethod.start();

        //assert
        TestReflection.invoke(verify(testMethod, times(0)), "subscribe", nullable(String.class));
    }


    @Test
    public void startSucceedsDoesNotCallsSubscribeIfStarted() throws TransportException
    {
        //arrange
        final MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMethod.start();
        //act
        testMethod.start();

        //assert
        TestReflection.invoke(verify(testMethod, atMost(0)), "subscribe", nullable(String.class));
    }

    /*
    Tests_SRS_MqttDeviceMethod_25_020: [**send method shall subscribe to topic from spec ($iothub/methods/POST/#) if the operation is of type DEVICE_OPERATION_METHOD_SUBSCRIBE_REQUEST.**]**
     */
    @Test
    public void sendSucceedsCallsSubscribe() throws IOException, TransportException
    {
        //arrange
        final String actualSubscribeTopic = "$iothub/methods/POST/#";
        byte[] actualPayload = "TestMessage".getBytes(StandardCharsets.UTF_8);
        IotHubTransportMessage testMessage = new IotHubTransportMessage(actualPayload, MessageType.DEVICE_METHODS);
        testMessage.setDeviceOperationType(DEVICE_OPERATION_METHOD_SUBSCRIBE_REQUEST);
        final MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMethod.start();

        //act
        testMethod.send(testMessage);

        //assert
        TestReflection.invoke(verify(testMethod, atMost(1)), "subscribe", actualSubscribeTopic);
    }

    /*
    Tests_SRS_MqttDeviceMethod_25_022: [**send method shall build the publish topic of the format mentioned in spec ($iothub/methods/res/{status}/?$rid={request id}) and publish if the operation is of type DEVICE_OPERATION_METHOD_SEND_RESPONSE.**]**
     */
    @Test
    public void sendSucceedsCallsPublish() throws IOException, TransportException
    {
        final byte[] actualPayload = "TestMessage".getBytes(StandardCharsets.UTF_8);
        final IotHubTransportMessage testMessage = new IotHubTransportMessage(actualPayload, MessageType.DEVICE_METHODS);
        testMessage.setDeviceOperationType(DEVICE_OPERATION_METHOD_SEND_RESPONSE);
        testMessage.setRequestId("ReqId");
        testMessage.setStatus("testStatus");
        final MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMethod.start();

        //act
        testMethod.send(testMessage);

        //assert
        TestReflection.invoke(verify(testMethod, atMost(1)), "publish", nullable(String.class), any());
    }

    @Test (expected = TransportException.class)
    public void sendThrowsOnInvalidOperation() throws TransportException
    {
        final byte[] actualPayload = "TestMessage".getBytes(StandardCharsets.UTF_8);
        final IotHubTransportMessage testMessage = new IotHubTransportMessage(actualPayload, MessageType.DEVICE_METHODS);
        testMessage.setDeviceOperationType(DEVICE_OPERATION_UNKNOWN);
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMethod.start();

        //act
        testMethod.send(testMessage);
    }

    //Tests_SRS_MqttDeviceMethod_25_018: [send method shall throw a TransportException if device method has not been started yet.]
    @Test (expected = TransportException.class)
    public void sendThrowsIfNotStarted() throws TransportException
    {
        final byte[] actualPayload = "TestMessage".getBytes(StandardCharsets.UTF_8);
        final IotHubTransportMessage testMessage = new IotHubTransportMessage(actualPayload, MessageType.DEVICE_METHODS);
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMethod.send(testMessage);
    }

    //Tests_SRS_MqttDeviceMethod_25_016: [send method shall throw an exception if the message is null.]
    @Test (expected = IllegalArgumentException.class)
    public void sendThrowsOnMessageNull() throws TransportException
    {
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMethod.start();
        //act
        testMethod.send(null);
    }

    /*
    Tests_SRS_MqttDeviceMethod_25_017: [**send method shall return if the message is not of Type DirectMethod.**]**
     */
    @Test
    public void sendDoesNotSendOnDifferentMessageType() throws TransportException
    {
        final byte[] actualPayload = "TestMessage".getBytes(StandardCharsets.UTF_8);
        final IotHubTransportMessage testMessage = new IotHubTransportMessage(actualPayload, MessageType.DEVICE_METHODS);
        testMessage.setMessageType(MessageType.DEVICE_TWIN);
        final MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        testMethod.start();

        //act
        testMethod.send(testMessage);

        //assert
        TestReflection.invoke(verify(testMethod, atMost(0)), "publish", nullable(String.class), eq(mockedMessage));
        TestReflection.invoke(verify(testMethod, atMost(0)), "subscribe", nullable(String.class));
    }

    //Tests_SRS_MqttDeviceMethod_25_021: [send method shall throw an IllegalArgumentException if message contains a null or empty request id if the operation is of type DEVICE_OPERATION_METHOD_SEND_RESPONSE.]
    @Test (expected = IllegalArgumentException.class)
    public void sendThrowsOnNullRequestID() throws TransportException
    {
        final byte[] actualPayload = "TestMessage".getBytes(StandardCharsets.UTF_8);
        final IotHubTransportMessage testMessage = new IotHubTransportMessage(actualPayload, MessageType.DEVICE_METHODS);
        testMessage.setMessageType(MessageType.DEVICE_METHODS);
        testMessage.setDeviceOperationType(DEVICE_OPERATION_METHOD_SEND_RESPONSE);
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMethod.start();

        //act
        testMethod.send(testMessage);
    }

    /*
    * Tests_SRS_MQTTDEVICEMETHOD_25_026: [**This method shall call peekMessage to get the message payload from the received Messages queue corresponding to the messaging client's operation.**]**
    * Tests_SRS_MQTTDEVICEMETHOD_25_028: [**If the topic is of type post topic then this method shall parse further for method name and set it for the message by calling setMethodName for the message**]**
    * Tests_SRS_MQTTDEVICEMETHOD_25_030: [**If the topic is of type post topic then this method shall parse further to look for request id which if found is set by calling setRequestId**]**
    * Tests_SRS_MQTTDEVICEMETHOD_25_032: [**If the topic is of type post topic and if method name and request id has been successfully parsed then this method shall set operation type as DEVICE_OPERATION_METHOD_RECEIVE_REQUEST **]**
    */
    @Test
    public void receiveSucceeds() throws TransportException
    {
        //arrange
        String topic = "$iothub/methods/POST/testMethod/?$rid=10";
        byte[] actualPayload = "TestPayload".getBytes(StandardCharsets.UTF_8);
        MqttMessage message = new MqttMessage(actualPayload);
        testreceivedMessages.add(new MutablePair<>(topic, message));
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        TestReflection.setField(testMethod, "receivedMessages", testreceivedMessages);
        testMethod.start();

        //act
        Message testMessage = testMethod.receive();
        IotHubTransportMessage testDMMessage = (IotHubTransportMessage) testMessage;

        //assert
        assertNotNull(testMessage);
        assertEquals(testMessage.getMessageType(), MessageType.DEVICE_METHODS);
        assertEquals(testDMMessage.getRequestId(), String.valueOf(10));
        assertEquals("testMethod", testDMMessage.getMethodName());
        assertEquals(testDMMessage.getDeviceOperationType(), DEVICE_OPERATION_METHOD_RECEIVE_REQUEST);
    }

    // Tests_SRS_MQTTDEVICEMETHOD_25_026: [**This method shall call peekMessage to get the message payload from the received Messages queue corresponding to the messaging client's operation.**]**
    @Test
    public void receiveReturnsNullMessageIfTopicNotFound() throws TransportException
    {
        //arrange
        Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMethod.start();

        //act
        Message testMessage = testMethod.receive();

        //assert
        assertNull(testMessage);
    }


    //Tests_SRS_MqttDeviceMethod_34_027: [This method shall parse message to look for Post topic ($iothub/methods/POST/) and return null other wise.]
    @Test
    public void receiveReturnsNullMessageIfTopicWasNotPost() throws TransportException
    {
        //arrange
        String topic = "$iothub/methods/Not_POST/testMethod/?$rid=10";
        byte[] actualPayload = "TestPayload".getBytes(StandardCharsets.UTF_8);
        MqttMessage message = new MqttMessage(actualPayload);
        Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        testreceivedMessages.add(new MutablePair<>(topic, message));
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMethod.start();

        //act
        Message actualMessage = testMethod.receive();

        //assert
        assertNull(actualMessage);
    }

    @Test
    public void receiveReturnsEmptyPayLoadIfNullPayloadParsed() throws TransportException
    {
        //arrange
        String topic = "$iothub/methods/POST/testMethod/?$rid=10";
        byte[] actualPayload = "".getBytes(StandardCharsets.UTF_8);
        MqttMessage message = new MqttMessage(actualPayload);
        testreceivedMessages.add(new MutablePair<>(topic, message));
        MqttDirectMethod testMethod = mockClient(MqttDirectMethod.class, mockMqtt, "", mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        TestReflection.setField(testMethod, "receivedMessages", testreceivedMessages);
        testMethod.start();

        //act
        Message testMessage = testMethod.receive();
        IotHubTransportMessage testDMMessage = (IotHubTransportMessage) testMessage;

        //assert
        assertNotNull(testMessage);
        assertEquals(0, testMessage.getBytes().length);
        assertEquals(testMessage.getMessageType(), MessageType.DEVICE_METHODS);
        assertEquals(testDMMessage.getRequestId(), String.valueOf(10));
        assertEquals("testMethod", testDMMessage.getMethodName());
        assertEquals(testDMMessage.getDeviceOperationType(), DEVICE_OPERATION_METHOD_RECEIVE_REQUEST);
    }
}
