package org.example;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Record {
    byte[] record; //[]

    //              ---------------------------------------------
    // Record:      | (int)keySize, (int)valueSize, key, value  |
    //              ---------------------------------------------
    // Constructor to initialize the Record object with key and value
    public Record(String key, String value) {
        byte[] keyBytes = key.getBytes();
        byte[] valueBytes = value.getBytes();
        int keySize = keyBytes.length;
        int valueSize = valueBytes.length;
        // Allocate space for the record byte array
        ByteBuffer buffer = ByteBuffer.allocate(8 + keySize + valueSize);
        // Store the sizes of key and value as integers in the record byte array
        buffer.putInt(keySize);
        buffer.putInt(valueSize);
        // Store key and value bytes in the record byte array
        buffer.put(keyBytes);
        buffer.put(valueBytes);
        // Assign the assembled byte array to the final record variable
        record = buffer.array();
    }

    // Method to print the key and the value of the record
    public void printRecord() {
        int keySize = getIntFromBytes(record, 0);
        int valueSize = getIntFromBytes(record, 4);
        String key = new String(record, 8, keySize);
        String value = new String(record, 8 + keySize, valueSize);

        // Print the key-value pair
        System.out.println("Key--> " + key + "\nValue--> " + value);
    }

    // Method to retrieve the record byte array
    public byte[] getRecord() {
        return record;
    }

    // Method to write the record byte array to a file
    public void writeRecord(String filePath) {
        try {
            // Write the record byte array to the specified file path
            Files.write(Path.of(filePath), record, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Method to extract an integer from a byte array
    private int getIntFromBytes(byte[] bytes, int startIndex) {
        return ByteBuffer.wrap(bytes, startIndex, 4).getInt();
    }
}