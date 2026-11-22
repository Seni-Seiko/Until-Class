package com.DiceGoddess.UntilClass.traffic;

// Which way a vehicle faces; the names match the end of the picture file names.
public enum Direction {
    UP("up"), DOWN("down"), LEFT("left"), RIGHT("right");

    private final String fileSuffix;

    Direction(String fileSuffix) {
        this.fileSuffix = fileSuffix;
    }

    public String getFileSuffix() {
        return fileSuffix;
    }

    public boolean isHorizontal() {
        return this == LEFT || this == RIGHT;
    }

    // the direction closest to a movement (dx, dy)
    public static Direction of(float dx, float dy) {
        if (Math.abs(dx) >= Math.abs(dy)) return dx >= 0 ? RIGHT : LEFT;
        return dy >= 0 ? UP : DOWN;
    }
}
