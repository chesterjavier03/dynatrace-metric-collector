package ai.curix.collector.utility;

import com.fasterxml.jackson.databind.JavaType;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author chesterjavier
 */
@Component
@Slf4j
public class JsonFileLoader {

  public static <T> List<T> loadAllJsonFile(String path, JavaType type) {

    final List<T> filterList = new ArrayList<>();

    log.info("loadJsonFile path: {}", new Object[] {path});

    File dir = new File(path);
    File[] dirListing = dir.listFiles();

    Arrays.stream(dirListing).forEach(file -> {
      try {
        if (file.isFile() && file.getName().endsWith(".json")) {
          log.info("Loading file - path: {}", file.getAbsolutePath());
          List<T> reader = Commons.MAPPER.readValue(new FileReader(file), type);
          reader.parallelStream().forEach(filterList::add);
        }
      } catch (IOException e) {
        log.error("File not loaded - check Json syntax: {}",
            e.getLocalizedMessage());
      }
    });
    return Collections.unmodifiableList(filterList);
  }

  /**
   * @param path
   * @param type
   * @param <T>
   * @return
   */
  public static <T> T loadSingleJsonFile(String path, JavaType type) {

    T reader = null;

    log.info("loadJsonFile path: {}", new Object[] {path});

    File file = new File(path);

    try {
      if (file.isFile() && file.getName().endsWith(".json")) {
        log.info("Loading file - path: {}", file.getAbsolutePath());
        reader = Commons.MAPPER.readValue(new FileReader(file), type);
      }
    } catch (IOException e) {
      log.error("File not loaded - check Json syntax: {}",
          e.getLocalizedMessage());
    }

    return reader;
  }

}
