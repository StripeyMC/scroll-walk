package net.naw.scrollwalk;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.network.chat.Component;

// Handles the creation of the configuration screen for ModMenu
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            // Creates the builder for the configuration screen
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Component.literal("Settings"));

            ConfigEntryBuilder entryBuilder = builder.entryBuilder();
            // Creates the general category in settings
            ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
            // Loads the current configuration instance
            ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

            // 1. MOD ENABLED - Toggles the whole mod
            general.addEntry(entryBuilder.startBooleanToggle(Component.literal("Mod Enabled"), config.modEnabled)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> {
                        config.modEnabled = newValue;
                        // Reset speed immediately when mod is disabled
                        if (!newValue) {
                            ScrollWalk.currentSpeed = 0.1;
                        }
                    })
                    .build());

            // 2. SHOW SPEEDOMETER - Toggles HUD display
            general.addEntry(entryBuilder.startBooleanToggle(Component.literal("Show Speedometer"), config.showSpeedometer)
                    .setDefaultValue(false)
                    .setSaveConsumer(newValue -> config.showSpeedometer = newValue)
                    .build());

            // 0. MODIFIER KEY - Which key to hold while scrolling
            general.addEntry(entryBuilder.startEnumSelector(Component.literal("Modifier Key"), ModConfig.ModifierKey.class, config.modifierKey)
                    .setDefaultValue(ModConfig.ModifierKey.ALT)
                    .setEnumNameProvider(value -> Component.literal(value.name().charAt(0) + value.name().substring(1).toLowerCase()))
                    .setTooltip(Component.literal("Hold this key while scrolling. Change it if it clashes with another mod."))
                    .setSaveConsumer(newValue -> config.modifierKey = newValue)
                    .build());

            // 3. MAX SPEED LIMIT - Slider for maximum possible speed
            general.addEntry(entryBuilder.startIntSlider(Component.literal("Max Speed Limit"), (int)(config.maxSpeed * 100), 1, 10)
                    .setDefaultValue(10)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.maxSpeed = newValue / 100f)
                    .build());

            // 4. MIN SPEED LIMIT - Slider for minimum possible speed
            general.addEntry(entryBuilder.startIntSlider(Component.literal("Min Speed Limit"), (int)(config.minSpeed * 100), 1, 10)
                    .setDefaultValue(5)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.minSpeed = newValue / 100f)
                    .build());

            // 5. SCROLL STEP - How much speed changes per scroll notch
            general.addEntry(entryBuilder.startIntSlider(Component.literal("Scroll Step"), (int)(config.scrollStep * 100), 1, 5)
                    .setDefaultValue(2)
                    .setTextGetter(value -> Component.literal(value + "%"))
                    .setSaveConsumer(newValue -> config.scrollStep = newValue / 100f)
                    .build());

            // 6. ACCELERATION - Controls how snappy or gradual the speed transition feels
            general.addEntry(entryBuilder.startIntSlider(Component.literal("Acceleration"), (int)(config.acceleration * 100), 1, 100)
                    .setDefaultValue(10)
                    .setTextGetter(value -> Component.literal(value + "%"))
                    .setSaveConsumer(newValue -> config.acceleration = newValue / 100f)
                    .build());

            // Saves the config file when the screen is closed
            builder.setSavingRunnable(() -> AutoConfig.getConfigHolder(ModConfig.class).save());

            // FLIGHT - its own tab
            ConfigCategory flight = builder.getOrCreateCategory(Component.literal("Flight"));

            flight.addEntry(entryBuilder.startBooleanToggle(Component.literal("Flight Scroll"), config.flightScroll)
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Scroll to change your creative flight speed while flying."))
                    .setSaveConsumer(newValue -> config.flightScroll = newValue)
                    .build());

            flight.addEntry(entryBuilder.startIntSlider(Component.literal("Min Flight Speed"), Math.round(config.minFlightSpeed * 10), 1, 10)
                    .setDefaultValue(1)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.minFlightSpeed = newValue / 10f)
                    .build());

            flight.addEntry(entryBuilder.startIntSlider(Component.literal("Max Flight Speed"), Math.round(config.maxFlightSpeed * 10), 10, 40)
                    .setDefaultValue(20)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.maxFlightSpeed = newValue / 10f)
                    .build());

            flight.addEntry(entryBuilder.startBooleanToggle(Component.literal("Reset Flight Speed On Landing"), config.resetFlightOnLanding)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> config.resetFlightOnLanding = newValue)
                    .build());

            // VEHICLES - one tab, with a dropdown section for each kind of vehicle
            ConfigCategory vehicles = builder.getOrCreateCategory(Component.literal("Vehicles"));

            SubCategoryBuilder horses = entryBuilder.startSubCategory(Component.literal("Horses"));
            horses.setTooltip(Component.literal("Scroll to change the speed of the horse you are riding. This also applies to mules, donkeys, camels, and skeleton and zombie horses."));
            horses.add(entryBuilder.startBooleanToggle(Component.literal("Horse Scroll"), config.horsesEnabled)
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Scroll to change the speed of the horse you are riding. This also applies to mules, donkeys, camels, and skeleton and zombie horses."))
                    .setSaveConsumer(newValue -> config.horsesEnabled = newValue)
                    .build());
            horses.add(entryBuilder.startEnumSelector(Component.literal("Mode"), ModConfig.HorseMode.class, config.horseMode)
                    .setDefaultValue(ModConfig.HorseMode.SMOOTH)
                    .setEnumNameProvider(value -> Component.literal(value.name().charAt(0) + value.name().substring(1).toLowerCase()))
                    .setTooltip(Component.literal("Smooth: slow your horse down gradually. Gaits: step through walk, trot, canter, and gallop."))
                    .setSaveConsumer(newValue -> config.horseMode = newValue)
                    .build());
            horses.add(entryBuilder.startIntSlider(Component.literal("Min Speed"), Math.round(config.horseMinSpeed * 10), 1, 10)
                    .setDefaultValue(2)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.horseMinSpeed = newValue / 10f)
                    .build());
            horses.add(entryBuilder.startIntSlider(Component.literal("Max Speed"), Math.round(config.horseMaxSpeed * 10), 1, 10)
                    .setDefaultValue(10)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.horseMaxSpeed = newValue / 10f)
                    .build());
            horses.add(entryBuilder.startBooleanToggle(Component.literal("Reset Speed On Dismount"), config.resetHorseOnDismount)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> config.resetHorseOnDismount = newValue)
                    .build());
            horses.setExpanded(true);
            vehicles.addEntry(horses.build());

            SubCategoryBuilder pigs = entryBuilder.startSubCategory(Component.literal("Pigs"));
            pigs.add(entryBuilder.startBooleanToggle(Component.literal("Pig Scroll"), config.pigsEnabled)
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Scroll to change the speed of the pig you are riding."))
                    .setSaveConsumer(newValue -> config.pigsEnabled = newValue)
                    .build());
            pigs.add(entryBuilder.startIntSlider(Component.literal("Min Speed"), Math.round(config.pigMinSpeed * 10), 1, 10)
                    .setDefaultValue(2)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.pigMinSpeed = newValue / 10f)
                    .build());
            pigs.add(entryBuilder.startIntSlider(Component.literal("Max Speed"), Math.round(config.pigMaxSpeed * 10), 1, 10)
                    .setDefaultValue(10)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.pigMaxSpeed = newValue / 10f)
                    .build());
            pigs.add(entryBuilder.startBooleanToggle(Component.literal("Reset Speed On Dismount"), config.resetPigOnDismount)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> config.resetPigOnDismount = newValue)
                    .build());
            vehicles.addEntry(pigs.build());

            SubCategoryBuilder striders = entryBuilder.startSubCategory(Component.literal("Striders"));
            striders.add(entryBuilder.startBooleanToggle(Component.literal("Strider Scroll"), config.stridersEnabled)
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Scroll to change the speed of the strider you are riding."))
                    .setSaveConsumer(newValue -> config.stridersEnabled = newValue)
                    .build());
            striders.add(entryBuilder.startIntSlider(Component.literal("Min Speed"), Math.round(config.striderMinSpeed * 10), 1, 10)
                    .setDefaultValue(2)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.striderMinSpeed = newValue / 10f)
                    .build());
            striders.add(entryBuilder.startIntSlider(Component.literal("Max Speed"), Math.round(config.striderMaxSpeed * 10), 1, 10)
                    .setDefaultValue(10)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.striderMaxSpeed = newValue / 10f)
                    .build());
            striders.add(entryBuilder.startBooleanToggle(Component.literal("Reset Speed On Dismount"), config.resetStriderOnDismount)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> config.resetStriderOnDismount = newValue)
                    .build());
            vehicles.addEntry(striders.build());

            SubCategoryBuilder boats = entryBuilder.startSubCategory(Component.literal("Boats"));
            boats.add(entryBuilder.startBooleanToggle(Component.literal("Boat Scroll"), config.boatsEnabled)
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Scroll to change the speed of the boat you are steering."))
                    .setSaveConsumer(newValue -> config.boatsEnabled = newValue)
                    .build());
            boats.add(entryBuilder.startIntSlider(Component.literal("Min Speed"), Math.round(config.boatMinSpeed * 10), 1, 10)
                    .setDefaultValue(2)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.boatMinSpeed = newValue / 10f)
                    .build());
            boats.add(entryBuilder.startIntSlider(Component.literal("Max Speed"), Math.round(config.boatMaxSpeed * 10), 1, 10)
                    .setDefaultValue(10)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.boatMaxSpeed = newValue / 10f)
                    .build());
            boats.add(entryBuilder.startBooleanToggle(Component.literal("Reset Speed On Dismount"), config.resetBoatOnDismount)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> config.resetBoatOnDismount = newValue)
                    .build());
            vehicles.addEntry(boats.build());

            // HAPPY GHASTS - always shown, but greyed out unless a Happy Ghast exists in this game
            boolean ghastAvailable = ScrollModes.happyGhastAvailable();
            SubCategoryBuilder ghasts = entryBuilder.startSubCategory(Component.literal("Happy Ghasts"));
            if (!ghastAvailable) {
                ghasts.add(entryBuilder.startTextDescription(Component.literal("Happy Ghast Scroll: no Happy Ghast mod detected. The Happy Ghast isn't in vanilla Minecraft 26.4. Install a mod that adds it to use this.")).build());
            }
            var ghastToggle = entryBuilder.startBooleanToggle(Component.literal("Happy Ghast Scroll"), config.happyGhastsEnabled)
                    .setDefaultValue(true)
                    .setTooltip(Component.literal("Scroll to change the speed of the Happy Ghast you are riding."))
                    .setSaveConsumer(newValue -> config.happyGhastsEnabled = newValue)
                    .build();
            var ghastMin = entryBuilder.startIntSlider(Component.literal("Min Speed"), Math.round(config.happyGhastMinSpeed * 10), 1, 10)
                    .setDefaultValue(2)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.happyGhastMinSpeed = newValue / 10f)
                    .build();
            var ghastMax = entryBuilder.startIntSlider(Component.literal("Max Speed"), Math.round(config.happyGhastMaxSpeed * 10), 1, 10)
                    .setDefaultValue(10)
                    .setTextGetter(value -> Component.literal(String.format("%.1fx", value / 10.0f)))
                    .setSaveConsumer(newValue -> config.happyGhastMaxSpeed = newValue / 10f)
                    .build();
            var ghastReset = entryBuilder.startBooleanToggle(Component.literal("Reset Speed On Dismount"), config.resetHappyGhastOnDismount)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> config.resetHappyGhastOnDismount = newValue)
                    .build();
            if (!ghastAvailable) {
                // Grey the settings out so nobody thinks Scroll Walk failed to find a vanilla Happy Ghast
                ghastToggle.setEditable(false);
                ghastMin.setEditable(false);
                ghastMax.setEditable(false);
                ghastReset.setEditable(false);
            }
            ghasts.add(ghastToggle);
            ghasts.add(ghastMin);
            ghasts.add(ghastMax);
            ghasts.add(ghastReset);
            vehicles.addEntry(ghasts.build());

            return builder.build();
        };
    }
}
