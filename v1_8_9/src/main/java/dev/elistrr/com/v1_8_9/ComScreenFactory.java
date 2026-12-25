package dev.elistrr.com.v1_8_9;

import dev.elistrr.com.ComDebug;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.lang.reflect.Method;

public final class ComScreenFactory {
    private static volatile Class<?> cachedScreenClass = null;

    private ComScreenFactory() {
    }

    public static Object create(Class<?> superCls) throws Exception {
        Class<?> cls = cachedScreenClass;
        if (cls == null) {
            synchronized (ComScreenFactory.class) {
                cls = cachedScreenClass;
                if (cls == null) {
                    String internalSuper = superCls.getName().replace('.', '/');
                    String internalName = "dev/elistrr/com/v1_8_9/ComBlankScreen";
                    String dotName = "dev.elistrr.com.v1_8_9.ComBlankScreen";

                    ClassWriter cw = new ClassWriter(0);
                    cw.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, internalName, null, internalSuper, null);
                    MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
                    mv.visitCode();
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitMethodInsn(Opcodes.INVOKESPECIAL, internalSuper, "<init>", "()V", false);
                    mv.visitInsn(Opcodes.RETURN);
                    mv.visitMaxs(1, 1);
                    mv.visitEnd();
                    cw.visitEnd();

                    byte[] bytes = cw.toByteArray();
                    ClassLoader loader = superCls.getClassLoader();
                    Method define = ClassLoader.class.getDeclaredMethod(
                        "defineClass",
                        String.class,
                        byte[].class,
                        int.class,
                        int.class
                    );
                    define.setAccessible(true);
                    cls = (Class<?>) define.invoke(loader, dotName, bytes, Integer.valueOf(0), Integer.valueOf(bytes.length));
                    ComDebug.log("ComScreenFactory defined " + cls.getName() + " super=" + cls.getSuperclass().getName() + " loader=" + cls.getClassLoader());
                    cachedScreenClass = cls;
                }
            }
        }
        Object inst = cls.getDeclaredConstructor().newInstance();
        return inst;
    }
}