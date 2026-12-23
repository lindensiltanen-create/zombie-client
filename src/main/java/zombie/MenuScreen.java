package zombie;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static int tab = 0;

    public MenuScreen() { super(Component.literal("Zombie Client")); }

    private int left() { return width / 2 - 150; }
    private int top() { return height / 2 - 90; }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(left(), top(), left() + 300, top() + 180, 0xF0080B09);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int x = left(), y = top();
        g.drawString(font, "ZOMBIE CLIENT", x + 10, y + 10, 0xFF8FBC94);
        String[][] tabs = ZombieClient.TABS;
        for (int i = 0; i < tabs.length; i++) {
            int ty = y + 30 + i * 22;
            if (i == tab) g.fill(x + 8, ty, x + 80, ty + 18, 0xFF8FBC94);
            g.drawString(font, tabs[i][0], x + 14, ty + 5, i == tab ? 0xFF06120A : 0xFFEAFFEF, false);
        }
        for (int i = 1; i < tabs[tab].length; i++) {
            int by = y + 30 + (i - 1) * 24;
            boolean on = ZombieClient.ON.contains(tabs[tab][i]);
            g.fill(x + 90, by, x + 292, by + 20, on ? 0xFF1A2A1E : 0xFF101511);
            g.drawString(font, tabs[tab][i], x + 98, by + 6, 0xFFEAFFEF);
            g.drawString(font, on ? "ON" : "OFF", x + 266, by + 6, on ? 0xFF8FBC94 : 0xFF93A596);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = left(), y = top();
        String[][] tabs = ZombieClient.TABS;
        for (int i = 0; i < tabs.length; i++) {
            int ty = y + 30 + i * 22;
            if (mx >= x + 8 && mx < x + 80 && my >= ty && my < ty + 18) { tab = i; return true; }
        }
        for (int i = 1; i < tabs[tab].length; i++) {
            int by = y + 30 + (i - 1) * 24;
            if (mx >= x + 90 && mx < x + 292 && my >= by && my < by + 20) {
                String name = tabs[tab][i];
                if (!ZombieClient.ON.remove(name)) ZombieClient.ON.add(name);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
