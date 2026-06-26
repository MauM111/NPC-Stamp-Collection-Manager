import data.CSVHandler;
import service.UserManager;
import service.StampManager;
import ui.LoginFrame;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        CSVHandler.getInstance().initialise();
        // Force table colors at UIManager level - overrides system LAF
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", new Color(25, 30, 50));
        UIManager.put("Table.selectionBackground", new Color(25, 90, 175));
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.gridColor", new Color(210, 215, 230));
        UIManager.put("Table.alternateRowColor", new Color(248, 249, 252));
        UIManager.put("TableHeader.background", new Color(25, 55, 110));
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("TabbedPane.foreground", new Color(25, 30, 50));
        UIManager.put("TabbedPane.selected", Color.WHITE);
        final UserManager userManager = new UserManager();
        final StampManager stampManager = new StampManager();
        SwingUtilities.invokeLater(() -> {
            new LoginFrame(userManager).setVisible(true);
        });
    }
}
