// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.
package com.microsoft.azure.sdk.iot.device.transport.mqtt;

import com.microsoft.azure.sdk.iot.device.ClientConfiguration;
import com.microsoft.azure.sdk.iot.device.Message;
import com.microsoft.azure.sdk.iot.device.auth.IotHubSasToken;
import com.microsoft.azure.sdk.iot.device.transport.ProtocolException;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.IotHubListener;
import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.eclipse.paho.client.mqttv3.*;
import org.junit.Before;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static com.microsoft.azure.sdk.iot.device.twin.DeviceOperations.*;
import static org.junit.Assert.*;

/**
 * Unit test for Mqtt class.
 * 100% methods, 92% lines covered
 */
@SuppressWarnings("ThrowableNotThrown")
public class MqttTest
{
    private org.mockito.MockedConstruction<TransportException> constructedTransportException;
    private final java.util.List<java.util.List<?>> constructedTransportExceptionArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttMessage> constructedMqttMessage;
    private final java.util.List<java.util.List<?>> constructedMqttMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttAsyncClient> constructedMqttAsyncClient;
    private final java.util.List<java.util.List<?>> constructedMqttAsyncClientArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttConnectOptions> constructedMqttConnectOptions;
    private final java.util.List<java.util.List<?>> constructedMqttConnectOptionsArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Message> constructedMessage;
    private final java.util.List<java.util.List<?>> constructedMessageArguments = new java.util.ArrayList<>();
    @org.junit.Before
    public void initializeMockitoScopes() throws MqttException
    {
        when(mockMqttAsyncClient.getPendingDeliveryTokens()).thenReturn(new IMqttDeliveryToken[0]);
        when(mockMqttAsyncClient.connect(mockMqttConnectionOptions)).thenReturn(mockMqttToken);
        when(mockMqttAsyncClient.publish(anyString(), any(MqttMessage.class))).thenReturn(mockMqttDeliveryToken);
        constructedTransportException = mockConstruction(TransportException.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedTransportException)), (mock, context) -> constructedTransportExceptionArguments.add(context.arguments()));
        constructedMqttMessage = mockConstruction(MqttMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockMqttMessage)), (mock, context) -> constructedMqttMessageArguments.add(context.arguments()));
        constructedMqttAsyncClient = mockConstruction(MqttAsyncClient.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockMqttAsyncClient)), (mock, context) -> constructedMqttAsyncClientArguments.add(context.arguments()));
        constructedMqttConnectOptions = mockConstruction(MqttConnectOptions.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockMqttConnectionOptions)), (mock, context) -> constructedMqttConnectOptionsArguments.add(context.arguments()));
        constructedMessage = mockConstruction(Message.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMessage)), (mock, context) -> constructedMessageArguments.add(context.arguments()));
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (constructedTransportException != null) constructedTransportException.close();
        if (constructedMqttMessage != null) constructedMqttMessage.close();
        if (constructedMqttAsyncClient != null) constructedMqttAsyncClient.close();
        if (constructedMqttConnectOptions != null) constructedMqttConnectOptions.close();
        if (constructedMessage != null) constructedMessage.close();
    }

    private org.slf4j.Logger mockLogger = mock(org.slf4j.Logger.class);
    private TransportException mockedTransportException = mock(TransportException.class);
    private Message mockedMessage = mock(Message.class, RETURNS_DEEP_STUBS);

    private static final String expectedInputName = "someInputName";
    private static final String expectedModuleId = "someModuleId";
    private static final String CLIENT_ID = "test.iothub";
    private static final String MOCK_PARSE_TOPIC = "devices/deviceID/messages/devicebound/%24.mid=69ea4caf-d83e-454b-81f2-caafda4c81c8&%24.exp=0&%24.to=%2Fdevices%2FdeviceID%2Fmessages%2FdeviceBound&%24.cid=169c34b3-99b0-49f9-b0f6-8fa9d2c99345&iothub-ack=full&property1=value1";
    private static final String MOCK_PARSE_TOPIC_WITH_INPUT_NAME = "devices/deviceID/modules/" + expectedModuleId + "/inputs/" + expectedInputName + "/messages/devicebound/%24.mid=69ea4caf-d83e-454b-81f2-caafda4c81c8&%24.exp=0&%24.to=%2Fdevices%2FdeviceID%2Fmessages%2FdeviceBound&%24.cid=169c34b3-99b0-49f9-b0f6-8fa9d2c99345&iothub-ack=full&property1=value1";
    private static final byte[] EXPECTED_PAYLOAD = {0x61, 0x62, 0x63};
    private Message expectedMessage;
    private static final String EXPECTED_EXPIRED_SAS_TOKEN = "SharedAccessSignature sr=hostname&sig=Signature&se=0";

    private IMqttDeliveryToken mockMqttDeliveryToken = mock(IMqttDeliveryToken.class, RETURNS_DEEP_STUBS);

    private MqttAsyncClient mockMqttAsyncClient = mock(MqttAsyncClient.class);

    private IMqttToken mockMqttToken = mock(IMqttToken.class, RETURNS_DEEP_STUBS);

    private MqttConnectOptions mockMqttConnectionOptions = mock(MqttConnectOptions.class);

    private MqttException mockMqttException = new MqttException(MqttException.REASON_CODE_CLIENT_EXCEPTION);

    private MqttMessage mockMqttMessage = mock(MqttMessage.class);

    private IotHubSasToken mockSASToken = mock(IotHubSasToken.class);

    private ClientConfiguration mockClientConfiguration = mock(ClientConfiguration.class, RETURNS_DEEP_STUBS);

    private IotHubListener mockedIotHubListener = mock(IotHubListener.class);

    private ProtocolException mockedProtocolException = mock(ProtocolException.class);

    private MqttMessageListener mockedMessageListener = mock(MqttMessageListener.class);

    @Before
    public void setUp()
    {
        expectedMessage = new Message(EXPECTED_PAYLOAD);
        expectedMessage.setProperty("property1", "value1");
        expectedMessage.setMessageId("69ea4caf-d83e-454b-81f2-caafda4c81c8");
        expectedMessage.setCorrelationId("169c34b3-99b0-49f9-b0f6-8fa9d2c99345");
    }

    private Mqtt instantiateMqtt(boolean withParameters)
    {
        return instantiateMqtt(withParameters, null);
    }

    private Mqtt instantiateMqtt(boolean withParameters, IotHubListener listener)
    {
        if (withParameters)
        {
            MqttMessaging mqttMessaging = new MqttMessaging(CLIENT_ID, mockedMessageListener, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            TestReflection.invoke(mqttMessaging, "setListener", new Class[]{IotHubListener.class}, listener);
            TestReflection.invoke(mqttMessaging, "setMqttAsyncClient", mockMqttAsyncClient);
            return mqttMessaging;
        }
        else
        {
            MqttTwin mqttTwin = new MqttTwin(null, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            TestReflection.invoke(mqttTwin, "setListener", new Class[]{IotHubListener.class}, listener);
            TestReflection.invoke(mqttTwin, "setMqttAsyncClient", mockMqttAsyncClient);
            return mqttTwin;
        }
    }

    private void baseConnectExpectation() throws MqttException
    {
        when(mockMqttAsyncClient.isConnected()).thenReturn(false);
        when(mockMqttAsyncClient.connect(mockMqttConnectionOptions)).thenReturn(mockMqttToken);
    }

    private void baseDisconnectExpectations() throws MqttException
    {
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttAsyncClient.disconnect()).thenReturn(mockMqttToken);
    }

    private void basePublishExpectations(final Message mockedMessage) throws MqttException
    {
        final byte[] payload = {0x61, 0x62, 0x63};
        when(mockedMessage.getBytes()).thenReturn(payload);
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttAsyncClient.publish(MOCK_PARSE_TOPIC, mockMqttMessage)).thenReturn(mockMqttDeliveryToken);
    }

    //Tests_SRS_Mqtt_25_005: [The function shall establish an MQTT connection with an IoT Hub using the provided host name, user name, device ID, and sas token.]
    //Tests_SRS_Mqtt_34_020: [If the MQTT connection is established successfully, this function shall notify its listener that connection was established.]
    @Test
    public void connectSuccess() throws TransportException, MqttException
    {
        //arrange
        baseConnectExpectation();
        Mqtt mockMqtt = instantiateMqtt(true, mockedIotHubListener);
        TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);

        //act
        TestReflection.invoke(mockMqtt, "connect");

        //assert
        verify(mockMqttAsyncClient, atLeast(1)).isConnected();
        verify(mockMqttAsyncClient, times(1)).connect(mockMqttConnectionOptions);
        verify(mockMqttToken, times(1)).waitForCompletion(anyLong());
    }

    /*
    **Tests_SRS_Mqtt_25_008: [If the MQTT connection is already open, the function shall do nothing.]
     */
    @Test
    public void connectDoesNothingIfAlreadyConnected() throws TransportException, MqttException
    {
        //arrange
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);

        //act
        TestReflection.invoke(mockMqtt, "connect");

        //assert
        verify(mockMqttAsyncClient, atLeast(1)).isConnected();
        verify(mockMqttAsyncClient, times(0)).connect(mockMqttConnectionOptions);
        verify(mockMqttToken, times(0)).waitForCompletion();
    }

    /*
    **Tests_SRS_Mqtt_25_009: [The function shall close the MQTT connection.]
     */
    @Test
    public void disconnectSucceeds() throws TransportException, MqttException
    {
        //arrange
        baseConnectExpectation();
        baseDisconnectExpectations();
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        TestReflection.invoke(mockMqtt, "disconnect");

        //assert
        TestReflection.invoke(verify(mockMqttAsyncClient, times(1)), "close");
    }

    //Tests_SRS_Mqtt_34_055: [If an MQTT connection is connected, the function shall disconnect that connection.]
    @Test
    public void disconnectDisconnectsIfConnected() throws MqttException, TransportException
    {
        baseConnectExpectation();
        baseDisconnectExpectations();
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.invoke(mockMqtt, "connect");
        when(TestReflection.invoke(mockMqttAsyncClient, "isConnected")).thenReturn(true);

        //act
        TestReflection.invoke(mockMqtt, "disconnect");

        //assert
        TestReflection.invoke(verify(mockMqttAsyncClient, times(1)), "disconnect");
    }

    //Tests_SRS_Mqtt_34_055: [If an MQTT connection is connected, the function shall disconnect that connection.]
    @Test
    public void disconnectDoesNotDisconnectIfNotConnected() throws IOException, MqttException, TransportException
    {
        //arrange
        baseConnectExpectation();
        baseDisconnectExpectations();
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.invoke(mockMqtt, "connect");
        when(TestReflection.invoke(mockMqttAsyncClient, "isConnected")).thenReturn(false);

        //act
        TestReflection.invoke(mockMqtt, "disconnect");

        //assert
        TestReflection.invoke(verify(mockMqttAsyncClient, times(0)), "disconnect");
    }

    //Tests_SRS_Mqtt_25_014: [The function shall publish message payload on the publishTopic specified to the IoT Hub given in the configuration.]
    @Test
    public void publishSucceedsWhenConnected() throws TransportException, MqttException
    {
        //arrange
        baseConnectExpectation();
        basePublishExpectations(mockedMessage);

        final byte[] payload = {0x61, 0x62, 0x63};
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        TestReflection.invoke(mockMqtt, "publish", MOCK_PARSE_TOPIC, mockedMessage);

        //assert
        verify(mockMqttAsyncClient, atLeast(2)).isConnected();
        verify(mockMqttAsyncClient, times(1)).publish(MOCK_PARSE_TOPIC, constructedMqttMessage.constructed().get(0));
        org.junit.Assert.assertArrayEquals(payload, (byte[]) constructedMqttMessageArguments.get(0).get(0));
    }

    /*
    **Tests_SRS_Mqtt_25_012: [If the MQTT connection is closed, the function shall throw a TransportException.]
     */
    @Test(expected = TransportException.class)
    public void publishFailsWhenNotConnected() throws TransportException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        when(mockMqttAsyncClient.isConnected()).thenReturn(false);
        Mqtt mockMqtt = instantiateMqtt(true);

        //act
        TestReflection.invoke(mockMqtt, "publish", MOCK_PARSE_TOPIC, mockedMessage);
    }

    /*
    **Tests_SRS_Mqtt_25_012: [If the MQTT connection is closed, the function shall throw a TransportException.]
    */
    @Test (expected = TransportException.class)
    public void publishFailsWhenConnectionBrokenWhilePublishing() throws TransportException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        final IMqttDeliveryToken[] testTokens = {mockMqttDeliveryToken, mockMqttDeliveryToken, mockMqttDeliveryToken,
                mockMqttDeliveryToken, mockMqttDeliveryToken, mockMqttDeliveryToken,
                mockMqttDeliveryToken, mockMqttDeliveryToken, mockMqttDeliveryToken,
                mockMqttDeliveryToken, mockMqttDeliveryToken, mockMqttDeliveryToken
        };
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttAsyncClient.getPendingDeliveryTokens()).thenReturn(testTokens);
        when(mockMqttAsyncClient.isConnected()).thenReturn(false);
        Mqtt mockMqtt = instantiateMqtt(true);

        //act
        TestReflection.invoke(mockMqtt, "publish", MOCK_PARSE_TOPIC, mockedMessage);
    }


    /*
     **Tests_SRS_Mqtt_25_047: [If the Mqtt Client Async throws MqttException, the function shall throw a ProtocolException with the message.]
     */
    @Test(expected = ProtocolException.class)
    public void publishThrowsIOExceptionWhenAnyOfTheAsyncMethodsThrow() throws MqttException, TransportException
    {
        //arrange
        basePublishExpectations(mockedMessage);
        final byte[] payload = {0x61, 0x62, 0x63};
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        doThrow(mockMqttException).when(mockMqttAsyncClient).publish(eq(MOCK_PARSE_TOPIC), any(MqttMessage.class));
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        TestReflection.invoke(mockMqtt, "publish", MOCK_PARSE_TOPIC, mockedMessage);

        //assert
        verify(mockMqttAsyncClient, atLeast(1)).isConnected();
    }

    /*
    **Tests_SRS_Mqtt_25_013: [If the either publishTopic or payload is null or empty, the function shall throw an IllegalArgumentException.]
     */
    @Test(expected = IllegalArgumentException.class)
    public void publishThrowsExceptionWhenPublishTopicIsNull() throws TransportException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        TestReflection.invoke(mockMqtt, "publish", String.class, payload, mockedMessage);

        //assert
        verify(mockMqttAsyncClient, atLeast(1)).isConnected();
    }

    /*
    **Tests_SRS_Mqtt_25_013: [If the either publishTopic or payload is null or empty, the function shall throw an IllegalArgumentException.]
    */
    @Test(expected = IllegalArgumentException.class)
    public void publishThrowsExceptionWhenPayloadIsNull() throws TransportException
    {
        //arrange
        final byte[] payload = null;
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        TestReflection.invoke(mockMqtt, "publish", MOCK_PARSE_TOPIC, byte[].class, mockedMessage);

        //assert
        verify(mockMqttAsyncClient, atLeast(1)).isConnected();
    }

    /*
    **Tests_SRS_Mqtt_25_017: [The function shall subscribe to subscribeTopic specified to the IoT Hub given in the configuration.]
     */
    @Test
    public void subscribeSucceeds() throws MqttException, TransportException
    {
        //arrange
        baseConnectExpectation();
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttAsyncClient.subscribe(eq(MOCK_PARSE_TOPIC), anyInt())).thenReturn(mockMqttToken);
        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        TestReflection.invoke(mockMqtt, "subscribe", MOCK_PARSE_TOPIC);

        //assert
        verify(mockMqttAsyncClient, atLeast(1)).isConnected();
        verify(mockMqttAsyncClient, times(1)).subscribe(eq(MOCK_PARSE_TOPIC), anyInt());
    }

    /*
    **Tests_SRS_Mqtt_25_015: [If the MQTT connection is closed, the function shall throw a TransportException with message.]
     */
    @Test(expected = TransportException.class)
    public void subscribeFailsWhenNotConnected() throws TransportException
    {
        //arrange
        when(mockMqttAsyncClient.isConnected()).thenReturn(false);

        Mqtt mockMqtt = instantiateMqtt(true);

        //act
        TestReflection.invoke(mockMqtt, "subscribe", MOCK_PARSE_TOPIC);

        //assert
        verify(mockMqttAsyncClient, atLeast(1)).isConnected();
    }

    @Test(expected = TransportException.class)
    public void subscribeFailsWhenConfigIsNotSet() throws TransportException
    {
        //arrange
        Mqtt mockMqtt = instantiateMqtt(false);

        //act
        TestReflection.invoke(mockMqtt, "subscribe", MOCK_PARSE_TOPIC);
    }

    /*
    **Tests_SRS_Mqtt_25_016: [If the subscribeTopic is null or empty, the function shall throw an IllegalArgumentException.]
     */
    @Test(expected = IllegalArgumentException.class)
    public void subscribeThrowsExceptionWhenTopicIsNull() throws TransportException
    {
        //arrange

        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        TestReflection.invoke(mockMqtt, "subscribe", String.class);
    }

    /*
    **Tests_SRS_Mqtt_25_048: [If the Mqtt Client Async throws MqttException for any reason, the function shall throw a ProtocolException with the message.]
     */
    @Test(expected = ProtocolException.class)
    public void subscribeThrowsProtocolConnectionExceptionWhenMqttAsyncThrows() throws TransportException, MqttException
    {
        //arrange
        baseConnectExpectation();

        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        doAnswer(invocation -> { throw mockMqttException; }).when(mockMqttAsyncClient).subscribe(eq(MOCK_PARSE_TOPIC), anyInt());

        Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        TestReflection.invoke(mockMqtt, "subscribe", MOCK_PARSE_TOPIC);

        verify(mockMqttAsyncClient, atLeast(1)).isConnected();
        verify(mockMqttAsyncClient, times(1)).subscribe(eq(MOCK_PARSE_TOPIC), anyInt());
    }

    // Tests_SRS_Mqtt_34_023: [This method shall call peekMessage to get the message payload from the received Messages queue corresponding to the messaging client's operation.]
    // Tests_SRS_Mqtt_34_024: [This method shall construct new Message with the bytes obtained from peekMessage and return the message.]
   @Test
   public void receiveSuccess() throws MqttException, TransportException
   {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        baseConnectExpectation();

       final Mqtt mockMqtt = new MqttMessaging(CLIENT_ID, null, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
       TestReflection.invoke(mockMqtt, "setMqttAsyncClient", mockMqttAsyncClient);
       when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttMessage.getPayload()).thenReturn(payload);

       Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        testreceivedMessages.add(new MutablePair<>(MOCK_PARSE_TOPIC, mockMqttMessage));
       TestReflection.setField(mockMqtt, "receivedMessages", testreceivedMessages);

        TestReflection.invoke(mockMqtt, "connect");

        //act
        Message receivedMessage = mockMqtt.receive();

        //assert
        byte[] actualPayload = receivedMessage.getBytes();
       assertEquals(actualPayload.length, payload.length);
        for (int i = 0; i < payload.length; i++)
        {
            assertEquals(actualPayload[i], payload[i]);
        }
        assertEquals(expectedMessage.getMessageId(), receivedMessage.getMessageId());
        assertEquals(expectedMessage.getCorrelationId(), receivedMessage.getCorrelationId());

        assertEquals(expectedMessage.getProperties().length, receivedMessage.getProperties().length);
        assertEquals(expectedMessage.getProperties()[0].getName(), receivedMessage.getProperties()[0].getName());
        assertEquals(expectedMessage.getProperties()[0].getValue(), receivedMessage.getProperties()[0].getValue());
    }

    //Tests_SRS_Mqtt_34_050: [This function shall extract the inputName from the topic if the topic string fits the following convention: 'devices/<deviceId>/modules/<moduleId>/inputs/<inputName>']
    //Tests_SRS_Mqtt_34_051: [This function shall extract the moduleId from the topic if the topic string fits the following convention: 'devices/<deviceId>/modules/<moduleId>']
    @Test
    public void receiveSuccessWithModuleIdAndInputName() throws MqttException, TransportException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        baseConnectExpectation();

        final Mqtt mockMqtt = new MqttMessaging(CLIENT_ID, null, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        TestReflection.invoke(mockMqtt, "setMqttAsyncClient", mockMqttAsyncClient);
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttMessage.getPayload()).thenReturn(payload);

        Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        TestReflection.setField(mockMqtt, "receivedMessages", testreceivedMessages);
        testreceivedMessages.add(new MutablePair<>(MOCK_PARSE_TOPIC_WITH_INPUT_NAME, mockMqttMessage));

        TestReflection.invoke(mockMqtt, "connect");

        //act
        Message receivedMessage = mockMqtt.receive();

        //assert
        assertEquals(expectedInputName, receivedMessage.getInputName());
        assertEquals(expectedModuleId, receivedMessage.getConnectionModuleId());
    }

    // Tests_SRS_Mqtt_34_022: [If the call peekMessage returns a null or empty string then this method shall do nothing and return null]
    @Test
    public void receiveReturnsNullMessageWhenParseTopicReturnsNull() throws TransportException, MqttException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        baseConnectExpectation();
        final Mqtt mockMqtt = new MqttMessaging(CLIENT_ID,  null, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        TestReflection.invoke(mockMqtt, "setMqttAsyncClient", mockMqttAsyncClient);

        when(mockMqttAsyncClient.isConnected()).thenReturn(true);

        TestReflection.invoke(mockMqtt, "connect");

        //act
        Message receivedMessage = mockMqtt.receive();

        //assert
        assertNull(receivedMessage);
    }

    //Tests_SRS_Mqtt_25_030: [The payload of the message and the topic is added to the received messages queue .]
    //Tests_SRS_Mqtt_34_045: [If there is a saved listener, this function shall notify that listener that a message arrived.]
    @Test
    public void messageArrivedAddsToQueue() throws TransportException, MqttException
    {
        //arrange
        Mqtt mockMqtt;
        final byte[] actualPayload = {0x61, 0x62, 0x63};
        baseConnectExpectation();

        when(mockMqttMessage.getPayload()).thenReturn(actualPayload);

        mockMqtt = instantiateMqtt(true);
        TestReflection.invoke(mockMqtt, "connect");

        //act
        mockMqtt.messageArrived(MOCK_PARSE_TOPIC, new MqttMessage(actualPayload));

        //assert
        Queue<Pair<String, MqttMessage>> actualQueue = TestReflection.getField(mockMqtt, "receivedMessages");
        Pair<String, MqttMessage> messagePair = actualQueue.poll();
        assertNotNull(messagePair);
        assertEquals(messagePair.getKey(), MOCK_PARSE_TOPIC);

        byte[] receivedPayload = messagePair.getValue().getPayload();
        assertEquals(actualPayload.length, receivedPayload.length);
        for (int i = 0; i < actualPayload.length; i++)
        {
            assertEquals(actualPayload[i], receivedPayload[i]);
        }

        verify(mockedMessageListener, times(1)).onMessageArrived(anyInt());
    }

    //Tests_SRS_Mqtt_34_045: [If this object has a saved listener, this function shall notify the listener that connection was lost.]
    @Test
    public void connectionLostAttemptsToReconnectWithSASTokenStillValid() throws IOException, MqttException
    {
        //arrange
        Mqtt mockMqtt;
        final Throwable t = new Throwable();



        //act
        try
        {
            mockMqtt = instantiateMqtt(true, mockedIotHubListener);
            TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);
            mockMqtt.connectionLost(t);
            assertEquals(t, constructedTransportExceptionArguments.get(0).get(0));
            verify(mockedIotHubListener).onConnectionLost(
                eq(constructedTransportException.constructed().get(0)), nullable(String.class));
        }
        catch (Exception e)
        {
            fail("Completed throwing exception - " + e.getCause() + e.getMessage());
        }
    }

    // Tests_SRS_Mqtt_34_021: [If the call peekMessage returns null then this method shall do nothing and return null]
    @Test
    public void receiveReturnsNullMessageIfTopicNotFound() throws TransportException
    {
        //can't be initialized to null, so set it as a default message
        Message receivedMessage = new Message();
        try
        {
            //arrange
            MqttMessaging testMqttClient = new MqttMessaging("deviceId", null, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
            Queue<Pair<String, byte[]>> testreceivedMessages = new ConcurrentLinkedQueue<>();
            TestReflection.setField(testMqttClient, "receivedMessages", testreceivedMessages);

            //act
            receivedMessage = testMqttClient.receive();
        }
        finally
        {
            //assert
            assertNull(receivedMessage);
        }
    }

    /*
    **Tests_SRS_Mqtt_34_051: [If a topic string's property's key and value are not separated by the '=' symbol, an IllegalArgumentException shall be thrown]
     */
    @Test (expected = IllegalArgumentException.class)
    public void receiveFailureFromInvalidPropertyStringThrowsIllegalArgumentException() throws MqttException, IllegalArgumentException, TransportException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        final String mockParseTopicInvalidPropertyFormat = "devices/deviceID/messages/devicebound/%24.mid=69ea4caf-d83e-454b-81f2-caafda4c81c8&%24.exp=99999&%24.to=%2Fdevices%2FdeviceID%2Fmessages%2FdeviceBound&%24.cid=169c34b3-99b0-49f9-b0f6-8fa9d2c99345&iothub-ack=full&property1value1";
        baseConnectExpectation();

        final Mqtt mockMqtt = new MqttMessaging(CLIENT_ID, null, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        TestReflection.invoke(mockMqtt, "setMqttAsyncClient", mockMqttAsyncClient);
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttMessage.getPayload()).thenReturn(payload);

        Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        TestReflection.setField(mockMqtt, "receivedMessages", testreceivedMessages);
        testreceivedMessages.add(new MutablePair<>(mockParseTopicInvalidPropertyFormat, mockMqttMessage));

        TestReflection.invoke(mockMqtt, "connect");

        //act
        mockMqtt.receive();
    }

    /*
    **Test_SRS_Mqtt_34_054: [A message may have 0 to many custom properties]
    */
    @Test
    public void receiveSuccessNoCustomProperties() throws TransportException, MqttException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        final String mockParseTopicNoCustomProperties = "devices/deviceID/messages/devicebound/%24.mid=69ea4caf-d83e-454b-81f2-caafda4c81c8&%24.exp=0&%24.to=%2Fdevices%2FdeviceID%2Fmessages%2FdeviceBound&%24.cid=169c34b3-99b0-49f9-b0f6-8fa9d2c99345&iothub-ack=full";
        baseConnectExpectation();

        final Mqtt mockMqtt = new MqttMessaging(CLIENT_ID, null, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        TestReflection.invoke(mockMqtt, "setMqttAsyncClient", mockMqttAsyncClient);

        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttMessage.getPayload()).thenReturn(payload);

        Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        TestReflection.setField(mockMqtt, "receivedMessages", testreceivedMessages);
        testreceivedMessages.add(new MutablePair<>(mockParseTopicNoCustomProperties, mockMqttMessage));

        TestReflection.invoke(mockMqtt, "connect");

        //act
        Message receivedMessage = mockMqtt.receive();

        //assert
        assertEquals(receivedMessage.getProperties().length, 0);
    }

    /*
    **Tests_SRS_Mqtt_34_053: [A property's key and value may include unusual characters such as &, %, $]
    */
    @Test
    public void receiveSuccessCustomPropertyHasUnusualCharacters() throws TransportException, MqttException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        final String mockParseTopicWithUnusualCharacters = "devices/deviceID/messages/devicebound/%24.mid=69ea4caf-d83e-454b-81f2-caafda4c81c8&%24.exp=0&%24.to=%2Fdevices%2FdeviceID%2Fmessages%2FdeviceBound&%24.cid=169c34b3-99b0-49f9-b0f6-8fa9d2c99345&iothub-ack=full&property1=%24&property2=%26&%25=_&finalProperty=.";
        baseConnectExpectation();

        final Mqtt mockMqtt = new MqttMessaging(CLIENT_ID, null, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        TestReflection.invoke(mockMqtt, "setMqttAsyncClient", mockMqttAsyncClient);
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttMessage.getPayload()).thenReturn(payload);

        Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        TestReflection.setField(mockMqtt, "receivedMessages", testreceivedMessages);
        testreceivedMessages.add(new MutablePair<>(mockParseTopicWithUnusualCharacters, mockMqttMessage));

        TestReflection.invoke(mockMqtt, "connect");

        //act
        Message receivedMessage = mockMqtt.receive();

        //assert
        byte[] actualPayload = receivedMessage.getBytes();
        assertEquals(actualPayload.length, payload.length);
        for (int i = 0; i < payload.length; i++)
        {
            assertEquals(actualPayload[i], payload[i]);
        }

        assertEquals(4, receivedMessage.getProperties().length);
        assertEquals("$", receivedMessage.getProperties()[0].getValue());
        assertEquals("&", receivedMessage.getProperties()[1].getValue());
        assertEquals("%", receivedMessage.getProperties()[2].getName());
        assertEquals("_", receivedMessage.getProperties()[2].getValue());
        assertEquals(".", receivedMessage.getProperties()[3].getValue());
    }

    //Tests_SRS_Mqtt_34_057: [This function shall parse the messageId, correlationId, outputname, content encoding and content type from the provided property string]
    @Test
    public void receiveSuccessWithSystemProperties() throws TransportException, MqttException, UnsupportedEncodingException
    {
        //arrange
        final byte[] payload = {0x61, 0x62, 0x63};
        final String msgId = "69ea4caf-d83e-454b-81f2-caafda4c81c8";
        final String corId = "169c34b3-99b0-49f9-b0f6-8fa9d2c99345";
        final String expTime = "1234";
        final String contentEncoding = "utf-8";
        final String contentType = "application/json";
        final String outputName = "outputChannel1";
        final String to = "/devices/deviceID/messages/deviceBound";
        final String mockParseTopicWithUnusualCharacters = "devices/deviceID/messages/devicebound/%24.mid=" + msgId + "&%24.exp=" + expTime + "&%24.to=" + URLEncoder.encode(to, StandardCharsets.UTF_8.name()) + "&%24.cid=" + corId + "&iothub-ack=full&%24.ce=" + contentEncoding + "&%24.ct=" + URLEncoder.encode(contentType, StandardCharsets.UTF_8.name()) + "&%24.on=" + outputName + "&property1=%24&property2=%26&%25=_&finalProperty=.";
        baseConnectExpectation();

        final Mqtt mockMqtt = new MqttMessaging(CLIENT_ID, null, "", false, mockMqttConnectionOptions, new HashMap<Integer, Message>(), new ConcurrentLinkedQueue<>());
        TestReflection.invoke(mockMqtt, "setMqttAsyncClient", mockMqttAsyncClient);
        when(mockMqttAsyncClient.isConnected()).thenReturn(true);
        when(mockMqttMessage.getPayload()).thenReturn(payload);

        TestReflection.invoke(mockMqtt, "connect");

        Queue<Pair<String, MqttMessage>> testreceivedMessages = new ConcurrentLinkedQueue<>();
        TestReflection.setField(mockMqtt, "receivedMessages", testreceivedMessages);
        testreceivedMessages.add(new MutablePair<>(mockParseTopicWithUnusualCharacters, mockMqttMessage));

        //act
        Message receivedMessage = mockMqtt.receive();

        //assert
        byte[] actualPayload = receivedMessage.getBytes();
        assertEquals(actualPayload.length, payload.length);
        for (int i = 0; i < payload.length; i++)
        {
            assertEquals(actualPayload[i], payload[i]);
        }

        assertEquals(msgId, receivedMessage.getMessageId());
        assertEquals(corId, receivedMessage.getCorrelationId());
        assertEquals(contentEncoding, receivedMessage.getContentEncoding());
        assertEquals(contentType, receivedMessage.getContentType());
        assertEquals(outputName, receivedMessage.getOutputName());
    }

    //Tests_SRS_Mqtt_34_042: [If this object has a saved listener, that listener shall be notified of the successfully delivered message.]
    @Test
    public void deliveryCompleteNotifiesListener() throws TransportException
    {
        //arrange
        final int expectedMessageId = 13;
        final Message otherMessage = new Message();
        final Message expectedMessage = new Message();
        Mqtt mockMqtt = instantiateMqtt(true, mockedIotHubListener);
        Map<Integer, Message> unacknowledgedMessages = new HashMap<>();
        unacknowledgedMessages.put(12, otherMessage);
        unacknowledgedMessages.put(expectedMessageId, expectedMessage);
        TestReflection.setField(mockMqtt, "unacknowledgedSentMessages", unacknowledgedMessages);
        final String deviceId = "someDeviceId";
        TestReflection.setField(mockMqtt, "deviceId", deviceId);
        when(mockMqttDeliveryToken.getMessageId()).thenReturn(expectedMessageId);

        //act
        mockMqtt.deliveryComplete(mockMqttDeliveryToken);

        //assert
        assertEquals("unacknowledgedSentMessages should have removed the sent message!", 1, unacknowledgedMessages.size());
        verify(mockedIotHubListener, times(1)).onMessageSent(expectedMessage, deviceId, null);
        verify(mockedIotHubListener, times(0)).onMessageSent(otherMessage, deviceId, null);
    }

    //Tests_SRS_Mqtt_34_056: [If the acknowledged message is of type
    // DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_REQUEST, DEVICE_OPERATION_METHOD_SUBSCRIBE_REQUEST,
    // or DEVICE_OPERATION_TWIN_UNSUBSCRIBE_DESIRED_PROPERTIES_REQUEST, this function shall not notify the saved
    // listener that the message was sent.]
    @Test
    public void deliveryCompleteDoesNotNotifyListenerIfSubscribeToDesiredProperties() throws TransportException
    {
        //arrange
        final int expectedMessageId = 13;
        final Message otherMessage = new Message();
        final IotHubTransportMessage expectedMessage = new IotHubTransportMessage("some body");
        expectedMessage.setDeviceOperationType(DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_REQUEST);
        Mqtt mockMqtt = instantiateMqtt(true, mockedIotHubListener);
        Map<Integer, Message> unacknowledgedMessages = new HashMap<>();
        unacknowledgedMessages.put(12, otherMessage);
        unacknowledgedMessages.put(expectedMessageId, expectedMessage);
        TestReflection.setField(mockMqtt, "unacknowledgedSentMessages", unacknowledgedMessages);
        when(mockMqttDeliveryToken.getMessageId()).thenReturn(expectedMessageId);

        //act
        mockMqtt.deliveryComplete(mockMqttDeliveryToken);

        //assert
        verify(mockedIotHubListener, times(0)).onMessageSent(expectedMessage, null, null);
    }

    //Tests_SRS_Mqtt_34_056: [If the acknowledged message is of type
    // DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_REQUEST, DEVICE_OPERATION_METHOD_SUBSCRIBE_REQUEST,
    // or DEVICE_OPERATION_TWIN_UNSUBSCRIBE_DESIRED_PROPERTIES_REQUEST, this function shall not notify the saved
    // listener that the message was sent.]
    @Test
    public void deliveryCompleteDoesNotNotifyListenerIfSubscribeToMethods() throws TransportException
    {
        //arrange
        final int expectedMessageId = 13;
        final Message otherMessage = new Message();
        final IotHubTransportMessage expectedMessage = new IotHubTransportMessage("some body");
        expectedMessage.setDeviceOperationType(DEVICE_OPERATION_METHOD_SUBSCRIBE_REQUEST);
        Mqtt mockMqtt = instantiateMqtt(true, mockedIotHubListener);
        Map<Integer, Message> unacknowledgedMessages = new HashMap<>();
        unacknowledgedMessages.put(12, otherMessage);
        unacknowledgedMessages.put(expectedMessageId, expectedMessage);
        TestReflection.setField(mockMqtt, "unacknowledgedSentMessages", unacknowledgedMessages);
        when(mockMqttDeliveryToken.getMessageId()).thenReturn(expectedMessageId);

        //act
        mockMqtt.deliveryComplete(mockMqttDeliveryToken);

        //assert
        verify(mockedIotHubListener, times(0)).onMessageSent(expectedMessage, null, null);
    }

    //Tests_SRS_Mqtt_34_056: [If the acknowledged message is of type
    // DEVICE_OPERATION_TWIN_SUBSCRIBE_DESIRED_PROPERTIES_REQUEST, DEVICE_OPERATION_METHOD_SUBSCRIBE_REQUEST,
    // or DEVICE_OPERATION_TWIN_UNSUBSCRIBE_DESIRED_PROPERTIES_REQUEST, this function shall not notify the saved
    // listener that the message was sent.]
    @Test
    public void deliveryCompleteDoesNotNotifyListenerIfUnsubscribeToDesiredProperties() throws TransportException
    {
        //arrange
        final int expectedMessageId = 13;
        final Message otherMessage = new Message();
        final IotHubTransportMessage expectedMessage = new IotHubTransportMessage("some body");
        expectedMessage.setDeviceOperationType(DEVICE_OPERATION_TWIN_UNSUBSCRIBE_DESIRED_PROPERTIES_REQUEST);
        Mqtt mockMqtt = instantiateMqtt(true, mockedIotHubListener);
        Map<Integer, Message> unacknowledgedMessages = new HashMap<>();
        unacknowledgedMessages.put(12, otherMessage);
        unacknowledgedMessages.put(expectedMessageId, expectedMessage);
        TestReflection.setField(mockMqtt, "unacknowledgedSentMessages", unacknowledgedMessages);
        when(mockMqttDeliveryToken.getMessageId()).thenReturn(expectedMessageId);

        //act
        mockMqtt.deliveryComplete(mockMqttDeliveryToken);

        //assert
        verify(mockedIotHubListener, times(0)).onMessageSent(expectedMessage, null, null);
    }

    //Tests_SRS_Mqtt_25_011: [If an MQTT connection is unable to be closed for any reason, the function shall throw a TransportException.]
    @Test
    public void mqttDisconnectThrowsMqttExceptionHandled() throws MqttException
    {
        //arrange
        final Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);
        final MqttException mqttException = new MqttException(new Throwable());
        TestReflection.invoke(doAnswer(invocation -> { throw mqttException; }).when(mockMqttAsyncClient), "isConnected");

        //act
        TestReflection.invoke(mockMqtt, "disconnect");

        verify(mockMqttAsyncClient, atLeastOnce()).close();
    }

    //Tests_SRS_Mqtt_34_044: [If an MqttException is encountered while connecting, this function shall throw the associated ProtocolException.]
    @Test (expected = ProtocolException.class)
    public void mqttConnectThrowsMqttExceptionHandled() throws TransportException, MqttException
    {
        //arrange
        final Mqtt mockMqtt = instantiateMqtt(true);
        TestReflection.setField(mockMqtt, "mqttAsyncClient", mockMqttAsyncClient);
        TestReflection.setField(mockMqtt, "stateLock", new Object());

        final MqttException mqttException = new MqttException(new Throwable());
        doAnswer(invocation -> { throw mqttException; }).when(mockMqttAsyncClient).connect(nullable(MqttConnectOptions.class));

        //act
        TestReflection.invoke(mockMqtt, "connect");
    }
}