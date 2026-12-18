// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.transport.https;

import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import java.net.URISyntaxException;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

/** Unit tests for IotHubAbandonUri. */
public class IotHubAbandonUriTest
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

    IotHubUri mockIotHubUri = mock(IotHubUri.class);

    /** The e-tag will be interpolated where the '%s' is placed. */
    protected static String ABANDON_PATH_FORMAT =
            "/messages/devicebound/%s/abandon";

    // Tests_SRS_IOTHUBABANDONURI_11_001: [The constructor returns a URI with the format "[iotHubHostname]/devices/[deviceId]/messages/devicebound/[eTag]/abandon?api-version=2016-02-03".]
    @Test
    public void constructorConstructsIotHubUriCorrectly()
            throws URISyntaxException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-deviceid";
        final String eTag = "test-etag";
        final String abandonPath = String.format(ABANDON_PATH_FORMAT, eTag);

        new IotHubAbandonUri(iotHubHostname, deviceId, eTag, null);

        org.junit.Assert.assertFalse(constructedIotHubUri.constructed().isEmpty());
        org.junit.Assert.assertEquals(iotHubHostname, constructedIotHubUriArguments.get(0).get(0));
        org.junit.Assert.assertEquals(deviceId, constructedIotHubUriArguments.get(0).get(1));
        org.junit.Assert.assertEquals(abandonPath, constructedIotHubUriArguments.get(0).get(2));
        org.junit.Assert.assertEquals(null, constructedIotHubUriArguments.get(0).get(3));
    }

    // Tests_SRS_IOTHUBABANDONURI_11_002: [The string representation of the IoT Hub event URI shall be constructed with the format "[iotHubHostname]/devices/[deviceId]/messages/devicebound/[eTag]/abandon?api-version=2016-02-03".]
    @Test
    public void toStringIsCorrect() throws URISyntaxException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-deviceid";
        final String eTag = "test-etag";
        final String uriStr = "test-uri-str";
        when(mockIotHubUri.toString()).thenReturn(uriStr);
        IotHubAbandonUri abandonUri =
                new IotHubAbandonUri(iotHubHostname, deviceId, eTag, null);

        String testUriStr = abandonUri.toString();

        assertThat(testUriStr, is(uriStr));
    }

    // Tests_SRS_IOTHUBABANDONURI_11_003: [The function shall return the hostname given in the constructor.] 
    @Test
    public void getHostnameIsCorrect() throws URISyntaxException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-deviceid";
        final String eTag = "test-etag";
        final String hostname = "test-hostname";
        when(mockIotHubUri.getHostname()).thenReturn(hostname);
        IotHubAbandonUri abandonUri =
                new IotHubAbandonUri(iotHubHostname, deviceId, eTag, null);

        String testHostname = abandonUri.getHostname();

        assertThat(testHostname, is(hostname));
    }

    // Tests_SRS_IOTHUBABANDONURI_11_004: [The function shall return a URI with the format '/devices/[deviceId]/messages/devicebound/[eTag]/abandon'.]
    @Test
    public void getPathIsCorrect() throws URISyntaxException
    {
        final String iotHubHostname = "test.iothub";
        final String deviceId = "test-deviceid";
        final String eTag = "test-etag";
        final String path = "test-path";
        when(mockIotHubUri.getPath()).thenReturn(path);
        IotHubAbandonUri abandonUri =
                new IotHubAbandonUri(iotHubHostname, deviceId, eTag, null);

        String testPath = abandonUri.getPath();

        assertThat(testPath, is(path));
    }
}
