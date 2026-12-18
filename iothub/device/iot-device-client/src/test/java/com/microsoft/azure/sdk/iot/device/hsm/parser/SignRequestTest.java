/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device.hsm.parser;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.junit.Test;

import javax.crypto.Mac;

import java.nio.charset.StandardCharsets;

import static junit.framework.TestCase.assertEquals;
import static org.apache.commons.codec.binary.Base64.encodeBase64String;
import static org.junit.Assert.assertArrayEquals;
import static org.mockito.Mockito.*;

public class SignRequestTest
{
    private final Mac mockedMac = mock(Mac.class);

    // Tests_SRS_HTTPHSMSIGNREQUEST_34_001: [This function shall save the provided keyId.]
    // Tests_SRS_HTTPHSMSIGNREQUEST_34_002: [This function shall return the saved data.]
    // Tests_SRS_HTTPHSMSIGNREQUEST_34_003: [This function shall save the provided data after base64 encoding it.]
    // Tests_SRS_HTTPHSMSIGNREQUEST_34_004: [This function shall save the provided algo.]
    @Test
    public void gettersAndSettersWork()
    {
        //arrange
        final String expectedAlgoString = "some algorithm";
        final String expectedKeyId = "some key id";
        final byte[] expectedData = "some data".getBytes(StandardCharsets.UTF_8);
        final String expectedEncodedData = encodeBase64String(expectedData);

        when(mockedMac.getAlgorithm()).thenReturn(expectedAlgoString);
        SignRequest request = new SignRequest();

        //act
        request.setAlgo(mockedMac);
        request.setKeyId(expectedKeyId);
        request.setData(expectedData);

        //assert
        assertEquals(mockedMac, TestReflection.getField(request, "algo"));
        assertEquals(expectedKeyId, TestReflection.getField(request, "keyId"));
        assertArrayEquals(expectedEncodedData.getBytes(StandardCharsets.UTF_8), request.getData());
    }
}
