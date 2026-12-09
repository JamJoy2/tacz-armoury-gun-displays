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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything TaCZ Armoury Gun Displays registers. */
public final class Reg {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TaczArmoury.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TaczArmoury.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TaczArmoury.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, TaczArmoury.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TaczArmoury.MODID);

    // Wall Display: a pegboard panel, two colours (dark wood for older buildings later)
    public static final DeferredBlock<WallDisplayBlock> WALL_DISPLAY_STEEL = BLOCKS.register("wall_display_steel",
            () -> new WallDisplayBlock(panel(MapColor.METAL)));
    public static final DeferredBlock<WallDisplayBlock> WALL_DISPLAY_TAN = BLOCKS.register("wall_display_tan",
            () -> new WallDisplayBlock(panel(MapColor.SAND)));
    public static final DeferredItem<BlockItem> WALL_DISPLAY_STEEL_ITEM = ITEMS.registerSimpleBlockItem(WALL_DISPLAY_STEEL);
    public static final DeferredItem<BlockItem> WALL_DISPLAY_TAN_ITEM = ITEMS.registerSimpleBlockItem(WALL_DISPLAY_TAN);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WallDisplayBlockEntity>> WALL_DISPLAY_BE =
            BLOCK_ENTITIES.register("wall_display", () -> BlockEntityType.Builder.of(WallDisplayBlockEntity::new,
                    WALL_DISPLAY_STEEL.get(), WALL_DISPLAY_TAN.get()).build(null));

    // 0.3.0 Ammo Shelf: ammo and ammo boxes standing on two shelves
    public static final DeferredBlock<AmmoShelfBlock> AMMO_SHELF = BLOCKS.register("ammo_shelf",
            () -> new AmmoShelfBlock(panel(MapColor.METAL)));
    public static final DeferredItem<BlockItem> AMMO_SHELF_ITEM = ITEMS.registerSimpleBlockItem(AMMO_SHELF);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmmoShelfBlockEntity>> AMMO_SHELF_BE =
            BLOCK_ENTITIES.register("ammo_shelf", () -> BlockEntityType.Builder.of(AmmoShelfBlockEntity::new, AMMO_SHELF.get()).build(null));

    // 0.4.0 Gun Rack: a floor rack, four long guns standing upright
    public static final DeferredBlock<GunRackBlock> GUN_RACK = BLOCKS.register("gun_rack",
            () -> new GunRackBlock(panel(MapColor.METAL)));
    public static final DeferredItem<BlockItem> GUN_RACK_ITEM = ITEMS.registerSimpleBlockItem(GUN_RACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GunRackBlockEntity>> GUN_RACK_BE =
            BLOCK_ENTITIES.register("gun_rack", () -> BlockEntityType.Builder.of(GunRackBlockEntity::new, GUN_RACK.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<DisplayMenu>> DISPLAY_MENU =
            MENUS.register("display", () -> new MenuType<>(DisplayMenu::clientWall, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<DisplayMenu>> RACK_MENU =
            MENUS.register("gun_rack", () -> new MenuType<>(DisplayMenu::clientRack, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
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
