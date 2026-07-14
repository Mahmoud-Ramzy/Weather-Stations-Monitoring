package org.example;

public interface IBitcask {
    public void appendRecord(String key, String message);

    public String readCurrRecords(String key);

    public void scheduleCompression(long interval);

    public void performCompression();

    public void recovery();
}