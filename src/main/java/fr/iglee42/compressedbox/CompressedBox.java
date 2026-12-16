package fr.iglee42.compressedbox;

import fr.iglee42.compressedbox.blockentities.CompressedBlockEntity;
import fr.iglee42.compressedbox.blockentities.modules.SlotModule;
import fr.iglee42.compressedbox.blockentities.modules.TankModule;
import fr.iglee42.compressedbox.blocks.modules.InfiniteChunkLoaderModuleBlock;
import fr.iglee42.compressedbox.commands.CCommand;
import fr.iglee42.compressedbox.config.CClientConfig;
import fr.iglee42.compressedbox.config.CClientConfigImpl;
import fr.iglee42.compressedbox.config.CConfig;
import fr.iglee42.compressedbox.config.CConfigImpl;
import fr.iglee42.compressedbox.forge.implementations.ConnectedTankWrapper;
import fr.iglee42.compressedbox.forge.implementations.FluidStackListWrapper;
import fr.iglee42.compressedbox.forge.implementations.SimpleTankWrapper;
import fr.iglee42.compressedbox.registries.CBlockEntities;
import fr.iglee42.compressedbox.registries.CBlocks;
import fr.iglee42.compressedbox.registries.CCreativeTabs;
import fr.iglee42.compressedbox.registries.CItems;
import fr.iglee42.compressedbox.registries.CNetworking;
import fr.iglee42.compressedbox.utils.BoxesSaveData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.versions.forge.ForgeVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Mod(CompressedBox.MODID)
public final class CompressedBox {
    public static final String MODID = "compressedbox";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    public static final Component PREFIX = Component.literal("[").withStyle(ChatFormatting.GRAY).append(Component.literal("Compressed Box").withStyle(ChatFormatting.GREEN)).append(Component.literal("] ").withStyle(ChatFormatting.GRAY));

    public CompressedBox() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        CBlocks.BLOCKS.register(modBus);
        CItems.ITEMS.register(modBus);
        CBlockEntities.BLOCK_ENTITIES.register(modBus);
        CCreativeTabs.initTabs(modBus);
        modBus.addListener(this::addCreativeTabContents);
        init();

        MinecraftForge.EVENT_BUS.addListener(this::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(this::onBlockPlace);
        MinecraftForge.EVENT_BUS.addListener(this::onBlockBreak);
        MinecraftForge.EVENT_BUS.addListener(this::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CConfigImpl.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CClientConfigImpl.SPEC);
    }

    public static void init() {
        LOGGER.info("Initializing " + MODID + " mod.");
        CNetworking.register();
    }

    public static CConfig getConfig() {
        return CConfigImpl.WRAPPED;
    }

    public static CClientConfig getClientConfig() {
        return FMLEnvironment.dist == Dist.CLIENT ? CClientConfigImpl.WRAPPED : null;
    }

    public static Path getGameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    public static String getPlatform() {
        return "Forge";
    }

    public static String getPlatformVersion() {
        return ForgeVersion.getVersion();
    }

    public static List<String> getModLoaded() {
        List<String> mods = new ArrayList<>();
        ModList.get().getMods().stream()
                .filter(mod -> !mod.getModId().equalsIgnoreCase(MODID))
                .forEach(mod -> mods.add(mod.getModId() + " (" + mod.getVersion() + ")"));
        return mods;
    }

    private void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof net.minecraft.server.level.ServerLevel level) {
            BoxesSaveData.get(level).tick(level);
        }
    }

    private void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.side.isServer()) {
            BoxesSaveData.exitFromDimIfPlayerOutOfBox(event.player);
        }
    }

    private void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof Level level
                && event.getEntity() != null && !BoxesSaveData.isActionAllowed(level, event.getEntity(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    private void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof Level level
                && !BoxesSaveData.isActionAllowed(level, event.getPlayer(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (InfiniteChunkLoaderModuleBlock.tryCraft(event.getEntity(), event.getHand(), event.getPos(), event.getFace())) {
            event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        new CCommand(event.getDispatcher());
    }

    private void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() != CCreativeTabs.TAB.get()) return;
        event.accept(CBlocks.COMPRESSED_BLOCK.get());
        event.accept(CBlocks.SLOT.get());
        event.accept(CBlocks.TANK.get());
        event.accept(CBlocks.CHUNK_LOADER.get());
        event.accept(CBlocks.INFINITE_CHUNK_LOADER.get());
        event.accept(CItems.WALL_PUSHER.get());
    }

}
