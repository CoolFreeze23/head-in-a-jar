package com.coolfreeze23.headinajar;

import com.coolfreeze23.headinajar.form.FormEvents;
import com.coolfreeze23.headinajar.network.Network;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(HeadInAJar.MOD_ID)
public class HeadInAJar {
    public static final String MOD_ID = "headinajar";
    /** Opt-in observations for GameTests and scripted smoke runs. Never retain personnel histories in normal play. */
    public static final boolean TRACE = Boolean.getBoolean("headinajar.testTrace") || Boolean.getBoolean("headinajar.smoke");
    public static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public HeadInAJar(IEventBus modBus, ModContainer container) {
        ModRegistry.register(modBus);
        Advance.register(modBus);
        com.coolfreeze23.headinajar.supplier.Supplier.register(modBus); // 0.8.0: the headinajar:registered condition
        com.coolfreeze23.headinajar.registry.ModSounds.register(modBus);
        com.coolfreeze23.headinajar.fx.FxParticles.register(modBus);
        modBus.addListener(Network::register);
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        NeoForge.EVENT_BUS.register(FormEvents.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.host.HostEvents.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.genetics.GeneEvents.class);
        com.coolfreeze23.headinajar.genetics.GentleGenes.register();
        com.coolfreeze23.headinajar.genetics.HostileGenes.register();
        com.coolfreeze23.headinajar.genetics.GeneActives.register();
        com.coolfreeze23.headinajar.host.HostTricks.register();
        com.coolfreeze23.headinajar.sniffer.SnifferDig.register(); // 0.8.1: the sniffer's dig, for hosts and staff
        com.coolfreeze23.headinajar.host.SnifferHost.register(); // 0.8.1: the sniffer host's Scent
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.block.Treadmills.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.form.BoardEvents.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.feedback.Refusals.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.block.MachineEvents.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.form.FormGuards.class);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                com.coolfreeze23.headinajar.command.HeadOfficeCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.staff.StaffEvents.class);
        // the secondment (0.7.1)
        com.coolfreeze23.headinajar.staff.second.SecondeeEvents.register();
        com.coolfreeze23.headinajar.staff.MomentsEvents.register(); // 0.7.2: promotions, grades, reviews, grievances, strikes
        com.coolfreeze23.headinajar.copper.Union.register(); // 0.8.4: the Headcount Question, the Scab, the Wellness Programme
        // the workforce (0.7.0)
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.item.StaffLanyardItem.class);
        com.coolfreeze23.headinajar.staff.work.WorkRules.register();
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.staff.work.jobs.JobEvents.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.staff.work.DetailEvents.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.clarity.MemoQueue.class);
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.staff.work.WorkerLooks.class); // what others see of a worker
        NeoForge.EVENT_BUS.register(com.coolfreeze23.headinajar.airship.CargoNet.class); // 0.8.3: a hauling happy ghast's net
        // 0.8.2: Pictogram Filing (the sherds' data map, the use, the sync) and Hatched on Site
        com.coolfreeze23.headinajar.heritage.Pictograms.register(modBus);
        com.coolfreeze23.headinajar.heritage.BranchFoundation.register(modBus);
        com.coolfreeze23.headinajar.heritage.Hatchery.register();
        com.coolfreeze23.headinajar.staff.DeskDressing.register(); // 0.8.2: Desk Dressing
        // 0.8.3: Grief to Joy (tears that carry their donor, the dried ghast that remembers) and the Graduate Scheme
        com.coolfreeze23.headinajar.airship.Tears.register(modBus);
        com.coolfreeze23.headinajar.airship.Graduates.register();
        com.coolfreeze23.headinajar.copper.Retirement.register(modBus); // 0.8.4: rust-proofing, retirement, pensions, the Mascot
    }
}
