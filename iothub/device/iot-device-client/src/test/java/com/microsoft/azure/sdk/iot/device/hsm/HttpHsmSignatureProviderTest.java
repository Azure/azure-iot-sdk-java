/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device.hsm;

import com.microsoft.azure.sdk.iot.device.ModuleClient;
import com.microsoft.azure.sdk.iot.device.hsm.parser.SignRequest;
import com.microsoft.azure.sdk.iot.device.hsm.parser.SignResponse;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.junit.Test;

import javax.crypto.Mac;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.assertArrayEquals;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class HttpHsmSignatureProviderTest
{
    private final SignResponse mockedSignResponse = mock(SignResponse.class);
    private final UnixDomainSocketChannel mockedUnixDomainSocketChannel = mock(UnixDomainSocketChannel.class);

    private static final String expectedProviderUri = "someProviderUri";
    private static final String expectedApiVersion = "1.1.1";
    private static final String expectedGenId = "gen1";
    private static final String defaultApiVersion = TestReflection.getField(ModuleClient.class, "DEFAULT_API_VERSION");

    // Codes_SRS_HTTPHSMSIGNATUREPROVIDER_34_001: [This constructor shall call the overloaded constructor with the default api version.]
    // Codes_SRS_HTTPHSMSIGNATUREPROVIDER_34_002: [This constructor shall create a new HttpsHsmClient with the provided providerUri.]
    @Test
    public void constructorSuccess() throws NoSuchAlgorithmException, URISyntaxException
    {
        try (MockedConstruction<HttpsHsmClient> clients = mockConstruction(HttpsHsmClient.class,
            (client, context) ->
            {
                assertEquals(expectedProviderUri, context.arguments().get(0));
                assertEquals(mockedUnixDomainSocketChannel, context.arguments().get(1));
            }))
        {
            HttpHsmSignatureProvider provider = new HttpHsmSignatureProvider(expectedProviderUri, defaultApiVersion, mockedUnixDomainSocketChannel);
            assertEquals(defaultApiVersion, TestReflection.getField(provider, "apiVersion"));
            assertEquals(1, clients.constructed().size());
        }
    }

    // Codes_SRS_HTTPHSMSIGNATUREPROVIDER_34_003: [This constructor shall save the provided api version.]
    @Test
    public void constructorSuccessWithApiVersion() throws NoSuchAlgorithmException, URISyntaxException
    {
        try (MockedConstruction<HttpsHsmClient> clients = mockConstruction(HttpsHsmClient.class,
            (client, context) ->
            {
                assertEquals(expectedProviderUri, context.arguments().get(0));
                assertEquals(mockedUnixDomainSocketChannel, context.arguments().get(1));
            }))
        {
            HttpHsmSignatureProvider provider = new HttpHsmSignatureProvider(expectedProviderUri, expectedApiVersion, mockedUnixDomainSocketChannel);
            assertEquals(expectedApiVersion, TestReflection.getField(provider, "apiVersion"));
            assertEquals(1, clients.constructed().size());
        }
    }

    // Codes_SRS_HTTPHSMSIGNATUREPROVIDER_34_004: [If the providerUri is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsIfProviderUriNullOrEmpty() throws NoSuchAlgorithmException, URISyntaxException
    {
        //act
        HttpHsmSignatureProvider httpHsmSignatureProvider = new HttpHsmSignatureProvider(null, expectedApiVersion, mockedUnixDomainSocketChannel);
    }

    // Codes_SRS_HTTPHSMSIGNATUREPROVIDER_34_005: [If the apiVersion is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsIfApiVersionNullOrEmpty() throws NoSuchAlgorithmException, URISyntaxException
    {
        //act
        HttpHsmSignatureProvider httpHsmSignatureProvider = new HttpHsmSignatureProvider(expectedProviderUri, null, mockedUnixDomainSocketChannel);
    }

    // Codes_SRS_HTTPHSMSIGNATUREPROVIDER_34_006: [This function shall create a signRequest for the hsm http client to sign, and shall return the utf-8 encoded result of that signing.]
    @Test
    public void signSuccess() throws NoSuchAlgorithmException, TransportException, IOException, URISyntaxException
    {
        //arrange
        final String keyName = "keyName";
        final String data = "some data";
        final String expectedDigest = "some digest";
        final String expectedDigestEncoded = URLEncoder.encode(expectedDigest, "UTF-8");
        when(mockedSignResponse.getDigest()).thenReturn(expectedDigest);
        try (MockedConstruction<HttpsHsmClient> clients = mockConstruction(HttpsHsmClient.class,
            (client, context) -> when(client.sign(eq(expectedApiVersion), eq(keyName), any(SignRequest.class), eq(expectedGenId)))
                .thenReturn(mockedSignResponse)))
        {
            HttpHsmSignatureProvider provider = new HttpHsmSignatureProvider(expectedProviderUri, expectedApiVersion, mockedUnixDomainSocketChannel);
            assertEquals(expectedDigestEncoded, provider.sign(keyName, data, expectedGenId));
            ArgumentCaptor<SignRequest> request = ArgumentCaptor.forClass(SignRequest.class);
            verify(clients.constructed().get(0)).sign(eq(expectedApiVersion), eq(keyName), request.capture(), eq(expectedGenId));
            assertArrayEquals(org.apache.commons.codec.binary.Base64.encodeBase64(data.getBytes(StandardCharsets.UTF_8)), request.getValue().getData());
            assertEquals("primary", TestReflection.getField(request.getValue(), "keyId"));
            assertEquals((Mac) TestReflection.getField(provider, "defaultSignRequestAlgo"), TestReflection.getField(request.getValue(), "algo"));
            verify(mockedSignResponse).getDigest();
        }
    }


    // Codes_SRS_HTTPHSMSIGNATUREPROVIDER_34_007: [If the provided data is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void signThrowsForNullData() throws NoSuchAlgorithmException, TransportException, IOException, URISyntaxException
    {
        //arrange
        final String keyName = "keyName";
        try (MockedConstruction<HttpsHsmClient> clients = mockConstruction(HttpsHsmClient.class))
        {
            HttpHsmSignatureProvider signatureProvider = new HttpHsmSignatureProvider(expectedProviderUri, expectedApiVersion, mockedUnixDomainSocketChannel);
            signatureProvider.sign(keyName, null, expectedGenId);
        }
    }

}
