package org.example;

public class ValueLocation {
    private String fileName;
    private int startPosition;
    private int dataSize;

    public ValueLocation(String fileName, int startPosition, int dataSize) {
        this.fileName = fileName;
        this.startPosition = startPosition;
        this.dataSize = dataSize;
    }

    public String getFileName() {
        return fileName;
    }

    public int getStartPosition() {
        return startPosition;
    }

    public int getDataSize() {
        return dataSize;
    }
}