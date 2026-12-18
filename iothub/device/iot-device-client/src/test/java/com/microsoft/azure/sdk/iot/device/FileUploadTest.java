package com.microsoft.azure.sdk.iot.device;

import com.microsoft.azure.sdk.iot.device.transport.IotHubTransportMessage;
import com.microsoft.azure.sdk.iot.device.transport.https.HttpsMethod;
import com.microsoft.azure.sdk.iot.device.transport.https.HttpsResponse;
import com.microsoft.azure.sdk.iot.device.transport.https.HttpsTransportManager;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedConstruction;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.test.TestReflection;

import java.io.IOException;

public class FileUploadTest
{
    private MockedConstruction<IotHubTransportMessage> constructedIotHubTransportMessage;
    private final List<List<?>> argumentsIotHubTransportMessage = new ArrayList<>();
    private MockedConstruction<FileUploadSasUriResponse> constructedFileUploadSasUriResponse;
    private final List<List<?>> argumentsFileUploadSasUriResponse = new ArrayList<>();

    @Before
    public void setUpMockito() throws Exception
    {
        constructedIotHubTransportMessage = mockConstruction(IotHubTransportMessage.class, withSettings().defaultAnswer(delegatesTo(mockIotHubTransportMessage)), (mock, context) -> argumentsIotHubTransportMessage.add(context.arguments()));
        constructedFileUploadSasUriResponse = mockConstruction(FileUploadSasUriResponse.class, withSettings().defaultAnswer(delegatesTo(mockFileUploadSasUriResponse)), (mock, context) -> argumentsFileUploadSasUriResponse.add(context.arguments()));
    }

    @After
    public void tearDownMockito()
    {
        constructedFileUploadSasUriResponse.closeOnDemand();
        constructedIotHubTransportMessage.closeOnDemand();
    }

    HttpsTransportManager mockHttpsTransportManager = mock(HttpsTransportManager.class);

    FileUploadSasUriRequest mockFileUploadSasUriRequest = mock(FileUploadSasUriRequest.class);

    IotHubTransportMessage mockIotHubTransportMessage = mock(IotHubTransportMessage.class);

    HttpsResponse mockResponseMessage = mock(HttpsResponse.class);

    FileUploadSasUriResponse mockFileUploadSasUriResponse = mock(FileUploadSasUriResponse.class);

    FileUploadCompletionNotification mockFileUploadCompletionNotification = mock(FileUploadCompletionNotification.class);

    @Test
    public void getFileUploadSasUri() throws IOException
    {
        final String mockJson = "";
        final String mockResponsePayloadString = "some response payload";
        final byte[] mockResponsePayload = mockResponsePayloadString.getBytes();
        when(mockFileUploadSasUriRequest.toJson()).thenReturn(mockJson);

        when(mockHttpsTransportManager.getFileUploadSasUri(any(IotHubTransportMessage.class))).thenReturn(mockResponseMessage);
        when(mockResponseMessage.getBody()).thenReturn(mockResponsePayload);
        when(mockResponseMessage.getStatus()).thenReturn(200);

        FileUpload fileUpload = TestReflection.newInstance(FileUpload.class, mockHttpsTransportManager);

        TestReflection.invoke(fileUpload, "getFileUploadSasUri", mockFileUploadSasUriRequest);

        verify(mockIotHubTransportMessage).setIotHubMethod(HttpsMethod.POST);

        assertEquals(1, argumentsFileUploadSasUriResponse.size());
        assertEquals(1, argumentsIotHubTransportMessage.size());
        assertEquals(mockJson, argumentsIotHubTransportMessage.get(0).get(0));
        assertEquals(mockResponsePayloadString, argumentsFileUploadSasUriResponse.get(0).get(0));

        verify(mockFileUploadSasUriRequest, atLeastOnce()).toJson();
        verify(mockIotHubTransportMessage, atLeastOnce()).setIotHubMethod(HttpsMethod.POST);
        verify(mockHttpsTransportManager, atLeastOnce()).getFileUploadSasUri(constructedIotHubTransportMessage.constructed().get(0));
        verify(mockResponseMessage, atLeastOnce()).getBody();
        verify(mockResponseMessage, atLeastOnce()).getStatus();
    }

    @Test
    public void sendNotification() throws IOException
    {
        final String mockJson = "";
        final String mockResponsePayloadString = "some response payload";
        final byte[] mockResponsePayload = mockResponsePayloadString.getBytes();
        when(mockFileUploadCompletionNotification.toJson()).thenReturn(mockJson);

        when(mockHttpsTransportManager.sendFileUploadNotification(any(IotHubTransportMessage.class))).thenReturn(mockResponseMessage);
        when(mockResponseMessage.getBody()).thenReturn(mockResponsePayload);
        when(mockResponseMessage.getStatus()).thenReturn(200);

        FileUpload fileUpload = TestReflection.newInstance(FileUpload.class, mockHttpsTransportManager);

        TestReflection.invoke(fileUpload, "sendNotification", mockFileUploadCompletionNotification);

        verify(mockIotHubTransportMessage).setIotHubMethod(HttpsMethod.POST);

        assertEquals(1, argumentsIotHubTransportMessage.size());
        assertEquals(mockJson, argumentsIotHubTransportMessage.get(0).get(0));

        verify(mockFileUploadCompletionNotification, atLeastOnce()).toJson();
        verify(mockIotHubTransportMessage, atLeastOnce()).setIotHubMethod(HttpsMethod.POST);
        verify(mockHttpsTransportManager, atLeastOnce()).sendFileUploadNotification(constructedIotHubTransportMessage.constructed().get(0));
        verify(mockResponseMessage, atLeastOnce()).getBody();
        verify(mockResponseMessage, atLeastOnce()).getStatus();
    }

}
