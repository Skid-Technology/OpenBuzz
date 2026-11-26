package org.stellardev.anticheat.client;

public class ClientBrandRule implements BrandMatcher {
    private final ClientBrand brand;
    private final String channel;

    @Override
    public String getName() {
        return this.brand.getDisplayName();
    }

    @Override
    public boolean isHacked() {
        return this.brand.isHacked();
    }

    public ClientBrand getBrand() {
        return this.brand;
    }

    public String getChannel() {
        return this.channel;
    }

    public ClientBrandRule(ClientBrand brand, String channel) {
        this.brand = brand;
        this.channel = channel;
    }
}
