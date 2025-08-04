package ai.curix.collector.entity;

import java.util.List;
import lombok.Data;

/**
 * @author chesterjavier
 */
@Data
public class PathOfEntity {

  private final String id;
  private final String type;
  private final String displayName;

  private final List<String> path;
  private final String hostId;

}
