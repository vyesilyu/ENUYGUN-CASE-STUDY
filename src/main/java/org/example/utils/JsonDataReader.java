package org.example.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;

public class JsonDataReader {

    public static Object[][] getJsonData(String jsonFilePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        
        // Reading JSON to List of HashMaps
        List<HashMap<String, String>> data = mapper.readValue(
            new File(jsonFilePath), 
            new TypeReference<List<HashMap<String, String>>>(){}
        );
        
        // Convert List<HashMap> to Object[][]
        Object[][] dataProvider = new Object[data.size()][1];
        
        for (int i = 0; i < data.size(); i++) {
            dataProvider[i][0] = data.get(i);
        }
        
        return dataProvider;
    }
}
