package mekanism.tools.common.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import mekanism.common.config.MekanismConfig;

public class MekanismToolsConfig {

    private MekanismToolsConfig() {
    }

    public static ToolsConfig tools;
    public static ToolsClientConfig toolsClient;

    public static void registerClientConfigs() {
        AutoConfig.register(ToolsClientConfig.class, (var1, var2) -> new GsonConfigSerializer<>(var1, var2, MekanismConfig.GSON));

        toolsClient = AutoConfig.getConfigHolder(ToolsClientConfig.class).getConfig();
    }

    public static void registerConfig() {
        AutoConfig.register(ToolsConfig.class, (var1, var2) -> new GsonConfigSerializer<>(var1, var2, MekanismConfig.GSON));

        tools = AutoConfig.getConfigHolder(ToolsConfig.class).getConfig();
    }
}