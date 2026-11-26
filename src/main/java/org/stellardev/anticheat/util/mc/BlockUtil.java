package org.stellardev.anticheat.util.mc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.math.MathHelper;

public final class BlockUtil {
    private static final BoundingBox[] BLOCK_BOXES = new BoundingBox[512];
    private static final BoundingBox EMPTY_BOX = new BoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    private static final BoundingBox FULL_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    private static final BoundingBox PARTIAL_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    private static final BoundingBox FENCE_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 1.5, 1.0);
    private static final BoundingBox CARPET_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
    private static final BoundingBox DAYLIGHT_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 0.375, 1.0);
    private static final BoundingBox CHEST_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 0.875, 1.0);
    private static final BoundingBox ENCHANT_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);
    private static final BoundingBox BED_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 0.5625, 1.0);
    private static final BoundingBox SKULL_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    private static final BoundingBox LILY_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 0.09375, 1.0);
    private static final BoundingBox FLOWER_POT_BOX = new BoundingBox(0.3125, 0.0, 0.3125, 0.6875, 0.375, 0.6875);
    private static final BoundingBox DIODE_BOX = new BoundingBox(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
    public static final Set<Material> LIQUIDS = new HashSet<>(Arrays.asList(Material.STATIONARY_WATER, Material.STATIONARY_LAVA, Material.WATER, Material.LAVA));
    public static final Set<Material> WATER = new HashSet<>(Arrays.asList(Material.STATIONARY_WATER, Material.WATER));
    public static final Set<Material> LAVA = new HashSet<>(Arrays.asList(Material.STATIONARY_LAVA, Material.LAVA));
    public static final Set<Material> CLIMBABLES = new HashSet<>(Arrays.asList(Material.LADDER, Material.VINE));
    public static final Set<Material> SLIMES = new HashSet<>();
    public static final Set<Material> ICES = new HashSet<>(Arrays.asList(Material.ICE, Material.PACKED_ICE));
    public static final Set<Material> WEBS = new HashSet<>(Collections.singletonList(Material.WEB));
    private static final int MAX_VOLUME;

    private static Block getBlockAsync(Location location) {
        return location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4) ? location.getBlock() : null;
    }

    public static boolean isOnGround(Player player, BoundingBox box, double minY, List<Block> blocks) {
        return blocks.stream().filter(Objects::nonNull).filter(block -> isSolid(block.getType())).map(block -> {
            BoundingBox blockBox = getBoxForOrdinal(block.getType().ordinal());
            if (blockBox == null) {
                return false;
            }

            BoundingBox offsetBox = blockBox.offset(block);
            return offsetBox.getMinY() <= minY && box.intersects(offsetBox);
        }).filter(Boolean::booleanValue).findFirst().orElse(false);
    }

    public static boolean collidesWithSolid(Player player, BoundingBox box, List<Block> blocks) {
        return blocks.stream().filter(Objects::nonNull).filter(block -> isSolid(block.getType())).map(block -> {
            BoundingBox blockBox = getBoxForOrdinal(block.getType().ordinal());
            if (blockBox == null) {
                return false;
            }

            BoundingBox offsetBox = blockBox.offset(block);
            return box.intersects(offsetBox);
        }).filter(Boolean::booleanValue).findFirst().orElse(false);
    }

    public static boolean hasPartialBlock(Player player, BoundingBox box, List<Block> blocks) {
        return blocks.stream()
            .filter(Objects::nonNull)
            .filter(block -> isSolid(block.getType()))
            .filter(block -> getBoxForOrdinal(block.getType().ordinal()) != EMPTY_BOX)
            .map(block -> {
                BoundingBox blockBox = getBoxForOrdinal(block.getType().ordinal());
                return blockBox != null && blockBox != FULL_BOX;
            })
            .filter(Boolean::booleanValue)
            .findFirst()
            .orElse(false);
    }

    public static List<Block> getBlocksInBox(PlayerData data, Player player, BoundingBox box) {
        List<Block> blocks = new ArrayList<>();
        int minX = MathHelper.floor(box.getMinX());
        int maxX = MathHelper.floor(box.getMaxX());
        int minY = Math.max(0, MathHelper.floor(box.getMinY()));
        int maxY = Math.min(MathHelper.floor(box.getMaxY()), 255);
        int minZ = MathHelper.floor(box.getMinZ());
        int maxZ = MathHelper.floor(box.getMaxZ());
        int volume = (maxX - minX) * (maxY - minY) * (maxZ - minZ);
        if (Math.abs(volume) > MAX_VOLUME) {
            return new ArrayList<>();
        } else {
            World world = player.getWorld();

            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (player.getWorld().isChunkLoaded(x >> 4, z >> 4)) {
                        for (int y = minY - 1; y <= maxY; y++) {
                            blocks.add(world.getBlockAt(x, y, z));
                        }
                    }
                }
            }

            return blocks;
        }
    }

    public static void getBlockIfLoaded(World world, int x, int y, int z, Consumer<Block> consumer) {
        if (world.isChunkLoaded(x >> 4, z >> 4)) {
            consumer.accept(world.getBlockAt(x, y, z));
        }
    }

    public static boolean collidesWithMaterials(List<Block> blocks, BoundingBox box, Set<Material> materials) {
        return blocks.stream().filter(Objects::nonNull).filter(block -> materials.contains(block.getType())).map(block -> {
            BoundingBox blockBox = getBoxForOrdinal(block.getType().ordinal());
            if (blockBox == null) {
                blockBox = new BoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            }

            BoundingBox offsetBox = blockBox.offset(block);
            return box.intersects(offsetBox);
        }).filter(Boolean::booleanValue).findFirst().orElse(false);
    }

    public static boolean collidesWithAnyBlock(Player player, BoundingBox box, List<Block> blocks) {
        return blocks.stream()
            .filter(Objects::nonNull)
            .filter(block -> block.getType() != Material.AIR)
            .filter(block -> getBoxForOrdinal(block.getType().ordinal()) != EMPTY_BOX)
            .map(block -> {
                BoundingBox blockBox = getBoxForOrdinal(block.getType().ordinal());
                if (blockBox == null) {
                    blockBox = new BoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                }

                BoundingBox offsetBox = blockBox.offset(block);
                return box.intersects(offsetBox);
            })
            .filter(Boolean::booleanValue)
            .findFirst()
            .orElse(false);
    }

    public static boolean collidesWithMaterials(Player player, BoundingBox box, Set<Material> materials, List<Block> blocks) {
        return blocks.stream().filter(Objects::nonNull).filter(block -> materials.contains(block.getType())).map(block -> {
            BoundingBox blockBox = getBoxForOrdinal(block.getType().ordinal());
            if (blockBox == null) {
                blockBox = new BoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            }

            BoundingBox offsetBox = blockBox.offset(block);
            return box.intersects(offsetBox);
        }).findFirst().filter(Boolean::booleanValue).orElse(false);
    }

    public static BoundingBox getBoxForOrdinal(int ordinal) {
        return BLOCK_BOXES[ordinal];
    }

    public static boolean isSolid(Material material) {
        if (!material.isBlock()) {
            return false;
        }

        switch (material) {
            case LADDER:
            case COCOA:
            case FLOWER_POT:
            case SKULL:
            case CARPET:
            case WATER_LILY:
            case SNOW:
            case STONE:
            case GRASS:
            case DIRT:
            case COBBLESTONE:
            case WOOD:
            case BEDROCK:
            case SAND:
            case GRAVEL:
            case GOLD_ORE:
            case IRON_ORE:
            case COAL_ORE:
            case LOG:
            case LEAVES:
            case SPONGE:
            case GLASS:
            case LAPIS_ORE:
            case LAPIS_BLOCK:
            case DISPENSER:
            case SANDSTONE:
            case NOTE_BLOCK:
            case BED_BLOCK:
            case PISTON_STICKY_BASE:
            case PISTON_BASE:
            case PISTON_EXTENSION:
            case WOOL:
            case PISTON_MOVING_PIECE:
            case GOLD_BLOCK:
            case IRON_BLOCK:
            case DOUBLE_STEP:
            case STEP:
            case BRICK:
            case TNT:
            case BOOKSHELF:
            case MOSSY_COBBLESTONE:
            case OBSIDIAN:
            case MOB_SPAWNER:
            case WOOD_STAIRS:
            case CHEST:
            case DIAMOND_ORE:
            case DIAMOND_BLOCK:
            case WORKBENCH:
            case SOIL:
            case FURNACE:
            case BURNING_FURNACE:
            case SIGN_POST:
            case WOODEN_DOOR:
            case COBBLESTONE_STAIRS:
            case WALL_SIGN:
            case IRON_DOOR_BLOCK:
            case REDSTONE_ORE:
            case GLOWING_REDSTONE_ORE:
            case ICE:
            case SNOW_BLOCK:
            case CACTUS:
            case CLAY:
            case JUKEBOX:
            case FENCE:
            case PUMPKIN:
            case NETHERRACK:
            case SOUL_SAND:
            case GLOWSTONE:
            case JACK_O_LANTERN:
            case CAKE_BLOCK:
            case STAINED_GLASS:
            case TRAP_DOOR:
            case MONSTER_EGGS:
            case SMOOTH_BRICK:
            case HUGE_MUSHROOM_1:
            case HUGE_MUSHROOM_2:
            case IRON_FENCE:
            case THIN_GLASS:
            case MELON_BLOCK:
            case FENCE_GATE:
            case BRICK_STAIRS:
            case SMOOTH_STAIRS:
            case MYCEL:
            case NETHER_BRICK:
            case NETHER_FENCE:
            case NETHER_BRICK_STAIRS:
            case ENCHANTMENT_TABLE:
            case BREWING_STAND:
            case CAULDRON:
            case ENDER_PORTAL_FRAME:
            case ENDER_STONE:
            case DRAGON_EGG:
            case REDSTONE_LAMP_OFF:
            case REDSTONE_LAMP_ON:
            case WOOD_DOUBLE_STEP:
            case WOOD_STEP:
            case SANDSTONE_STAIRS:
            case EMERALD_ORE:
            case ENDER_CHEST:
            case EMERALD_BLOCK:
            case SPRUCE_WOOD_STAIRS:
            case BIRCH_WOOD_STAIRS:
            case JUNGLE_WOOD_STAIRS:
            case COMMAND:
            case BEACON:
            case COBBLE_WALL:
            case ANVIL:
            case TRAPPED_CHEST:
            case DAYLIGHT_DETECTOR:
            case REDSTONE_BLOCK:
            case QUARTZ_ORE:
            case HOPPER:
            case QUARTZ_BLOCK:
            case QUARTZ_STAIRS:
            case DROPPER:
            case STAINED_CLAY:
            case HAY_BLOCK:
            case HARD_CLAY:
            case COAL_BLOCK:
            case STAINED_GLASS_PANE:
            case LEAVES_2:
            case LOG_2:
            case ACACIA_STAIRS:
            case DARK_OAK_STAIRS:
            case PACKED_ICE:
            case RED_SANDSTONE:
            case SLIME_BLOCK:
            case BARRIER:
            case IRON_TRAPDOOR:
            case PRISMARINE:
            case SEA_LANTERN:
            case DOUBLE_STONE_SLAB2:
            case RED_SANDSTONE_STAIRS:
            case STONE_SLAB2:
            case SPRUCE_FENCE_GATE:
            case BIRCH_FENCE_GATE:
            case JUNGLE_FENCE_GATE:
            case DARK_OAK_FENCE_GATE:
            case ACACIA_FENCE_GATE:
            case SPRUCE_FENCE:
            case BIRCH_FENCE:
            case JUNGLE_FENCE:
            case DARK_OAK_FENCE:
            case ACACIA_FENCE:
            case STANDING_BANNER:
            case WALL_BANNER:
            case DAYLIGHT_DETECTOR_INVERTED:
            case SPRUCE_DOOR:
            case BIRCH_DOOR:
            case JUNGLE_DOOR:
            case ACACIA_DOOR:
            case DARK_OAK_DOOR:
            case DIODE_BLOCK_OFF:
            case DIODE_BLOCK_ON:
            case REDSTONE_COMPARATOR_OFF:
            case REDSTONE_COMPARATOR_ON:
                return true;
            default:
                return false;
        }
    }

    private BlockUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    static {
        if (!AntiCheat.getInstance().isLegacy17()) {
            SLIMES.add(Material.SLIME_BLOCK);
        }

        for (int i = 0; i < Material.values().length; i++) {
            Material material = Material.values()[i];
            String name = material.name();
            if (material.isSolid() && !name.contains("_PLATE") && !name.contains("SIGN_POST")) {
                BLOCK_BOXES[i] = FULL_BOX;
            } else if (name.contains("_PLATE") || name.contains("SIGN_POST")) {
                BLOCK_BOXES[i] = EMPTY_BOX;
            }

            if (material.getId() == 36) {
                BLOCK_BOXES[i] = EMPTY_BOX;
            }

            if (name.contains("SNOW")) {
                BLOCK_BOXES[i] = PARTIAL_BOX;
            }

            if (name.contains("FLOWER_POT")) {
                BLOCK_BOXES[i] = FLOWER_POT_BOX;
            }

            if (name.contains("WATER_LILY")) {
                BLOCK_BOXES[i] = LILY_BOX;
            }

            if (name.contains("SKULL")) {
                BLOCK_BOXES[i] = SKULL_BOX;
            }

            if (name.contains("BED_BLOCK")) {
                BLOCK_BOXES[i] = BED_BOX;
            }

            if (name.contains("DIODE") || name.contains("COMPARATOR")) {
                BLOCK_BOXES[i] = DIODE_BOX;
            }

            if (name.contains("ENCHANT")) {
                BLOCK_BOXES[i] = ENCHANT_BOX;
            }

            if (name.contains("CHEST") || name.contains("BREWING_STAND")) {
                BLOCK_BOXES[i] = CHEST_BOX;
            }

            if (name.contains("_STAIRS")) {
                BLOCK_BOXES[i] = PARTIAL_BOX;
            }

            if (name.contains("SLAB") || name.contains("STEP")) {
                BLOCK_BOXES[i] = PARTIAL_BOX;
            }

            if (name.contains("DOUBLE_STEP") || name.contains("CAKE_BLOCK") || name.contains("COCOA")) {
                BLOCK_BOXES[i] = PARTIAL_BOX;
            }

            if (name.contains("LADDER")) {
                BLOCK_BOXES[i] = PARTIAL_BOX;
            }

            if (name.contains("CLAY")) {
                BLOCK_BOXES[i] = FULL_BOX;
            }

            if (name.contains("FENCE") || name.contains("WALL")) {
                BLOCK_BOXES[i] = FENCE_BOX;
            }

            if (name.contains("CARPET")) {
                BLOCK_BOXES[i] = CARPET_BOX;
            }

            if (name.contains("DAYLIGHT")) {
                BLOCK_BOXES[i] = DAYLIGHT_BOX;
            }
        }

        MAX_VOLUME = (int)Math.pow(32.0, 3.0);
    }
}
