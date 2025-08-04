package ai.curix.collector.entity;

import java.util.List;
import lombok.Data;

/**
 * @author chesterjavier
 * @Date 8/4/25
 */
@Data
public class MetricSelectorBase {
  private Integer totalCount;
  private String nextPageKey;
  private String resolution;
  private List<MetricSelectorResult> result;

}
