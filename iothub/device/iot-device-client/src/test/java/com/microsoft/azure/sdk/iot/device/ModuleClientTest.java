/*
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.device;

import com.microsoft.azure.sdk.iot.device.auth.IotHubAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.auth.IotHubSSLContext;
import com.microsoft.azure.sdk.iot.device.edge.DirectMethodRequest;
import com.microsoft.azure.sdk.iot.device.edge.DirectMethodResponse;
import com.microsoft.azure.sdk.iot.device.edge.HttpsHsmTrustBundleProvider;
import com.microsoft.azure.sdk.iot.device.exceptions.IotHubClientException;
import com.microsoft.azure.sdk.iot.device.hsm.HttpHsmSignatureProvider;
import com.microsoft.azure.sdk.iot.device.hsm.IotHubSasTokenHsmAuthenticationProvider;
import com.microsoft.azure.sdk.iot.device.hsm.UnixDomainSocketChannel;
import com.microsoft.azure.sdk.iot.device.transport.TransportException;
import com.microsoft.azure.sdk.iot.device.transport.https.HttpsTransportManager;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.test.TestReflection;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for ModuleClient.java
 * Methods:
 * Lines:
 */
public class ModuleClientTest
{
    private final HttpsHsmTrustBundleProvider mockedHttpsHsmTrustBundleProvider = mock(HttpsHsmTrustBundleProvider.class);
    private MockedConstruction<IotHubConnectionString> constructedIotHubConnectionString;
    private final List<List<?>> argumentsIotHubConnectionString = new ArrayList<>();
    private MockedConstruction<ClientConfiguration> constructedClientConfiguration;
    private final List<List<?>> argumentsClientConfiguration = new ArrayList<>();
    private MockedConstruction<DeviceIO> constructedDeviceIO;
    private final List<List<?>> argumentsDeviceIO = new ArrayList<>();
    private MockedConstruction<HttpHsmSignatureProvider> constructedHttpHsmSignatureProvider;
    private final List<List<?>> argumentsHttpHsmSignatureProvider = new ArrayList<>();
    private MockedConstruction<HttpsHsmTrustBundleProvider> constructedHttpsHsmTrustBundleProvider;
    private final List<List<?>> argumentsHttpsHsmTrustBundleProvider = new ArrayList<>();
    private MockedConstruction<HttpsTransportManager> constructedHttpsTransportManager;
    private final List<List<?>> argumentsHttpsTransportManager = new ArrayList<>();
    private MockedStatic<IotHubSSLContext> staticIotHubSSLContext;
    private MockedStatic<IotHubSasTokenHsmAuthenticationProvider> staticIotHubSasTokenHsmAuthenticationProvider;
    @org.junit.Rule
    public uk.org.webcompere.systemstubs.rules.EnvironmentVariablesRule environment =
        new uk.org.webcompere.systemstubs.rules.EnvironmentVariablesRule();

    private void setEnvironment(Map<String, String> values)
    {
        new java.util.HashSet<>(System.getenv().keySet()).forEach(key -> environment.set(key, null));
        values.forEach((key, value) -> { if (value != null) environment.set(key, value); });
    }

    @Before
    public void setUpMockito() throws Exception
    {
        constructedIotHubConnectionString = mockConstruction(IotHubConnectionString.class, withSettings().defaultAnswer(delegatesTo(mockedIotHubConnectionString)), (mock, context) -> argumentsIotHubConnectionString.add(context.arguments()));
        constructedClientConfiguration = mockConstruction(ClientConfiguration.class, withSettings().defaultAnswer(delegatesTo(mockedClientConfiguration)), (mock, context) -> argumentsClientConfiguration.add(context.arguments()));
        constructedDeviceIO = mockConstruction(DeviceIO.class, withSettings().defaultAnswer(delegatesTo(mockedDeviceIO)), (mock, context) -> argumentsDeviceIO.add(context.arguments()));
        constructedHttpHsmSignatureProvider = mockConstruction(HttpHsmSignatureProvider.class, withSettings().defaultAnswer(delegatesTo(mockedHttpHsmSignatureProvider)), (mock, context) -> argumentsHttpHsmSignatureProvider.add(context.arguments()));
        constructedHttpsHsmTrustBundleProvider = mockConstruction(HttpsHsmTrustBundleProvider.class, withSettings().defaultAnswer(delegatesTo(mockedHttpsHsmTrustBundleProvider)), (mock, context) -> argumentsHttpsHsmTrustBundleProvider.add(context.arguments()));
        constructedHttpsTransportManager = mockConstruction(HttpsTransportManager.class, withSettings().defaultAnswer(delegatesTo(mockedHttpsTransportManager)), (mock, context) -> argumentsHttpsTransportManager.add(context.arguments()));
        staticIotHubSSLContext = mockStatic(IotHubSSLContext.class);
        staticIotHubSasTokenHsmAuthenticationProvider = mockStatic(IotHubSasTokenHsmAuthenticationProvider.class);
    }

    @After
    public void tearDownMockito()
    {
        staticIotHubSasTokenHsmAuthenticationProvider.closeOnDemand();
        staticIotHubSSLContext.closeOnDemand();
        constructedHttpsTransportManager.closeOnDemand();
        constructedHttpsHsmTrustBundleProvider.closeOnDemand();
        constructedHttpHsmSignatureProvider.closeOnDemand();
        constructedDeviceIO.closeOnDemand();
        constructedClientConfiguration.closeOnDemand();
        constructedIotHubConnectionString.closeOnDemand();
    }

    ClientConfiguration mockedClientConfiguration = mock(ClientConfiguration.class);

    IotHubConnectionString mockedIotHubConnectionString = mock(IotHubConnectionString.class);

    Message mockedMessage = mock(Message.class);

    MessageSentCallback mockedMessageSentCallback = mock(MessageSentCallback.class);

    DeviceIO mockedDeviceIO = mock(DeviceIO.class);

    MessageCallback mockedMessageCallback = mock(MessageCallback.class);

    HttpHsmSignatureProvider mockedHttpHsmSignatureProvider = mock(HttpHsmSignatureProvider.class);

    IotHubAuthenticationProvider mockedIotHubAuthenticationProvider = mock(IotHubAuthenticationProvider.class);

    IotHubSasTokenHsmAuthenticationProvider mockedModuleAuthenticationWithHsm = mock(IotHubSasTokenHsmAuthenticationProvider.class);

    URL mockedURL = mock(URL.class);

    DirectMethodResponse mockedDirectMethodResponse = mock(DirectMethodResponse.class);

    DirectMethodRequest mockedDirectMethodRequest = mock(DirectMethodRequest.class);

    HttpsTransportManager mockedHttpsTransportManager = mock(HttpsTransportManager.class);

    IotHubSSLContext mockIotHubSSLContext = mock(IotHubSSLContext.class);

    UnixDomainSocketChannel mockedUnixDomainSocketChannel = mock(UnixDomainSocketChannel.class);

    private void baseExpectations() throws URISyntaxException
    {
        when(mockedIotHubConnectionString.getModuleId()).thenReturn("someModuleId");
        when(mockedClientConfiguration.getModuleId()).thenReturn("someModuleId");
    }

    //Tests_SRS_MODULECLIENT_34_004: [If the provided connection string does not contain a module id, this function shall throw an IllegalArgumentException.]
    @Test
    public void constructorRequiresModuleId() throws URISyntaxException
    {
        //arrange
        final String connectionString = "some connection string";
        when(mockedIotHubConnectionString.getModuleId()).thenReturn(null);

        //act
        assertThrows(IllegalArgumentException.class,
            () -> new ModuleClient(connectionString, IotHubClientProtocol.AMQPS));

        assertEquals(1, argumentsIotHubConnectionString.size());
        assertEquals(connectionString, argumentsIotHubConnectionString.get(0).get(0));
    }

    //Tests_SRS_MODULECLIENT_34_007: [If the provided protocol is not MQTT, AMQPS, MQTT_WS, or AMQPS_WS, this function shall throw an UnsupportedOperationException.]
    @Test
    public void constructorThrowsForHTTP() throws URISyntaxException
    {
        //arrange
        final String connectionString = "some connection string";
        when(mockedIotHubConnectionString.getModuleId()).thenReturn("module");

        //act
        assertThrows(UnsupportedOperationException.class,
            () -> new ModuleClient(connectionString, IotHubClientProtocol.HTTPS));

        assertEquals(1, argumentsIotHubConnectionString.size());
        assertEquals(connectionString, argumentsIotHubConnectionString.get(0).get(0));
    }

    @Test
    public void constructorFromEnvironmentWithModelIdSuccess() throws URISyntaxException, IOException, IotHubClientException
    {

        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        final String expectedEdgeHubConnectionString = null;
        final String expectedIotHubConnectionString = "testConnectionString";
        final ClientOptions clientOptions = ClientOptions.builder().modelId("testModelId").build();

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "EdgehubConnectionstringVariableName").toString(), expectedEdgeHubConnectionString);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IothubConnectionstringVariableName").toString(), expectedIotHubConnectionString);

        //assert
        setEnvironment(mockedSystemVariables);
        when(mockedClientConfiguration.getModuleId()).thenReturn("someModuleId");

        // act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol, clientOptions);
        verify(mockedClientConfiguration, atLeastOnce()).getModuleId();
        ClientOptions actualOptions = (ClientOptions) argumentsClientConfiguration.get(0).get(2);
        assertEquals(clientOptions.getModelId(), actualOptions.getModelId());
        assertEquals(protocol, argumentsClientConfiguration.get(0).get(1));
        assertEquals(expectedIotHubConnectionString, argumentsIotHubConnectionString.get(0).get(0));
    }

    //Tests_SRS_MODULECLIENT_34_006: [This function shall invoke the super constructor.]
    @Test
    public void constructorCallsSuper() throws URISyntaxException
    {
        //arrange
        final String connectionString = "some connection string";
        when(mockedIotHubConnectionString.getModuleId()).thenReturn("some module");
        when(mockedIotHubConnectionString.isUsingX509()).thenReturn(false);

        //act
        assertThrows(IllegalArgumentException.class,
            () -> new ModuleClient(connectionString, IotHubClientProtocol.AMQPS));
        when(mockedClientConfiguration.getModuleId()).thenReturn("some module");
        ModuleClient client = new ModuleClient(connectionString, IotHubClientProtocol.AMQPS);

        //assert
        assertNotNull(client.getConfig());
        assertNotNull(TestReflection.getField(client, "deviceIO"));

        assertEquals(2, argumentsIotHubConnectionString.size());
        assertEquals(connectionString, argumentsIotHubConnectionString.get(0).get(0));
    }

    @Test
    public void constructorWithModelIdSuccess() throws URISyntaxException {
        // arrange
        final String connString =
                "TestConnectionString";
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS_WS;

        when(mockedClientConfiguration.getModuleId()).thenReturn("some module id");

        // act
        new ModuleClient(connString, protocol, null);

        assertEquals(1, argumentsIotHubConnectionString.size());
        assertEquals(connString, argumentsIotHubConnectionString.get(0).get(0));

        verify(mockedClientConfiguration, atLeastOnce()).getModuleId();
    }

    //Tests_SRS_MODULECLIENT_34_001: [If the provided outputName is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void sendEventAsyncWithOutputThrowsForEmptyOutputName() throws URISyntaxException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("some connection string", IotHubClientProtocol.MQTT);

        //act
        client.sendEventAsync(mockedMessage, mockedMessageSentCallback, new Object(), "");
    }

    //Tests_SRS_MODULECLIENT_34_001: [If the provided outputName is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void sendEventAsyncWithOutputThrowsForNullOutputName() throws URISyntaxException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("some connection string", IotHubClientProtocol.MQTT);

        //act
        client.sendEventAsync(mockedMessage, mockedMessageSentCallback, new Object(), null);
    }

    //Tests_SRS_MODULECLIENT_34_002: [This function shall set the provided message with the provided outputName, device id, and module id properties.]
    //Tests_SRS_MODULECLIENT_34_003: [This function shall invoke super.sendEventAsync(message, callback, callbackContext).]
    @Test
    public void sendEventAsyncToOutputSuccess() throws URISyntaxException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("some connection string", IotHubClientProtocol.MQTT);
        final String expectedOutputName = "some output name";
        TestReflection.setField(client, "config", mockedClientConfiguration);

        //act
        client.sendEventAsync(mockedMessage, mockedMessageSentCallback, new Object(), expectedOutputName);

        //assert
        verify(mockedMessage).setOutputName(expectedOutputName);
        verify(mockedDeviceIO).sendEventAsync(eq(mockedMessage), eq(mockedMessageSentCallback), any(), nullable(String.class));
    }

    //Tests_SRS_MODULECLIENT_34_040: [This function shall set the message's connection moduleId to the config's saved module id.]
    //Tests_SRS_MODULECLIENT_34_041: [This function shall invoke super.sendEventAsync(message, callback, callbackContext).]
    @Test
    public void sendEventAsyncSuccess() throws URISyntaxException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("some connection string", IotHubClientProtocol.MQTT);
        final String expectedDeviceId = "1234";
        final String expectedModuleId = "5678";
        TestReflection.setField(client, "config", mockedClientConfiguration);

        when(mockedClientConfiguration.getDeviceId()).thenReturn(expectedDeviceId);
        when(mockedClientConfiguration.getModuleId()).thenReturn(expectedModuleId);

        //act
        client.sendEventAsync(mockedMessage, mockedMessageSentCallback, new Object());

        //assert
        verify(mockedMessage).setConnectionDeviceId(expectedDeviceId);
        verify(mockedMessage).setConnectionModuleId(expectedModuleId);
        verify(mockedDeviceIO).sendEventAsync(eq(mockedMessage), eq(mockedMessageSentCallback), any(), eq(expectedDeviceId));
    }

    //Tests_SRS_MODULECLIENT_34_010: [If the provided callback is null and the provided context is not null, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void setMessageCallbackWithInputThrowsForNullCallbackWithoutNullContext() throws URISyntaxException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("some connection string", IotHubClientProtocol.AMQPS_WS);

        //act
        client.setMessageCallback("validInputName", null, new Object());
    }

    //Tests_SRS_MODULECLIENT_34_011: [If the provided inputName is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void setMessageCallbackWithInputThrowsForNullInputName() throws URISyntaxException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("some connection string", IotHubClientProtocol.AMQPS_WS);

        //act
        client.setMessageCallback(null, mockedMessageCallback, new Object());
    }

    //Tests_SRS_MODULECLIENT_34_011: [If the provided inputName is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void setMessageCallbackWithInputThrowsForEmptyInputName() throws URISyntaxException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("some connection string", IotHubClientProtocol.AMQPS_WS);

        //act
        client.setMessageCallback("", mockedMessageCallback, new Object());
    }

    //Tests_SRS_MODULECLIENT_34_012: [This function shall save the provided callback with context in config tied to the provided inputName.]
    @Test
    public void setMessageCallbackWithInputSavesInConfig() throws URISyntaxException
    {
        //arrange
        baseExpectations();
        final String expectedInputName = "someInputNameString";
        ModuleClient client = new ModuleClient("some connection string", IotHubClientProtocol.AMQPS_WS);

        //act
        client.setMessageCallback(expectedInputName, mockedMessageCallback, new Object());

        //assert
        verify(mockedClientConfiguration).setMessageCallback(eq(expectedInputName), eq(mockedMessageCallback), any());
    }

    //Tests_SRS_MODULECLIENT_34_014: [This function shall check for environment variables for edgedUri, deviceId, moduleId,
            // hostname, authScheme, gatewayHostname, and generationId. If any of these other than gatewayHostname is missing,
            // this function shall throw a ModuleClientException.]
    @Test (expected = IllegalStateException.class)
    public void createFromEnvironmentChecksForHostname() throws IotHubClientException, IOException
    {

        //arrange
        IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        String expectedIotEdgedUri = "someUri";
        String expectedApiVersion = "1.1.1";
        String expectedHostname = null;
        String expectedGatewayHostname = "someGatewayHostname";
        String expectedDeviceId = "1234";
        String expectedModuleId = "5678";
        String expectedGenerationId = "gen1";
        String expectedAuthScheme = TestReflection.getField(ModuleClient.class, "SasTokenAuthScheme");

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotHubHostnameVariableName").toString(), expectedHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "DeviceIdVariableName").toString(), expectedDeviceId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleIdVariableName").toString(), expectedModuleId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "AuthSchemeVariableName").toString(), expectedAuthScheme);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleGenerationIdVariableName").toString(), expectedGenerationId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "GatewayHostnameVariableName").toString(), expectedGatewayHostname);
        setEnvironment(mockedSystemVariables);

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);
    }

    //Tests_SRS_MODULECLIENT_34_014: [This function shall check for environment variables for edgedUri, deviceId, moduleId,
            // hostname, authScheme, gatewayHostname, and generationId. If any of these other than gatewayHostname is missing,
            // this function shall throw a ModuleClientException.]
    @Test (expected = IllegalStateException.class)
    public void createFromEnvironmentChecksForDeviceId() throws IotHubClientException, IOException
    {

        //arrange
        IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        String expectedIotEdgedUri = "someUri";
        String expectedApiVersion = "1.1.1";
        String expectedHostname = "someHostname";
        String expectedGatewayHostname = "someGatewayHostname";
        String expectedDeviceId = null;
        String expectedModuleId = "5678";
        String expectedGenerationId = "gen1";
        String expectedAuthScheme = TestReflection.getField(ModuleClient.class, "SasTokenAuthScheme");

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotHubHostnameVariableName").toString(), expectedHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "DeviceIdVariableName").toString(), expectedDeviceId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleIdVariableName").toString(), expectedModuleId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "AuthSchemeVariableName").toString(), expectedAuthScheme);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleGenerationIdVariableName").toString(), expectedGenerationId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "GatewayHostnameVariableName").toString(), expectedGatewayHostname);
        setEnvironment(mockedSystemVariables);

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);
    }

    //Tests_SRS_MODULECLIENT_34_014: [This function shall check for environment variables for edgedUri, deviceId, moduleId,
            // hostname, authScheme, gatewayHostname, and generationId. If any of these other than gatewayHostname is missing,
            // this function shall throw a ModuleClientException.]
    @Test (expected = IllegalStateException.class)
    public void createFromEnvironmentChecksForModuleId() throws IotHubClientException, IOException
    {

        //arrange
        IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        String expectedIotEdgedUri = "someUri";
        String expectedApiVersion = "1.1.1";
        String expectedHostname = "someHostname";
        String expectedGatewayHostname = "someGatewayHostname";
        String expectedDeviceId = "1234";
        String expectedModuleId = null;
        String expectedGenerationId = "gen1";
        String expectedAuthScheme = TestReflection.getField(ModuleClient.class, "SasTokenAuthScheme");

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotHubHostnameVariableName").toString(), expectedHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "DeviceIdVariableName").toString(), expectedDeviceId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleIdVariableName").toString(), expectedModuleId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "AuthSchemeVariableName").toString(), expectedAuthScheme);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleGenerationIdVariableName").toString(), expectedGenerationId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "GatewayHostnameVariableName").toString(), expectedGatewayHostname);
        setEnvironment(mockedSystemVariables);

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);
    }

    //Tests_SRS_MODULECLIENT_34_014: [This function shall check for environment variables for edgedUri, deviceId, moduleId,
            // hostname, authScheme, gatewayHostname, and generationId. If any of these other than gatewayHostname is missing,
            // this function shall throw a ModuleClientException.]
    @Test (expected = IllegalStateException.class)
    public void createFromEnvironmentChecksForAuthScheme() throws IotHubClientException, IOException
    {

        //arrange
        IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        String expectedIotEdgedUri = "someUri";
        String expectedApiVersion = "1.1.1";
        String expectedHostname = "someHostname";
        String expectedGatewayHostname = "someGatewayHostname";
        String expectedDeviceId = "1234";
        String expectedModuleId = "5678";
        String expectedGenerationId = "gen1";
        String expectedAuthScheme = null;

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotHubHostnameVariableName").toString(), expectedHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "DeviceIdVariableName").toString(), expectedDeviceId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleIdVariableName").toString(), expectedModuleId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "AuthSchemeVariableName").toString(), expectedAuthScheme);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleGenerationIdVariableName").toString(), expectedGenerationId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "GatewayHostnameVariableName").toString(), expectedGatewayHostname);
        setEnvironment(mockedSystemVariables);

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);
    }

    //Tests_SRS_MODULECLIENT_34_030: [If the auth scheme environment variable is not "SasToken", this function shall throw a moduleClientException.]
    @Test (expected = IllegalStateException.class)
    public void createFromEnvironmentChecksForAuthSchemeToBeSasToken() throws IotHubClientException, IOException
    {

        //arrange
        IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        String expectedIotEdgedUri = "someUri";
        String expectedApiVersion = "1.1.1";
        String expectedHostname = "someHostname";
        String expectedGatewayHostname = "someGatewayHostname";
        String expectedDeviceId = "1234";
        String expectedModuleId = "5678";
        String expectedAuthScheme = "not sas token auth";

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotHubHostnameVariableName").toString(), expectedHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "DeviceIdVariableName").toString(), expectedDeviceId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleIdVariableName").toString(), expectedModuleId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "AuthSchemeVariableName").toString(), expectedAuthScheme);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "GatewayHostnameVariableName").toString(), expectedGatewayHostname);
        setEnvironment(mockedSystemVariables);

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);
    }

    //Tests_SRS_MODULECLIENT_34_017: [This function shall create an authentication provider using the created
    // signature provider, and the environment variables for deviceid, moduleid, hostname, gatewayhostname,
    // and the default time for tokens to live and the default sas token buffer time.]
    //Tests_SRS_MODULECLIENT_34_018: [This function shall return a new ModuleClient instance built from the created authentication provider and the provided protocol.]
    //Tests_SRS_MODULECLIENT_34_032: [This function shall retrieve the trust bundle from the hsm and set them in the module client.]
    @Test
    public void signatureProvider() throws IotHubClientException, IOException, NoSuchAlgorithmException, IOException, TransportException, URISyntaxException
    {
        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        final String expectedIotEdgedUri = "someUri";
        final String expectedApiVersion = TestReflection.getField(ModuleClient.class, "DEFAULT_API_VERSION");
        final String expectedGenerationId = "gen1";
        final String expectedHostname = "someHostname";
        final String expectedGatewayHostname = "someGatewayHostname";
        final String expectedDeviceId = "1234";
        final String expectedModuleId = "5678";
        String expectedAuthScheme = TestReflection.getField(ModuleClient.class, "SasTokenAuthScheme");
        final String expectedTrustedCerts = "some string of trusted certs";

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotHubHostnameVariableName").toString(), expectedHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "DeviceIdVariableName").toString(), expectedDeviceId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleIdVariableName").toString(), expectedModuleId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "AuthSchemeVariableName").toString(), expectedAuthScheme);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleGenerationIdVariableName").toString(), expectedGenerationId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "GatewayHostnameVariableName").toString(), expectedGatewayHostname);

        setEnvironment(mockedSystemVariables);
        staticIotHubSasTokenHsmAuthenticationProvider.when(() -> IotHubSasTokenHsmAuthenticationProvider.create(any(HttpHsmSignatureProvider.class), eq(expectedDeviceId), eq(expectedModuleId), eq(expectedHostname), eq(expectedGatewayHostname), eq(expectedGenerationId), anyInt(), anyInt(), (SSLContext) any())).thenReturn(mockedModuleAuthenticationWithHsm);
        when(mockedHttpsHsmTrustBundleProvider.getTrustBundleCerts(expectedIotEdgedUri, expectedApiVersion, mockedUnixDomainSocketChannel)).thenReturn(expectedTrustedCerts);

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);

        assertEquals(1, argumentsHttpsHsmTrustBundleProvider.size());
        assertEquals(1, argumentsHttpHsmSignatureProvider.size());
        assertEquals(expectedIotEdgedUri, argumentsHttpHsmSignatureProvider.get(0).get(0));
        assertEquals(expectedApiVersion, argumentsHttpHsmSignatureProvider.get(0).get(1));
        assertEquals(mockedUnixDomainSocketChannel, argumentsHttpHsmSignatureProvider.get(0).get(2));
        staticIotHubSasTokenHsmAuthenticationProvider.verify(() ->
            IotHubSasTokenHsmAuthenticationProvider.create(
                eq(constructedHttpHsmSignatureProvider.constructed().get(0)),
                eq(expectedDeviceId), eq(expectedModuleId), eq(expectedHostname),
                eq(expectedGatewayHostname), eq(expectedGenerationId), anyInt(), anyInt(), nullable(SSLContext.class)));
        assertEquals(mockedModuleAuthenticationWithHsm, argumentsClientConfiguration.get(0).get(0));
        assertEquals(protocol, argumentsClientConfiguration.get(0).get(1));
        assertEquals(1, argumentsClientConfiguration.size());
        assertEquals(1, argumentsDeviceIO.size());

        verify(mockedHttpsHsmTrustBundleProvider, atLeastOnce()).getTrustBundleCerts(expectedIotEdgedUri, expectedApiVersion, mockedUnixDomainSocketChannel);
    }

    //Tests_SRS_MODULECLIENT_34_014: [This function shall check for environment variables for edgedUri, deviceId, moduleId,
            // hostname, authScheme, gatewayHostname, and generationId. If any of these other than gatewayHostname is missing,
            // this function shall throw a ModuleClientException.]
    @Test (expected = IllegalStateException.class)
    public void createFromEnvironmentChecksForEdgedUri() throws IotHubClientException, IOException
    {

        //arrange
        IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        String expectedIotEdgedUri = null;
        String expectedApiVersion = "1.1.1";
        String expectedHostname = "someHostname";
        String expectedGatewayHostname = "someGatewayHostname";
        String expectedDeviceId = "1234";
        String expectedModuleId = "5678";
        String expectedGenerationId = "gen1";
        String expectedAuthScheme = TestReflection.getField(ModuleClient.class, "SasTokenAuthScheme");

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotHubHostnameVariableName").toString(), expectedHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "DeviceIdVariableName").toString(), expectedDeviceId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleIdVariableName").toString(), expectedModuleId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "AuthSchemeVariableName").toString(), expectedAuthScheme);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleGenerationIdVariableName").toString(), expectedGenerationId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "GatewayHostnameVariableName").toString(), expectedGatewayHostname);
        setEnvironment(mockedSystemVariables);

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);
    }

    //Tests_SRS_MODULECLIENT_34_014: [This function shall check for environment variables for edgedUri, deviceId, moduleId,
    // hostname, authScheme, gatewayHostname, and generationId. If any of these other than gatewayHostname is missing,
    // this function shall throw a ModuleClientException.]
    @Test (expected = IllegalStateException.class)
    public void createFromEnvironmentChecksForGenerationId() throws IotHubClientException, IOException
    {

        //arrange
        IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        String expectedIotEdgedUri = null;
        String expectedApiVersion = "1.1.1";
        String expectedHostname = "someHostname";
        String expectedGatewayHostname = "someGatewayHostname";
        String expectedDeviceId = "1234";
        String expectedModuleId = "5678";
        String expectedAuthScheme = TestReflection.getField(ModuleClient.class, "SasTokenAuthScheme");

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotHubHostnameVariableName").toString(), expectedHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "DeviceIdVariableName").toString(), expectedDeviceId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleIdVariableName").toString(), expectedModuleId);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "AuthSchemeVariableName").toString(), expectedAuthScheme);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IotEdgedUriVariableName").toString(), expectedIotEdgedUri);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "GatewayHostnameVariableName").toString(), expectedGatewayHostname);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "ModuleGenerationIdVariableName").toString(), null);
        setEnvironment(mockedSystemVariables);

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);
    }

    //Tests_SRS_MODULECLIENT_34_013: [This function shall check for a saved edgehub connection string.]
    //Tests_SRS_MODULECLIENT_34_020: [If an edgehub or iothub connection string is present, this function shall create a module client instance using that connection string and the provided protocol.]
    //Tests_SRS_MODULECLIENT_34_031: [If an alternative default trusted cert is saved in the environment
    // variables, this function shall set that trusted cert in the created module client.]
    @Test
    public void createFromEnvironmentChecksForEnvVarOfEdgeHub() throws IotHubClientException, IOException, URISyntaxException, CertificateException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, IOException
    {

        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        final String expectedEdgeHubConnectionString = "edgehubConnString";
        final String expectedIotHubConnectionString = "iothubConnString";
        final String expectedTrustedCert = "some trusted cert";

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "EdgehubConnectionstringVariableName").toString(), expectedEdgeHubConnectionString);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IothubConnectionstringVariableName").toString(), expectedIotHubConnectionString);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "EdgeCaCertificateFileVariableName").toString(), expectedTrustedCert);

        //assert
        setEnvironment(mockedSystemVariables);
        when(mockedClientConfiguration.getModuleId()).thenReturn("someModuleId");

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);

        //assert
        staticIotHubSSLContext.verify(() -> IotHubSSLContext.getSSLContextFromFile(expectedTrustedCert), times(1));

        assertEquals(1, argumentsIotHubConnectionString.size());
        assertEquals(expectedEdgeHubConnectionString, argumentsIotHubConnectionString.get(0).get(0));

        verify(mockedClientConfiguration, atLeastOnce()).getModuleId();
    }

    //Tests_SRS_MODULECLIENT_34_019: [If no edgehub connection string is present, this function shall check for a saved iothub connection string.]
    //Tests_SRS_MODULECLIENT_34_020: [If an edgehub or iothub connection string is present, this function shall create a module client instance using that connection string and the provided protocol.]
    @Test
    public void createFromEnvironmentChecksForEnvVarOfIotHub() throws IotHubClientException, IOException, URISyntaxException
    {

        //arrange
        final IotHubClientProtocol protocol = IotHubClientProtocol.AMQPS;
        final String expectedEdgeHubConnectionString = null;
        final String expectedIotHubConnectionString = "HostName=hub.azure-devices.net;DeviceId=device;ModuleId=module;SharedAccessKey=ecI+YlN6YFCACtVXaPM73/z/Pradyfh4IbtHusg4zEbE=";

        final Map<String, String> mockedSystemVariables = new HashMap<>();
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "EdgehubConnectionstringVariableName").toString(), expectedEdgeHubConnectionString);
        mockedSystemVariables.put(TestReflection.getField(ModuleClient.class, "IothubConnectionstringVariableName").toString(), expectedIotHubConnectionString);

        //assert
        setEnvironment(mockedSystemVariables);
        when(mockedClientConfiguration.getModuleId()).thenReturn("someModuleId");

        //act
        ModuleClient.createFromEnvironment(mockedUnixDomainSocketChannel, protocol);

        assertEquals(1, argumentsIotHubConnectionString.size());
        assertEquals(expectedIotHubConnectionString, argumentsIotHubConnectionString.get(0).get(0));

        verify(mockedClientConfiguration, atLeastOnce()).getModuleId();
    }

    //Tests_SRS_MODULECLIENT_34_033: [This function shall create an HttpsTransportManager and use it to invoke the method on the device.]
    @Test
    public void invokeMethodOnDeviceSuccess() throws URISyntaxException, IOException, TransportException, IotHubClientException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);
        final String expectedDeviceId = "someDevice";

        when(mockedHttpsTransportManager.invokeMethod(mockedDirectMethodRequest, expectedDeviceId, "")).thenReturn(mockedDirectMethodResponse);

        //act
        DirectMethodResponse actualResult = client.invokeMethod(expectedDeviceId, mockedDirectMethodRequest);

        //assert
        assertEquals(mockedDirectMethodResponse, actualResult);
        verify(mockedHttpsTransportManager).invokeMethod(mockedDirectMethodRequest, expectedDeviceId, "");

        assertEquals(1, argumentsHttpsTransportManager.size());
    }

    //Tests_SRS_MODULECLIENT_34_034: [If this function encounters an exception, it shall throw a moduleClientException with that exception nested.]
    @Test
    public void invokeMethodOnDeviceWrapsExceptions() throws URISyntaxException, IOException, TransportException, IotHubClientException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);
        final String expectedDeviceId = "someDevice";

        IOException cause = new IOException();
        doThrow(cause).when(mockedHttpsTransportManager).invokeMethod(mockedDirectMethodRequest, expectedDeviceId, "");

        //act
        IotHubClientException exception = assertThrows(IotHubClientException.class,
            () -> client.invokeMethod(expectedDeviceId, mockedDirectMethodRequest));

        assertSame(cause, exception.getCause());
        verify(mockedHttpsTransportManager).invokeMethod(mockedDirectMethodRequest, expectedDeviceId, "");
        assertEquals(1, argumentsHttpsTransportManager.size());
    }

    //Tests_SRS_MODULECLIENT_34_035: [This function shall create an HttpsTransportManager and use it to invoke the method on the module.]
    @Test
    public void invokeMethodOnModuleSuccess() throws URISyntaxException, IOException, TransportException, IotHubClientException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);
        final String expectedDeviceId = "someDevice";
        final String expectedModuleId = "someModule";

        when(mockedHttpsTransportManager.invokeMethod(mockedDirectMethodRequest, expectedDeviceId, expectedModuleId)).thenReturn(mockedDirectMethodResponse);

        //act
        DirectMethodResponse actualResult = client.invokeMethod(expectedDeviceId, expectedModuleId, mockedDirectMethodRequest);

        //assert
        assertEquals(mockedDirectMethodResponse, actualResult);
        verify(mockedHttpsTransportManager).invokeMethod(mockedDirectMethodRequest, expectedDeviceId, expectedModuleId);

        assertEquals(1, argumentsHttpsTransportManager.size());
    }

    //Tests_SRS_MODULECLIENT_34_036: [If this function encounters an exception, it shall throw a moduleClientException with that exception nested.]
    @Test
    public void invokeMethodOnModuleWrapsExceptions() throws URISyntaxException, IOException, TransportException, IotHubClientException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);
        final String expectedDeviceId = "someDevice";
        final String expectedModuleId = "someModule";

        IOException cause = new IOException();
        doThrow(cause).when(mockedHttpsTransportManager).invokeMethod(mockedDirectMethodRequest, expectedDeviceId, expectedModuleId);

        //act
        IotHubClientException exception = assertThrows(IotHubClientException.class,
            () -> client.invokeMethod(expectedDeviceId, expectedModuleId, mockedDirectMethodRequest));

        assertSame(cause, exception.getCause());
        verify(mockedHttpsTransportManager).invokeMethod(mockedDirectMethodRequest, expectedDeviceId, expectedModuleId);
        assertEquals(1, argumentsHttpsTransportManager.size());
    }

    //Tests_SRS_MODULECLIENT_34_037: [If the provided deviceId is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void invokeMethodOnDeviceThrowsForNullDeviceId() throws URISyntaxException, IotHubClientException, IOException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);

        //act
        client.invokeMethod(null, mockedDirectMethodRequest);
    }

    //Tests_SRS_MODULECLIENT_34_037: [If the provided deviceId is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void invokeMethodOnDeviceThrowsForEmptyDeviceId() throws URISyntaxException, IotHubClientException, IOException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);

        //act
        client.invokeMethod("", mockedDirectMethodRequest);
    }

    //Tests_SRS_MODULECLIENT_34_038: [If the provided deviceId is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void invokeMethodOnModuleThrowsForNullDeviceId() throws URISyntaxException, IotHubClientException, IOException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);

        //act
        client.invokeMethod(null, "someValidModule", mockedDirectMethodRequest);
    }

    //Tests_SRS_MODULECLIENT_34_038: [If the provided deviceId is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void invokeMethodOnModuleThrowsForEmptyDeviceId() throws URISyntaxException, IotHubClientException, IOException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);

        //act
        client.invokeMethod("", "someValidModule", mockedDirectMethodRequest);
    }

    //Tests_SRS_MODULECLIENT_34_039: [If the provided deviceId is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void invokeMethodOnModuleThrowsForNullModuleId() throws URISyntaxException, IotHubClientException, IOException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);

        //act
        client.invokeMethod("someValidDevice", null, mockedDirectMethodRequest);
    }

    //Tests_SRS_MODULECLIENT_34_039: [If the provided deviceId is null or empty, this function shall throw an IllegalArgumentException.]
    @Test (expected = IllegalArgumentException.class)
    public void invokeMethodOnModuleThrowsForEmptyModuleId() throws URISyntaxException, IotHubClientException, IOException
    {
        //arrange
        baseExpectations();
        ModuleClient client = new ModuleClient("connection string", IotHubClientProtocol.AMQPS);

        //act
        client.invokeMethod("someValidDevice", "", mockedDirectMethodRequest);
    }
}
