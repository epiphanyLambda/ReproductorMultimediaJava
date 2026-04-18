package model;

public class MediaFile {
    private String path;
    private String type;

    public MediaFile(String path, String type) {
        this.path = path;
        this.type = type;
    }

    public String getPath() { return path; }
    public String getType() { return type; }
}