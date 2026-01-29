package com.JadGameDev27.repairToolPlusQuickPlayerRestore;

import java.util.UUID;

public class MUUID {
    private UUID d;
    private long timeCreated;
    public MUUID (UUID a, long tC){
        d = a;
        timeCreated = tC;
    }
    public void setUUID (UUID a) {
        d = a;
    }
    public boolean isExpired (long currentTime){
        return currentTime - timeCreated > 60;
    }

    public UUID getUUID (){
        return d;
    }
}
