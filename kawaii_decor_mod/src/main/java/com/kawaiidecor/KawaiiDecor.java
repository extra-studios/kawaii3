package com.kawaiidecor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class KawaiiDecor implements ModInitializer {
    public static final String MOD_ID = "kawaii_decor";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Box is in 1/16 block units, defined for a north-facing placement (matches the JSON models). */
    private record Decor(String id, double x1, double y1, double z1, double x2, double y2, double z2,
                         int light, BlockSoundGroup sound) {}

    private static final Decor[] DECOR = {
        new Decor("sakura_lantern", 4.0, 0.0, 4.0, 12.0, 13.0, 12.0, 12, BlockSoundGroup.LANTERN),
        new Decor("maneki_neko", 2.0, 0.0, 4.0, 14.0, 15.0, 11.0, 0, BlockSoundGroup.STONE),
        new Decor("bunny_plush", 4.0, 0.0, 4.0, 12.0, 16.0, 12.0, 0, BlockSoundGroup.WOOL),
        new Decor("zabuton_cushion", 2.0, 0.0, 2.0, 14.0, 4.0, 14.0, 0, BlockSoundGroup.WOOL),
        new Decor("strawberry_milk_lamp", 4.0, 0.0, 4.0, 12.0, 12.0, 12.0, 13, BlockSoundGroup.GLASS),
        new Decor("sakura_vase", 3.0, 0.0, 5.0, 13.0, 15.0, 11.0, 0, BlockSoundGroup.STONE),
        new Decor("cloud_lamp", 2.0, 0.0, 5.0, 14.0, 9.0, 11.0, 14, BlockSoundGroup.WOOL),
        new Decor("kokeshi_doll", 4.0, 0.0, 4.0, 12.0, 15.0, 12.0, 0, BlockSoundGroup.WOOD),
        new Decor("tea_set", 2.0, 0.0, 4.0, 14.0, 8.0, 12.0, 0, BlockSoundGroup.STONE),
        new Decor("dango_plate", 3.0, 0.0, 3.0, 13.0, 12.0, 13.0, 0, BlockSoundGroup.STONE) 
    };

    @Override
    public void onInitialize() {
        List<Item> items = new ArrayList<>();

        for (Decor d : DECOR) {
            final int light = d.light();
            AbstractBlock.Settings settings = AbstractBlock.Settings.create()
                    .mapColor(MapColor.PINK)
                    .strength(0.5f)
                    .sounds(d.sound())
                    .nonOpaque()
                    .pistonBehavior(PistonBehavior.DESTROY)
                    .luminance(state -> light);

            Identifier id = new Identifier(MOD_ID, d.id());
            Block block = Registry.register(Registries.BLOCK, id,
                    new DecorBlock(settings, d.x1(), d.y1(), d.z1(), d.x2(), d.y2(), d.z2()));
            Item item = Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
            items.add(item);
        }

        // ---- v1.1: tech decor ----
        registerExtra(items, "pc_case", new DecorBlock.Styled(
                AbstractBlock.Settings.create().mapColor(MapColor.PINK).strength(1.0f)
                        .sounds(BlockSoundGroup.METAL).nonOpaque()
                        .pistonBehavior(PistonBehavior.DESTROY).luminance(state -> 5),
                4, 0, 2, 12, 16, 14, 3));
        registerExtra(items, "dual_monitor", new DecorBlock(
                AbstractBlock.Settings.create().mapColor(MapColor.PINK).strength(0.8f)
                        .sounds(BlockSoundGroup.METAL).nonOpaque()
                        .pistonBehavior(PistonBehavior.DESTROY).luminance(state -> 7),
                0, 0, 3, 16, 13, 15));
        registerExtra(items, "kawaii_poster", new DecorBlock.Poster(
                AbstractBlock.Settings.create().mapColor(MapColor.PINK).strength(0.2f)
                        .sounds(BlockSoundGroup.WOOL).nonOpaque().noCollision()
                        .pistonBehavior(PistonBehavior.DESTROY)));

        // ---- v1.2: collectible figures (up to 3 per block) ----
        FigureBlock.FIGURE_BLOCK = Registry.register(Registries.BLOCK, new Identifier(MOD_ID, "figure_row"),
                new FigureBlock(AbstractBlock.Settings.create().mapColor(MapColor.PINK).strength(0.3f)
                        .sounds(BlockSoundGroup.STONE).nonOpaque().noCollision()
                        .pistonBehavior(PistonBehavior.DESTROY)));
        String[] figureIds = {"teal_idol", "pink_mage", "orange_ninja", "straw_hat", "checker_swordsman", "silver_elf", "neko_maid", "shrine_maiden", "kitsune", "plugsuit_pilot", "cat_mascot", "bunny_idol"};
        for (int i = 0; i < figureIds.length; i++) {
            Item figure = Registry.register(Registries.ITEM, new Identifier(MOD_ID, "figure_" + figureIds[i]),
                    new FigureBlock.FigureItem(new Item.Settings(), i + 1));
            FigureBlock.ITEMS[i + 1] = figure;
            items.add(figure);
        }

        // ---- v1.3: blank spacer figure ----
        Item blank = Registry.register(Registries.ITEM, new Identifier(MOD_ID, "blank_figure"),
                new FigureBlock.FigureItem(new Item.Settings(), FigureBlock.FIGURES));
        FigureBlock.ITEMS[FigureBlock.FIGURES] = blank;
        items.add(blank);

        // ---- v1.3: maximalist bedroom decor ----
        registerExtra(items, "fairy_lights", new WallDecor(soft(BlockSoundGroup.WOOL).noCollision().luminance(state -> 10), 0, 9, 14.5, 16, 14, 16, 3));
        registerExtra(items, "heart_mirror", new WallDecor(soft(BlockSoundGroup.WOOL).noCollision(), 1, 0, 14.5, 15, 16, 16, 3));
        registerExtra(items, "wall_hanging", new WallDecor(soft(BlockSoundGroup.WOOL).noCollision(), 0, 0, 14.5, 16, 16, 16, 3));
        registerExtra(items, "neon_sign", new WallDecor(soft(BlockSoundGroup.WOOL).noCollision().luminance(state -> 12), 0.8, 1, 14.8, 15.2, 15, 16, 3));
        registerExtra(items, "plush_pile", new DecorBlock.Styled(soft(BlockSoundGroup.WOOL), 2, 0, 3.5, 14, 16, 11.5, 3));
        registerExtra(items, "cloud_pouf", new DecorBlock.Styled(soft(BlockSoundGroup.WOOL), 1, 0, 1, 15, 9, 15, 3));
        registerExtra(items, "bedside_table", new DecorBlock.Styled(soft(BlockSoundGroup.WOOD).luminance(state -> state.get(DecorBlock.Styled.STYLE) == 0 ? 9 : 0), 2, 0, 3, 14, 15.5, 13, 2));
        registerExtra(items, "vanity_table", new DecorBlock.Styled(soft(BlockSoundGroup.WOOD).luminance(state -> 6), 1, 0, 5.8, 15, 16, 13, 2));
        registerExtra(items, "pillow_pile", new DecorBlock.Styled(soft(BlockSoundGroup.WOOL), 2, 0, 3, 14, 8, 13, 3));
        registerExtra(items, "cute_rug", new DecorBlock.Styled(soft(BlockSoundGroup.WOOL).noCollision(), 0, 0, 0, 16, 1.2, 16, 3));
        registerExtra(items, "plant_pots", new DecorBlock.Styled(soft(BlockSoundGroup.STONE), 3, 0, 3, 13, 14, 13, 3));
        registerExtra(items, "sweets_display", new DecorBlock.Styled(soft(BlockSoundGroup.GLASS), 3, 0, 3, 13, 12, 13, 3));

        // ---- v1.4: showcase PC + desk tech ----
        registerExtra(items, "showcase_pc", new DecorBlock.Styled(
                AbstractBlock.Settings.create().mapColor(MapColor.WHITE).strength(1.0f)
                        .sounds(BlockSoundGroup.GLASS).nonOpaque()
                        .pistonBehavior(PistonBehavior.DESTROY).luminance(state -> 8),
                0.5, 0, 1, 15.5, 14.5, 15, 3));
        DeskBlock.DESK_BLOCK = Registry.register(Registries.BLOCK, new Identifier(MOD_ID, "desk_tech"),
                new DeskBlock(soft(BlockSoundGroup.METAL).strength(0.5f)
                        .luminance(state -> state.get(DeskBlock.MONITOR) != 0 ? 7 : 0)));
        DeskBlock.MONITOR_ITEM = Registry.register(Registries.ITEM, new Identifier(MOD_ID, "white_monitor"),
                new DeskBlock.DeskItem(new Item.Settings(), 1));
        DeskBlock.ANGLED_ITEM = Registry.register(Registries.ITEM, new Identifier(MOD_ID, "angled_monitor"),
                new DeskBlock.DeskItem(new Item.Settings(), 2));
        DeskBlock.KEYBOARD_ITEM = Registry.register(Registries.ITEM, new Identifier(MOD_ID, "white_keyboard"),
                new DeskBlock.DeskItem(new Item.Settings(), 0));
        items.add(DeskBlock.MONITOR_ITEM);
        items.add(DeskBlock.ANGLED_ITEM);
        items.add(DeskBlock.KEYBOARD_ITEM);

        Registry.register(Registries.ITEM_GROUP, new Identifier(MOD_ID, "main"),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(items.get(0)))
                        .displayName(Text.translatable("itemGroup." + MOD_ID + ".main"))
                        .entries((context, entries) -> items.forEach(i -> entries.add(i)))
                        .build());

        LOGGER.info("Kawaii Decor loaded: {} cute items registered", items.size());
    }

    private static AbstractBlock.Settings soft(BlockSoundGroup sound) {
        return AbstractBlock.Settings.create().mapColor(MapColor.PINK).strength(0.3f)
                .sounds(sound).nonOpaque().pistonBehavior(PistonBehavior.DESTROY);
    }

    private static void registerExtra(List<Item> items, String name, Block block) {
        Identifier id = new Identifier(MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        items.add(Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings())));
    }
}
