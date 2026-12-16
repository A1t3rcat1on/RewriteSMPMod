package com.rewritesmp.mod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RewriteSMPMod implements ModInitializer {
    public static final String MOD_ID = "rewritesmpmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("RewriteSMPMod initialized. Rod features are under development.");
    }
}
