package com.squart.fantasydraft.data;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

@JsonPropertyOrder({
        /*"id",*/"player","position","team","points","sd_pts","dropoff","floor","ceiling","points_vor",
        "floor_vor","ceiling_vor","rank","floor_rank","ceiling_rank","position_rank","tier","adp","aav","uncertainty"
})
@Getter
@Setter
@ToString
public class Player {
    private String id;
    private String player;
    private Position position;
    private Team team;
    private Doubley points;
    @JsonProperty("sd_pts")
    private Doubley sdPoints;
    private Doubley dropoff;
    private Doubley floor;
    private Doubley ceiling;
    @JsonProperty("points_vor")
    private Doubley pointsVor;
    @JsonProperty("floor_vor")
    private Doubley floorVor;
    @JsonProperty("ceiling_vor")
    private Doubley ceilingVor;
    private Doubley rank;
    @JsonProperty("floor_rank")
    private Doubley floorRank;
    @JsonProperty("ceiling_rank")
    private Doubley ceilingRank;
    @JsonProperty("position_rank")
    private Doubley positionRank;
    private Doubley tier;
    private Doubley adp;
    private Doubley aav;
    private Doubley uncertainty;

    public String getId() {
        return UUID.randomUUID().toString();
    }
}
