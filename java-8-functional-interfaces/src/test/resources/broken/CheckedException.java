import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class CheckedException {
    List<String> readNotes(List<Path> files) {
        return files.stream()
                .map(path -> Files.readString(path))
                .toList();
    }
}
