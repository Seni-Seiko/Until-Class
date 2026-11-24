package com.DiceGoddess.UntilClass.traffic;

// What happened with the player in traffic this frame (TrafficManager.update returns it).
public enum TrafficEvent {
    NONE,
    HONK,   // a vehicle just started braking because the player is in front of it (a warning)
    HIT     // a vehicle touched the player (side, back, or the player walked into it)
}
