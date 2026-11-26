package org.stellardev.anticheat.manager;

import org.stellardev.anticheat.gui.impl.MainGui;

public class GuiManager {
    private final MainGui mainGui = new MainGui();

    public MainGui getMainGui() {
        return this.mainGui;
    }
}
