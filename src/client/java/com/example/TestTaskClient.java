package com.example;

import com.example.grpc.GrpcClient;
import com.example.gui.SendMessageScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;

public class TestTaskClient implements ClientModInitializer {

    @Override
	public void onInitializeClient() {
        GrpcClient client = new GrpcClient();
        SendMessageScreen sendMessageScreen = new SendMessageScreen(client);
        registerLaunchScreeCommand(sendMessageScreen);
	}

    private void registerLaunchScreeCommand(SendMessageScreen sendMessageScreen) {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    Commands.literal("send_msg")
                            .executes(
                                    context -> {
                                Minecraft.getInstance().setScreen(sendMessageScreen);
                                return 1;
                            })
            );
        });
    }
}