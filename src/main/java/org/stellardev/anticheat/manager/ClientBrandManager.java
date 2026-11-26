package org.stellardev.anticheat.manager;

import java.util.HashSet;
import java.util.Set;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.client.ClientBrand;
import org.stellardev.anticheat.client.ClientBrandRule;
import org.stellardev.anticheat.data.PlayerData;

public class ClientBrandManager {
    private final AntiCheat plugin = AntiCheat.getInstance();
    private final Set<ClientBrandRule> brandRules = new HashSet<>();

    public ClientBrandManager() {
        this.registerBrand(ClientBrand.HYPERIUM, "hyperium");
        this.registerBrand(ClientBrand.CHEAT_BREAKER, "CB-Client");
        this.registerBrand(ClientBrand.WORLD_DOWNLOADER, "WDL|INIT");
        this.registerBrand(ClientBrand.HACKED_CLIENT_A, "LOLIMAHCKER");
        this.registerBrand(ClientBrand.HACKED_CLIENT_A2, "#unbanearwax");
        this.registerBrand(ClientBrand.HACKED_CLIENT_A3, "EROUAXWASHERE");
        this.registerBrand(ClientBrand.HACKED_CLIENT_A4, "EARWAXWASHERE");
        this.registerBrand(ClientBrand.HACKED_CLIENT_A5, this.decodeChannel("CQR^A@HZPKKR_CDJJH_"));
        this.registerBrand(ClientBrand.HACKED_CLIENT_B, "cock");
        this.registerBrand(ClientBrand.HACKED_CLIENT_B2, "lmaohax");
        this.registerBrand(ClientBrand.HACKED_CLIENT_B3, "reach");
        this.registerBrand(ClientBrand.HACKED_CLIENT_B4, "gg");
        this.registerBrand(ClientBrand.HACKED_CLIENT_C, "n");
        this.registerBrand(ClientBrand.HACKED_CLIENT_C2, "MCnetHandler");
        this.registerBrand(ClientBrand.HACKED_CLIENT_D, "customGuiOpenBspkrs");
        this.registerBrand(ClientBrand.HACKED_CLIENT_D2, "0SO1Lk2KASxzsd");
        this.registerBrand(ClientBrand.HACKED_CLIENT_D3, "mincraftpvphcker");
        this.registerBrand(ClientBrand.HACKED_CLIENT_E, "i like cocks");
    }

    private String decodeChannel(String encoded) {
        char[] chars = encoded.toCharArray();

        for (int i = 0; i < chars.length; i++) {
            chars[i] = (char)(chars[i] ^ 13 % (i + 1));
        }

        return new String(chars);
    }

    public void handlePayload(PlayerData data, String channel, String payload) {
        if (payload != null && channel != null) {
            this.brandRules
                .stream()
                .filter(rule -> rule.getChannel().equalsIgnoreCase(channel))
                .findFirst()
                .ifPresent(rule -> data.setClientBrand(rule.getBrand()));
            if (channel.startsWith("CRYSTAL")) {
                data.setClientBrand(ClientBrand.HACKED_CLIENT_F);
            }

            if (data.getClientBrand() == ClientBrand.UNKNOWN) {
                payload = payload.replaceAll("[^a-zA-Z0-9_-]", "");
                if (channel.equals("MC|Brand") || channel.equals("minecraft:brand")) {
                    if (payload.contains("lunarclient")) {
                        data.setClientBrand(ClientBrand.LUNAR);
                    } else if (payload.contains("PLC")) {
                        data.setClientBrand(ClientBrand.PVPLOUNGE);
                    } else if (payload.contains("fmlforge")) {
                        data.setClientBrand(ClientBrand.FORGE);
                    } else if (payload.contains("hyperium")) {
                        data.setClientBrand(ClientBrand.FORGE);
                    } else if (payload.equals("vanilla")) {
                        data.setClientBrand(ClientBrand.VANILLA);
                    } else {
                        data.setClientBrand(ClientBrand.CUSTOM);
                        data.getClientBrand().setCustomBrand(payload);
                    }
                }
            }
        }
    }

    private void registerBrand(ClientBrand brand, String channel) {
        this.brandRules.add(new ClientBrandRule(brand, channel));
    }
}
