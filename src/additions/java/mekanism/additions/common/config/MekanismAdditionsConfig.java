package mekanism.additions.common.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import mekanism.common.config.MekanismConfig;

public class MekanismAdditionsConfig {

    private MekanismAdditionsConfig() {
    }

    public static AdditionsConfig additions;
    public static AdditionsClientConfig additionsClient;

    public static void registerClientConfigs() {
        AutoConfig.register(AdditionsClientConfig.class, (var1, var2) -> new GsonConfigSerializer<>(var1, var2, MekanismConfig.GSON));

        additionsClient = AutoConfig.getConfigHolder(AdditionsClientConfig.class).getConfig();
    }

    public static void registerConfig() {
        AutoConfig.register(AdditionsConfig.class, (var1, var2) -> new GsonConfigSerializer<>(var1, var2, MekanismConfig.GSON));
        additions = AutoConfig.getConfigHolder(AdditionsConfig.class).getConfig();
    }
}