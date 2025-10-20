package com.example;

import com.example.database.repo.MessageRepository;
import com.example.grpc.GrpcServer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.loader.api.FabricLoader;

public class TestTask implements ModInitializer {

    public static final String MOD_ID = "test-task";

	@Override
	public void onInitialize() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER) {
            new GrpcServer(new MessageRepository());
        }
    }
}