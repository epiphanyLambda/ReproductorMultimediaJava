package view;

import javax.swing.*;
import java.awt.*;
import javafx.embed.swing.JFXPanel;

public class MainView extends JFrame {

    public JButton openBtn = new JButton("Abrir");
    public JButton deleteBtn = new JButton("Eliminar");
    public JButton playBtn = new JButton("Presentación");
    public JButton videoPlay = new JButton("⏯");

    public JSlider progress = new JSlider();
    public JSlider volume = new JSlider(0, 100, 50);

    public JSpinner timeSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));

    public JPanel strip = new JPanel();

    public JLabel display = new JLabel("", JLabel.CENTER);
    public JFXPanel jfxPanel = new JFXPanel();

    // 🔥 IMPORTANTE
    public JPanel mediaPanel = new JPanel(new CardLayout());

    public MainView() {
        setTitle("Carrusel Multimedia PRO");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        display.setOpaque(true);
        display.setBackground(Color.BLACK);

        strip.setLayout(new FlowLayout(FlowLayout.LEFT));

        // 🔥 CardLayout
        mediaPanel.add(display, "IMAGE");
        mediaPanel.add(jfxPanel, "VIDEO");

        add(mediaPanel, BorderLayout.CENTER);
        add(new JScrollPane(strip), BorderLayout.SOUTH);

        JPanel top = new JPanel();
        top.add(openBtn);
        top.add(deleteBtn);
        top.add(new JLabel("Tiempo:"));
        top.add(timeSpinner);
        top.add(playBtn);
        top.add(videoPlay);
        top.add(progress);
        top.add(new JLabel("Vol"));
        top.add(volume);

        add(top, BorderLayout.NORTH);
    }
}