package com.example.grpc;

import com.example.TestTask;
import io.grpc.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GrpcClient {

    public static final Logger LOGGER = LoggerFactory.getLogger(TestTask.MOD_ID);
    private final MessageSenderGrpc.MessageSenderBlockingStub messageSenderStub;

    public GrpcClient() {
        ManagedChannel channel = Grpc.newChannelBuilder(
                        "localhost:50050",
                        InsecureChannelCredentials.create())
                .build();
        this.messageSenderStub = MessageSenderGrpc.newBlockingStub(channel);
    }

    public boolean sendMessage(String text) {
        try {
            MessageProto.Message request = MessageProto.Message.newBuilder().setText(text).build();
            MessageProto.Response response = messageSenderStub.sendMessage(request);
            return response.getSuccess();
        } catch (StatusRuntimeException e) {
            LOGGER.error(e.getMessage());
        }
        return false;
    }
}