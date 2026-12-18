// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.https;

import com.microsoft.azure.sdk.iot.device.Message;
import com.microsoft.azure.sdk.iot.device.MessageProperty;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static com.microsoft.azure.sdk.iot.device.transport.https.HttpsMessage.HTTPS_APP_PROPERTY_PREFIX;
import static com.microsoft.azure.sdk.iot.device.transport.https.HttpsMessage.HTTPS_SYSTEM_PROPERTY_PREFIX;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.junit.Assert.*;


/* Unit tests for HttpsSingleMessage.
* 100% methods covered
* 98% lines covered
*/
public class HttpsSingleMessageTest
{
    private org.mockito.MockedConstruction<MessageProperty> constructedMessageProperty;
    private final java.util.List<java.util.List<?>> constructedMessagePropertyArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Message> constructedMessage;
    private final java.util.List<java.util.List<?>> constructedMessageArguments = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<HttpsResponse> constructedHttpsResponse;
    private final java.util.List<java.util.List<?>> constructedHttpsResponseArguments = new java.util.ArrayList<>();
    private org.mockito.MockedStatic<MessageProperty> staticMessageProperty;
    @org.junit.Before
    public void initializeMockitoScopes()
    {
        constructedMessageProperty = mockConstruction(MessageProperty.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockProperty)), (mock, context) -> constructedMessagePropertyArguments.add(context.arguments()));
        constructedMessage = mockConstruction(Message.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockMsg)), (mock, context) -> constructedMessageArguments.add(context.arguments()));
        constructedHttpsResponse = mockConstruction(HttpsResponse.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(httpsResponse)), (mock, context) -> constructedHttpsResponseArguments.add(context.arguments()));
        staticMessageProperty = mockStatic(MessageProperty.class);
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (staticMessageProperty != null) staticMessageProperty.close();
        if (constructedMessageProperty != null) constructedMessageProperty.close();
        if (constructedMessage != null) constructedMessage.close();
        if (constructedHttpsResponse != null) constructedHttpsResponse.close();
    }

    private HttpsResponse httpsResponse = mock(HttpsResponse.class);
    private Message mockMsg = mock(Message.class, RETURNS_DEEP_STUBS);
    private MessageProperty mockProperty = mock(MessageProperty.class);

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_001: [The parsed HttpsSingleMessage shall have a copy of the original message body as its body.]
    @Test
    public void parseHttpsMessageFromMessageCopiesBody()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(mockMsg);
        byte[] testBody = httpsMsg.getBody();

        assertThat(testBody, is(body));

        body[0] = 0x34;
        assertThat(testBody, is(not(body)));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_21_002: [The parsed HttpsSingleMessage shall set the contentType as `binary/octet-stream`.]
    @Test
    public void parseHttpsMessageFromMessageSetContentType()
    {
        // arrange
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        // act
        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(mockMsg);

        // assert
        String testContentType = httpsMsg.getContentType();
        assertThat(testContentType, is("binary/octet-stream"));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_003: [The parsed HttpsSingleMessage shall add the prefix 'iothub-app-' to each of the message properties.]
    @Test
    public void parseHttpsMessageFromMessageSavesPropertiesWithPrefix()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsSingleMessage.parseHttpsMessage(mockMsg);

        final String expectedPrefix = "iothub-app-";
        final String expectedPropertyName = expectedPrefix + propertyName;
        org.junit.Assert.assertFalse(constructedMessageProperty.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedPropertyName, constructedMessagePropertyArguments.get(0).get(0));
        org.junit.Assert.assertEquals(propertyValue, constructedMessagePropertyArguments.get(0).get(1));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_004: [The parsed HttpsSingleMessage shall have a copy of the original response body as its body.]
    @Test
    public void parseHttpsMessageFromResponseCopiesBody()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final Map<String, String> headerFields = new HashMap<>();
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        headerFields.put(propertyName, propertyValue);
        when(httpsResponse.getBody()).thenReturn(body);
        when(httpsResponse.getHeaderFields()).thenReturn(headerFields);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(httpsResponse);
        byte[] testBody = httpsMsg.getBody();

        assertThat(testBody, is(body));

        body[0] = 0x34;
        assertThat(testBody, is(not(body)));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_34_014: [If the message contains a system property, the parsed HttpsSingleMessage shall add the corresponding property with property value]
    @Test
    public void parseHttpsMessageFromMessageWithMessageId()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String messageidName = HTTPS_SYSTEM_PROPERTY_PREFIX + "messageid";
        final String messageidValue = "test_messageid-value";
        final String correlationidName = HTTPS_SYSTEM_PROPERTY_PREFIX + "correlationid";
        final String correlationidValue = "1234";
        final String useridName = HTTPS_SYSTEM_PROPERTY_PREFIX + "userid";
        final String useridValue = "3456";
        final String toName = HTTPS_SYSTEM_PROPERTY_PREFIX + "to";
        final String toValue = "device4";

        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockMsg.getMessageId()).thenReturn(messageidValue);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);
        when(mockMsg.getCorrelationId()).thenReturn(correlationidValue);
        when(mockMsg.getUserId()).thenReturn(useridValue);
        when(mockMsg.getTo()).thenReturn(toValue);

        HttpsSingleMessage httpsSingleMessage = HttpsSingleMessage.parseHttpsMessage(mockMsg);

        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), messageidName, messageidValue));
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), correlationidName, correlationidValue));
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), useridName, useridValue));
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), toName, toValue));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_21_016: [The parsed HttpsSingleMessage shall have a copy of the original message body as its body.]
    @Test
    public void parseHttpsJsonMessageFromMessageCopiesBody()
    {
        // arrange
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        // act
        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsJsonMessage(mockMsg);

        // assert
        byte[] testBody = httpsMsg.getBody();

        assertThat(testBody, is(body));

        body[0] = 0x34;
        assertThat(testBody, is(not(body)));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_21_017: [The parsed HttpsSingleMessage shall set the contentType as `application/json;charset=utf-8`.]
    @Test
    public void parseHttpsJsonMessageFromMessageSetContentType()
    {
        // arrange
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        // act
        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsJsonMessage(mockMsg);

        // assert
        String testContentType = httpsMsg.getContentType();
        assertThat(testContentType, is("application/json;charset=utf-8"));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_21_018: [The parsed HttpsSingleMessage shall add the prefix 'iothub-app-' to each of the message properties.]
    @Test
    public void parseHttpsJsonMessageFromMessageSavesPropertiesWithPrefix()
    {
        // arrange
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        // act
        HttpsSingleMessage.parseHttpsJsonMessage(mockMsg);

        // assert
        final String expectedPrefix = "iothub-app-";
        final String expectedPropertyName = expectedPrefix + propertyName;
        org.junit.Assert.assertFalse(constructedMessageProperty.constructed().isEmpty());
        org.junit.Assert.assertEquals(expectedPropertyName, constructedMessagePropertyArguments.get(0).get(0));
        org.junit.Assert.assertEquals(propertyValue, constructedMessagePropertyArguments.get(0).get(1));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_34_019: [If the message contains a system property, the parsed HttpsSingleMessage shall add the corresponding property with property value.]
    @Test
    public void parseHttpsJsonMessageFromMessageWithMessageId()
    {
        // arrange
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String messageidName = HTTPS_SYSTEM_PROPERTY_PREFIX + "messageid";
        final String messageidValue = "test_messageid-value";
        final String correlationidName = HTTPS_SYSTEM_PROPERTY_PREFIX + "correlationid";
        final String correlationidValue = "1234";
        final String useridName = HTTPS_SYSTEM_PROPERTY_PREFIX + "userid";
        final String useridValue = "3456";
        final String toName = HTTPS_SYSTEM_PROPERTY_PREFIX + "to";
        final String toValue = "device4";
        final String contentEncodingName = HTTPS_SYSTEM_PROPERTY_PREFIX + "contentencoding";
        final String contentEncodingValue = "test_contentencoding-value";
        final String contentTypeName = HTTPS_SYSTEM_PROPERTY_PREFIX + "contenttype";
        final String contentTypeValue = "test_contenttype-value";
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockMsg.getMessageId()).thenReturn(messageidValue);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);
        when(mockMsg.getCorrelationId()).thenReturn(correlationidValue);
        when(mockMsg.getUserId()).thenReturn(useridValue);
        when(mockMsg.getTo()).thenReturn(toValue);
        when(mockMsg.getContentType()).thenReturn(contentTypeValue);
        when(mockMsg.getContentEncoding()).thenReturn(contentEncodingValue);

        // act
        HttpsSingleMessage httpsSingleMessage = HttpsSingleMessage.parseHttpsJsonMessage(mockMsg);

        // assert
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), messageidName, messageidValue));
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), correlationidName, correlationidValue));
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), useridName, useridValue));
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), toName, toValue));
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), contentTypeName, contentTypeValue));
        assertTrue(systemPropertyAssignedCorrectly(httpsSingleMessage.getSystemProperties(), contentEncodingName, contentEncodingValue));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_005: [The parsed HttpsSingleMessage shall not be Base64-encoded.]
    @Test
    public void parseHttpsMessageFromResponseDoesNotBase64EncodeBody()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final Map<String, String> headerFields = new HashMap<>();
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        headerFields.put(propertyName, propertyValue);
        when(httpsResponse.getBody()).thenReturn(body);
        when(httpsResponse.getHeaderFields()).thenReturn(headerFields);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(httpsResponse);
        boolean testBase64Encoded = httpsMsg.isBase64Encoded();

        boolean expectedBase64Encoded = false;
        assertThat(testBase64Encoded, is(expectedBase64Encoded));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_006: [The parsed HttpsSingleMessage shall include all valid HTTPS application-defined properties in the response header as message properties.]
    @Test
    public void parseHttpsMessageFromResponseDoesNotIncludeNonAppProperties()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final Map<String, String> headerFields = new HashMap<>();
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        headerFields.put(propertyName, propertyValue);
        when(httpsResponse.getBody()).thenReturn(body);
        when(httpsResponse.getHeaderFields()).thenReturn(headerFields);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(httpsResponse);
        MessageProperty[] testProperties = httpsMsg.getProperties();

        MessageProperty[] expectedProperties = {};
        assertThat(testProperties, is(expectedProperties));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_006: [The parsed HttpsSingleMessage shall include all valid HTTPS application-defined properties in the response header as message properties.]
    @Test
    public void parseHttpsMessageFromResponseIncludesAppProperties()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final Map<String, String> headerFields = new HashMap<>();
        final String propertyName = "iothub-app-test-property-name";
        final String propertyValue = "test-property-value";
        headerFields.put(propertyName, propertyValue);
        when(httpsResponse.getBody()).thenReturn(body);
        when(httpsResponse.getHeaderFields()).thenReturn(headerFields);
        staticMessageProperty.when(() -> MessageProperty.isValidAppProperty(propertyName, propertyValue)).thenReturn(true);

        HttpsSingleMessage.parseHttpsMessage(httpsResponse);

        org.junit.Assert.assertFalse(constructedMessageProperty.constructed().isEmpty());
        org.junit.Assert.assertEquals(propertyName, constructedMessagePropertyArguments.get(0).get(0));
        org.junit.Assert.assertEquals(propertyValue, constructedMessagePropertyArguments.get(0).get(1));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_007: [The function shall return an IoT Hub message with a copy of the message body as its body.]
    @Test
    public void toMessageCopiesBody()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final Map<String, String> headerFields = new HashMap<>();
        final String propertyName = "iothub-app-test-property-name";
        final String propertyValue = "test-property-value";
        headerFields.put(propertyName, propertyValue);
        when(httpsResponse.getBody()).thenReturn(body);
        when(httpsResponse.getHeaderFields()).thenReturn(headerFields);
        staticMessageProperty.when(() -> MessageProperty.isValidAppProperty(propertyName, propertyValue)).thenReturn(true);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(httpsResponse);
        httpsMsg.toMessage();

        assertArrayEquals(body, (byte[]) constructedMessageArguments.get(0).get(0));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_008: [The function shall return an IoT Hub message with application-defined properties that have the prefix 'iothub-app' removed.]
    @Test
    public void toMessageRemovesPrefixFromProperties()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final Map<String, String> headerFields = new HashMap<>();
        final String propertyName = "iothub-app-test-property-name";
        final String propertyValue = "test-property-value";
        headerFields.put(propertyName, propertyValue);
        when(httpsResponse.getBody()).thenReturn(body);
        when(httpsResponse.getHeaderFields()).thenReturn(headerFields);
        staticMessageProperty.when(() -> MessageProperty.isValidAppProperty(propertyName, propertyValue)).thenReturn(true);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(httpsResponse);
        httpsMsg.toMessage();

        final String expectedPropertyName = "test-property-name";
        verify(mockMsg, atLeastOnce()).setProperty(expectedPropertyName, propertyValue);
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_009: [The function shall return a copy of the message body.]
    @Test
    public void getBodyReturnsCopyOfBody()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(mockMsg);
        byte[] testBody = httpsMsg.getBody();

        assertThat(testBody, is(body));

        testBody[0] = 0x34;
        testBody = httpsMsg.getBody();
        assertThat(testBody, is(body));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_010: [The function shall return the message body as a string encoded using charset UTF-8.]
    @Test
    public void getBodyAsStringsReturnsUtf8Body()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(mockMsg);
        String testBody = httpsMsg.getBodyAsString();

        String expectedBody = "abc";
        assertThat(testBody, is(expectedBody));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_011: [The function shall return the message content-type as 'binary/octet-stream'.]
    @Test
    public void getContentTypeReturnsCorrectContentType()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final boolean base64Encoded = false;
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsSingleMessage httpsMsg =
                HttpsSingleMessage.parseHttpsMessage(mockMsg);
        String testContentType = httpsMsg.getContentType();

        String expectedContentType = "binary/octet-stream";
        assertThat(testContentType, is(expectedContentType));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_11_013: [The function shall return a copy of the message properties.]
    @Test
    public void getPropertiesReturnsCopyOfProperties()
    {
        final byte[] body = { 0x61, 0x62, 0x63 };
        final MessageProperty[] properties = { mockProperty };
        final String propertyName = "test-property-name";
        final String httpsPropertyName = "iothub-app-test-property-name";
        final String propertyValue = "test-property-value";
        when(mockMsg.getBytes()).thenReturn(body);
        when(mockMsg.getProperties()).thenReturn(properties);
        when(mockProperty.getName()).thenReturn(propertyName, httpsPropertyName);
        when(mockProperty.getValue()).thenReturn(propertyValue);

        HttpsSingleMessage httpsMsg = HttpsSingleMessage.parseHttpsMessage(mockMsg);
        MessageProperty[] testProperties = httpsMsg.getProperties();

        assertThat(testProperties.length, is(properties.length));
        org.junit.Assert.assertEquals(2, constructedMessageProperty.constructed().size());
        org.junit.Assert.assertEquals(httpsPropertyName, constructedMessagePropertyArguments.get(0).get(0));
        org.junit.Assert.assertEquals(propertyValue, constructedMessagePropertyArguments.get(0).get(1));
    }

    // Tests_SRS_HTTPSSINGLEMESSAGE_34_020: [The function shall return an IoT Hub message with all system properties set accordingly.]
    // Tests_SRS_HTTPSSINGLEMESSAGE_34_021: [The parsed HttpsSingleMessage shall include all valid HTTPS system-defined properties in the response header as message properties.]
    // Tests_SRS_HTTPSSINGLEMESSAGE_34_015: [The function shall return a copy of the message's system properties.]
    @Test
    public void parseHttpsMessageHandlesPropertiesCorrectlyAndToMessageExposesCorrectSystemProperties()
    {
        constructedMessageProperty.close();
        constructedMessageProperty = null;
        staticMessageProperty.close();
        staticMessageProperty = null;
        constructedMessage.close();
        constructedMessage = null;
        // arrange
        String correlationIdKey = HTTPS_SYSTEM_PROPERTY_PREFIX + "correlationid";
        String userIdKey = HTTPS_SYSTEM_PROPERTY_PREFIX + "userid";
        String messageIdKey = HTTPS_SYSTEM_PROPERTY_PREFIX + "messageid";
        String toKey = HTTPS_SYSTEM_PROPERTY_PREFIX + "to";
        String appPropertyKey = "app_property";
        String correlationId = "1234";
        String messageId = "3456";
        String userId = "6789";
        String to = "device4";
        String appProperty = "app_property_value";

        final Map<String, String> headerFields = new HashMap<>();
        headerFields.put(correlationIdKey, correlationId);
        headerFields.put(userIdKey, userId);
        headerFields.put(messageIdKey, messageId);
        headerFields.put(toKey, to);
        headerFields.put(HTTPS_APP_PROPERTY_PREFIX + appPropertyKey, appProperty);

        when(httpsResponse.getBody()).thenReturn("body".getBytes(StandardCharsets.UTF_8));
        when(httpsResponse.getHeaderFields()).thenReturn(headerFields);

        // act (parseHttpMessage)
        final HttpsSingleMessage actualHttpMessage = HttpsSingleMessage.parseHttpsMessage(httpsResponse);

        // assert (parseHttpMessage)
        assertEquals(1, actualHttpMessage.getProperties().length);
        assertTrue(propertyAssignedCorrectly(actualHttpMessage.getProperties(),HTTPS_APP_PROPERTY_PREFIX + appPropertyKey, appProperty));

        assertTrue(systemPropertyAssignedCorrectly(actualHttpMessage.getSystemProperties(), correlationIdKey, correlationId));
        assertTrue(systemPropertyAssignedCorrectly(actualHttpMessage.getSystemProperties(), messageIdKey, messageId));
        assertTrue(systemPropertyAssignedCorrectly(actualHttpMessage.getSystemProperties(), userIdKey, userId));
        assertTrue(systemPropertyAssignedCorrectly(actualHttpMessage.getSystemProperties(), toKey, to));

        // act (toMessage)
        Message actualMessage = actualHttpMessage.toMessage();

        // assert (toMessage)
        assertEquals(correlationId, actualMessage.getCorrelationId());
        assertEquals(messageId, actualMessage.getMessageId());

        assertEquals(3, actualMessage.getProperties().length);
        assertTrue(propertyAssignedCorrectly(actualMessage.getProperties(), appPropertyKey, appProperty));
        assertTrue(propertyAssignedCorrectly(actualMessage.getProperties(), HTTPS_APP_PROPERTY_PREFIX + userIdKey, userId));
        assertTrue(propertyAssignedCorrectly(actualMessage.getProperties(), HTTPS_APP_PROPERTY_PREFIX + toKey, to));
    }

    private static boolean propertyAssignedCorrectly(MessageProperty[] properties, String name, String value)
    {
        for (MessageProperty property : properties)
        {
            if (property.getName().equals(name))
            {
                if (property.getValue().equals(value))
                {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean systemPropertyAssignedCorrectly(Map<String, String> systemProperties, String name, String value)
    {
        for (String key : systemProperties.keySet())
        {
            if (key.equals(name))
            {
                return systemProperties.get(key).equals(value);
            }
        }

        return false;
    }
}
