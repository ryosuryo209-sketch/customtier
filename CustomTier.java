package id.customtier;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CustomTier implements ClientModInitializer {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("customtier.json");
    private static final Gson GSON = new Gson();
    // Kunci "@self" dan "@all" tidak mungkin bentrok dengan nickname
    private static Map<String, String> tiers = new HashMap<>();

    @Override
    public void onInitializeClient() {
        load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
            ClientCommands.literal("tier")
                .then(ClientCommands.literal("set")
                    .then(ClientCommands.argument("nama", StringArgumentType.word())
                        .then(ClientCommands.argument("teks", StringArgumentType.greedyString())
                            .executes(c -> {
                                put(StringArgumentType.getString(c, "nama").toLowerCase(Locale.ROOT),
                                    StringArgumentType.getString(c, "teks"));
                                c.getSource().sendFeedback(Component.literal("Tier disimpan"));
                                return 1;
                            }))))
                .then(ClientCommands.literal("self")
                    .then(ClientCommands.argument("teks", StringArgumentType.greedyString())
                        .executes(c -> {
                            put("@self", StringArgumentType.getString(c, "teks"));
                            c.getSource().sendFeedback(Component.literal("Tier kamu disimpan"));
                            return 1;
                        })))
                .then(ClientCommands.literal("all")
                    .then(ClientCommands.argument("teks", StringArgumentType.greedyString())
                        .executes(c -> {
                            put("@all", StringArgumentType.getString(c, "teks"));
                            c.getSource().sendFeedback(Component.literal("Tier semua player lain disimpan"));
                            return 1;
                        })))
                .then(ClientCommands.literal("remove")
                    .then(ClientCommands.argument("nama", StringArgumentType.word())
                        .executes(c -> {
                            String n = StringArgumentType.getString(c, "nama").toLowerCase(Locale.ROOT);
                            tiers.remove(n.equals("self") ? "@self" : n.equals("all") ? "@all" : n);
                            save();
                            c.getSource().sendFeedback(Component.literal("Tier dihapus"));
                            return 1;
                        })))
                .then(ClientCommands.literal("clear").executes(c -> {
                    tiers.clear();
                    save();
                    c.getSource().sendFeedback(Component.literal("Semua tier dihapus"));
                    return 1;
                }))
        ));
    }

    public static Component decorate(String name, Component original) {
        boolean self = name.equalsIgnoreCase(Minecraft.getInstance().getUser().getName());
        String tier = self ? tiers.get("@self")
            : tiers.getOrDefault(name.toLowerCase(Locale.ROOT), tiers.get("@all"));
        if (tier == null) return original;
        // &c, &l, dst. jadi kode warna Minecraft
        String colored = tier.replaceAll("&([0-9a-fk-or])", "\u00a7$1");
        return Component.empty()
            .append(Component.literal(colored + "\u00a7r \u00a77| \u00a7r"))
            .append(original);
    }

    private static void put(String key, String value) {
        tiers.put(key, value);
        save();
    }

    private static void load() {
        try {
            if (Files.exists(FILE)) {
                Map<String, String> data = GSON.fromJson(Files.readString(FILE),
                    new TypeToken<HashMap<String, String>>() {}.getType());
                if (data != null) tiers = data;
            }
        } catch (Exception e) {
            System.err.println("[CustomTier] gagal memuat: " + e);
        }
    }

    private static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(tiers));
        } catch (Exception e) {
            System.err.println("[CustomTier] gagal menyimpan: " + e);
        }
    }
}
