package ai.curix.collector.entity;

import java.util.List;
import lombok.Data;

/**
 * @author chesterjavier
 */
@Data
public class MetricSelectorData {
  private List<String> dimensions;
  private List<Long> timestamps;
  private List<Long> values;

}
