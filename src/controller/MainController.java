package controller;

import model.*;
import view.MainView;

import javax.swing.*;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Image;
import java.awt.event.*;
import java.awt.dnd.*;
import java.awt.datatransfer.*;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.awt.image.BufferedImage;

// JavaFX
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.media.*;
import javafx.util.Duration;

public class MainController {

    private MainView view;
    private MediaModel model;

    private int index = 0;
    private javax.swing.Timer timer;
    private MediaPlayer mediaPlayer;

    private boolean slideshowRunning = false;
    private boolean videoPlaying = true;

    private Map<String, ImageIcon> cache = new HashMap<>();

    public MainController(MainView view, MediaModel model) {
        this.view = view;
        this.model = model;

        initFX();
        initEvents();
        initKeyboard(); // 🔥 navegación con teclas
    }

    private void initFX() {
        Platform.runLater(() -> {
            view.jfxPanel.setScene(new Scene(new StackPane()));
        });
    }

    private void initEvents() {

        view.openBtn.addActionListener(e -> open());
        view.deleteBtn.addActionListener(e -> delete());

        view.playBtn.addActionListener(e -> toggleSlideshow());
        view.videoPlay.addActionListener(e -> toggleVideo());

        // barra progreso
        view.progress.addChangeListener(e -> {
            if (mediaPlayer != null && view.progress.getValueIsAdjusting()) {
                mediaPlayer.seek(Duration.seconds(view.progress.getValue()));
            }
        });

        // volumen
        view.volume.addChangeListener(e -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(view.volume.getValue() / 100.0);
            }
        });

        // Drag & Drop
        new DropTarget(view, new DropTargetAdapter() {
            public void drop(DropTargetDropEvent evt) {
                try {
                    evt.acceptDrop(DnDConstants.ACTION_COPY);
                    List<File> files = (List<File>) evt.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);

                    cache.clear();
                    model.loadMultiple(files.toArray(new File[0]));

                    index = 0;
                    updateStrip();
                    show();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
    }

    // ========================= TECLADO =========================
    private void initKeyboard() {

        InputMap im = view.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = view.getRootPane().getActionMap();

        im.put(KeyStroke.getKeyStroke("RIGHT"), "next");
        im.put(KeyStroke.getKeyStroke("LEFT"), "prev");
        im.put(KeyStroke.getKeyStroke("SPACE"), "play");

        am.put("next", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                next();
            }
        });

        am.put("prev", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                previous();
            }
        });

        am.put("play", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                toggleSlideshow();
            }
        });
    }

    // ========================= ABRIR =========================
    private void open() {

        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);

        if (chooser.showOpenDialog(view) == JFileChooser.APPROVE_OPTION) {

            File[] selected = chooser.getSelectedFiles();

            new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground() {
                    cache.clear();

                    if (selected.length > 0) {
                        model.loadMultiple(selected);
                    } else {
                        File f = chooser.getSelectedFile();
                        if (f.isDirectory()) model.loadDirectory(f);
                        else model.loadSingleFile(f);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    index = 0;
                    updateStrip();
                    show();
                }

            }.execute();
        }
    }

    // ========================= MOSTRAR =========================
    private void show() {

        List<MediaFile> list = model.getMedia();
        if (list.isEmpty()) return;

        MediaFile m = list.get(index);

        CardLayout cl = (CardLayout) view.mediaPanel.getLayout();

        if (m.getType().equals("image")) {

            stopVideo();
            cl.show(view.mediaPanel, "IMAGE");

            SwingUtilities.invokeLater(() -> {

                int w = view.display.getWidth();
                int h = view.display.getHeight();

                if (w <= 0) w = 800;
                if (h <= 0) h = 600;

                Image img = new ImageIcon(m.getPath()).getImage()
                        .getScaledInstance(w, h, Image.SCALE_SMOOTH);

                view.display.setIcon(new ImageIcon(img));
            });

        } else {

            cl.show(view.mediaPanel, "VIDEO");
            playVideo(m.getPath());
        }

        updateStrip();
    }

    // ========================= VIDEO =========================
    private void playVideo(String path) {

        Platform.runLater(() -> {
            try {
                stopVideo();

                Media media = new Media(new File(path).toURI().toString());
                mediaPlayer = new MediaPlayer(media);
                mediaPlayer.setCycleCount(1);

                MediaView mv = new MediaView(mediaPlayer);
                mv.setPreserveRatio(true);

                StackPane root = new StackPane();
                root.setStyle("-fx-background-color: black;");
                root.getChildren().add(mv);

                mv.fitWidthProperty().bind(root.widthProperty());
                mv.fitHeightProperty().bind(root.heightProperty());

                view.jfxPanel.setScene(new Scene(root));

                mediaPlayer.play();
                videoPlaying = true;

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void stopVideo() {
        Platform.runLater(() -> {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
                mediaPlayer = null;
            }
        });
    }

    private void toggleVideo() {
        if (mediaPlayer == null) return;

        if (videoPlaying) mediaPlayer.pause();
        else mediaPlayer.play();

        videoPlaying = !videoPlaying;
    }

    // ========================= SLIDESHOW =========================
    private void toggleSlideshow() {

        if (slideshowRunning) {
            if (timer != null) timer.stop();
            view.playBtn.setText("Presentación");
        } else {

            int delay = (int) view.timeSpinner.getValue() * 1000;

            timer = new javax.swing.Timer(delay, e -> {
                if (!model.getMedia().isEmpty()) {
                    if (model.getMedia().get(index).getType().equals("image")) {
                        next();
                    }
                }
            });

            timer.start();
            view.playBtn.setText("Pausar");
        }

        slideshowRunning = !slideshowRunning;
    }

    // ========================= NAVEGACIÓN =========================
    private void next() {
        if (model.getMedia().isEmpty()) return;

        index = (index + 1) % model.getMedia().size();
        show();
    }

    private void previous() {
        if (model.getMedia().isEmpty()) return;

        index--;
        if (index < 0) index = model.getMedia().size() - 1;

        show();
    }

    // ========================= THUMBNAILS =========================
    private void updateStrip() {

        view.strip.removeAll();

        int limit = Math.min(model.getMedia().size(), 50);

        for (int i = 0; i < limit; i++) {

            int idx = i;
            JLabel lbl = new JLabel();

            lbl.setIcon(getThumb(model.getMedia().get(i), 100, 80));

            if (i == index) {
                lbl.setBorder(BorderFactory.createLineBorder(Color.GREEN, 3));
            }

            lbl.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    index = idx;
                    show();
                }
            });

            view.strip.add(lbl);
        }

        view.strip.revalidate();
        view.strip.repaint();
    }

    private ImageIcon getThumb(MediaFile m, int w, int h) {

        if (cache.containsKey(m.getPath())) return cache.get(m.getPath());

        ImageIcon icon;

        try {
            if (m.getType().equals("image")) {

                Image img = new ImageIcon(m.getPath()).getImage()
                        .getScaledInstance(100, 80, Image.SCALE_FAST);

                icon = new ImageIcon(img);

            } else {
                icon = new ImageIcon(new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB));
            }

        } catch (Exception e) {
            icon = new ImageIcon(new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB));
        }

        cache.put(m.getPath(), icon);
        return icon;
    }

    private void delete() {
        model.delete(index);
        index = 0;
        updateStrip();
        show();
    }
}