import java.io.*;
import java.nio.file.*;

public class ObjectSerialization {
    private final File file;

    public ObjectSerialization(String fileName) {
        file = new File(fileName);
    }

    public Store readStore() {
        if (!file.exists())
            return new Store();
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            return (Store) input.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new IllegalStateException("Cannot load " + file.getName(), e);
        }
    }

    // Save to a temporary file first so a failed save does not overwrite old data.
    public void writeStore(Store store) throws IOException {
        Path target = file.toPath().toAbsolutePath();
        Path temp = Files.createTempFile(target.getParent(), "bookstore", ".tmp");
        try {
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temp))) {
                output.writeObject(store);
            }
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
