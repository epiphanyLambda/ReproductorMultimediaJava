package model;

import java.io.File;
import java.util.*;

public class MediaModel {

    private List<MediaFile> media = new ArrayList<>();

    public void loadDirectory(File dir) {
        media.clear();
        loadRecursive(dir);
    }

    private void loadRecursive(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File f : files) {
            if (f.isDirectory()) loadRecursive(f);
            else addIfValid(f);
        }
    }

    public void loadSingleFile(File file) {
        media.clear();
        addIfValid(file);
    }

    public void loadMultiple(File[] files) {
        media.clear();
        for (File f : files) {
            if (f.isDirectory()) loadRecursive(f);
            else addIfValid(f);
        }
    }

    private void addIfValid(File f) {
        String n = f.getName().toLowerCase();

        if (n.endsWith(".jpg") || n.endsWith(".png") || n.endsWith(".jpeg"))
            media.add(new MediaFile(f.getAbsolutePath(), "image"));

        else if (n.endsWith(".mp4") || n.endsWith(".avi") || n.endsWith(".mkv"))
            media.add(new MediaFile(f.getAbsolutePath(), "video"));
    }

    public List<MediaFile> getMedia() { return media; }

    public void delete(int index) {
        if (index >= 0 && index < media.size()) {
            new File(media.get(index).getPath()).delete();
            media.remove(index);
        }
    }
}