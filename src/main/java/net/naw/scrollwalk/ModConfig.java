package net.naw.scrollwalk;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

// Defines the configuration file named "scrollwalk.json"
@Config(name = "scrollwalk")
public class ModConfig implements ConfigData {
    // Which key must be held while scrolling (change it if it clashes with another mod)
    public ModifierKey modifierKey = ModifierKey.ALT;
    // Toggles the mod functionality on or off
    public boolean modEnabled = true;
    // Determines if the speed display is shown on screen
    public boolean showSpeedometer = false;
    // The current walking speed set by the user
    public float scrollSpeed = 0.1f;
    // The maximum allowable walking speed
    public float maxSpeed = 0.1f;
    // The minimum allowable walking speed
    public float minSpeed = 0.05f;
    // The amount the speed changes with each scroll tick
    public float scrollStep = 0.02f;
    // Controls how quickly the speed transitions to the target value
    public float acceleration = 0.1f;

    // ----- Creative flight -----
    // Lets the scroll wheel change your creative flight speed
    public boolean flightScroll = true;
    // The slowest and fastest creative flight speed you can scroll to (1.0 is normal)
    public float minFlightSpeed = 0.1f;
    public float maxFlightSpeed = 2.0f;
    // Go back to normal flight speed when you stop flying
    public boolean resetFlightOnLanding = true;

    // ----- Vehicles: each one has its own on/off switch -----
    public boolean horsesEnabled = true;
    // Smooth slows the horse gradually; Gaits steps through walk, trot, canter, and gallop
    public HorseMode horseMode = HorseMode.SMOOTH;
    public boolean resetHorseOnDismount = true;
    // The slowest and fastest speed you can scroll to (1.0 is the normal speed)
    public float horseMinSpeed = 0.2f;
    public float horseMaxSpeed = 1.0f;

    public boolean pigsEnabled = true;
    public boolean resetPigOnDismount = true;
    // The slowest and fastest speed you can scroll to (1.0 is the normal speed)
    public float pigMinSpeed = 0.2f;
    public float pigMaxSpeed = 1.0f;

    public boolean stridersEnabled = true;
    public boolean resetStriderOnDismount = true;
    // The slowest and fastest speed you can scroll to (1.0 is the normal speed)
    public float striderMinSpeed = 0.2f;
    public float striderMaxSpeed = 1.0f;

    public boolean boatsEnabled = true;
    public boolean resetBoatOnDismount = true;
    // The slowest and fastest speed you can scroll to (1.0 is the normal speed)
    public float boatMinSpeed = 0.2f;
    public float boatMaxSpeed = 1.0f;

    // Only does anything when a Happy Ghast exists (vanilla 1.21.6 and newer, or a mod that adds it)
    public boolean happyGhastsEnabled = true;
    public boolean resetHappyGhastOnDismount = true;
    public float happyGhastMinSpeed = 0.2f;
    public float happyGhastMaxSpeed = 1.0f;

    // The keys you can choose to hold while scrolling
    public enum ModifierKey {
        ALT,
        CONTROL,
        SHIFT
    }

    // The ways the scroll wheel can control a horse
    public enum HorseMode {
        SMOOTH,
        GAITS
    }
}
