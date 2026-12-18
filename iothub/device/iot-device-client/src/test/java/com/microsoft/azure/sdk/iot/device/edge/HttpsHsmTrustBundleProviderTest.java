/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device.edge;

import com.microsoft.azure.sdk.iot.device.hsm.UnixDomainSocketChannel;
import com.microsoft.azure.sdk.iot.device.hsm.parser.TrustBundleResponse;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.hsm.HttpsHsmClient;
import org.mockito.MockedConstruction;
import org.junit.Test;

import java.io.IOException;
import java.net.URISyntaxException;

import static junit.framework.TestCase.assertEquals;
import static org.mockito.Mockito.*;

public class HttpsHsmTrustBundleProviderTest
{
    private final UnixDomainSocketChannel mockedUnixDomainSocketChannel = mock(UnixDomainSocketChannel.class);
    private final TrustBundleResponse mockedTrustBundleResponse = mock(TrustBundleResponse.class);

    final static String expectedUri = "someUri";
    final static String expectedAPIVersion = "1.1.1";


    // Tests_SRS_TRUSTBUNDLEPROVIDER_34_001: [This function shall create an HttpsHsmClient using the provided provider uri.]
    // Tests_SRS_TRUSTBUNDLEPROVIDER_34_002: [This function shall invoke getTrustBundle on the HttpsHsmClient and return the resulting certificates.]
    @Test
    public void getTrustBundleCertsSuccess() throws TransportException, IOException, URISyntaxException
    {
        //arrange
        final String expectedCertificatesString = "some collection of certificates";
        HttpsHsmTrustBundleProvider provider = new HttpsHsmTrustBundleProvider();
        when(mockedTrustBundleResponse.getCertificates()).thenReturn(expectedCertificatesString);
        try (MockedConstruction<HttpsHsmClient> clients = mockConstruction(HttpsHsmClient.class, (client, context) ->
        {
            assertEquals(expectedUri, context.arguments().get(0));
            assertEquals(mockedUnixDomainSocketChannel, context.arguments().get(1));
            when(client.getTrustBundle(expectedAPIVersion)).thenReturn(mockedTrustBundleResponse);
        }))
        {
            String actualCertificatesString = provider.getTrustBundleCerts(expectedUri, expectedAPIVersion, mockedUnixDomainSocketChannel);
            assertEquals(expectedCertificatesString, actualCertificatesString);
            assertEquals(1, clients.constructed().size());
            verify(clients.constructed().get(0)).getTrustBundle(expectedAPIVersion);
        }
    }
}
