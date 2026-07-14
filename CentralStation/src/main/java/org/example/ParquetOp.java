package org.example;

import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.parquet.avro.AvroParquetWriter;
import org.apache.parquet.hadoop.ParquetFileWriter;
import org.apache.parquet.hadoop.ParquetWriter;
import org.apache.parquet.hadoop.metadata.CompressionCodecName;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class ParquetOp {

    private static final Schema WEATHER_STATUS_SCHEMA = new Schema.Parser().parse(
            "{"
                    + "\"type\": \"record\","
                    + "\"name\": \"WeatherStatus\","
                    + "\"namespace\": \"com.example.weather\","
                    + "\"fields\": ["
                    + "{\"name\": \"station_id\", \"type\": \"long\"},"
                    + "{\"name\": \"s_no\", \"type\": \"long\"},"
                    + "{\"name\": \"battery_status\", \"type\": \"string\"},"
                    + "{\"name\": \"status_timestamp\", \"type\": \"long\"},"
                    + "{\"name\": \"humidity\", \"type\": \"int\"},"
                    + "{\"name\": \"temperature\", \"type\": \"int\"},"
                    + "{\"name\": \"wind_speed\", \"type\": \"int\"}"
                    + "]"
                    + "}");
    private final HashMap<Long, List<GenericRecord>> stationsRecords;
    private final int batchSize;
    Schema schema = new Schema.Parser().parse(String.valueOf(WEATHER_STATUS_SCHEMA));

    public ParquetOp(int size) {
        batchSize = size;
        stationsRecords = new HashMap<>();
    }

    public void writeToParquetFile(String filePath, List<GenericRecord> records) throws IOException {
        Configuration conf = new Configuration();
        ParquetWriter<GenericRecord> writer = AvroParquetWriter
                .<GenericRecord>builder(new Path(filePath))
                .withSchema(schema)
                .withConf(conf)
                .withCompressionCodec(CompressionCodecName.SNAPPY)
                .withWriteMode(ParquetFileWriter.Mode.OVERWRITE)
                .build();

        for (GenericRecord record : records) {
            writer.write(record);
        }
        writer.close();
    }

    public GenericRecord Record(Message message) {
        GenericRecord record = new GenericData.Record(schema);
        record.put("station_id", message.getStation_id());
        record.put("s_no", message.getS_no());
        record.put("battery_status", message.getBattery_status());
        record.put("status_timestamp", message.getStatus_timestamp());
        record.put("humidity", message.getWeather().getHumidity());
        record.put("wind_speed", message.getWeather().getWindSpeed());
        record.put("temperature", message.getWeather().getTemperature());

        return record;
    }

    public String Filename() {
        String name = "weather";
        long timestamp = System.currentTimeMillis();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd-HHmm");
        String timestampStr = dateFormat.format(new Date(timestamp));
        // Concatenate the base filename and the timestamp string to form the unique filename
        return name + "-" + timestampStr + ".parquet";
    }

    public void messagesConsumer(Message message, String parquetFilesPath) throws IOException {
        GenericRecord record = Record(message);
        List<GenericRecord> temp;
        if (stationsRecords.containsKey(message.getStation_id())) {
            temp = stationsRecords.get(message.getStation_id());
        } else {
            temp = new ArrayList<>();
        }
        temp.add(record);
        stationsRecords.put(message.getStation_id(), temp);
        if (temp.size() >= batchSize) {
            String fileName = Filename();
            String path = parquetFilesPath + "/" + LocalDate.now().toString() + "/" + message.getStation_id() + "/" + fileName;
            System.out.println("fileName " + path);
            writeToParquetFile(path, temp);
            temp.clear();
        }
    }
}

