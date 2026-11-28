package com.DiceGoddess.UntilClass.traffic;

import com.DiceGoddess.UntilClass.Player;
import com.DiceGoddess.UntilClass.collision.CollisionSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

// Traffic: reads the lanes from the Tiled object layer "traffic" and drives vehicles along them.
//
// In Tiled, draw a POLYLINE along each lane, starting where vehicles come in and ending where they leave.
// Optional properties on each polyline (any property type works):
//   vehicles = car,motorcycle,jeepney   which kinds can drive there (default: all)
//   speed    = 140                      game units per second (default DEFAULT_SPEED)
//   interval = 2.5                      seconds between new vehicles (default DEFAULT_INTERVAL)
//   max      = 6                        most vehicles on the lane at once (default: worked out from the lane length)
// Every lane starts the day already filled with vehicles spread along it.
//
// Pedestrian crossings: draw RECTANGLES in the object layer "crosswalks" over each zebra crossing (stripes plus a
// bit of sidewalk on each side). While the player stands in one, vehicles heading towards it stop before it and
// wait (no honking); vehicles already on the stripes drive on. Anywhere else, cars only brake at the last second.
public class TrafficManager {

    public static final String LAYER_NAME = "traffic";
    public static final String CROSSWALK_LAYER = "crosswalks";

    // ---- defaults for lanes without properties (raise/lower these to change how busy the roads are) ----
    private static final float DEFAULT_SPEED = 420f;   // Andrew walks 240, sprints 360
    private static final float DEFAULT_INTERVAL = 2.5f;
    private static final float UNITS_PER_VEHICLE = 450f;  // lanes without "max": one vehicle per this much lane (smaller = busier)
    private static final int MIN_VEHICLES = 3;             // ...but at least this many
    private static final float MIN_GAP = 24f;      // space kept between vehicles in the same lane
    private static final float MIN_SPACING = 220f; // never start vehicles closer than this (longest vehicle + gap)

    private final VehicleArt art = new VehicleArt();
    private final ArrayList<TrafficLane> lanes = new ArrayList<>();
    private final ArrayList<ArrayList<Vehicle>> vehiclesByLane = new ArrayList<>();
    private final ArrayList<Float> spawnTimers = new ArrayList<>();

    private final HashSet<Vehicle> touchingPlayer = new HashSet<>();
    private final HashSet<Vehicle> brakingForPlayer = new HashSet<>();
    private Vehicle lastHit;
    private static final float WET_ROAD_BRAKING = 0.5f;   // on wet roads cars notice the player this much later
    private float lookAhead = Vehicle.LOOK_AHEAD;          // how far ahead cars check for the player today
    // some drivers don't stop for you: they honk and keep going (they still stop at a crossing you're on,
    // so the zebra crossings are the safe place to cross)
    private static final float RECKLESS_CHANCE = 0.15f;      // dry roads: about 1 vehicle in 7
    private static final float RECKLESS_CHANCE_WET = 0.25f;  // wet roads: 1 in 4
    private float recklessChance = RECKLESS_CHANCE;
    private final Rectangle front = new Rectangle();
    private final Rectangle playerBox = new Rectangle();

    // ---- pedestrian crossings ----
    private static final float CROSSWALK_LOOK_AHEAD = 200f;  // vehicles stop when they get this close to a crossing in use
    private static final float CROSSWALK_HOLD = 0.6f;        // they keep waiting this long after the player steps off
    private final ArrayList<Rectangle> crosswalks = new ArrayList<>();
    private float[] crosswalkHold = new float[0];            // > 0 = that crossing is in use (vehicles wait)
    private final Rectangle crosswalkFront = new Rectangle();
    private final Rectangle vehicleBox = new Rectangle();

    // ---- vehicles from any lane don't drive into each other (crossings, merging lanes, corners) ----
    private static final float CAR_LOOK_AHEAD = 30f;   // a vehicle stops if another one is this close in front
    private static final float CAR_PATH_PART = 0.6f;   // ...in the middle 60% of its width (not the lane beside it)
    private static final float CROSS_GIVE_UP = 4f;     // stuck this long (a jam): it drives on anyway
    private final ArrayList<Vehicle> allVehicles = new ArrayList<>();
    private final Rectangle myPath = new Rectangle(), myBox = new Rectangle();
    private final Rectangle otherPath = new Rectangle(), otherBox = new Rectangle();

    // scale = how much bigger the map is drawn than in Tiled (2 in this game)
    public TrafficManager(TiledMap map, float scale) {
        loadCrosswalks(map, scale);
        MapLayer layer = null;
        for (MapLayer l : map.getLayers()) {
            if (l.getName().equalsIgnoreCase(LAYER_NAME)) {
                layer = l;
                break;
            }
        }
        if (layer == null) {
            Gdx.app.log("Traffic", "No " + LAYER_NAME + " object layer, so no vehicles");
            return;
        }

        for (MapObject obj : layer.getObjects()) {
            if (!(obj instanceof PolylineMapObject)) {
                Gdx.app.log("Traffic", "skipped object id " + obj.getProperties().get("id") + ", lanes must be polylines");
                continue;
            }
            float[] raw = ((PolylineMapObject) obj).getPolyline().getTransformedVertices();
            if (raw.length < 4) continue;   // needs at least 2 points
            float[] points = new float[raw.length];
            for (int i = 0; i < raw.length; i++) points[i] = raw[i] * scale;

            MapProperties p = obj.getProperties();
            float length = laneLength(points);
            int autoMax = Math.max(MIN_VEHICLES, (int) (length / UNITS_PER_VEHICLE));
            TrafficLane lane = new TrafficLane(points,
                readTypes(p.get("vehicles")),
                readFloat(p.get("speed"), DEFAULT_SPEED),
                readFloat(p.get("interval"), DEFAULT_INTERVAL),
                (int) readFloat(p.get("max"), autoMax));
            lanes.add(lane);
            ArrayList<Vehicle> vehicles = new ArrayList<>();
            vehiclesByLane.add(vehicles);
            fillLane(lane, vehicles);
            spawnTimers.add(MathUtils.random(0f, lane.getSpawnInterval()));  // lanes don't all start at once
        }

        int total = 0;
        for (ArrayList<Vehicle> v : vehiclesByLane) total += v.size();
        Gdx.app.log("Traffic", "Traffic lanes: " + lanes.size() + ", vehicles at start: " + total);
    }

    // the rectangles from the "crosswalks" layer, at game scale
    private void loadCrosswalks(TiledMap map, float scale) {
        for (MapLayer l : map.getLayers()) {
            if (!l.getName().equalsIgnoreCase(CROSSWALK_LAYER)) continue;
            for (MapObject obj : l.getObjects()) {
                if (!(obj instanceof RectangleMapObject)) {
                    Gdx.app.log("Traffic", "skipped crosswalk id " + obj.getProperties().get("id") + ", crosswalks must be rectangles");
                    continue;
                }
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                crosswalks.add(new Rectangle(r.x * scale, r.y * scale, r.width * scale, r.height * scale));
            }
        }
        crosswalkHold = new float[crosswalks.size()];
        Gdx.app.log("Traffic", "Crosswalks: " + crosswalks.size());
    }

    // the player is standing in a crossing: mark it in use, and count down the ones they left
    private boolean updateCrosswalks(float delta) {
        boolean onCrosswalk = false;
        for (int c = 0; c < crosswalks.size(); c++) {
            if (crosswalks.get(c).overlaps(playerBox)) {
                crosswalkHold[c] = CROSSWALK_HOLD;
                onCrosswalk = true;
            } else {
                crosswalkHold[c] = Math.max(0f, crosswalkHold[c] - delta);
            }
        }
        return onCrosswalk;
    }

    // this vehicle is coming up to a crossing in use (and isn't on the stripes yet), so it waits
    private boolean mustWaitAtCrosswalk(Vehicle vehicle) {
        if (crosswalks.isEmpty()) return false;
        vehicle.frontArea(crosswalkFront, CROSSWALK_LOOK_AHEAD);
        vehicleBox.set(vehicle.getX(), vehicle.getY(), vehicle.getHitbox().getWidth(), vehicle.getHitbox().getHeight());
        for (int c = 0; c < crosswalks.size(); c++) {
            if (crosswalkHold[c] <= 0f) continue;
            Rectangle cw = crosswalks.get(c);
            if (crosswalkFront.overlaps(cw) && !vehicleBox.overlaps(cw)) return true;
        }
        return false;
    }

    // spreads vehicles evenly along the lane, list order = furthest along first
    private void fillLane(TrafficLane lane, ArrayList<Vehicle> vehicles) {
        int count = lane.getMaxVehicles();
        float spacing = lane.getLength() / count;
        if (spacing < MIN_SPACING) {
            count = (int) (lane.getLength() / MIN_SPACING);
            spacing = MIN_SPACING;
        }
        for (int k = 0; k < count; k++) {
            float distance = lane.getLength() - (k + 0.5f) * spacing;
            if (distance <= 0f) break;
            vehicles.add(randomVehicle(lane, distance));
        }
    }

    private Vehicle randomVehicle(TrafficLane lane, float distance) {
        VehicleType type = lane.getAllowedTypes().get(MathUtils.random(lane.getAllowedTypes().size() - 1));
        String color = type.getColors()[MathUtils.random(type.getColors().length - 1)];
        Vehicle vehicle = new Vehicle(type, color, lane, art, distance);
        vehicle.setReckless(MathUtils.random() < recklessChance);
        return vehicle;
    }

    private static float laneLength(float[] points) {
        float total = 0f;
        for (int i = 2; i < points.length; i += 2) {
            total += (float) Math.hypot(points[i] - points[i - 2], points[i + 1] - points[i - 1]);
        }
        return total;
    }

    // moves every vehicle. Returns HIT on the frame a vehicle first touches the player (not while the
    // player is still blinking from the last hit), HONK on the frame a vehicle first has to brake
    // because the player is in front of it, otherwise NONE. After a HIT, getLastHit() is the vehicle.
    public TrafficEvent update(float delta, Player player) {
        playerBox.set(player.getHitbox().getX(player.getX()), player.getHitbox().getY(player.getY()),
            player.getHitbox().getWidth(), player.getHitbox().getHeight());

        boolean onCrosswalk = updateCrosswalks(delta);   // cars are giving way, so no honking
        allVehicles.clear();
        for (ArrayList<Vehicle> list : vehiclesByLane) allVehicles.addAll(list);
        boolean honk = false;
        boolean hit = false;
        for (int i = 0; i < lanes.size(); i++) {
            TrafficLane lane = lanes.get(i);
            ArrayList<Vehicle> vehicles = vehiclesByLane.get(i);

            // vehicles[0] is the one furthest along; each one keeps its distance from the one ahead
            for (int v = 0; v < vehicles.size(); v++) {
                Vehicle vehicle = vehicles.get(v);
                boolean playerInFront = vehicle.frontArea(front, lookAhead).overlaps(playerBox);
                if (playerInFront) {
                    if (brakingForPlayer.add(vehicle) && !onCrosswalk) honk = true;   // just started braking for the player
                } else {
                    brakingForPlayer.remove(vehicle);
                }

                // a reckless driver honks (above) but doesn't brake for the player
                boolean blocked = (playerInFront && !vehicle.isReckless()) || mustWaitAtCrosswalk(vehicle);
                if (v > 0) {
                    Vehicle ahead = vehicles.get(v - 1);
                    float gap = (ahead.getDistance() - ahead.getLength() / 2f)
                        - (vehicle.getDistance() + vehicle.getLength() / 2f);
                    if (gap < MIN_GAP) blocked = true;
                }
                if (!blocked) {
                    // another vehicle (any lane) right in front: wait, unless stuck in a jam for too long
                    if (vehicleInTheWay(vehicle)) {
                        vehicle.setCrossWait(vehicle.getCrossWait() + delta);
                        if (vehicle.getCrossWait() < CROSS_GIVE_UP) blocked = true;
                    } else {
                        vehicle.setCrossWait(0f);
                    }
                }

                if (!vehicle.update(delta, blocked)) {
                    vehicles.remove(v);
                    touchingPlayer.remove(vehicle);
                    brakingForPlayer.remove(vehicle);
                    v--;
                    continue;
                }

                if (CollisionSystem.overlaps(vehicle, player)) {
                    // only counts when it starts touching, and not while the player is still blinking
                    if (touchingPlayer.add(vehicle) && !player.isInvulnerable()) {
                        hit = true;
                        lastHit = vehicle;
                        Gdx.app.log("Traffic", "A vehicle hit the player");
                    }
                } else {
                    touchingPlayer.remove(vehicle);
                }
            }

            spawnTimers.set(i, spawnTimers.get(i) - delta);
            if (spawnTimers.get(i) <= 0f && canSpawn(lane, vehicles)) {
                Vehicle fresh = randomVehicle(lane, 0f);
                if (!spotTaken(fresh)) {   // a vehicle from another lane is on the start: try again next frame
                    vehicles.add(fresh);
                    allVehicles.add(fresh);
                    spawnTimers.set(i, lane.getSpawnInterval());
                }
            }
        }
        if (hit) return TrafficEvent.HIT;
        return honk ? TrafficEvent.HONK : TrafficEvent.NONE;
    }

    // is another vehicle (from any lane) on the road just in front of this one? When two are in each
    // other's way (both nosing into a crossing), the one with the lower id goes first, so they don't both wait forever.
    private boolean vehicleInTheWay(Vehicle vehicle) {
        vehicle.pathArea(myPath, CAR_LOOK_AHEAD, CAR_PATH_PART);
        vehicle.bounds(myBox);
        for (Vehicle other : allVehicles) {
            if (other == vehicle) continue;
            if (!myPath.overlaps(other.bounds(otherBox))) continue;
            boolean mutual = other.pathArea(otherPath, CAR_LOOK_AHEAD, CAR_PATH_PART).overlaps(myBox);
            if (mutual && vehicle.getId() < other.getId()) continue;   // we go first
            return true;
        }
        return false;
    }

    // would this new vehicle appear on top of one already on the road?
    private boolean spotTaken(Vehicle fresh) {
        fresh.bounds(myBox);
        for (Vehicle other : allVehicles) {
            if (myBox.overlaps(other.bounds(otherBox))) return true;
        }
        return false;
    }

    // every vehicle's box right now, into out (its Rectangles are reused frame to frame), so the player can't walk into them
    public void vehicleBounds(ArrayList<Rectangle> out) {
        int n = 0;
        for (ArrayList<Vehicle> list : vehiclesByLane) {
            for (Vehicle v : list) {
                if (n >= out.size()) out.add(new Rectangle());
                v.bounds(out.get(n++));
            }
        }
        while (out.size() > n) out.remove(out.size() - 1);
    }

    // wet roads (rain): cars brake later, so stepping in front of one is more dangerous
    public void setWetRoads(boolean wet) {
        lookAhead = Vehicle.LOOK_AHEAD * (wet ? WET_ROAD_BRAKING : 1f);
        recklessChance = wet ? RECKLESS_CHANCE_WET : RECKLESS_CHANCE;   // (for vehicles that come onto the road from now on)
    }

    // the vehicle from the last HIT
    public Vehicle getLastHit() {
        return lastHit;
    }

    // room at the start of the lane, and not too many vehicles
    private boolean canSpawn(TrafficLane lane, ArrayList<Vehicle> vehicles) {
        if (vehicles.size() >= lane.getMaxVehicles()) return false;
        if (vehicles.isEmpty()) return true;
        Vehicle last = vehicles.get(vehicles.size() - 1);
        return last.getDistance() - last.getLength() / 2f > 96f + MIN_GAP;  // 96 = longest vehicle half-length, rounded up
    }

    // call between batch.begin() and batch.end(), with the world camera
    public void draw(SpriteBatch batch) {
        for (ArrayList<Vehicle> vehicles : vehiclesByLane) {
            for (Vehicle vehicle : vehicles) vehicle.draw(batch, art);
        }
    }

    // lanes in yellow for debug mode; call between shape.begin(Line) and shape.end()
    public void drawDebug(ShapeRenderer shape) {
        shape.setColor(Color.YELLOW);
        for (TrafficLane lane : lanes) lane.drawDebug(shape);
        // crossings: white, green while in use
        for (int c = 0; c < crosswalks.size(); c++) {
            Rectangle cw = crosswalks.get(c);
            shape.setColor(crosswalkHold[c] > 0f ? Color.GREEN : Color.WHITE);
            shape.rect(cw.x, cw.y, cw.width, cw.height);
        }
        // reckless drivers (won't brake for the player): a red box around them
        shape.setColor(Color.RED);
        for (ArrayList<Vehicle> list : vehiclesByLane) {
            for (Vehicle v : list) {
                if (v.isReckless()) shape.rect(v.getX(), v.getY(), v.getHitbox().getWidth(), v.getHitbox().getHeight());
            }
        }
    }

    public void dispose() {
        art.dispose();
    }

    private static List<VehicleType> readTypes(Object value) {
        ArrayList<VehicleType> types = new ArrayList<>();
        if (value != null) {
            for (String name : value.toString().split(",")) {
                VehicleType type = VehicleType.fromName(name);
                if (type != null) types.add(type);
            }
        }
        if (types.isEmpty()) {
            for (VehicleType type : VehicleType.values()) types.add(type);
        }
        return types;
    }

    private static float readFloat(Object value, float fallback) {
        if (value == null) return fallback;
        if (value instanceof Number) return ((Number) value).floatValue();
        try {
            return Float.parseFloat(value.toString().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
