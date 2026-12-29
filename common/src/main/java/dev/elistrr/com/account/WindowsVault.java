package dev.elistrr.com.account;

import com.sun.jna.Memory;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;

import java.io.IOException;

final class WindowsVault {
    private static final int NO_WINDOWS = 1;

    private WindowsVault() {
    }

    static byte[] open(byte[] sealed) throws IOException {
        return run("CryptUnprotectData", sealed);
    }

    static byte[] seal(byte[] plain) throws IOException {
        return run("CryptProtectData", plain);
    }

    private static byte[] run(String name, byte[] input) throws IOException {
        if (input.length == 0) {
            throw new IOException("nothing to read");
        }
        Memory data = new Memory(input.length);
        data.write(0, input, 0, input.length);
        Memory in = new Memory(Pointer.SIZE * 2);
        in.clear();
        in.setInt(0, input.length);
        in.setPointer(Pointer.SIZE, data);
        Memory out = new Memory(Pointer.SIZE * 2);
        out.clear();
        try {
            int ok = NativeLibrary.getInstance("crypt32").getFunction(name).invokeInt(new Object[]{in, null, null, null, null, Integer.valueOf(NO_WINDOWS), out});
            if (ok == 0) {
                throw new IOException("Windows refused " + name);
            }
            Pointer result = out.getPointer(Pointer.SIZE);
            int length = out.getInt(0);
            byte[] bytes = result.getByteArray(0, length);
            result.setMemory(0, length, (byte) 0);
            NativeLibrary.getInstance("kernel32").getFunction("LocalFree").invokePointer(new Object[]{result});
            return bytes;
        } finally {
            data.clear();
        }
    }
}