package foo.starred.updater.worker;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.locks.LockSupport;

public class Worker {
    static void main(String[] args) {
        if (args.length < 4) return;

        long pid = Long.parseLong(args[0]);
        String old = args[1];
        String update = args[2];
        String target = args[3];

        ProcessHandle process = ProcessHandle.of(pid).orElse(null);
        while (process != null && process.isAlive()) {
            LockSupport.parkNanos(150_000_000L);
        }

        LockSupport.parkNanos(2_000_000_000L);
        File file0 = old.isEmpty() ? null : unlock(new File(old));
        File file1 = unlock(new File(update));
        File file2 = unlock(new File(target));

        for (int i = 0; i < 50; i++) {
            try {
                if (file0 != null && !file0.equals(file2)) Files.deleteIfExists(file0.toPath());
                if (!file1.exists()) return;

                Files.move(file1.toPath(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);
                return;
            } catch (Exception ignored) {
                LockSupport.parkNanos(200_000_000L);
            }
        }
    }

    private static File unlock(File file) {
        while (file.exists() && !file.renameTo(file)) LockSupport.parkNanos(500_000_000L);
        return file;
    }
}
