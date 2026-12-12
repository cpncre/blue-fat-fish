package com.deepseek.fish;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeepSeekFishMod implements ModInitializer {
    public static final String MOD_ID = "deepseekfish";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        LOGGER.info("蓝色大肥鱼模组加载完成！");
    }
}
