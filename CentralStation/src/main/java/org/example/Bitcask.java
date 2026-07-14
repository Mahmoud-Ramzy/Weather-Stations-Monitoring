package org.example;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Bitcask implements IBitcask {
    HashMap<String, ValueLocation> memTable;
    HashMap<String, ValueLocation> mergeTable;
    HashMap<String, String> valueMergeTable=new HashMap<>();
    String compressedFileName = (System.nanoTime()-1)+".data";
    String currFile = System.nanoTime() + ".data";
    String dirPath;
    int maxSize = 4096;
    // Constructor to initialize Bit-cask  with directoryPath and interval for compression
    public Bitcask(String directoryPath, long interval) {
        this.dirPath = directoryPath;

        if (Files.exists(Paths.get(dirPath))) {
            System.out.println("Dir exists");
            if (!Files.exists(Paths.get(dirPath + File.separator + currFile))) {
                System.out.println("Curr file doesn't exist, creating it...");
                try {
                    Files.createFile(Paths.get(dirPath + File.separator + currFile));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }else{
                System.out.println("Curr file exists");
            }
        } else {
            System.out.println("Directory doesn't exist, creating it...");
            try {
                Files.createDirectory(Paths.get(dirPath));
                Files.createFile(Paths.get(dirPath + File.separator + currFile));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        this.memTable = new HashMap<>();
        this.mergeTable = new HashMap<>();
        recovery();
        scheduleCompression(interval);
    }
    //Append Record to the end if the file.
    public void appendRecord(String key, String message) {
        System.out.println("appending record...");
        Record record = new Record(key, message);
        int fileSize ;
        try {
            fileSize = (int) Files.size(Paths.get(dirPath + File.separator + currFile));
            if( (fileSize + record.getRecord().length) > maxSize) {
                System.out.println("no space in curr file, creating new file...");
                closeAndCreateNewFile();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        memTable.put(key, new ValueLocation(currFile, fileSize, record.getRecord().length));
        record.writeRecord(dirPath + File.separator + currFile);
    }
    // Methode to close the file which exceeds the max size and create new file
    private void closeAndCreateNewFile() {
        File oldFile = new File(dirPath + File.separator + currFile);
        currFile = System.nanoTime() + ".data";
        try {
            Files.createFile(Paths.get(dirPath + File.separator + currFile));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    // Read record of memtable key from current file
    public String readCurrRecords(String key){
        return readRecord(key,true);
    }
    // Read record of mergeTable key from compressed file
    private String readCompressedRecord(String key){
        return readRecord(key,false);
    }
    // Reads a record from a file based on the provided key.
    private String readRecord(String key, boolean curr) {
        // Determine the hashmap to use based on the curr flag.
        HashMap<String, ValueLocation> table = curr ? memTable : mergeTable;
        if (table.containsKey(key)) {
            ValueLocation location = table.get(key);
            try (RandomAccessFile locToRead = new RandomAccessFile(dirPath + File.separator + location.getFileName(), "r")) {
                // Seek to the start position of the record.
                locToRead.seek(location.getStartPosition());
                byte[] readRecord = new byte[location.getDataSize()];
                // Read the entire record into the byte array.
                locToRead.readFully(readRecord);
                // Extract the key size and value size from the byte array.
                int currKeySize = ByteBuffer.wrap(readRecord, 0, 4).getInt();
                int currValSize = ByteBuffer.wrap(readRecord, 4, 4).getInt();
                // Extract the key and value from the byte array.
                String currKey = new String(Arrays.copyOfRange(readRecord, 8, 8 + currKeySize));
                String currValue = new String(Arrays.copyOfRange(readRecord, 8 + currKeySize, 8+currKeySize+currValSize));
                System.out.println("(Key--value) = ("+currKey+"--"+currValue+")");
                return currValue;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            System.out.println("Key doesn't exist");
            return "Key doesn't exist";
        }
    }
    // Schedules compression periodically at a fixed rate using a scheduled executor service.
    public void scheduleCompression(long interval) {
        // Create a scheduled executor service with a single thread
        ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(1);
        // Schedule compression to run at a fixed rate
        scheduledExecutorService.scheduleAtFixedRate(() -> performCompression(), interval, interval, TimeUnit.SECONDS);
    }
    // Performs compression when scheduled periodically at the specified interval.
    public void performCompression() {
        // Initialize the mergeTable
        mergeTable = new HashMap<>();
        // Get a list of files in the directory
        File directory = new File(dirPath);
        File[] oldFiles = directory.listFiles();
        // Sort old files based on the numerical part of their names in ascending order
        Arrays.sort(oldFiles, (o1, o2) -> {
            long first = Long.parseLong(o1.getName().split("\\.")[0]);
            long second = Long.parseLong(o2.getName().split("\\.")[0]);
            return (int) (first - second);
        });
        // If there are fewer than 2 files or exactly 2 but contains hint files, return without further processing
        if (oldFiles.length < 2 || (oldFiles.length == 3 && oldFiles[0].getName().contains("hint"))) {
            return;
        }
        // Process each old data file
        for (File oldFile : oldFiles) {
            if (!oldFile.getName().contains("hint") && !oldFile.getName().contains(currFile) ) {
                processDataFile(oldFile);
            }
        }
        try {
            Files.deleteIfExists(Paths.get(dirPath + File.separator + compressedFileName));
            Files.createFile(Paths.get(dirPath + File.separator + compressedFileName));
            System.out.println(" compressedFileName is :"+ compressedFileName);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        File compressedFile = new File(dirPath + File.separator + compressedFileName);

        // Write records to the new compressed file and update mergeTable with new file name and new offset
        for (String key : valueMergeTable.keySet()) {
            String val = valueMergeTable.get(key);
            Record record = new Record(key, val);
            ValueLocation newFilePosition = new ValueLocation(compressedFileName, (int) (compressedFile.length()), record.record.length);
            mergeTable.put(key, newFilePosition);
            record.writeRecord(dirPath + File.separator + compressedFileName);
        }
        // Create a hint file with values in mergeTable
        String hintName = compressedFileName.replace("data", "hint");
        createHintFile(hintName);
        // Delete old files that were used in compression
        for (File f : oldFiles) {
            if(f.getName().contains(compressedFileName) || f.getName().contains(hintName) ||  f.getName().contains(currFile) ){
                continue;
            }
            f.delete();
        }
        // Add compressed values to the current hashmap with values of the current file hashmap
        updateMemTable();
    }
    // Method to Process the data file.
    private void processDataFile(File fileName) {
        System.out.println("we are here prcessing file: "+fileName);
        // Read the content of the file into a byte array
        byte[] readIn = new byte[(int) fileName.length()];
        try (FileInputStream toRead = new FileInputStream(fileName)) {
            toRead.read(readIn);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        int i = 0;
        while (i < readIn.length) {
            // Extract the size of the key and value from the byte array
            int readKeySize = ByteBuffer.wrap(readIn, i, 4).getInt();
            int readValSize = ByteBuffer.wrap(readIn, i + 4, 4).getInt();
            // Extract the key and value strings from the byte array
            String readKey = new String(Arrays.copyOfRange(readIn, i + 8, i + 8 + readKeySize));
            System.out.println("Key: "+readKey);
            String readValue = new String(Arrays.copyOfRange(readIn, i + 8 + readKeySize, i + 8 + readKeySize + readValSize));
            // Create a value location object and add it to the merge table
            valueMergeTable.put(readKey, readValue);
            // Update the index counter
            i += 8 + readKeySize + readValSize;
        }
    }
    //Method Creates a hint file from the compressed file, with same name but .hint.
    private void createHintFile(String hintName){
        // Create a hint file by replacing "data" with "hint" in the compression name
        try {
            Files.deleteIfExists(Paths.get(dirPath + File.separator + hintName));
            Files.createFile(Paths.get(dirPath + File.separator + hintName));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // Iterate over the keys in the merge table
        for (String key : mergeTable.keySet()) {
            byte[] keyBytes = key.getBytes();
            byte[] hintRecord;
            //                  ----------------------------------------------------
            // hintRecord:      | (int)keySize, (int)offset, (int)recordSize, Key  |
            //                  ----------------------------------------------------
            ValueLocation recordLoc = mergeTable.get(key);
            // Allocate space for the hint record byte array
            ByteBuffer buffer = ByteBuffer.allocate(12 + keyBytes.length);
            // Copy the key size, start offset, record size, and key value bytes into the hint record
            buffer.putInt(keyBytes.length);
            buffer.putInt(recordLoc.getStartPosition());
            buffer.putInt(recordLoc.getDataSize());
            buffer.put(keyBytes);
            // Assign the assembled byte array to the final hint record variable
            hintRecord = buffer.array();
            try (FileOutputStream hintFile = new FileOutputStream(dirPath + File.separator + hintName, true)) {
                hintFile.write(hintRecord);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
    //Performs the recovery process when first open program, by loading hint files,sorting them based on their names,
    //processing each hint file, and then performing rehashing operations on the current file and merge table.
    public void recovery() {
        memTable = new HashMap<>();
        mergeTable = new HashMap<>();
        File dir = new File(dirPath);
        File[] hintFiles = dir.listFiles(pathname -> pathname.getName().contains("hint"));
        if (hintFiles.length == 0) {return;}
        processHintFile(hintFiles[0]);
        compressedFileName=hintFiles[0].getName().replace("hint", "data");
        System.out.println("Recovered compressedFileName is :"+ compressedFileName);
        // Perform rehashing on the current file and merge table
        updateCurrentFiles();
        updateMemTable();
    }
    //rehash from mergeTable
    private void updateMemTable(){
        for(String key: mergeTable.keySet()){
            if(!memTable.containsKey(key)){
                memTable.put(key,mergeTable.get(key));
            }
        }
        mergeTable = new HashMap<>();
    }
    //Processes the hint file, extracting key information and updating the merge table.
    private void processHintFile(File hintFile) {
        try (FileInputStream inputStream = new FileInputStream(hintFile)) {
            // Read the contents of the hint file into a buffer
            byte[] buffer = new byte[(int) hintFile.length()];
            inputStream.read(buffer);
            int i = 0;
            while (i < buffer.length) {
                // Extract key size, offset, record size, and key from the buffer
                int keySize = ByteBuffer.wrap(buffer, i, 4).getInt();
                int offset = ByteBuffer.wrap(buffer, i + 4, 4).getInt();
                int recordSize = ByteBuffer.wrap(buffer, i + 8, 4).getInt();
                String key = new String(Arrays.copyOfRange(buffer, i + 12, i + 12 + keySize));
                // Update merge table if the key is not already present
                if (!mergeTable.containsKey(key)) {
                    String dataFileName = hintFile.getName().replace("hint", "data");
                    mergeTable.put(key, new ValueLocation(dataFileName, offset, recordSize));
                }
                i += 12 + keySize;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    //  Reads and processes the current file for rehashing.
    private void processCurrFile(File currentFile) {
        try (FileInputStream inputStream = new FileInputStream(currentFile)) {
            // Read the contents of the hint file into a buffer
            byte[] buffer = new byte[(int) currentFile.length()];
            inputStream.read(buffer);
            int i = 0;
            while (i < buffer.length) {
                // Extract key size, offset, record size, and key from the buffer
                int currKeySize = ByteBuffer.wrap(buffer, i, 4).getInt();
                int currValSize = ByteBuffer.wrap(buffer, i + 4, 4).getInt();
                String key = new String(Arrays.copyOfRange(buffer, i + 8, i + 8 + currKeySize));
                // Update merge table if the key is not already present
                String currentFileName = currentFile.getName();
                memTable.put(key, new ValueLocation(currentFileName, i, 8 + currKeySize + currValSize));
                i += 8 + currKeySize + currValSize;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void updateCurrentFiles() {
        File dir = new File(dirPath);
        File[] nonCompressedFiles = dir.listFiles(pathname -> {
            String fileName = pathname.getName();
            return !fileName.contains("hint") && !fileName.contains(compressedFileName);
        });
        // Sort hint files based on their names
        Arrays.sort(nonCompressedFiles, (file1, file2) -> {
            long first = Long.parseLong(file1.getName().split("\\.")[0]);
            long second = Long.parseLong(file2.getName().split("\\.")[0]);
            return Long.compare(first, second);
        });
        Arrays.stream(nonCompressedFiles).forEach(this::processCurrFile);

    }
}