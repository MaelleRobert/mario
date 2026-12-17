package com.mario.model.entities;

/**
 * Un slime violet : il patrouille comme le vert, mais dès que le joueur entre dans son
 * rayon de vision, il le suit (plus lentement que lui). Quand le joueur s'éloigne, il
 * retourne vers sa zone.
 * Apparaît dans Tiled avec le type "slime_purple" ; propriétés facultatives en plus de
 * "range" et "speed" : "sight" (rayon de vision, en pixels) et "chase_speed" (vitesse de poursuite).
 */
public class SlimePurple extends Slime implements Chaser {

    public static final String TYPE = "slime_purple";
    public static final float DEFAULT_SIGHT = 64f;        // 4 cases
    public static final float DEFAULT_CHASE_SPEED = 50f;  // toujours plus lent que le joueur (100)

    private static final float DEAD_ZONE = 2f; // évite de trembler quand on est pile au-dessus

    private final float sight;
    private final float chaseSpeed;
    private Entity target;

    public SlimePurple(float x, float y, float speed, float range, float sight, float chaseSpeed) {
        super(TYPE, x, y, speed, range);
        this.sight = sight;
        this.chaseSpeed = chaseSpeed;
    }

    @Override
    public void setTarget(Entity target) {
        this.target = target;
    }

    @Override
    protected void decide(float delta) {
        if (canSeeTarget()) {
            float dx = target.getX() - getX();
            setVelocityX(Math.abs(dx) < DEAD_ZONE ? 0f : Math.signum(dx) * chaseSpeed);
        } else {
            patrol();
        }
    }

    /** Vrai si la cible est dans le rayon de vision (distance entre les centres). */
    private boolean canSeeTarget() {
        if (target == null) {
            return false;
        }
        float dx = target.getX() - getX();
        float dy = target.getY() - getY();
        return dx * dx + dy * dy <= sight * sight;
    }
}
