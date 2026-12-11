package com.gokturk.lobby;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public class GokturkDonutLobbyMod implements ClientModInitializer {

    private static final int OUTER_RADIUS = 14;
    private static final int INNER_RADIUS = 5;

    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    static {
        GLYPHS.put('G', new String[]{
                " ### ",
                "#   #",
                "#    ",
                "# ###",
                "#   #",
                "#   #",
                " ### "
        });
        GLYPHS.put('O', new String[]{
                " ### ",
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                " ### "
        });
        GLYPHS.put('K', new String[]{
                "#   #",
                "#  # ",
                "# #  ",
                "##   ",
                "# #  ",
                "#  # ",
                "#   #"
        });
        GLYPHS.put('T', new String[]{
                "#####",
                "  #  ",
                "  #  ",
                "  #  ",
                "  #  ",
                "  #  ",
                "  #  "
        });
        GLYPHS.put('U', new String[]{
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                "#   #",
                " ### "
        });
        GLYPHS.put('R', new String[]{
                "#### ",
                "#   #",
                "#   #",
                "#### ",
                "# #  ",
                "#  # ",
                "#   #"
        });
        GLYPHS.put('S', new String[]{
                " ####",
                "#    ",
                "#    ",
                " ### ",
                "    #",
                "    #",
                "#### "
        });
        GLYPHS.put('M', new String[]{
                "#   #",
                "## ##",
                "# # #",
                "#   #",
                "#   #",
                "#   #",
                "#   #"
        });
        GLYPHS.put('P', new String[]{
                "#### ",
                "#   #",
                "#   #",
                "#### ",
                "#    ",
                "#    ",
                "#    "
        });
    }

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> registerCommands(dispatcher));
    }

    private void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommandManager.literal("gokturklobby")
                .executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    LocalPlayer player = mc.player;
                    if (player == null || mc.level == null) {
                        return 0;
                    }
                    BlockPos anchor = player.blockPosition().relative(player.getDirection(), OUTER_RADIUS + 3);
                    buildDonutLobbyAndBanner(mc, anchor);
                    player.displayClientMessage(Component.literal("§6[Göktürk] §aDonut Lobby ve GöktürkSMP blok yazısı oluşturuldu."), false);
                    return 1;
                }));
    }

    private void buildDonutLobbyAndBanner(Minecraft mc, BlockPos center) {
        int baseY = center.getY();

        // 1. Temizleme alanı ve Donut platformu
        for (int dx = -OUTER_RADIUS - 2; dx <= OUTER_RADIUS + 2; dx++) {
            for (int dz = -OUTER_RADIUS - 2; dz <= OUTER_RADIUS + 2; dz++) {
                double distSq = dx * dx + dz * dz;
                double outerSq = OUTER_RADIUS * OUTER_RADIUS;
                double innerSq = INNER_RADIUS * INNER_RADIUS;

                for (int dy = 1; dy <= 10; dy++) {
                    setBlock(mc, center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }

                if (distSq <= outerSq && distSq >= innerSq) {
                    boolean rim = distSq >= (OUTER_RADIUS - 1.5) * (OUTER_RADIUS - 1.5);
                    boolean innerEdge = distSq <= (INNER_RADIUS + 1.3) * (INNER_RADIUS + 1.3);

                    BlockState floorState;
                    if (rim) {
                        floorState = ((Math.abs(dx + dz) % 2) == 0)
                                ? Blocks.CHISELED_DEEPSLATE.defaultBlockState()
                                : Blocks.SPRUCE_PLANKS.defaultBlockState();
                    } else if (innerEdge) {
                        floorState = Blocks.POLISHED_ANDESITE.defaultBlockState();
                    } else {
                        floorState = ((dx + dz) % 2 == 0)
                                ? Blocks.DEEPSLATE_TILES.defaultBlockState()
                                : Blocks.SMOOTH_STONE.defaultBlockState();
                    }
                    setBlock(mc, center.offset(dx, 0, dz), floorState);

                    // Dış halka korkuluk ve fener detayları
                    if (rim && (Math.abs(dx) == OUTER_RADIUS || Math.abs(dz) == OUTER_RADIUS || (dx * dx + dz * dz) >= (OUTER_RADIUS - 1) * (OUTER_RADIUS - 1))) {
                        if (Math.abs(dx) % 4 == 0 && Math.abs(dz) % 4 == 0) {
                            setBlock(mc, center.offset(dx, 1, dz), Blocks.DARK_OAK_FENCE.defaultBlockState());
                            setBlock(mc, center.offset(dx, 2, dz), Blocks.LANTERN.defaultBlockState());
                        } else if ((Math.abs(dx) + Math.abs(dz)) % 3 == 0) {
                            setBlock(mc, center.offset(dx, 1, dz), Blocks.AZALEA_LEAVES.defaultBlockState());
                        }
                    }
                } else if (distSq < innerSq) {
                    // Donut ortasındaki çökük halka tabanı ve aydınlatma halkası
                    setBlock(mc, center.offset(dx, -1, dz), Blocks.DARK_PRISMARINE.defaultBlockState());
                    if (distSq <= 2.2) {
                        setBlock(mc, center.offset(dx, -1, dz), Blocks.SEA_LANTERN.defaultBlockState());
                    }
                }
            }
        }

        // 2. Arka duvarda bloklarla "GÖKTÜRKSMP" yazısı
        String text = "GOKTURKSMP";
        int glyphWidth = 5;
        int glyphHeight = 7;
        int spacing = 1;
        int totalWidth = text.length() * (glyphWidth + spacing) - spacing;

        int wallZ = center.getZ() + OUTER_RADIUS + 4;
        int startX = center.getX() - (totalWidth / 2);
        int startY = baseY + 2;

        // Arka koyu dekoratif duvar
        for (int wx = startX - 3; wx <= startX + totalWidth + 2; wx++) {
            for (int wy = startY - 2; wy <= startY + glyphHeight + 2; wy++) {
                setBlock(mc, new BlockPos(wx, wy, wallZ + 2), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                if (wy == startY - 2 || wy == startY + glyphHeight + 2) {
                    setBlock(mc, new BlockPos(wx, wy, wallZ + 1), Blocks.GOLD_BLOCK.defaultBlockState());
                }
            }
        }

        // Harfleri blok matrisi olarak yerleştir
        int cursorX = startX;
        for (int i = 0; i < text.length(); i++) {
            char ch = Character.toUpperCase(text.charAt(i));
            String[] pattern = GLYPHS.get(ch);
            if (pattern != null) {
                for (int row = 0; row < glyphHeight; row++) {
                    String line = pattern[row];
                    int yPos = startY + (glyphHeight - 1 - row);
                    for (int col = 0; col < glyphWidth; col++) {
                        if (line.charAt(col) == '#') {
                            int xPos = cursorX + col;
                            BlockState frontBlock = (i >= 7)
                                    ? Blocks.GOLD_BLOCK.defaultBlockState()
                                    : Blocks.YELLOW_CONCRETE.defaultBlockState();
                            BlockState shadowBlock = Blocks.ORANGE_CONCRETE.defaultBlockState();

                            setBlock(mc, new BlockPos(xPos, yPos, wallZ), frontBlock);
                            setBlock(mc, new BlockPos(xPos, yPos, wallZ + 1), shadowBlock);
                        }
                    }
                }
            }
            cursorX += glyphWidth + spacing;
        }
    }

    private void setBlock(Minecraft mc, BlockPos pos, BlockState state) {
        if (mc.level != null) {
            mc.level.setBlock(pos, state, 3);
        }
    }
                  }
