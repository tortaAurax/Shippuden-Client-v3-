package com.hackclient.module;

import com.hackclient.HackMenuScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ModuleManager {
    public static final FlyModule FLY = new FlyModule();
    public static final CrosshairModule CROSSHAIR = new CrosshairModule();
    public static final JumpResetModule JUMP_RESET = new JumpResetModule();
    public static final WTapModule WTAP = new WTapModule();
    public static final AutoParkourModule AUTO_PARKOUR = new AutoParkourModule();
    public static final HidePlayersModule HIDE_PLAYERS = new HidePlayersModule();
    public static final OreEspModule ORE_ESP = new OreEspModule();
    public static final ReachModule REACH = new ReachModule();
    public static final KillAuraModule KILL_AURA = new KillAuraModule();
    public static final AutoMlgModule AUTO_MLG = new AutoMlgModule();
    public static final AutoClickerModule AUTO_CLICKER = new AutoClickerModule();

    private static final List<Module> ALL = List.of(
            FLY, CROSSHAIR, JUMP_RESET, WTAP, AUTO_PARKOUR, HIDE_PLAYERS,
            ORE_ESP, REACH, KILL_AURA, AUTO_MLG, AUTO_CLICKER);

    public static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("hackclient", "main"));

    public static List<Module> all() { return ALL; }

    public static void init() {
        KeyBinding openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hackclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HackMenuScreen());
            }
            for (Module m : ALL) {
                if (m.isEnabled()) m.onTick(client);
            }
        });
    }
}
