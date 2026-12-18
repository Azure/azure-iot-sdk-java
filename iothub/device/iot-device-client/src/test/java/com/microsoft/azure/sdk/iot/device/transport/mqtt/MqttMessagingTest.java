// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.


package com.microsoft.azure.sdk.iot.device.transport.mqtt;

import com.microsoft.azure.sdk.iot.device.Message;
import com.microsoft.azure.sdk.iot.device.MessageProperty;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.IotHubListener;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;
import static com.microsoft.azure.sdk.iot.device.transport.mqtt.MqttTestMocking.mockClient;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/*
 * Unit tests for MqttMessaging.java
 * Code coverage: 100% methods, 100% lines
 */
public class MqttMessagingTest
{
    private org.mockito.MockedConstruction<Message> constructedMessage;
    private final java.util.List<java.util.List<?>> constructedMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttAsyncClient> constructedMqttAsyncClient;
    private final java.util.List<java.util.List<?>> constructedMqttAsyncClientArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttConnectOptions> constructedMqttConnectOptions;
    private final java.util.List<java.util.List<?>> constructedMqttConnectOptionsArguments = new java.util.ArrayList<>();
    @org.junit.Before
    public void initializeMockitoScopes()
    {
        when(mockedMessage.getProperties()).thenReturn(new MessageProperty[0]);
        constructedMessage = mockConstruction(Message.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMessage)), (mock, context) -> constructedMessageArguments.add(context.arguments()));
        constructedMqttAsyncClient = mockConstruction(MqttAsyncClient.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttConnection)), (mock, context) -> constructedMqttAsyncClientArguments.add(context.arguments()));
        constructedMqttConnectOptions = mockConstruction(MqttConnectOptions.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockConnectOptions)), (mock, context) -> constructedMqttConnectOptionsArguments.add(context.arguments()));
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (constructedMessage != null) constructedMessage.close();
        if (constructedMqttAsyncClient != null) constructedMqttAsyncClient.close();
        if (constructedMqttConnectOptions != null) constructedMqttConnectOptions.close();
    }

    private Mqtt mockMqtt = mock(Mqtt.class);

    private static final String CLIENT_ID = "test.iothub";
    private static final String MOCK_PARSE_TOPIC = "testTopic";

    private IOException mockedIOException = mock(IOException.class);

    private Message mockedMessage = mock(Message.class, RETURNS_DEEP_STUBS);

    private MqttAsyncClient mockedMqttConnection = mock(MqttAsyncClient.class);

    private IotHubListener mockedIotHubListener = mock(IotHubListener.class);

    private MqttConnectOptions mockConnectOptions = mock(MqttConnectOptions.class);

    //Tests_SRS_MqttMessaging_25_002: [The constructor shall use the configuration to instantiate super class and passing the parameters.]
    //Tests_SRS_MqttMessaging_25_003: [The constructor construct publishTopic and subscribeTopic from deviceId.]
    //Tests_SRS_MqttMessaging_25_004: [The constructor shall save the provided listener.]
    @Test
    public void constructorCallsBaseConstructorWithArguments() throws TransportException
    {

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        String actualPublishTopic = TestReflection.getField(testMqttMessaging, "publishTopic");
        assertNotNull(actualPublishTopic);
        String actualSubscribeTopic = TestReflection.getField(testMqttMessaging, "eventsSubscribeTopic");
        assertNotNull(actualSubscribeTopic);
        assertNull(TestReflection.getField(testMqttMessaging, "inputsSubscribeTopic"));
    }

    //Tests_SRS_MqttMessaging_34_031: [The constructor construct publishTopic and subscribeTopic from deviceId and moduleId.]
    @Test
    public void constructorBuildsRoutesWithModuleIdIfPresent() throws TransportException
    {
        //arrange
        final String expectedModuleId = "someModule";
        final String expectedDeviceId = "someDevice";
        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, expectedDeviceId, null, expectedModuleId, false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        String actualPublishTopic = TestReflection.getField(testMqttMessaging, "publishTopic");
        assertEquals("devices/" + expectedDeviceId + "/modules/" + expectedModuleId +"/messages/events/", actualPublishTopic);
        String actualInputsSubscribeTopic = TestReflection.getField(testMqttMessaging, "inputsSubscribeTopic");
        assertEquals("devices/" + expectedDeviceId + "/modules/" + expectedModuleId + "/inputs/#", actualInputsSubscribeTopic);
        String actualEventsSubscribeTopic = TestReflection.getField(testMqttMessaging, "eventsSubscribeTopic");
        assertEquals("devices/" + expectedDeviceId + "/modules/" + expectedModuleId + "/messages/devicebound/#", actualEventsSubscribeTopic);
    }

    /*
     **Tests_SRS_MqttMessaging_25_001: [The constructor shall throw IllegalArgumentException if any of the parameters are null or empty .]
     */
    @Test (expected = IllegalArgumentException.class)
    public void constructorFailsIfDeviceIDIsEmpty() throws TransportException
    {
        new MqttMessaging("", null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorFailsIfDeviceIDIsNull() throws TransportException
    {
        new MqttMessaging(null, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
    }

    /*
     **Tests_SRS_MqttMessaging_25_020: [start method shall be call connect to establish a connection to IOT Hub with the given configuration.]
     */
    @Test
    public  void startCallsConnectAndSubscribe() throws TransportException
    {



        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        testMqttMessaging.start();
        TestReflection.invoke(verify(mockMqtt, times(1)), "connect");
        TestReflection.invoke(verify(mockMqtt, times(1)), "subscribe", nullable(String.class));

    }

    @Test (expected = TransportException.class)
    public void startThrowsIoExceptionIfConnectFails() throws TransportException
    {
        TestReflection.invoke(doAnswer(invocation -> { throw new TransportException(); }).when(mockMqtt), "connect");

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMqttMessaging.start();

        TestReflection.invoke(verify(mockMqtt, times(1)), "connect");
        TestReflection.invoke(verify(mockMqtt, times(0)), "subscribe", nullable(String.class));

    }

    @Test (expected = TransportException.class)
    public void startThrowsIoExceptionIfSubscribeFails() throws TransportException
    {
        TestReflection.invoke(doAnswer(invocation -> { throw new TransportException(); }).when(mockMqtt), "subscribe", nullable(String.class));

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMqttMessaging.start();

        TestReflection.invoke(verify(mockMqtt, times(1)), "connect");
        TestReflection.invoke(verify(mockMqtt, times(1)), "subscribe", nullable(String.class));

    }

    /*
     **Tests_SRS_MqttMessaging_25_022: [stop method shall be call disconnect to tear down a connection to IOT Hub with the given configuration.]

     **Tests_SRS_MqttMessaging_25_023: [stop method shall be call restartBaseMqtt to tear down a the base class even if disconnect fails.]
     */
    @Test
    public void stopCallsDisconnect() throws TransportException
    {


        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMqttMessaging.start();
        testMqttMessaging.stop();

        TestReflection.invoke(verify(mockMqtt, times(1)), "disconnect");
    }

    @Test (expected = TransportException.class)
    public void stopIfDisconnectFailsThrowsIOException() throws TransportException
    {
        TestReflection.invoke(doAnswer(invocation -> { throw new TransportException(); }).when(mockMqtt), "disconnect");

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMqttMessaging.start();
        testMqttMessaging.stop();

        TestReflection.invoke(verify(mockMqtt, times(1)), "disconnect");
    }

    /*
     **Tests_SRS_MqttMessaging_25_024: [send method shall publish a message to the IOT Hub on the publish topic by calling method publish().]
     */
    @Test
    public void sendShallMessageToLowerLayer() throws TransportException
    {
        final byte[] messageBody = {0x61, 0x62, 0x63};
        when(mockedMessage.getBytes()).thenReturn(messageBody);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMqttMessaging.send(mockedMessage);

        //assert
        verify(mockedMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", nullable(String.class), eq(mockedMessage));

    }

    //Tests_SRS_MqttMessaging_25_025: [send method shall throw an IllegalArgumentException if the message is null.]
    @Test (expected =  IllegalArgumentException.class)
    public void sendShallThrowIllegalArgumentExceptionIfMessageIsEmpty() throws TransportException
    {
        final byte[] messageBody = {};
        when(mockedMessage.getBytes()).thenReturn(messageBody);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMqttMessaging.send(null);

        verify(mockedMessage, times(1)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", MOCK_PARSE_TOPIC, new byte[1]);
    }

    /*
     **Tests_SRS_MqttMessaging_25_025: [send method shall throw an IllegalArgumentException if the message is null.]
     */
    @Test (expected = IllegalArgumentException.class)
    public void sendShallThrowTransportExceptionIfMessageIsNull() throws TransportException
    {

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        testMqttMessaging.send(null);

        verify(mockedMessage, times(0)).getBytes();
        TestReflection.invoke(verify(mockMqtt, times(0)), "publish", MOCK_PARSE_TOPIC, new byte[1]);
    }

    //Tests_SRS_MqttMessaging_34_026: [This method shall append each custom property's name and value to the publishTopic before publishing.]
    @Test
    public void sendShallIncludeAllCustomPropertiesInPublishTopic() throws TransportException
    {
        final byte[] messageBody = {0x61, 0x62, 0x63};
        final String propertyName1 = "key1";
        final String propertyValue1 = "value1";
        final String propertyName2 = "key2";
        final String propertyValue2 = "value2";
        final MessageProperty[] messageProperties = new MessageProperty[]
                {
                        new MessageProperty(propertyName1, propertyValue1),
                        new MessageProperty(propertyName2, propertyValue2)
                };
        when(mockedMessage.getBytes()).thenReturn(messageBody);
        when(mockedMessage.getProperties()).thenReturn(messageProperties);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        final String publishTopicWithCustomProperties = String.format(
                "devices/%s/messages/events/%s=%s&%s=%s", CLIENT_ID, propertyName1, propertyValue1, propertyName2, propertyValue2);

        // act
        testMqttMessaging.send(mockedMessage);

        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", publishTopicWithCustomProperties, mockedMessage);
    }

    //Tests_SRS_MqttMessaging_21_027: [send method shall append the messageid to publishTopic before publishing using the key name `$.mid`.]
    @Test
    public void sendShallIncludeMessageIdInPublishTopic() throws TransportException
    {
        //arrange
        final byte[] messageBody = {0x61, 0x62, 0x63};
        final MessageProperty[] messageProperties = new MessageProperty[]{};
        final String messageId = "test-message-id";
        final String publishTopicWithMessageId = String.format("devices/%s/messages/events/$.mid=%s", CLIENT_ID, messageId);
        when(mockedMessage.getBytes()).thenReturn(messageBody);
        when(mockedMessage.getProperties()).thenReturn(messageProperties);
        when(mockedMessage.getMessageId()).thenReturn(messageId);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMqttMessaging.send(mockedMessage);

        //assert
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", publishTopicWithMessageId, mockedMessage);
    }

    //Tests_SRS_MqttMessaging_34_028: [If the message has a correlationId, this method shall append that correlationid to publishTopic before publishing using the key name `$.cid`.]
    @Test
    public void sendShallIncludeCorrelationIdInPublishTopic() throws TransportException
    {
        //arrange
        final byte[] messageBody = {0x61, 0x62, 0x63};
        final MessageProperty[] messageProperties = new MessageProperty[]{};
        final String correlationId = "test-correlation-id";
        final String publishTopicWithCorrelationId = String.format("devices/%s/messages/events/$.cid=%s", CLIENT_ID, correlationId);
        when(mockedMessage.getBytes()).thenReturn(messageBody);
        when(mockedMessage.getProperties()).thenReturn(messageProperties);
        when(mockedMessage.getCorrelationId()).thenReturn(correlationId);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMqttMessaging.send(mockedMessage);

        //assert
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", publishTopicWithCorrelationId, mockedMessage);
    }

    @Test
    public void sendShallIncludeComponentNameInPublishTopic() throws TransportException
    {
        //arrange
        final byte[] messageBody = {0x61, 0x62, 0x63};
        final MessageProperty[] messageProperties = new MessageProperty[]{};
        final String componentName = "test-component-name";
        final String publishTopicWithCorrelationId = String.format("devices/%s/messages/events/$.sub=%s", CLIENT_ID, componentName);
        when(mockedMessage.getBytes()).thenReturn(messageBody);
        when(mockedMessage.getProperties()).thenReturn(messageProperties);
        when(mockedMessage.getComponentName()).thenReturn(componentName);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMqttMessaging.send(mockedMessage);

        //assert
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", publishTopicWithCorrelationId, mockedMessage);
    }

    //Tests_SRS_MqttMessaging_34_030: [If the message has a UserId, this method shall append that userId to publishTopic before publishing using the key name `$.uid`.]
    @Test
    public void sendShallIncludeUserIdInPublishTopic() throws TransportException
    {
        //arrange
        final byte[] messageBody = {0x61, 0x62, 0x63};
        final MessageProperty[] messageProperties = new MessageProperty[]{};
        final String userId = "test-user-id";
        final String publishTopicWithUserId = String.format("devices/%s/messages/events/$.uid=%s", CLIENT_ID, userId);
        when(mockedMessage.getBytes()).thenReturn(messageBody);
        when(mockedMessage.getProperties()).thenReturn(messageProperties);
        when(mockedMessage.getUserId()).thenReturn(userId);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMqttMessaging.send(mockedMessage);

        //assert
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", publishTopicWithUserId, mockedMessage);
    }

    //Tests_SRS_MqttMessaging_34_029: [If the message has a To, this method shall append that To to publishTopic before publishing using the key name `$.to`.]
    @Test
    public void sendShallIncludeToInPublishTopic() throws TransportException
    {
        //arrange
        final byte[] messageBody = {0x61, 0x62, 0x63};
        final MessageProperty[] messageProperties = new MessageProperty[]{};
        final String to = "test-to";
        final String publishTopicWithTo = String.format("devices/%s/messages/events/$.to=%s", CLIENT_ID, to);
        when(mockedMessage.getBytes()).thenReturn(messageBody);
        when(mockedMessage.getProperties()).thenReturn(messageProperties);
        when(mockedMessage.getTo()).thenReturn(to);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMqttMessaging.send(mockedMessage);

        //assert
        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", publishTopicWithTo, mockedMessage);
    }

    //Tests_SRS_MqttMessaging_34_029: [If the message has a To, this method shall append that To to publishTopic before publishing using the key name `$.to`.]
    //Tests_SRS_MqttMessaging_34_030: [If the message has a UserId, this method shall append that userId to publishTopic before publishing using the key name `$.uid`.]
    //Tests_SRS_MqttMessaging_34_028: [If the message has a correlationId, this method shall append that correlationid to publishTopic before publishing using the key name `$.cid`.]
    //Tests_SRS_MqttMessaging_21_027: [send method shall append the messageid to publishTopic before publishing using the key name `$.mid`.]
    //Tests_SRS_MqttMessaging_34_026: [This method shall append each custom property's name and value to the publishTopic before publishing.]
    //Tests_SRS_MqttMessaging_34_032: [If the message has a OutputName, this method shall append that to publishTopic before publishing using the key name `$.on`.]
    //Tests_SRS_MqttMessaging_34_032: [If the message has a content type, this method shall append that to publishTopic before publishing using the key name `$.ct`.]
    //Tests_SRS_MqttMessaging_34_034: [If the message has a creation time utc, this method shall append that to publishTopic before publishing using the key name `$.ctime`.]
    @Test
    public void sendShallIncludeAllSystemPropertiesAndAllCustomPropertiesInPublishTopic() throws TransportException, UnsupportedEncodingException
    {
        final byte[] messageBody = {0x61, 0x62, 0x63};
        final String propertyName1 = "key1";
        final String propertyValue1 = "value1";
        final String propertyName2 = "key2";
        final String propertyValue2 = "value2";
        final String messageId = "test-message-id";
        final String correlationId = "test-correlation-id";
        final String userId = "test-user-id";
        final String to = "test-to";
        final String outputName = "outputName";
        final String contentType = "application/json";
        final String contentTypeEncoded = URLEncoder.encode(contentType, StandardCharsets.UTF_8.name());
        final String contentEncoding = "utf-8";
        final String creationTimeUtc = "2008-10-01T17:04:32.0000000";
        final String creationTimeUtcEncoded = URLEncoder.encode(creationTimeUtc, StandardCharsets.UTF_8.name());
        final MessageProperty[] messageProperties = new MessageProperty[]
                {
                        new MessageProperty(propertyName1, propertyValue1),
                        new MessageProperty(propertyName2, propertyValue2)
                };
        when(mockedMessage.getBytes()).thenReturn(messageBody);
        when(mockedMessage.getMessageId()).thenReturn(messageId);
        when(mockedMessage.getCorrelationId()).thenReturn(correlationId);
        when(mockedMessage.getUserId()).thenReturn(userId);
        when(mockedMessage.getTo()).thenReturn(to);
        when(mockedMessage.getContentType()).thenReturn(contentType);
        when(mockedMessage.getContentEncoding()).thenReturn(contentEncoding);
        when(mockedMessage.getProperties()).thenReturn(messageProperties);
        when(mockedMessage.getOutputName()).thenReturn(outputName);
        when(mockedMessage.getCreationTimeUTC()).thenReturn(new Date(1234));
        when(mockedMessage.getCreationTimeUTCString()).thenReturn(creationTimeUtc);

        MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, CLIENT_ID, null, "", false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        final String publishTopicWithAllSystemAndCustomProperties = String.format(
                "devices/%s/messages/events/$.mid=%s&$.cid=%s&$.uid=%s&$.to=%s&$.on=%s&$.ce=%s&$.ct=%s&$.ctime=%s&%s=%s&%s=%s", CLIENT_ID, messageId, correlationId, userId, to, outputName, contentEncoding, contentTypeEncoded, creationTimeUtcEncoded, propertyName1, propertyValue1, propertyName2, propertyValue2);

        // act
        testMqttMessaging.send(mockedMessage);

        TestReflection.invoke(verify(mockMqtt, times(1)), "publish", publishTopicWithAllSystemAndCustomProperties, mockedMessage);
    }

    //Tests_SRS_MqttMessaging_34_035: [start method shall subscribe to the cloud to device events if not communicating to an edgeHub.]
    @Test
    public void startSubscribesForInputEventsIfEdgehub() throws TransportException
    {
        //arrange
        String deviceId = "1234";
        String moduleId = "5678";
        final String inputsSubsriptionChannel = "devices/" + deviceId + "/modules/" + moduleId + "/inputs/#";
        final String eventsSubsriptionChannel = "devices/" + deviceId + "/modules/" + moduleId + "/messages/devicebound/#";
        final MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, deviceId, null, moduleId, true, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMqttMessaging.start();

        //assert
        TestReflection.invoke(verify(mockMqtt, times(1)), "subscribe", inputsSubsriptionChannel);
        TestReflection.invoke(verify(mockMqtt, times(0)), "subscribe", eventsSubsriptionChannel);
    }

    //Tests_SRS_MqttMessaging_34_036: [start method shall subscribe to the inputs channel if communicating as a module to an edgehub.]
    @Test
    public void startDoesNotSubscribeForInputEventsIfIotHub() throws TransportException
    {
        //arrange
        String deviceId = "1234";
        String moduleId = "5678";
        final String inputsSubsriptionChannel = "devices/" + deviceId + "/modules/" + moduleId + "/inputs/#";
        final String eventsSubsriptionChannel = "devices/" + deviceId + "/modules/" + moduleId + "/messages/devicebound/#";
        final MqttMessaging testMqttMessaging = mockClient(MqttMessaging.class, mockMqtt, deviceId, null, moduleId, false, mockConnectOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());

        //act
        testMqttMessaging.start();

        //assert
        TestReflection.invoke(verify(mockMqtt, times(0)), "subscribe", inputsSubsriptionChannel);
        TestReflection.invoke(verify(mockMqtt, times(1)), "subscribe", eventsSubsriptionChannel);
    }
}
