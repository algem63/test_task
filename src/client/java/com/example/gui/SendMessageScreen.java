package com.example.gui;

import com.example.TestTask;
import com.example.grpc.GrpcClient;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SendMessageScreen extends Screen {

    public static final Logger LOGGER = LoggerFactory.getLogger(TestTask.MOD_ID);
    private final GrpcClient client;
    private String messageToSend;

    public SendMessageScreen(GrpcClient client) {
        super(Component.literal("Send message screen"));
        this.client = client;
    }

    @Override
    protected void init() {
        super.init();

        EditBox messageField = createMessageField();
        this.addRenderableWidget(messageField);

        Button sendMessageButton = createSendMessageButton();
        this.addRenderableWidget(sendMessageButton);
    }

    private EditBox createMessageField() {
        EditBox textField = new EditBox(
                this.font,
                this.width / 2 - 100,
                this.height / 2 - 20,
                200, 20,
                Component.literal("Enter text here")
        );
        textField.setMaxLength(256);
        textField.setFocused(true);
        textField.setResponder(s -> {
            this.messageToSend = s;
        });
        return textField;
    }

    private Button createSendMessageButton() {
        return Button.builder(
                        Component.literal("Send"),
                        button -> {
                            if (client.sendMessage(messageToSend)) {
                                LOGGER.info("{} successfully sent!", messageToSend);
                            } else {
                                LOGGER.error("Something went wrong");
                            }
                        }
                )
                .bounds(this.width / 2 - 100, this.height / 2 + 10, 200, 20)
                .build();
    }
}
