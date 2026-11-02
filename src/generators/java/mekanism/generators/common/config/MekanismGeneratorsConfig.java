package mekanism.generators.common.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import mekanism.common.config.MekanismConfig;

public class MekanismGeneratorsConfig {

    private MekanismGeneratorsConfig() {
    }

    public static GeneratorsConfig generators;
    public static GeneratorsGearConfig gear;
    public static GeneratorsStorageConfig storageConfig;

    public static void registerConfigs() {
        AutoConfig.register(GeneratorsConfig.class, (var1, var2) -> new GsonConfigSerializer<>(var1, var2, MekanismConfig.GSON));
        AutoConfig.register(GeneratorsGearConfig.class, (var1, var2) -> new GsonConfigSerializer<>(var1, var2, MekanismConfig.GSON));
        AutoConfig.register(GeneratorsStorageConfig.class, (var1, var2) -> new GsonConfigSerializer<>(var1, var2, MekanismConfig.GSON));

        generators = AutoConfig.getConfigHolder(GeneratorsConfig.class).getConfig();
        gear = AutoConfig.getConfigHolder(GeneratorsGearConfig.class).getConfig();
        storageConfig = AutoConfig.getConfigHolder(GeneratorsStorageConfig.class).getConfig();
    }
}