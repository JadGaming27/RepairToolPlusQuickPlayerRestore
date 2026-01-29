package com.JadGameDev27.repairToolPlusQuickPlayerRestore;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Players {
    public UUID uuid;
    public String playername;
    public List<String> timestamps = new ArrayList<>();
    public int qrCounts;
    public Players (UUID u, String p, List<String> ts, int qrC){
        uuid = u;
        playername = p;
        timestamps = ts;
        qrCounts = qrC;
    }
}//uuid, player, timestamp kapan quick recover, quick recover counts
