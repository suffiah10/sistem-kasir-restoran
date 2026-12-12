
package main;

import view.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager
                                .getCrossPlatformLookAndFeelClassName());

            } catch (Exception e) {

                System.out.println(
                        "Menggunakan tampilan bawaan Java");
            }

            new LoginFrame().setVisible(true);
        });
    }
}
