package ai.curix.collector.entity;

import java.util.List;
import lombok.Data;

/**
 * @author chesterjavier
 */
@Data
public class MetricSelectorResult {

  private String metricId;
  private Float dataPointCountRatio;
  private Float dimensionCountRatio;
  private List<MetricSelectorData> data;

}
