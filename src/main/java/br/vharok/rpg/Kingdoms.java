package br.vharok.rpg;

import br.vharok.Vharok;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Povoados espalhados pelo mundo: uma celula de 640 blocos tem um reino, cidade ou taverna,
 * construido quando um jogador se aproxima.
 */
final class Kingdoms {
    private static final int CELL = 640;

    enum Type { REINO, CIDADE, TAVERNA }

    record Site(long id, Type type, int x, int z, String name) {}

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "vharok");
    private static final Supplier<AttachmentType<List<Long>>> BUILT = ATTACHMENTS.register("built_sites",
            () -> AttachmentType.<List<Long>>builder(() -> new ArrayList<Long>())
                    .serialize(Codec.LONG.listOf().<List<Long>>xmap(ArrayList::new, l -> l).fieldOf("sites")).build());

    static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    static Site site(ServerLevel level, int cx, int cz) {
        long id = ((long) cx << 32) ^ (cz & 0xffffffffL);
        RandomSource r = RandomSource.create(level.getSeed() ^ (id * 341873128712L + 132897987541L));
        int x = cx * CELL + 160 + r.nextInt(CELL - 320);
        int z = cz * CELL + 160 + r.nextInt(CELL - 320);
        Type type = Type.values()[r.nextInt(3)];
        return new Site(id, type, x, z, Npcs.name(r) + (r.nextBoolean() ? "heim" : "mar"));
    }

    /** Povoados das nove celulas ao redor. */
    static List<Site> nearby(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        List<Site> out = new ArrayList<>();
        int cx = Math.floorDiv(player.getBlockX(), CELL);
        int cz = Math.floorDiv(player.getBlockZ(), CELL);
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) out.add(site(level, cx + i, cz + j));
        }
        out.sort((a, b) -> Double.compare(distance(player, a), distance(player, b)));
        return out;
    }

    static double distance(ServerPlayer player, Site s) {
        return Math.hypot(player.getX() - s.x(), player.getZ() - s.z());
    }

    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 60 != 0) return;
        ServerLevel level = (ServerLevel) player.level();
        if (level.dimension() != Level.OVERWORLD || Progress.clazz(player).isEmpty()) return;
        populateStart(level, player);
        Site s = nearby(player).get(0);
        if (distance(player, s) > 90) return;
        List<Long> built = level.getData(BUILT.get());
        if (built.contains(s.id())) return;
        built.add(s.id());
        build(level, s);
        player.sendSystemMessage(Component.translatable("vharok.site.found",
                Component.translatable("vharok.site." + s.type().name().toLowerCase(java.util.Locale.ROOT)), s.name()));
    }

    /** Os locais de inicio criados na escolha do personagem tambem ganham habitantes. */
    private static void populateStart(ServerLevel level, ServerPlayer player) {
        for (BlockPos pos : level.getData(Vharok.PLACES.get()).values()) {
            long id = pos.asLong() | Long.MIN_VALUE;
            if (player.blockPosition().distSqr(pos) > 48 * 48) continue;
            List<Long> built = level.getData(BUILT.get());
            if (built.contains(id)) continue;
            built.add(id);
            Npcs.spawn(level, pos.offset(1, 0, 0), Npcs.Job.ARAUTO);
            Npcs.spawn(level, pos.offset(-1, 0, 0), Npcs.Job.TAVERNEIRO);
            Npcs.spawn(level, pos.offset(0, 0, 1), Npcs.Job.GUARDA);
        }
    }

    static void build(ServerLevel level, Site s) {
        level.getChunk(s.x() >> 4, s.z() >> 4);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s.x(), s.z());
        BlockPos c = new BlockPos(s.x(), Math.max(y, level.getSeaLevel() + 1), s.z());
        RandomSource r = RandomSource.create(s.id());
        switch (s.type()) {
            case TAVERNA -> tavern(level, c);
            case CIDADE -> town(level, c, r);
            case REINO -> kingdom(level, c, r);
        }
    }

    // ---- construcao ----
    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    private static void fill(ServerLevel level, BlockPos c, int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
        BlockState state = block.defaultBlockState();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(x0, y0, z0), c.offset(x1, y1, z1))) set(level, p, state);
    }

    private static void clear(ServerLevel level, BlockPos c, int half, int height) {
        fill(level, c, -half, -4, -half, half, -2, half, Blocks.DIRT);
        fill(level, c, -half, -1, -half, half, -1, half, Blocks.GRASS_BLOCK);
        fill(level, c, -half, 0, -half, half, height, half, Blocks.AIR);
    }

    /** Casa 7x7 com porta ao sul, janelas, cama, lampiao e bloco de trabalho. */
    private static void house(ServerLevel level, BlockPos c, Block wall, Block roof, Block work, Npcs.Job job) {
        fill(level, c, -3, -1, -3, 3, -1, 3, Blocks.SPRUCE_PLANKS);
        fill(level, c, -3, 0, -3, 3, 3, 3, wall);
        fill(level, c, -2, 0, -2, 2, 3, 2, Blocks.AIR);
        for (int x : new int[] {-3, 3}) {
            for (int z : new int[] {-3, 3}) fill(level, c, x, 0, z, x, 3, z, Blocks.OAK_LOG);
        }
        fill(level, c, -3, 4, -3, 3, 4, 3, roof);
        fill(level, c, -2, 5, -2, 2, 5, 2, roof);
        fill(level, c, -3, 1, -1, -3, 1, 1, Blocks.GLASS);
        fill(level, c, 3, 1, -1, 3, 1, 1, Blocks.GLASS);
        door(level, c.offset(0, 0, 3));
        bed(level, c.offset(-2, 0, -1));
        set(level, c.offset(2, 0, -2), work.defaultBlockState());
        set(level, c.offset(0, 3, 0), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        Npcs.spawn(level, c, job);
    }

    private static void door(ServerLevel level, BlockPos pos) {
        BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
        set(level, pos, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(level, pos.above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /** Pe em pos, cabeceira um bloco ao norte. */
    private static void bed(ServerLevel level, BlockPos pos) {
        BlockState bed = Blocks.BED.red().defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        set(level, pos, bed.setValue(BedBlock.PART, BedPart.FOOT));
        set(level, pos.north(), bed.setValue(BedBlock.PART, BedPart.HEAD));
    }

    private static void square(ServerLevel level, BlockPos c) {
        fill(level, c, -3, -1, -3, 3, -1, 3, Blocks.STONE_BRICKS);
        fill(level, c, -1, 0, -1, 1, 0, 1, Blocks.COBBLESTONE);
        set(level, c, Blocks.WATER.defaultBlockState());
        set(level, c.offset(2, 0, 2), Blocks.BELL.defaultBlockState());
    }

    private static void tavern(ServerLevel level, BlockPos c) {
        clear(level, c, 9, 9);
        fill(level, c, -7, -1, -5, 7, -1, 5, Blocks.DARK_OAK_PLANKS);
        fill(level, c, -7, 0, -5, 7, 4, 5, Blocks.SPRUCE_PLANKS);
        fill(level, c, -6, 0, -4, 6, 4, 4, Blocks.AIR);
        fill(level, c, -7, 5, -5, 7, 5, 5, Blocks.DARK_OAK_PLANKS);
        for (int x : new int[] {-7, 7}) {
            for (int z : new int[] {-5, 5}) fill(level, c, x, 0, z, x, 5, z, Blocks.OAK_LOG);
            fill(level, c, x, 1, -2, x, 2, 2, Blocks.GLASS);
        }
        door(level, c.offset(0, 0, 5));
        fill(level, c, -5, 0, -2, 1, 0, -2, Blocks.OAK_PLANKS);   // balcao
        for (int x = -5; x <= 5; x += 2) fill(level, c, x, 0, -4, x, 0, -4, Blocks.BARREL);
        for (int x : new int[] {-4, 0, 4}) set(level, c.offset(x, 4, 0), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        for (int x : new int[] {-5, 3, 5}) bed(level, c.offset(x, 0, 3));
        set(level, c.offset(2, 0, -3), Blocks.SMOKER.defaultBlockState());
        set(level, c.offset(6, 0, 0), Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        set(level, c.offset(-6, 0, 0), Blocks.GRINDSTONE.defaultBlockState());
        set(level, c.offset(3, 0, 1), Blocks.BELL.defaultBlockState());
        Npcs.spawn(level, c.offset(-2, 0, -3), Npcs.Job.TAVERNEIRO);
        Npcs.spawn(level, c.offset(4, 0, 0), Npcs.Job.ARAUTO);
        Npcs.spawn(level, c.offset(-4, 0, 1), Npcs.Job.GUARDA);
    }

    private static void town(ServerLevel level, BlockPos c, RandomSource r) {
        clear(level, c, 20, 10);
        fill(level, c, -18, -1, -1, 18, -1, 1, Blocks.DIRT_PATH);
        fill(level, c, -1, -1, -18, 1, -1, 18, Blocks.DIRT_PATH);
        square(level, c);
        Block wall = r.nextBoolean() ? Blocks.OAK_PLANKS : Blocks.SPRUCE_PLANKS;
        house(level, c.offset(-11, 0, -11), wall, Blocks.DARK_OAK_PLANKS, Blocks.CARTOGRAPHY_TABLE, Npcs.Job.ARAUTO);
        house(level, c.offset(11, 0, -11), wall, Blocks.DARK_OAK_PLANKS, Blocks.SMITHING_TABLE, Npcs.Job.FERREIRO);
        house(level, c.offset(-11, 0, 11), wall, Blocks.DARK_OAK_PLANKS, Blocks.COMPOSTER, Npcs.Job.FAZENDEIRO);
        house(level, c.offset(11, 0, 11), wall, Blocks.DARK_OAK_PLANKS, Blocks.GRINDSTONE, Npcs.Job.GUARDA);
        house(level, c.offset(0, 0, -13), wall, Blocks.DARK_OAK_PLANKS, Blocks.BARREL, Npcs.Job.PESCADOR);
    }

    private static void kingdom(ServerLevel level, BlockPos c, RandomSource r) {
        clear(level, c, 30, 18);
        fill(level, c, -28, -1, -1, 28, -1, 1, Blocks.STONE_BRICKS);
        fill(level, c, -1, -1, -28, 1, -1, 28, Blocks.STONE_BRICKS);
        // muralha, portoes e torres
        for (int side : new int[] {-28, 28}) {
            fill(level, c, -28, 0, side, 28, 4, side, Blocks.STONE_BRICKS);
            fill(level, c, side, 0, -28, side, 4, 28, Blocks.STONE_BRICKS);
            fill(level, c, -2, 0, side, 2, 3, side, Blocks.AIR);
            fill(level, c, side, 0, -2, side, 3, 2, Blocks.AIR);
        }
        for (int x : new int[] {-28, 28}) {
            for (int z : new int[] {-28, 28}) {
                fill(level, c, x - 2, 0, z - 2, x + 2, 9, z + 2, Blocks.STONE_BRICKS);
                set(level, c.offset(x, 10, z), Blocks.LANTERN.defaultBlockState());
            }
        }
        // castelo ao norte
        fill(level, c, -8, 0, -26, 8, 9, -13, Blocks.STONE_BRICKS);
        fill(level, c, -7, 0, -25, 7, 8, -14, Blocks.AIR);
        fill(level, c, -2, 0, -13, 2, 3, -13, Blocks.AIR);
        fill(level, c, -1, -1, -25, 1, -1, -13, Blocks.GOLD_BLOCK);
        set(level, c.offset(0, 0, -24), Blocks.GOLD_BLOCK.defaultBlockState());  // trono
        for (int x : new int[] {-5, 5}) {
            for (int z : new int[] {-23, -17}) {
                fill(level, c, x, 0, z, x, 7, z, Blocks.OAK_LOG);
                set(level, c.offset(x + (x < 0 ? 1 : -1), 3, z), Blocks.LANTERN.defaultBlockState());
            }
        }
        Npcs.spawn(level, c.offset(0, 0, -20), Npcs.Job.ARAUTO);
        Npcs.spawn(level, c.offset(3, 0, -15), Npcs.Job.GUARDA);
        Npcs.spawn(level, c.offset(-3, 0, -15), Npcs.Job.GUARDA);
        square(level, c);
        house(level, c.offset(-18, 0, -12), Blocks.OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.SMITHING_TABLE, Npcs.Job.FERREIRO);
        house(level, c.offset(18, 0, -12), Blocks.OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.BLAST_FURNACE, Npcs.Job.ARMEIRO);
        house(level, c.offset(-18, 0, 10), Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.LECTERN, Npcs.Job.ESCRIBA);
        house(level, c.offset(18, 0, 10), Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.BREWING_STAND, Npcs.Job.SACERDOTE);
        house(level, c.offset(-9, 0, 18), Blocks.OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.COMPOSTER, Npcs.Job.FAZENDEIRO);
        house(level, c.offset(9, 0, 18), Blocks.OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.FLETCHING_TABLE, Npcs.Job.CACADOR);
    }

    private Kingdoms() {}
}
