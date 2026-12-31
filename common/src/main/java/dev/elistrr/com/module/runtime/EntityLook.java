package dev.elistrr.com.module.runtime;

public final class EntityLook {
    private static final Class<?> OWN_PLAYER = Mc.type("bew", "blk");
    private static final Mc.F YAW = Mc.f("pk.y", "sa.y");
    private static final Mc.F PITCH = Mc.f("pk.z", "sa.z");
    private static final Mc.F PREV_YAW = Mc.f("pk.A", "sa.A");
    private static final Mc.F PREV_PITCH = Mc.f("pk.B", "sa.B");
    private static final Mc.M VECTOR = Mc.m("pk.f", "sa.f", float.class, float.class);

    private EntityLook() {
    }

    public static Object get(Object entity, float partialTicks) {
        if (entity.getClass() != OWN_PLAYER || FreelookState.isSwappedBody(entity)) {
            return null;
        }
        float yaw = (float) YAW.getDouble(entity);
        float pitch = (float) PITCH.getDouble(entity);
        if (partialTicks != 1.0f) {
            float prevYaw = (float) PREV_YAW.getDouble(entity);
            float prevPitch = (float) PREV_PITCH.getDouble(entity);
            yaw = prevYaw + (yaw - prevYaw) * partialTicks;
            pitch = prevPitch + (pitch - prevPitch) * partialTicks;
        }
        return VECTOR.call(entity, Float.valueOf(pitch), Float.valueOf(yaw));
    }
}