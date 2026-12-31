package com.Huziyang520.alexscavessaccuratemobspawn;

import com.huziyang.neoconfigurationscreenport.forge.ConfigScreenRegistration;

final class ClientConfigScreen {
    private ClientConfigScreen() {
    }

    static void register(String modId) {
        ConfigScreenRegistration.register(modId);
    }
}
