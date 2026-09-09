package com.DiceGoddess.UntilClass.collision;

public class CollisionSystem {

    public static boolean overlaps(Collidable object1, Collidable object2) {

        Hitbox hitbox1 = object1.getHitbox();
        Hitbox hitbox2 = object2.getHitbox();

        float left1 = hitbox1.getX(object1.getX());
        float right1 = left1 + hitbox1.getWidth();

        float bottom1 = hitbox1.getY(object1.getY());
        float top1 = bottom1 + hitbox1.getHeight();

        float left2 = hitbox2.getX(object2.getX());
        float right2 = left2 + hitbox2.getWidth();

        float bottom2 = hitbox2.getY(object2.getY());
        float top2 = bottom2 + hitbox2.getHeight();

        return left1 < right2 &&
            right1 > left2 &&
            bottom1 < top2 &&
            top1 > bottom2;
    }
}
