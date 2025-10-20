package com.example.grpc;

import com.example.TestTask;
import com.example.database.entities.Message;
import com.example.database.repo.MessageRepository;
import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GrpcServer {

    private static class MessageSenderGrpcImpl extends MessageSenderGrpc.MessageSenderImplBase {

        private final MessageRepository repository;

        public MessageSenderGrpcImpl(MessageRepository repository) {
            this.repository = repository;
        }

        @Override
        public void sendMessage(MessageProto.Message request, StreamObserver<MessageProto.Response> responseObserver) {
            MessageProto.Response reply = MessageProto.Response.newBuilder().setSuccess(true).build();
            responseObserver.onNext(reply);
            responseObserver.onCompleted();

            Message message = new Message();
            message.setUuid(UUID.randomUUID());
            message.setText(request.getText());

            repository.save(message);
        }
    }

    public static final Logger LOGGER = LoggerFactory.getLogger(TestTask.MOD_ID);
    private Server server;

    public GrpcServer(MessageRepository repository) {
        startGrpcServer(repository);
    }

    private void startGrpcServer(MessageRepository repository) {
        LOGGER.info("Starting gRPC server...");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            this.server = Grpc.newServerBuilderForPort(
                            50050, InsecureServerCredentials.create())
                    .executor(executor)
                    .addService(new MessageSenderGrpcImpl(repository))
                    .build()
                    .start();
            Runtime.getRuntime().addShutdownHook(new Thread(this::stopGrpcServer));
            if (server != null) {
                server.awaitTermination();
            }
        } catch (IOException | InterruptedException e) {
            LOGGER.info("gRPC server startup failed!");
            throw new RuntimeException(e);
        }
    }

    private void stopGrpcServer() {
        if (server != null && !server.isShutdown()) {
            LOGGER.info("Stopping gRPC server...");
            server.shutdown();
            LOGGER.info("gRPC server stopped");
        }
    }
}
