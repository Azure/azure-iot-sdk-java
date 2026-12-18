// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.https;

import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import java.net.URISyntaxException;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

/** Unit tests for IotHubCompleteUri. */
public class IotHubCompleteUriTest
{
    private org.mockito.MockedConstruction<IotHubUri> constructedIotHubUri;
    private final java.util.List<java.util.List<?>> constructedIotHubUriArguments = new java.util.ArrayList<>();
    @org.junit.Before
    public void initializeMockitoScopes()
    {
        constructedIotHubUri = mockConstruction(IotHubUri.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockIotHubUri)), (mock, context) -> constructedIotHubUriArguments.add(context.arguments()));
    }

    @org.junit.After
    public void closeMockitoScopes()
    {
        if (constructedIotHubUri != null) constructedIotHubUri.close();
    }

    /** The e-tag will be interpolated where the '%s' is placed. */
    protected static String COMPLETE_PATH_FORMAT = "/messages/devicebound/%s";

    IotHubUri mockIotHubUri = mock(IotHubUri.class);

    // Tests_SRS_IOTHUBCOMPLETEURI_11_001: [The constructor returns a URI with the format "[iotHubHostname]/devices/[deviceId]/messages/devicebound/[eTag]?api-version=2016-02-03".]
    @Test
    public void constructorConstructsIotHubUriCorrectly()
            throws URISyntaxException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-deviceid";
        final String eTag = "test-etag";
        final String completePath = String.format(COMPLETE_PATH_FORMAT, eTag);

        new IotHubCompleteUri(iotHubHostname, deviceId, eTag, null);

        org.junit.Assert.assertFalse(constructedIotHubUri.constructed().isEmpty());
        org.junit.Assert.assertEquals(iotHubHostname, constructedIotHubUriArguments.get(0).get(0));
        org.junit.Assert.assertEquals(deviceId, constructedIotHubUriArguments.get(0).get(1));
        org.junit.Assert.assertEquals(completePath, constructedIotHubUriArguments.get(0).get(2));
        org.junit.Assert.assertEquals(null, constructedIotHubUriArguments.get(0).get(3));
    }

    // Tests_SRS_IOTHUBCOMPLETEURI_11_002: [The string representation of the IoT Hub event URI shall be constructed with the format "[iotHubHostname]/devices/[deviceId]/messages/devicebound/[eTag]?api-version=2016-02-03".]
    @Test
    public void toStringIsCorrect() throws URISyntaxException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-deviceid";
        final String eTag = "test-etag";
        final String uriStr = "test-uri-str";
        when(mockIotHubUri.toString()).thenReturn(uriStr);
        IotHubCompleteUri completeUri = new IotHubCompleteUri(iotHubHostname, deviceId, eTag, null);

        String testUriStr = completeUri.toString();

        assertThat(testUriStr, is(uriStr));
    }

    // Tests_SRS_IOTHUBCOMPLETEURI_11_003: [The function shall return the hostname given in the constructor.] 
    @Test
    public void getHostnameIsCorrect() throws URISyntaxException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-deviceid";
        final String eTag = "test-etag";
        final String hostname = "test-hostname";
        when(mockIotHubUri.getHostname()).thenReturn(hostname);
        IotHubCompleteUri completeUri = new IotHubCompleteUri(iotHubHostname, deviceId, eTag, null);

        String testHostname = completeUri.getHostname();

        assertThat(testHostname, is(hostname));
    }

    // Tests_SRS_IOTHUBCOMPLETEURI_11_004: [The function shall return a URI with the format '/devices/[deviceId]/messages/devicebound/[eTag].]
    @Test
    public void getPathIsCorrect() throws URISyntaxException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-deviceid";
        final String eTag = "test-etag";
        final String path = "test-path";
        when(mockIotHubUri.getPath()).thenReturn(path);
        IotHubCompleteUri completeUri = new IotHubCompleteUri(iotHubHostname, deviceId, eTag, null);

        String testPath = completeUri.getPath();

        assertThat(testPath, is(path));
    }
}
