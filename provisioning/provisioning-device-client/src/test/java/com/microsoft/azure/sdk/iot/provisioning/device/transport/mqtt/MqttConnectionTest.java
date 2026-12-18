/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.device.transport.mqtt;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.transport.mqtt.MqttMessage;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.junit.Assert;
import org.junit.Test;
import javax.net.ssl.SSLContext;
import java.io.IOException;

/** Unit tests for AmqpConnection.
 * Coverage : 100% method, 96% line */
public class MqttConnectionTest
{
    private org.mockito.MockedConstruction<MqttAsyncClient> MqttAsyncClientConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> MqttAsyncClientConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttConnectOptions> MqttConnectOptionsConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> MqttConnectOptionsConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttMessage> MqttMessageConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> MqttMessageConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<org.eclipse.paho.client.mqttv3.MqttMessage> orgeclipsepahoclientmqttv3MqttMessageConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> orgeclipsepahoclientmqttv3MqttMessageConstructionContexts = new java.util.ArrayList<>();
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedSSLContext = mock(SSLContext.class, RETURNS_DEEP_STUBS);
        mockedMqttAsyncClient = mock(MqttAsyncClient.class, RETURNS_DEEP_STUBS);
        mockedMqttConnectOptions = mock(MqttConnectOptions.class, RETURNS_DEEP_STUBS);
        mockedMqttListener = mock(MqttListener.class, RETURNS_DEEP_STUBS);
        mockedMqttMessage = mock(MqttMessage.class, RETURNS_DEEP_STUBS);
        mockedMqttQos = mock(MqttQos.class, RETURNS_DEEP_STUBS);
        mockedIMqttToken = mock(IMqttToken.class, RETURNS_DEEP_STUBS);
        mockedIMqttDeliveryToken = mock(IMqttDeliveryToken.class, RETURNS_DEEP_STUBS);
        mockedPahoMqttMessage = mock(org.eclipse.paho.client.mqttv3.MqttMessage.class, RETURNS_DEEP_STUBS);
        MqttAsyncClientConstruction = mockConstruction(MqttAsyncClient.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttAsyncClient)), (mock, context) -> MqttAsyncClientConstructionContexts.add(context));
        MqttConnectOptionsConstruction = mockConstruction(MqttConnectOptions.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttConnectOptions)), (mock, context) -> MqttConnectOptionsConstructionContexts.add(context));
        MqttMessageConstruction = mockConstruction(MqttMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttMessage)), (mock, context) -> MqttMessageConstructionContexts.add(context));
        orgeclipsepahoclientmqttv3MqttMessageConstruction = mockConstruction(org.eclipse.paho.client.mqttv3.MqttMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedPahoMqttMessage)), (mock, context) -> orgeclipsepahoclientmqttv3MqttMessageConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
            for (org.junit.function.ThrowingRunnable check : mockChecks) check.run();
        }
        finally
        {
            if (orgeclipsepahoclientmqttv3MqttMessageConstruction != null) orgeclipsepahoclientmqttv3MqttMessageConstruction.close();
            if (MqttMessageConstruction != null) MqttMessageConstruction.close();
            if (MqttConnectOptionsConstruction != null) MqttConnectOptionsConstruction.close();
            if (MqttAsyncClientConstruction != null) MqttAsyncClientConstruction.close();
        }
    }

    private static final String TEST_HOST_NAME = "testHostName";
    private static final String TEST_CLIENT_ID = "testClientId";

    // Semmle flags this as a security issue, but this is a test username so the warning can be suppressed
    private static final String TEST_USERNAME = "testUserName"; // lgtm

    // Semmle flags this as a security issue, but this is a test password so the warning can be suppressed
    private static final String TEST_PASSWORD = "testPassword"; // lgtm

    private static final String WEB_SOCKET_URI_NAME = "wss://testHostName:443";
    private static final String SOCKET_URI_NAME = "ssl://testHostName:8883";
    private static final String TEST_TOPIC = "testTopic";

    private SSLContext mockedSSLContext;

    private MqttAsyncClient mockedMqttAsyncClient;

    private MqttConnectOptions mockedMqttConnectOptions;

    private MqttListener mockedMqttListener;

    private MqttMessage mockedMqttMessage;

    private MqttQos mockedMqttQos;

    private IMqttToken mockedIMqttToken;

    private IMqttDeliveryToken mockedIMqttDeliveryToken;

    private org.eclipse.paho.client.mqttv3.MqttMessage mockedPahoMqttMessage;

    private final Throwable mockedThrowable = new Throwable();

    @Test (expected = IllegalArgumentException.class)
    public void mqttConnectionConstructorThrowsWhenHostnameNULL() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection(null, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, false);

        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void mqttConnectionConstructorThrowsWhenHostnameEmpty() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection("", TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, false);

        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void mqttConnectionConstructorThrowsWhenClientIdNULL() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, null, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, false);

        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void mqttConnectionConstructorThrowsWhenClientIdEmpty() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, "", TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, false);

        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void MqttConnectionConstructorThrowsWhenUsernameNULL() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, null, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, false);

        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void mqttConnectionConstructorThrowsWhenUsernameEmpty() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, "", TEST_PASSWORD, mockedSSLContext, mockedMqttListener, false);

        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void MqttConnectionConstructorThrowsWhenSslContextNULL() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, null, mockedMqttListener, false);

        //assert
    }

    @Test
    public void mqttConnectionConstructorSucceeds() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, false);

        //assert
    }

    @Test
    public void mqttConnectionConstructorWebSocketsSucceeds() throws Exception
    {
        // Arrange


        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        //assert
    }

    @Test (expected = IOException.class)
    public void mqttConnectionConstructorThrowsOnMqttAsyncClient() throws Exception
    {
        // Arrange
        doAnswer(invocation -> { throw new MqttException(0); })
            .when(mockedMqttAsyncClient).setCallback(any(MqttCallback.class));

        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        //assert
    }


    @Test (expected = IllegalArgumentException.class)
    public void mqttConnectionConstructorThrowsOnListenerNullFail() throws Exception
    {
        // Arrange

        // Act
        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, null, true);

        //assert
    }

    @Test
    public void isMqttConnectedSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(true).when(mockedMqttAsyncClient).isConnected();

        // Act
        boolean result = mqttConnection.isMqttConnected();

        //assert
        Assert.assertTrue(result);
    }

    @Test
    public void isMqttConnectedMqttAsyncClientNullSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        // Act
        boolean result = mqttConnection.isMqttConnected();

        //assert
        Assert.assertFalse(result);
    }

    @Test
    public void connectSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(false).when(mockedMqttAsyncClient).isConnected();
        doReturn(mockedIMqttToken).when(mockedMqttAsyncClient).connect(nullable(MqttConnectOptions.class));
        mockChecks.add(() -> verify(mockedIMqttToken, times(1)).waitForCompletion());

        // Act
        mqttConnection.connect();

        //assert
    }

    @Test
    public void connectWithListnerSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(false).when(mockedMqttAsyncClient).isConnected();
        doReturn(mockedIMqttToken).when(mockedMqttAsyncClient).connect(nullable(MqttConnectOptions.class));
        mockChecks.add(() -> verify(mockedIMqttToken, times(1)).waitForCompletion());

        // Act
        mqttConnection.connect();

        //assert
    }

    @Test (expected = IOException.class)
    public void connectThrowsOnConnectFail() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(false).when(mockedMqttAsyncClient).isConnected();
        doAnswer(invocation -> { throw new MqttException(0); }).when(mockedMqttAsyncClient).connect(nullable(MqttConnectOptions.class));

        // Act
        mqttConnection.connect();

        //assert
    }

    @Test
    public void disconnectSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(true).when(mockedMqttAsyncClient).isConnected();
        doReturn(mockedIMqttToken).when(mockedMqttAsyncClient).disconnect();
        mockChecks.add(() -> verify(mockedIMqttToken, times(1)).waitForCompletion());

        // Act
        mqttConnection.disconnect();

        //assert
    }

    @Test (expected = IOException.class)
    public void disconnectThrowsOnDisconnect() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(true).when(mockedMqttAsyncClient).isConnected();
        doAnswer(invocation -> { throw new MqttException(0); }).when(mockedMqttAsyncClient).disconnect();

        // Act
        mqttConnection.disconnect();

        //assert
    }

    @Test
    public void publishMessageTopicSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        mockChecks.add(() -> verify(mockedMqttMessage, times(1)).setQos(mockedMqttQos));
        doReturn(true).when(mockedMqttAsyncClient).isConnected();
        doReturn(mockedIMqttDeliveryToken).when(mockedMqttAsyncClient).publish(nullable(String.class), nullable(org.eclipse.paho.client.mqttv3.MqttMessage.class));
        mockChecks.add(() -> verify(mockedIMqttDeliveryToken, times(1)).waitForCompletion());

        // Act
        mqttConnection.publishMessage(TEST_TOPIC, mockedMqttQos, null);

        //assert
    }

    @Test
    public void publishMessageTopicWithMessageSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);
        doReturn(TEST_TOPIC).when(mockedMqttMessage).getTopic();

        mockChecks.add(() -> verify(mockedMqttMessage, times(1)).setQos(mockedMqttQos));
        doReturn(true).when(mockedMqttAsyncClient).isConnected();
        doReturn(mockedIMqttDeliveryToken).when(mockedMqttAsyncClient).publish(eq(TEST_TOPIC), nullable(org.eclipse.paho.client.mqttv3.MqttMessage.class));
        mockChecks.add(() -> verify(mockedIMqttDeliveryToken, times(1)).waitForCompletion());

        byte[] message = new byte[10];

        // Act
        mqttConnection.publishMessage(TEST_TOPIC, mockedMqttQos, message);

        //assert
    }

    @Test
    public void publishMessageMqttMessageSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(true).when(mockedMqttAsyncClient).isConnected();
        doReturn(mockedIMqttDeliveryToken).when(mockedMqttAsyncClient).publish(nullable(String.class), nullable(org.eclipse.paho.client.mqttv3.MqttMessage.class));
        mockChecks.add(() -> verify(mockedIMqttDeliveryToken, times(1)).waitForCompletion());

        // Act
        mqttConnection.publishMessage(mockedMqttMessage);

        //assert
    }

    @Test (expected = IOException.class)
    public void publishMessageThrowsOnPublishFail() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(true).when(mockedMqttAsyncClient).isConnected();
        doAnswer(invocation -> { throw new MqttException(0); }).when(mockedMqttAsyncClient).publish(nullable(String.class), nullable(org.eclipse.paho.client.mqttv3.MqttMessage.class));

        // Act
        mqttConnection.publishMessage(mockedMqttMessage);

        //assert
    }

    @Test (expected = IOException.class)
    public void publishMessageThrowsOnNoConnectedFail() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(false).when(mockedMqttAsyncClient).isConnected();

        // Act
        mqttConnection.publishMessage(mockedMqttMessage);

        //assert
    }

    @Test (expected = IOException.class)
    public void publishMessageThrowsOnMessageNullFail() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(true).when(mockedMqttAsyncClient).isConnected();

        // Act
        mqttConnection.publishMessage(null);

        //assert
    }

    @Test
    public void subscribeSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(true).when(mockedMqttAsyncClient).isConnected();
        doReturn(mockedIMqttToken).when(mockedMqttAsyncClient).subscribe(eq(TEST_TOPIC), anyInt());
        mockChecks.add(() -> verify(mockedIMqttToken, times(1)).waitForCompletion(anyLong()));

        // Act
        mqttConnection.subscribe(TEST_TOPIC, mockedMqttQos);

        //assert
    }

    @Test (expected = IOException.class)
    public void subscribeThrowsOnSubscribeFail() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(true).when(mockedMqttAsyncClient).isConnected();
        doAnswer(invocation -> { throw new MqttException(0); }).when(mockedMqttAsyncClient).subscribe(eq(TEST_TOPIC), anyInt());

        // Act
        mqttConnection.subscribe(TEST_TOPIC, mockedMqttQos);

        //assert
    }

    @Test (expected = IOException.class)
    public void subscribeThrowsOnNotConnectedFail() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(false).when(mockedMqttAsyncClient).isConnected();

        // Act
        mqttConnection.subscribe(TEST_TOPIC, mockedMqttQos);

        //assert
    }

    @Test
    public void unsubscribeSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doReturn(mockedIMqttToken).when(mockedMqttAsyncClient).unsubscribe(TEST_TOPIC);
        mockChecks.add(() -> verify(mockedIMqttToken, times(1)).waitForCompletion());

        // Act
        mqttConnection.unsubscribe(TEST_TOPIC);

        //assert
    }

    @Test (expected = IOException.class)
    public void unsubscribeThrowsOnSubscribeFail() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        doAnswer(invocation -> { throw new MqttException(0); }).when(mockedMqttAsyncClient).unsubscribe(TEST_TOPIC);

        // Act
        mqttConnection.unsubscribe(TEST_TOPIC);

        //assert
    }

    @Test
    public void messageArrivedSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);

        mockChecks.add(() -> verify(mockedMqttListener, times(1)).messageReceived(nullable(MqttMessage.class)));

        // Act
        mqttConnection.messageArrived(TEST_TOPIC, mockedPahoMqttMessage);

        //assert
    }

    @Test
    public void deliveryCompleteSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);



        // Act
        mqttConnection.deliveryComplete(mockedIMqttDeliveryToken);

        //assert
    }

    @Test
    public void connectionLostSucceeds() throws Exception
    {
        // Arrange

        MqttConnection mqttConnection = new MqttConnection(TEST_HOST_NAME, TEST_CLIENT_ID, TEST_USERNAME, TEST_PASSWORD, mockedSSLContext, mockedMqttListener, true);



        // Act
        mqttConnection.connectionLost(mockedThrowable);

        //assert
    }

}
