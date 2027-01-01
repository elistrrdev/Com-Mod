package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class Mc {
    public static final boolean V18 = Mc.class.getResource("/mixins.com.1_8_9.json") != null;
    private static final Set<String> LOGGED = new HashSet<String>();
    private static final Map<String, Class<?>> TYPES = new ConcurrentHashMap<String, Class<?>>();

    public static final F WORLD = f("ave.f", "bao.f");
    public static final F RENDER_GLOBAL = f("ave.g", "bao.g");
    public static final F PLAYER = f("ave.h", "bao.h");
    public static final F SCREEN = f("ave.m", "bao.n");
    public static final F MOUSE_OVER = f("ave.s", "bao.t");
    public static final F SETTINGS = f("ave.t", "bao.u");
    public static final F DISPLAY_W = f("ave.d", "bao.d");
    public static final F DISPLAY_H = f("ave.e", "bao.e");
    public static final F SCREEN_W = f("axu.l", "bdw.l");
    public static final F SCREEN_H = f("axu.m", "bdw.m");
    public static final F X = f("pk.s", "sa.s");
    public static final F Y = f("pk.t", "sa.t");
    public static final F Z = f("pk.u", "sa.u");
    public static final M INSTANCE = m("ave.A", "bao.B");
    public static final M DISPLAY_SCREEN = m("ave.a", "bao.a", "axu|bdw");
    public static final M TEXTURE_MANAGER = m("ave.P", "bao.P");
    public static final M RESOURCE_MANAGER = m("ave.Q", "bao.Q");

    private Mc() {
    }

    public static F f(String v18, String v17) {
        return new F(V18 ? v18 : v17);
    }

    public static M m(String v18, String v17, Object... params) {
        return new M(V18 ? v18 : v17, params);
    }

    public static Object instance() {
        return INSTANCE.call(null);
    }

    public static Class<?> type(String v18, String v17) {
        return load(V18 ? v18 : v17);
    }

    public static boolean is(Object o, String v18, String v17) {
        if (o == null) {
            return false;
        }
        Class<?> c = type(v18, v17);
        return c != null && c.isInstance(o);
    }

    public static Object create(String v18, String v17, Object[] params, Object... args) {
        return c(v18, v17, params).create(args);
    }

    public static C c(String v18, String v17, Object... params) {
        return new C(V18 ? v18 : v17, params);
    }

    static void fail(String what, Throwable ex) {
        synchronized (LOGGED) {
            if (!LOGGED.add(what)) {
                return;
            }
        }
        ComDebug.log("game access failed: " + what + " -> " + (ex.getCause() == null ? ex : ex.getCause()));
    }

    private static Class<?> load(String name) {
        Class<?> known = TYPES.get(name);
        if (known != null) {
            return known;
        }
        try {
            Class<?> found = Class.forName(name);
            TYPES.put(name, found);
            return found;
        } catch (Throwable ex) {
            fail(name, ex);
            return null;
        }
    }

    private static Class<?>[] resolve(Object[] params) throws ClassNotFoundException {
        Class<?>[] out = new Class<?>[params.length];
        for (int i = 0; i < params.length; i++) {
            if (params[i] instanceof Class) {
                out[i] = (Class<?>) params[i];
            } else {
                String[] names = String.valueOf(params[i]).split("\\|");
                out[i] = Class.forName(names[V18 || names.length < 2 ? 0 : 1]);
            }
        }
        return out;
    }

    public static final class C {
        private final String name;
        private final Object[] params;
        private Constructor<?> constructor;
        private boolean broken;

        C(String name, Object[] params) {
            this.name = name;
            this.params = params;
        }

        public Object create(Object... args) {
            if (broken) {
                return null;
            }
            try {
                if (constructor == null) {
                    Constructor<?> found = Class.forName(name).getDeclaredConstructor(resolve(params));
                    found.setAccessible(true);
                    constructor = found;
                }
                return constructor.newInstance(args);
            } catch (Throwable ex) {
                broken = true;
                fail("new " + name, ex);
                return null;
            }
        }
    }

    public static final class F {
        private final String path;
        private java.lang.reflect.Field field;
        private boolean broken;

        F(String path) {
            this.path = path;
        }

        private java.lang.reflect.Field field() throws Exception {
            if (field == null) {
                int dot = path.lastIndexOf('.');
                java.lang.reflect.Field found = Class.forName(path.substring(0, dot)).getDeclaredField(path.substring(dot + 1));
                found.setAccessible(true);
                field = found;
            }
            return field;
        }

        public Object get(Object o) {
            if (broken) {
                return null;
            }
            try {
                return field().get(o);
            } catch (NullPointerException ex) {
                return null;
            } catch (Throwable ex) {
                broken = true;
                fail(path, ex);
                return null;
            }
        }

        public void set(Object o, Object value) {
            if (broken) {
                return;
            }
            try {
                field().set(o, value);
            } catch (NullPointerException ignored) {
            } catch (Throwable ex) {
                broken = true;
                fail(path, ex);
            }
        }

        public int getInt(Object o) {
            if (broken || o == null && !isStatic()) {
                return 0;
            }
            try {
                java.lang.reflect.Field f = field();
                if (f.getType() == int.class) {
                    return f.getInt(o);
                }
            } catch (Throwable ignored) {
            }
            Object v = get(o);
            return v instanceof Number ? ((Number) v).intValue() : 0;
        }

        public double getDouble(Object o) {
            if (broken || o == null && !isStatic()) {
                return 0.0;
            }
            try {
                java.lang.reflect.Field f = field();
                if (f.getType() == double.class || f.getType() == float.class) {
                    return f.getDouble(o);
                }
            } catch (Throwable ignored) {
            }
            Object v = get(o);
            return v instanceof Number ? ((Number) v).doubleValue() : 0.0;
        }

        public boolean getBool(Object o) {
            return Boolean.TRUE.equals(get(o));
        }

        private boolean isStatic() {
            try {
                return java.lang.reflect.Modifier.isStatic(field().getModifiers());
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    public static final class M {
        private final String path;
        private final Object[] params;
        private Method method;
        private boolean broken;

        M(String path, Object[] params) {
            this.path = path;
            this.params = params;
        }

        private Method method() throws Exception {
            if (method == null) {
                int dot = path.lastIndexOf('.');
                Method found = Class.forName(path.substring(0, dot)).getDeclaredMethod(path.substring(dot + 1), resolve(params));
                found.setAccessible(true);
                method = found;
            }
            return method;
        }

        public Object call(Object o, Object... args) {
            if (broken) {
                return null;
            }
            try {
                return method().invoke(o, args);
            } catch (NullPointerException ex) {
                return null;
            } catch (java.lang.reflect.InvocationTargetException ex) {
                fail(path + "()", ex);
                return null;
            } catch (Throwable ex) {
                broken = true;
                fail(path, ex);
                return null;
            }
        }

        public int callInt(Object o, Object... args) {
            Object v = call(o, args);
            return v instanceof Number ? ((Number) v).intValue() : 0;
        }

        public boolean callBool(Object o, Object... args) {
            return Boolean.TRUE.equals(call(o, args));
        }

        public String callString(Object o, Object... args) {
            Object v = call(o, args);
            return v == null ? "" : v.toString();
        }
    }
}