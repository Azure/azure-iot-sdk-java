// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.device.auth;

import org.mockito.MockedStatic;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/** Unit tests for Signature. */
public class SignatureTest
{
    // Tests_SRS_SIGNATURE_11_001: [The signature shall be computed from a composition of functions as such: convertSignatureHexDigitsToLowercase(encodeSignatureWebSafe(encodeSignatureUtf8(encodeSignatureBase64(encryptSignatureHmacSha256(buildRawSignature(scope, expiryTime)))))).]
    @Test
    public void signatureComputedInOrder()
    {
        final String resourceUri = "test-resource-uri";
        final String deviceKey = "test-device-key";
        final long expiryTime = 101L;

        try (MockedStatic<SignatureHelper> helper = mockStatic(SignatureHelper.class))
        {
            byte[] raw = new byte[] {1};
            byte[] key = new byte[] {2};
            byte[] encrypted = new byte[] {3};
            byte[] base64 = new byte[] {4};
            helper.when(() -> SignatureHelper.buildRawSignature(resourceUri, expiryTime)).thenReturn(raw);
            helper.when(() -> SignatureHelper.decodeDeviceKeyBase64(deviceKey)).thenReturn(key);
            helper.when(() -> SignatureHelper.encryptSignatureHmacSha256(raw, key)).thenAnswer(invocation -> {
                helper.verify(() -> SignatureHelper.buildRawSignature(resourceUri, expiryTime));
                return encrypted;
            });
            helper.when(() -> SignatureHelper.encodeSignatureBase64(encrypted)).thenAnswer(invocation -> {
                helper.verify(() -> SignatureHelper.encryptSignatureHmacSha256(raw, key));
                return base64;
            });
            helper.when(() -> SignatureHelper.encodeSignatureUtf8(base64)).thenAnswer(invocation -> {
                helper.verify(() -> SignatureHelper.encodeSignatureBase64(encrypted));
                return "encoded";
            });
            helper.when(() -> SignatureHelper.encodeSignatureWebSafe("encoded")).thenAnswer(invocation -> {
                helper.verify(() -> SignatureHelper.encodeSignatureUtf8(base64));
                return "signature";
            });

            new Signature(resourceUri, expiryTime, deviceKey);
            helper.verify(() -> SignatureHelper.encodeSignatureWebSafe("encoded"));
        }
    }

    // Tests_SRS_SIGNATURE_11_002: [The device key shall be decoded using Base64 before the signature computation begins, excluding buildRawSignature().]
    // Tests_SRS_SIGNATURE_11_003: [The signature string shall be encoded using charset UTF-8.]
    @Test
    public void deviceKeyDecodedBeforeSignatureComputation()
    {
        final String resourceUri = "test-resource-uri";
        final String deviceKey = "test-device-key";
        final long expiryTime = 101L;

        try (MockedStatic<SignatureHelper> helper = mockStatic(SignatureHelper.class))
        {
            byte[] raw = new byte[] {1};
            byte[] key = new byte[] {2};
            byte[] encrypted = new byte[] {3};
            byte[] base64 = new byte[] {4};
            helper.when(() -> SignatureHelper.buildRawSignature(resourceUri, expiryTime)).thenReturn(raw);
            helper.when(() -> SignatureHelper.decodeDeviceKeyBase64(deviceKey)).thenReturn(key);
            helper.when(() -> SignatureHelper.encryptSignatureHmacSha256(raw, key)).thenAnswer(invocation -> {
                helper.verify(() -> SignatureHelper.decodeDeviceKeyBase64(deviceKey));
                return encrypted;
            });
            helper.when(() -> SignatureHelper.encodeSignatureBase64(encrypted)).thenAnswer(invocation -> {
                helper.verify(() -> SignatureHelper.encryptSignatureHmacSha256(raw, key));
                return base64;
            });
            helper.when(() -> SignatureHelper.encodeSignatureUtf8(base64)).thenAnswer(invocation -> {
                helper.verify(() -> SignatureHelper.encodeSignatureBase64(encrypted));
                return "encoded";
            });
            helper.when(() -> SignatureHelper.encodeSignatureWebSafe("encoded")).thenAnswer(invocation -> {
                helper.verify(() -> SignatureHelper.encodeSignatureUtf8(base64));
                return "signature";
            });

            new Signature(resourceUri, expiryTime, deviceKey);
            helper.verify(() -> SignatureHelper.encodeSignatureWebSafe("encoded"));
        }
    }

    // Tests_SRS_SIGNATURE_11_005: [The function shall return the string representation of the signature.]
    @Test
    public void toStringReturnsCorrectString()
    {
        final String resourceUri = "test-resource-uri";
        final String deviceKey = "test-device-key";
        final long expiryTime = 101L;
        final String sigStr = "test-signature";
        try (MockedStatic<SignatureHelper> helper = mockStatic(SignatureHelper.class))
        {
            helper.when(() -> SignatureHelper.encodeSignatureWebSafe(nullable(String.class))).thenReturn(sigStr);

            Signature sig = new Signature(resourceUri, expiryTime, deviceKey);
            String testSigStr = sig.toString();

            assertThat(testSigStr, is(sigStr));
        }
    }
}
