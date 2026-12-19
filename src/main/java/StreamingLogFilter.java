import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class StreamingLogFilter {
    public static int filterByKeyword(Path source, Path target, String
            keyword) throws IOException {
        if (source == null || target == null || keyword == null) {
            return 0;
        }
        if (!Files.exists(source)) {
            return 0;
        }
        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }
        try (var reader = Files.newBufferedReader(source, StandardCharsets.UTF_8);
             var writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {

            int lineNumber = 0;
            int found = 0;

            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.contains(keyword)) {
                    writer.write("Строка " + lineNumber + ": " + line);
                    writer.newLine();
                    found+=1;
                }
            }
            return found;
        }
    }

    public static void main(String[] args) throws IOException {
        Path src = Path.of("app.log");
        Path dst = Path.of("filtered", "errors.log");
        Files.writeString(src, """
                10:00 INFO Старт сервера
                10:01 ERROR Ошибка подключения к БД
                10:02 INFO Запрос выполнен
                10:03 ERROR Таймаут ответа
                """, StandardCharsets.UTF_8);

        int count = filterByKeyword(src, dst, "ERROR");
        System.out.println("Найдено строк: " + count);
    }
}