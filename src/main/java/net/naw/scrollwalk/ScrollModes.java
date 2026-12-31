package net.naw.scrollwalk;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;

// Decides what the scroll wheel controls (walking, creative flight, or a vehicle you steer)
// and keeps track of the separate flight and vehicle speeds.
public final class ScrollModes {
    private ScrollModes() {}

    public enum Mode { WALK, FLIGHT, VEHICLE }

    // The kinds of vehicles the scroll wheel can slow down
    public enum Kind {
        HORSE("Horse"),
        PIG("Pig"),
        STRIDER("Strider"),
        BOAT("Boat"),
        HAPPY_GHAST("Happy Ghast");

        public final String label;

        Kind(String label) {
            this.label = label;
        }
    }

    // Vanilla creative flight speed
    public static final double NORMAL_FLIGHT_SPEED = 0.05;
    // The four horse gaits (fractions of the horse's normal speed)
    private static final double[] GAIT_SPEEDS = {0.25, 0.5, 0.75, 1.0};
    private static final String[] GAIT_NAMES = {"Walk", "Trot", "Canter", "Gallop"};

    // 1.0 means normal speed
    public static double flightMultiplier = 1.0;
    private static final double[] vehicleMultiplier = {1.0, 1.0, 1.0, 1.0, 1.0};
    public static int gaitIndex = GAIT_SPEEDS.length - 1;

    private static boolean wasFlying = false;
    private static Kind lastKind = null;

    // ---------- which vehicle is the player steering? ----------

    private static Kind kindOf(Entity entity) {
        if (entity instanceof AbstractHorse) return Kind.HORSE;
        if (entity instanceof Pig) return Kind.PIG;
        if (entity instanceof Strider) return Kind.STRIDER;
        if (entity instanceof AbstractBoat) return Kind.BOAT;
        if (isHappyGhast(entity)) return Kind.HAPPY_GHAST;
        return null;
    }

    // The Happy Ghast is matched by its id, so there is no need to depend on any particular mod.
    // This works for the vanilla one (1.21.6 and newer) and for backports, whatever their namespace.
    private static boolean isHappyGhast(Entity entity) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id != null && id.getPath().equals("happy_ghast");
    }

    private static Boolean happyGhastFound = null;

    // True if any entity called "happy_ghast" exists in this game (vanilla or from a mod)
    public static boolean happyGhastAvailable() {
        if (happyGhastFound == null) {
            boolean found = false;
            for (var id : BuiltInRegistries.ENTITY_TYPE.keySet()) {
                if (id.getPath().equals("happy_ghast")) {
                    found = true;
                    break;
                }
            }
            happyGhastFound = found;
        }
        return happyGhastFound;
    }

    private static boolean isEnabled(ModConfig c, Kind kind) {
        switch (kind) {
            case HORSE: return c.horsesEnabled;
            case PIG: return c.pigsEnabled;
            case STRIDER: return c.stridersEnabled;
            case HAPPY_GHAST: return c.happyGhastsEnabled;
            default: return c.boatsEnabled;
        }
    }

    private static boolean resetsOnDismount(ModConfig c, Kind kind) {
        switch (kind) {
            case HORSE: return c.resetHorseOnDismount;
            case PIG: return c.resetPigOnDismount;
            case STRIDER: return c.resetStriderOnDismount;
            case HAPPY_GHAST: return c.resetHappyGhastOnDismount;
            default: return c.resetBoatOnDismount;
        }
    }

    private static double minOf(ModConfig c, Kind kind) {
        double lo;
        switch (kind) {
            case HORSE: lo = c.horseMinSpeed; break;
            case PIG: lo = c.pigMinSpeed; break;
            case STRIDER: lo = c.striderMinSpeed; break;
            case HAPPY_GHAST: lo = c.happyGhastMinSpeed; break;
            default: lo = c.boatMinSpeed; break;
        }
        return Math.min(lo, maxOf(c, kind));
    }

    private static double maxOf(ModConfig c, Kind kind) {
        switch (kind) {
            case HORSE: return c.horseMaxSpeed;
            case PIG: return c.pigMaxSpeed;
            case STRIDER: return c.striderMaxSpeed;
            case HAPPY_GHAST: return c.happyGhastMaxSpeed;
            default: return c.boatMaxSpeed;
        }
    }

    // The enabled vehicle the player is steering right now, or null
    public static Kind ridingKind(Player player) {
        ModConfig c = ScrollWalk.config;
        if (player == null || c == null) return null;
        Entity vehicle = player.getVehicle();
        if (vehicle == null || vehicle.getControllingPassenger() != player) return null;
        Kind kind = kindOf(vehicle);
        return (kind != null && isEnabled(c, kind)) ? kind : null;
    }

    public static Mode modeFor(Player player) {
        ModConfig c = ScrollWalk.config;
        if (player == null || c == null) return Mode.WALK;
        if (ridingKind(player) != null) return Mode.VEHICLE;
        if (c.flightScroll && player.getAbilities().flying) return Mode.FLIGHT;
        return Mode.WALK;
    }

    // ---------- scrolling ----------

    // Applies one scroll step to flight or vehicle speed
    public static void scroll(Mode mode, Player player, double yoffset) {
        ModConfig c = ScrollWalk.config;
        int dir = yoffset > 0 ? 1 : (yoffset < 0 ? -1 : 0);
        if (c == null || dir == 0) return;
        // The walking step is 0.02 per click, which is 0.2x on the normal scale
        double step = c.scrollStep * 10.0;

        if (mode == Mode.FLIGHT) {
            flightMultiplier = clamp(round2(flightMultiplier + dir * step), Math.min(c.minFlightSpeed, c.maxFlightSpeed), c.maxFlightSpeed);
        } else if (mode == Mode.VEHICLE) {
            Kind kind = ridingKind(player);
            if (kind == null) return;
            if (kind == Kind.HORSE && c.horseMode == ModConfig.HorseMode.GAITS) {
                gaitIndex = (int) clamp(gaitIndex + dir, 0, GAIT_SPEEDS.length - 1);
            } else {
                vehicleMultiplier[kind.ordinal()] = clamp(round2(vehicleMultiplier[kind.ordinal()] + dir * step), minOf(c, kind), maxOf(c, kind));
            }
        }
    }

    // The speed being used for a vehicle (1.0 = its normal speed)
    public static double factor(Kind kind) {
        ModConfig c = ScrollWalk.config;
        if (kind == Kind.HORSE && c != null && c.horseMode == ModConfig.HorseMode.GAITS) return GAIT_SPEEDS[gaitIndex];
        // Stay inside the limits even if they were changed in the settings after scrolling
        if (c == null) return vehicleMultiplier[kind.ordinal()];
        return clamp(vehicleMultiplier[kind.ordinal()], minOf(c, kind), maxOf(c, kind));
    }

    // What to show in the speedometer's brackets while steering a vehicle
    public static String stateLabel(Kind kind) {
        ModConfig c = ScrollWalk.config;
        if (kind == Kind.HORSE && c != null && c.horseMode == ModConfig.HorseMode.GAITS) return GAIT_NAMES[gaitIndex];
        return kind == Kind.BOAT ? "Sailing" : "Riding";
    }

    // Used when the player takes damage: back to normal speed everywhere
    public static void resetMounts() {
        flightMultiplier = 1.0;
        for (int i = 0; i < vehicleMultiplier.length; i++) vehicleMultiplier[i] = 1.0;
        gaitIndex = GAIT_SPEEDS.length - 1;
    }

    private static void resetKind(Kind kind) {
        vehicleMultiplier[kind.ordinal()] = 1.0;
        if (kind == Kind.HORSE) gaitIndex = GAIT_SPEEDS.length - 1;
    }

    // ---------- every tick ----------

    // Runs every tick for the player you control
    public static void tick(Player player) {
        ModConfig c = ScrollWalk.config;
        boolean active = c != null && c.modEnabled;
        boolean flying = player.getAbilities().flying;

        // Creative flight speed
        if (active && c.flightScroll && flying) {
            double multiplier = player.isSprinting() ? 1.0 : flightMultiplier;
            player.getAbilities().setFlyingSpeed((float) (NORMAL_FLIGHT_SPEED * multiplier));
            wasFlying = true;
        } else if (wasFlying) {
            player.getAbilities().setFlyingSpeed((float) NORMAL_FLIGHT_SPEED);
            if (active && c.resetFlightOnLanding) flightMultiplier = 1.0;
            wasFlying = false;
        }

        // Getting off a vehicle
        Kind kind = active ? ridingKind(player) : null;
        if (lastKind != null && kind != lastKind && active && resetsOnDismount(c, lastKind)) {
            resetKind(lastKind);
        }
        lastKind = kind;
    }

    // ---------- slowing the vehicle ----------

    // The kind of vehicle this entity is, if the local player is steering it and it is switched on
    private static Kind controlledKind(Entity entity) {
        ModConfig c = ScrollWalk.config;
        if (c == null || !c.modEnabled) return null;
        Player player = Minecraft.getInstance().player;
        if (player == null || entity == player || entity.getControllingPassenger() != player) return null;
        Kind kind = kindOf(entity);
        return (kind != null && isEnabled(c, kind)) ? kind : null;
    }

    // Called from Entity.move: scales the sideways movement of the vehicle the local player is steering.
    // The vehicle's own speed is untouched, so this works the same with other mods that change it.
    public static Vec3 scaleMovement(Entity entity, Vec3 movement) {
        Kind kind = controlledKind(entity);
        if (kind == null) return movement;
        double factor = factor(kind);
        if (factor >= 0.9999) return movement;
        // A Happy Ghast flies, so it is slowed in every direction. Everything else keeps its normal jump and fall.
        if (kind == Kind.HAPPY_GHAST) return movement.scale(factor);
        return new Vec3(movement.x * factor, movement.y, movement.z * factor);
    }

    // Keeps the leg animation looking right on a slowed animal.
    // Pigs and striders would otherwise look like they glide, because their legs barely move,
    // so their legs swing a bit more than the real distance walked.
    // Horses (and the gaits in Better Horses) already follow the real speed, but the leg animation
    // maxes out once a horse is fast. A horse at half speed would still have legs moving at
    // more than half the pace, which looks like running in slow motion. So the legs are slowed
    // by exactly the same fraction as the horse.
    public static float boostWalkAnimation(Entity entity, float movement) {
        Kind kind = controlledKind(entity);
        if (kind == null || kind == Kind.BOAT || kind == Kind.HAPPY_GHAST) return movement;
        double factor = factor(kind);
        if (factor >= 0.9999) return movement;
        if (kind == Kind.HORSE) {
            // Undo our slowdown to get how far the horse would normally move, find its normal leg
            // pace (the game caps it at 1.0 = distance * 4), then take the same fraction of that
            double normalPace = Math.min(movement / factor * 4.0, 1.0);
            return (float) (normalPace * factor / 4.0);
        }
        return (float) (movement / Math.sqrt(factor));
    }

    // Boat paddles normally turn at one fixed speed. This slows them down with the boat.
    public static float paddleSpeedFactor(Entity entity) {
        Kind kind = controlledKind(entity);
        if (kind != Kind.BOAT) return 1.0f;
        return (float) factor(kind);
    }

    // Set to true once the boat has played a paddle sound itself (see BoatMixin).
    // Until then the server's paddle sounds are left alone, so the boat is never silent.
    public static boolean localPaddleSoundPlayed = false;

    // In the real game the paddle sounds come from the server, always at the normal pace.
    // While the boat is slowed, they are muted here and the boat plays its own, at the slowed pace.
    public static boolean shouldMuteServerPaddleSound(double x, double y, double z, SoundEvent sound) {
        if (!localPaddleSoundPlayed) return false;
        if (sound != SoundEvents.BOAT_PADDLE_WATER && sound != SoundEvents.BOAT_PADDLE_LAND) return false;
        Player player = Minecraft.getInstance().player;
        if (player == null) return false;
        Entity vehicle = player.getVehicle();
        if (vehicle == null || controlledKind(vehicle) != Kind.BOAT || factor(Kind.BOAT) >= 0.9999) return false;
        return vehicle.distanceToSqr(x, y, z) < 16.0;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
