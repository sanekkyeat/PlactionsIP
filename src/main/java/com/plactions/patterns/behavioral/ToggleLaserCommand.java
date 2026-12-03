package com.plactions.patterns.behavioral;

import com.plactions.model.LaserTile;
import com.plactions.model.Player;
import com.plactions.patterns.structural.LevelComponent;
import com.plactions.patterns.structural.TileGroup;

public class ToggleLaserCommand implements ActionCommand {
    private final TileGroup levelComposite;

    public ToggleLaserCommand(TileGroup levelComposite) {
        this.levelComposite = levelComposite;
    }

    @Override
    public void execute(Player player) {
        toggleAllLasers();
    }

    @Override
    public void undo(Player player) {
        toggleAllLasers();
    }

    private void toggleAllLasers() {
        for (LevelComponent component : levelComposite.getChildren()) {
            if (component instanceof LaserTile laser) {
                laser.toggleState();
            }
        }
    }

    @Override
    public String getName() {
        return "LASER OFF/ON";
    }
}