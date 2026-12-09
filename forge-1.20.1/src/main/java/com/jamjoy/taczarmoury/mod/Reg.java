package com.jamjoy.taczarmoury.mod;

import com.jamjoy.taczarmoury.mod.block.AmmoShelfBlock;
import com.jamjoy.taczarmoury.mod.block.AmmoShelfBlockEntity;
import com.jamjoy.taczarmoury.mod.block.GunRackBlock;
import com.jamjoy.taczarmoury.mod.block.GunRackBlockEntity;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlock;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlockEntity;
import com.jamjoy.taczarmoury.mod.menu.DisplayMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/** Everything TaCZ Armoury Gun Displays registers (same ids as the NeoForge 1.21.1 mod). */
public final class Reg {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, TaczArmoury.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TaczArmoury.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TaczArmoury.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, TaczArmoury.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TaczArmoury.MODID);

    public static final RegistryObject<WallDisplayBlock> WALL_DISPLAY_STEEL = block("wall_display_steel", () -> new WallDisplayBlock(panel(MapColor.METAL)));
    public static final RegistryObject<WallDisplayBlock> WALL_DISPLAY_TAN = block("wall_display_tan", () -> new WallDisplayBlock(panel(MapColor.SAND)));
    public static final RegistryObject<AmmoShelfBlock> AMMO_SHELF = block("ammo_shelf", () -> new AmmoShelfBlock(panel(MapColor.METAL)));
    public static final RegistryObject<GunRackBlock> GUN_RACK = block("gun_rack", () -> new GunRackBlock(panel(MapColor.METAL)));

    public static final RegistryObject<BlockItem> WALL_DISPLAY_STEEL_ITEM = item(WALL_DISPLAY_STEEL);
    public static final RegistryObject<BlockItem> WALL_DISPLAY_TAN_ITEM = item(WALL_DISPLAY_TAN);
    public static final RegistryObject<BlockItem> AMMO_SHELF_ITEM = item(AMMO_SHELF);
    public static final RegistryObject<BlockItem> GUN_RACK_ITEM = item(GUN_RACK);

    public static final RegistryObject<BlockEntityType<WallDisplayBlockEntity>> WALL_DISPLAY_BE = BLOCK_ENTITIES.register("wall_display",
            () -> BlockEntityType.Builder.of(WallDisplayBlockEntity::new, WALL_DISPLAY_STEEL.get(), WALL_DISPLAY_TAN.get()).build(null));
    public static final RegistryObject<BlockEntityType<AmmoShelfBlockEntity>> AMMO_SHELF_BE = BLOCK_ENTITIES.register("ammo_shelf",
            () -> BlockEntityType.Builder.of(AmmoShelfBlockEntity::new, AMMO_SHELF.get()).build(null));
    public static final RegistryObject<BlockEntityType<GunRackBlockEntity>> GUN_RACK_BE = BLOCK_ENTITIES.register("gun_rack",
            () -> BlockEntityType.Builder.of(GunRackBlockEntity::new, GUN_RACK.get()).build(null));

    public static final RegistryObject<MenuType<DisplayMenu>> DISPLAY_MENU =
            MENUS.register("display", () -> new MenuType<>(DisplayMenu::clientWall, FeatureFlags.DEFAULT_FLAGS));
    public static final RegistryObject<MenuType<DisplayMenu>> RACK_MENU =
            MENUS.register("gun_rack", () -> new MenuType<>(DisplayMenu::clientRack, FeatureFlags.DEFAULT_FLAGS));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.tacz_armoury"))
            .icon(() -> new ItemStack(WALL_DISPLAY_STEEL_ITEM.get()))
            .displayItems((params, out) -> {
                out.accept(WALL_DISPLAY_STEEL_ITEM.get());
                out.accept(WALL_DISPLAY_TAN_ITEM.get());
                out.accept(AMMO_SHELF_ITEM.get());
                out.accept(GUN_RACK_ITEM.get());
            })
            .build());

    private Reg() {
    }

    private static <B extends Block> RegistryObject<B> block(String name, Supplier<B> s) {
        return BLOCKS.register(name, s);
    }

    private static RegistryObject<BlockItem> item(RegistryObject<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static BlockBehaviour.Properties panel(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(2.0f, 6.0f).sound(SoundType.METAL).noOcclusion();
    }

    static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        TABS.register(modBus);
    }
}
