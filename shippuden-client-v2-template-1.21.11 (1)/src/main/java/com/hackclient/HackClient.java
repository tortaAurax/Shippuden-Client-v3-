package com.hackclient;

import com.hackclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;

public class HackClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.init();
    }
}
