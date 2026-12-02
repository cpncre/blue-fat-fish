package com.deepseek.fish;

import com.mojang.logging.LogUtils;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DeepSeekFishMod.MOD_ID)
public class DeepSeekFishMod {
    public static final String MOD_ID = "deepseekfish";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DeepSeekFishMod(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ModItems.ITEMS.register(modBusGroup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(ModItems::addCreative);
        LOGGER.info("蓝色大肥鱼模组加载完成！");
    }
}
