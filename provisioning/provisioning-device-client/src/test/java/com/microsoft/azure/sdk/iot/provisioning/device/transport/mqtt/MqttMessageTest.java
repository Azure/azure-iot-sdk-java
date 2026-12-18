/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.device.transport.mqtt;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.junit.Assert;
import org.junit.Test;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/** Unit tests for MqttMessage.
 * Coverage : 100% method, 100% line */
public class MqttMessageTest
{
    private org.mockito.MockedConstruction<org.eclipse.paho.client.mqttv3.MqttMessage> orgeclipsepahoclientmqttv3MqttMessageConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> orgeclipsepahoclientmqttv3MqttMessageConstructionContexts = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedMqttMessage = mock(org.eclipse.paho.client.mqttv3.MqttMessage.class, RETURNS_DEEP_STUBS);
        orgeclipsepahoclientmqttv3MqttMessageConstruction = mockConstruction(org.eclipse.paho.client.mqttv3.MqttMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttMessage)), (mock, context) -> orgeclipsepahoclientmqttv3MqttMessageConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
        }
        finally
        {
            if (orgeclipsepahoclientmqttv3MqttMessageConstruction != null) orgeclipsepahoclientmqttv3MqttMessageConstruction.close();
        }
    }

    private static final String TEST_TOPIC = "testTopic";
    private static final String TEST_TOPIC_2 = "testTopic_2";

    private final String mockedtopic = "someTopic";

    private final byte[] mockedPayload = "somePayload".getBytes(StandardCharsets.UTF_8);

    private org.eclipse.paho.client.mqttv3.MqttMessage mockedMqttMessage;

    @Test
    public void MqttMessageConstructorTopicSucceeds() throws Exception
    {
        // Arrange


        // Act
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC);

        //assert
        assertEquals(TEST_TOPIC, TestReflection.getField(mqttMessage, "topic"));
    }

    @Test
    public void MqttMessageConstructorMessage0Succeeds() throws Exception
    {
        // Arrange
        doReturn(mockedPayload).when(mockedMqttMessage).getPayload();
        doReturn(0).when(mockedMqttMessage).getQos();

        // Act
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC, mockedMqttMessage);

        //assert
        assertEquals(TEST_TOPIC, TestReflection.getField(mqttMessage, "topic"));
        assertEquals(MqttQos.DELIVER_AT_MOST_ONCE, TestReflection.getField(mqttMessage, "qos"));
    }

    @Test
    public void MqttMessageConstructorMessage1Succeeds() throws Exception
    {
        // Arrange
        doReturn(mockedPayload).when(mockedMqttMessage).getPayload();
        doReturn(1).when(mockedMqttMessage).getQos();

        // Act
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC, mockedMqttMessage);

        //assert
        assertEquals(TEST_TOPIC, TestReflection.getField(mqttMessage, "topic"));
        assertEquals(MqttQos.DELIVER_FAILURE, TestReflection.getField(mqttMessage, "qos"));
    }

    @Test
    public void MqttMessageConstructorMessage2Succeeds() throws Exception
    {
        // Arrange
        doReturn(mockedPayload).when(mockedMqttMessage).getPayload();
        doReturn(2).when(mockedMqttMessage).getQos();

        // Act
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC, mockedMqttMessage);

        //assert
        assertEquals(TEST_TOPIC, TestReflection.getField(mqttMessage, "topic"));
        assertEquals(MqttQos.DELIVER_EXACTLY_ONCE, TestReflection.getField(mqttMessage, "qos"));
    }

    @Test
    public void MqttMessageConstructorPayloadSucceeds() throws Exception
    {
        // Arrange


        // Act
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC, mockedPayload);

        //assert
        assertEquals(TEST_TOPIC, TestReflection.getField(mqttMessage, "topic"));
    }

    @Test
    public void retrieveQosValueSucceeds() throws Exception
    {
        // Arrange


        // Act
        MqttMessage.retrieveQosValue(MqttQos.DELIVER_UNKNOWN);

        //assert
        assertEquals(128, MqttMessage.retrieveQosValue(MqttQos.DELIVER_UNKNOWN));
        assertEquals(0, MqttMessage.retrieveQosValue(MqttQos.DELIVER_AT_MOST_ONCE));
        assertEquals(1, MqttMessage.retrieveQosValue(MqttQos.DELIVER_AT_LEAST_ONCE));
        assertEquals(2, MqttMessage.retrieveQosValue(MqttQos.DELIVER_EXACTLY_ONCE));
        assertEquals(128, MqttMessage.retrieveQosValue(MqttQos.DELIVER_FAILURE));
    }

    @Test
    public void setTopicSucceeds() throws Exception
    {
        // Arrange
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC);



        // Act
        mqttMessage.setTopic(TEST_TOPIC_2);

        //assert
        assertEquals(TEST_TOPIC_2, TestReflection.getField(mqttMessage, "topic"));
    }

    @Test
    public void getTopicSucceeds() throws Exception
    {
        // Arrange
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC);



        // Act

        //assert
        assertEquals(TEST_TOPIC, mqttMessage.getTopic());
    }

    @Test
    public void getPayloadSucceeds() throws Exception
    {
        // Arrange
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC);



        // Act

        //assert
        Assert.assertNull(mqttMessage.getPayload());
    }

    @Test
    public void setPayloadSucceeds() throws Exception
    {
        // Arrange
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC);



        // Act
        mqttMessage.setPayload(mockedPayload);

        //assert
        assertEquals(mockedPayload, mqttMessage.getPayload());
    }

    @Test
    public void setQosSucceeds() throws Exception
    {
        // Arrange
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC);



        // Act
        mqttMessage.setQos(MqttQos.DELIVER_AT_MOST_ONCE);

        //assert
        assertEquals(MqttQos.DELIVER_AT_MOST_ONCE, mqttMessage.getQos());
    }

    @Test
    public void getMqttMessageNoPayloadSucceeds() throws Exception
    {
        // Arrange
        MqttMessage mqttMessage = new MqttMessage(TEST_TOPIC);



        // Act
        org.eclipse.paho.client.mqttv3.MqttMessage pahoMessage = mqttMessage.getMqttMessage();

        //assert
        Assert.assertNotNull(pahoMessage);
    }
}
