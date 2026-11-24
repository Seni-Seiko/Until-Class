package com.DiceGoddess.UntilClass.navigation;

import com.DiceGoddess.UntilClass.TestWall;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

// The map as a grid of small squares: can the player stand here or not (from the collision
// rectangles). Finds the shortest walkable route between two points with A* (the usual GPS way).
public class NavGrid {

    public static final float CELL = 32f;          // size of one square in game units (half a map tile)
    private static final float BODY_HALF = 11f;    // half the player's body box: squares this close to a wall are blocked
    private static final int SEARCH_RADIUS = 12;   // a point inside a wall moves to the nearest free square within this many squares
    private static final float DIAGONAL = 1.4142f;
    private static final int SMOOTH_LOOK_AHEAD = 40;   // straightening looks this many squares ahead (more = smoother but slower)

    private final int cols, rows;
    private final boolean[] blocked;

    // mapWidth/mapHeight in game units; solids = every collision rectangle
    public NavGrid(float mapWidth, float mapHeight, List<TestWall> solids) {
        cols = (int) Math.ceil(mapWidth / CELL);
        rows = (int) Math.ceil(mapHeight / CELL);
        blocked = new boolean[cols * rows];

        // a square is blocked if the player's middle can't be there without the body touching a wall
        for (TestWall wall : solids) {
            float left = wall.getX() - BODY_HALF;
            float right = wall.getX() + wall.getHitbox().getWidth() + BODY_HALF;
            float bottom = wall.getY() - BODY_HALF;
            float top = wall.getY() + wall.getHitbox().getHeight() + BODY_HALF;
            int c0 = Math.max(0, (int) Math.floor(left / CELL - 0.5f));
            int c1 = Math.min(cols - 1, (int) Math.ceil(right / CELL - 0.5f));
            int r0 = Math.max(0, (int) Math.floor(bottom / CELL - 0.5f));
            int r1 = Math.min(rows - 1, (int) Math.ceil(top / CELL - 0.5f));
            for (int r = r0; r <= r1; r++) {
                float cy = (r + 0.5f) * CELL;
                if (cy <= bottom || cy >= top) continue;
                for (int c = c0; c <= c1; c++) {
                    float cx = (c + 0.5f) * CELL;
                    if (cx > left && cx < right) blocked[r * cols + c] = true;
                }
            }
        }
    }

    // a copy of this grid (to add extra blocked areas without changing the original)
    public NavGrid copy() {
        return new NavGrid(this);
    }

    private NavGrid(NavGrid other) {
        cols = other.cols;
        rows = other.rows;
        blocked = other.blocked.clone();
    }

    // also treat this area as a wall (e.g. deep floodwater, so a safe route goes around it).
    // Squares whose middle is inside the polygon, or close to its edge (body size), are blocked.
    public void block(com.badlogic.gdx.math.Polygon area) {
        com.badlogic.gdx.math.Rectangle box = area.getBoundingRectangle();
        int c0 = Math.max(0, (int) ((box.x - BODY_HALF) / CELL));
        int c1 = Math.min(cols - 1, (int) ((box.x + box.width + BODY_HALF) / CELL));
        int r0 = Math.max(0, (int) ((box.y - BODY_HALF) / CELL));
        int r1 = Math.min(rows - 1, (int) ((box.y + box.height + BODY_HALF) / CELL));
        for (int r = r0; r <= r1; r++) {
            for (int c = c0; c <= c1; c++) {
                float cx = (c + 0.5f) * CELL, cy = (r + 0.5f) * CELL;
                if (area.contains(cx, cy) || area.contains(cx - BODY_HALF, cy) || area.contains(cx + BODY_HALF, cy)
                    || area.contains(cx, cy - BODY_HALF) || area.contains(cx, cy + BODY_HALF)) {
                    blocked[r * cols + c] = true;
                }
            }
        }
    }

    // route from (fromX, fromY) to (toX, toY) as corner points, start and end included.
    // Empty list if there is no way there.
    public List<Vector2> findPath(float fromX, float fromY, float toX, float toY) {
        int start = nearestFree(cellCol(fromX), cellRow(fromY));
        int goal = nearestFree(cellCol(toX), cellRow(toY));
        List<Vector2> result = new ArrayList<>();
        if (start < 0 || goal < 0) return result;

        int n = cols * rows;
        float[] cost = new float[n];
        Arrays.fill(cost, Float.MAX_VALUE);
        int[] cameFrom = new int[n];
        Arrays.fill(cameFrom, -1);
        boolean[] done = new boolean[n];

        // queue of {cell, cost so far + guess to the goal}
        PriorityQueue<float[]> open = new PriorityQueue<>((a, b) -> Float.compare(a[1], b[1]));
        cost[start] = 0f;
        open.add(new float[]{start, guess(start, goal)});

        int[] dc = {1, -1, 0, 0, 1, 1, -1, -1};
        int[] dr = {0, 0, 1, -1, 1, -1, 1, -1};

        while (!open.isEmpty()) {
            int cell = (int) open.poll()[0];
            if (done[cell]) continue;
            done[cell] = true;
            if (cell == goal) break;

            int c = cell % cols, r = cell / cols;
            for (int k = 0; k < 8; k++) {
                int nc = c + dc[k], nr = r + dr[k];
                if (!isFree(nc, nr)) continue;
                // diagonal only if both sides are free (no cutting through wall corners)
                if (k >= 4 && (!isFree(c + dc[k], r) || !isFree(c, r + dr[k]))) continue;
                int next = nr * cols + nc;
                float newCost = cost[cell] + (k >= 4 ? DIAGONAL : 1f);
                if (newCost < cost[next]) {
                    cost[next] = newCost;
                    cameFrom[next] = cell;
                    open.add(new float[]{next, newCost + guess(next, goal)});
                }
            }
        }
        if (!done[goal]) return result;

        // walk back from the goal, then smooth it into straight lines
        ArrayList<Integer> cells = new ArrayList<>();
        for (int cell = goal; cell != -1; cell = cameFrom[cell]) cells.add(0, cell);
        result.add(new Vector2(fromX, fromY));
        int i = 0;
        while (i < cells.size() - 1) {
            int far = i + 1;
            for (int j = Math.min(cells.size() - 1, i + SMOOTH_LOOK_AHEAD); j > i + 1; j--) {
                if (clearLine(cells.get(i), cells.get(j))) {
                    far = j;
                    break;
                }
            }
            int cell = cells.get(far);
            result.add(new Vector2((cell % cols + 0.5f) * CELL, (cell / cols + 0.5f) * CELL));
            i = far;
        }
        result.add(new Vector2(toX, toY));
        return result;
    }

    // straight-line distance in squares (never more than the real route, so A* stays correct)
    private float guess(int a, int b) {
        float dx = a % cols - b % cols, dy = a / cols - b / cols;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    // can you walk straight from square a to square b? (checks the squares along the line,
    // a bit wider than the line so the smoothed route doesn't scrape wall corners)
    private boolean clearLine(int a, int b) {
        float x0 = a % cols + 0.5f, y0 = a / cols + 0.5f;
        float x1 = b % cols + 0.5f, y1 = b / cols + 0.5f;
        float length = (float) Math.hypot(x1 - x0, y1 - y0);
        int steps = (int) Math.ceil(length * 3f);
        for (int s = 0; s <= steps; s++) {
            float t = steps == 0 ? 0f : (float) s / steps;
            float x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t;
            if (!isFree((int) Math.floor(x - 0.3f), (int) Math.floor(y - 0.3f))) return false;
            if (!isFree((int) Math.floor(x + 0.3f), (int) Math.floor(y + 0.3f))) return false;
            if (!isFree((int) Math.floor(x - 0.3f), (int) Math.floor(y + 0.3f))) return false;
            if (!isFree((int) Math.floor(x + 0.3f), (int) Math.floor(y - 0.3f))) return false;
        }
        return true;
    }

    private boolean isFree(int c, int r) {
        return c >= 0 && r >= 0 && c < cols && r < rows && !blocked[r * cols + c];
    }

    // the free square closest to (c, r), or -1
    private int nearestFree(int c, int r) {
        for (int radius = 0; radius <= SEARCH_RADIUS; radius++) {
            int best = -1;
            float bestDist = Float.MAX_VALUE;
            for (int dr = -radius; dr <= radius; dr++) {
                for (int dc = -radius; dc <= radius; dc++) {
                    if (Math.max(Math.abs(dc), Math.abs(dr)) != radius) continue;   // just the ring
                    if (!isFree(c + dc, r + dr)) continue;
                    float d = dc * dc + dr * dr;
                    if (d < bestDist) {
                        bestDist = d;
                        best = (r + dr) * cols + (c + dc);
                    }
                }
            }
            if (best >= 0) return best;
        }
        return -1;
    }

    private int cellCol(float x) {
        return Math.max(0, Math.min(cols - 1, (int) (x / CELL)));
    }

    private int cellRow(float y) {
        return Math.max(0, Math.min(rows - 1, (int) (y / CELL)));
    }
}
