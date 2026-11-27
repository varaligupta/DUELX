
package com.duelx;

import javax.swing.SwingUtilities;
import com.duelx.ui.WelcomeFrame;

public class DUELX {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            WelcomeFrame frame = new WelcomeFrame();
            frame.setVisible(true);
        });

    }
}
