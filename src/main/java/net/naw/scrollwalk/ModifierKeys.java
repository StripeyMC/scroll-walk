package net.naw.scrollwalk;

import com.mojang.blaze3d.platform.InputConstants;

// Checks whether the chosen modifier key (Alt, Control or Shift) is physically held down.
// Minecraft 26.3 replaced GLFW with SDL, so keys use SDL scancodes.
public final class ModifierKeys {
    private ModifierKeys() {}

    public static boolean isHeld(ModConfig.ModifierKey key) {
        int left;
        int right;
        switch (key) {
            case CONTROL:
                left = InputConstants.KEY_LCONTROL;
                right = InputConstants.KEY_RCONTROL;
                break;
            case SHIFT:
                left = InputConstants.KEY_LSHIFT;
                right = InputConstants.KEY_RSHIFT;
                break;
            default:
                left = InputConstants.KEY_LALT;
                right = InputConstants.KEY_RALT;
                break;
        }
        return InputConstants.isKeyDown(left) || InputConstants.isKeyDown(right);
    }
}
