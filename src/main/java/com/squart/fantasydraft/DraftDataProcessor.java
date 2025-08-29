package com.squart.fantasydraft;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.opencsv.CSVReader;
import com.squart.fantasydraft.csv.CsvSerializer;
import com.squart.fantasydraft.data.DataManager;
import com.squart.fantasydraft.data.Doubley;
import com.squart.fantasydraft.data.Player;
import lombok.Getter;
import lombok.Setter;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Handler;
import java.util.stream.Collectors;

public class DraftDataProcessor {

    public DraftDataProcessor() {

    }

    public static void main(String[] args) throws Exception {
        DraftDataProcessor processor = new DraftDataProcessor();
        processor.run();
        //processor.draftOrder();
    }

    public void draftOrder() {
        List<String> players = new ArrayList<>(Arrays.asList("Jim", "Tom", "Colin", "Scott", "Jay", "Steve", "Mike",
                            "Garth", "Kaz", "Conor"));
        for (int i = 0; i < 100; i++) {
            players.sort((a, b) -> Math.random() > .5 ? 1 : -1);
        }

        System.out.println(players);
    }

    public void run() throws Exception {
        CSVReader r = new CSVReader(new FileReader("C:\\Users\\scott\\Downloads\\projections_2025_wk0.csv"));
        List<List<String>> lines = new ArrayList<>();
        String[] line;
        while ((line = r.readNext()) != null) {
            lines.add(Arrays.asList(line));
        }

        File f = new File("C:\\Users\\scott\\Downloads\\projections_2025_wk0.csv");
        CsvMapper csvMapper = new CsvMapper();

        CsvSchema csvSchema = csvMapper
                .typedSchemaFor(Player.class)
                .withHeader()
                .withColumnSeparator(',')
                .withComments();

        MappingIterator<Player> playersIt = csvMapper
                .readerWithTypedSchemaFor(Player.class)
                .with(csvSchema)
                .readValues(f);

        List<Player> players = playersIt.readAll();

        DataManager dataManager = new DataManager(players);

        ObjectMapper mapper = new ObjectMapper();
        System.out.println(mapper.writeValueAsString(dataManager.getPlayersSortedByRank()));

        Map<String, Player> map = new HashMap<>();
        dataManager.getPlayersSortedByRank().stream().forEach(p -> {
            map.put(p.getId(), p);
        });

        mapper.writeValue(new File("C:\\Users\\scott\\Downloads\\projections.js"), map);
    }
}
