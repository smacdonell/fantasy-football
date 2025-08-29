package com.squart.fantasydraft.data;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class DataManager {
    List<Player> players;

    public DataManager(List<Player> players) {
        this.players = players;
    }

    public List<Player> getPlayersSortedByRank() {
        List<Player> sorted = new ArrayList<>(players);
        sorted.sort(Comparator.comparingDouble(a -> a.getRank().getValue()));
        return sorted;
    }

    /*public Map<String, Player>*/
}
