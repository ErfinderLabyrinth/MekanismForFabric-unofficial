package mekanism.common.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.CollapsibleObject;
import me.shedaniel.autoconfig.serializer.ConfigSerializer;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;
import mekanism.api.math.FloatingLong;

import java.lang.reflect.Type;

public class MekanismConfig {
    private MekanismConfig() {}

    // Define config instances
//    public static ClientConfig client;
//    public static CommonConfig common;
//    public static GeneralConfig general;
//    public static GearConfig gear;
//    public static StorageConfig storage;
//    public static TierConfig tiers;
//    public static UsageConfig usage;
//    public static WorldConfig world;

    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(FloatingLong.class, new FloatingLongTypeAdapter())
            .create();

    public static Common COMMON;
    public static Client CLIENT;

    public static void registerClientConfig() {
        AutoConfig.register(Client.class, PartitioningSerializer.wrap((var1, var2) -> new GsonConfigSerializer<>(var1, var2, GSON)));

        CLIENT = AutoConfig.getConfigHolder(Client.class).getConfig();
    }

    public static void registerCommonConfigs() {
        // Register each config with AutoConfig
//        AutoConfig.register(CommonConfig.class, GsonConfigSerializer::new);
//        AutoConfig.register(GeneralConfig.class, GsonConfigSerializer::new);
//        AutoConfig.register(GearConfig.class, GsonConfigSerializer::new);
//        AutoConfig.register(StorageConfig.class, GsonConfigSerializer::new);
//        AutoConfig.register(TierConfig.class, GsonConfigSerializer::new);
//        AutoConfig.register(UsageConfig.class, GsonConfigSerializer::new);
//        AutoConfig.register(WorldConfig.class, GsonConfigSerializer::new);
//
//        // Get instances
//        common = AutoConfig.getConfigHolder(CommonConfig.class).getConfig();
//        general = AutoConfig.getConfigHolder(GeneralConfig.class).getConfig();
//        gear = AutoConfig.getConfigHolder(GearConfig.class).getConfig();
//        storage = AutoConfig.getConfigHolder(StorageConfig.class).getConfig();
//        tiers = AutoConfig.getConfigHolder(TierConfig.class).getConfig();
//        usage = AutoConfig.getConfigHolder(UsageConfig.class).getConfig();
//        world = AutoConfig.getConfigHolder(WorldConfig.class).getConfig();

        AutoConfig.register(Common.class, PartitioningSerializer.wrap((var1, var2) -> new GsonConfigSerializer<>(var1, var2, GSON)));

        COMMON = AutoConfig.getConfigHolder(Common.class).getConfig();
    }

    @Config(name = "mekanism")
    public static class Common extends PartitioningSerializer.GlobalData {
        @CollapsibleObject public CommonConfig common;
        @CollapsibleObject public GeneralConfig general;
        @CollapsibleObject public GearConfig gear;
        @CollapsibleObject public StorageConfig storage;
        @CollapsibleObject public TierConfig tiers;
        @CollapsibleObject public UsageConfig usage;
        @CollapsibleObject public WorldConfig world;
    }

    @Config(name = "mekanism")
    public static class Client extends PartitioningSerializer.GlobalData {
        @CollapsibleObject public ClientConfig client;
    }
}