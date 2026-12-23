package com.skd.equivalentlegacy.network;

import com.skd.equivalentlegacy.ELCore;
import com.skd.equivalentlegacy.utils.text.PELang;
import com.skd.equivalentlegacy.utils.text.TextComponentUtil;
import net.minecraft.client.player.LocalPlayer;
import java.net.URI;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.util.TimeUtil;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.VersionChecker;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.fml.loading.FMLConfig.ConfigValue;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.ComparableVersion;

@EventBusSubscriber(modid = ELCore.MODID, value = Dist.CLIENT)
public class ThreadCheckUpdate extends Thread {

	private static final String curseURL = "https://github.com/Yaskulsky/projecte-26-port/releases";
	private static volatile ComparableVersion target = null;
	private static volatile boolean hasSentMessage = false;

	public ThreadCheckUpdate() {
		this.setName("EquivalentLegacy Update Checker Notifier");
	}

	@Override
	public void run() {
		if (!FMLConfig.getBoolConfigValue(ConfigValue.VERSION_CHECK)) {
			//Forge update checker disabled, just exit
			return;
		}
		IModInfo info = ELCore.MOD_CONTAINER.getModInfo();
		VersionChecker.CheckResult result = null;

		int tries = 0;
		do {
			VersionChecker.CheckResult res = VersionChecker.getResult(info);
			//26.3 removed the PENDING status; getResult returns null while a check is still in progress
			if (res != null) {
				result = res;
			}
			try {
				Thread.sleep(TimeUtil.MILLISECONDS_PER_SECOND);
			} catch (InterruptedException ignored) {
			}
			tries++;
		} while (result == null && tries < 10);

		if (result == null) {
			ELCore.LOGGER.warn("Update check failed.");
			return;
		}

		if (result.status() == VersionChecker.Status.OUTDATED) {
			target = result.target();
		}
	}

	@SubscribeEvent
	public static void worldLoad(EntityJoinLevelEvent evt) {
		if (evt.getEntity() instanceof LocalPlayer player && target != null && !hasSentMessage) {
			hasSentMessage = true;
			player.sendSystemMessage(PELang.UPDATE_AVAILABLE.translate(target));
			player.sendSystemMessage(PELang.UPDATE_GET_IT.translate());
			player.sendSystemMessage(TextComponentUtil.build(new ClickEvent.OpenUrl(URI.create(curseURL)), curseURL));
		}
	}
}