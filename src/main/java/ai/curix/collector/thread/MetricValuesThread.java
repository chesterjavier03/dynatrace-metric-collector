package ai.curix.collector.thread;

import ai.curix.collector.entity.MetricSelectorData;
import ai.curix.collector.exception.EntityNotFoundException;
import ai.curix.collector.service.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import lombok.extern.slf4j.Slf4j;

/**
 * @author chesterjavier
 */
@Slf4j
public class MetricValuesThread implements Callable<List> {

  private final long fromTimestamp;
  private final long toTimestamp;
  private final String metrics;
  private final HttpConnectorWrapper httpConnectorWrapper;
  private final EntityManager entityManager;
  private final boolean isConfigurationPhase;
  private final String endpointMetricData;

  public MetricValuesThread(long fromTimestamp, long toTimestamp, String metrics,
      HttpConnectorWrapper httpConnectorWrapper, EntityManager entityManager,
      boolean isConfigurationPhase, String endpointMetricData) {
    super();
    this.fromTimestamp = fromTimestamp;
    this.toTimestamp = toTimestamp;
    this.metrics = metrics;
    this.httpConnectorWrapper = httpConnectorWrapper;
    this.entityManager = entityManager;
    this.isConfigurationPhase = isConfigurationPhase;
    this.endpointMetricData = endpointMetricData;
  }

  @Override
  public List<CxCollectedIndicator> call() throws Exception {

    List<CxCollectedIndicator> cxCollectedIndicators = new ArrayList<>();

    String response =
        httpConnectorWrapper.get(endpointMetricData.replace("{from}", String.valueOf(fromTimestamp))
            .replace("{to}", String.valueOf(toTimestamp)).replace("{metricSelector}", metrics));

    MetricSelectorBase metricsData = Commons.MAPPER.readValue(response, MetricSelectorBase.class);

    if (metricsData != null && !metricsData.getResult().isEmpty()) {
      processMetricSelectorResultExtraction(cxCollectedIndicators, metricsData.getResult());
    }
    return cxCollectedIndicators;
  }

  private void processMetricSelectorResultExtraction(
      List<CxCollectedIndicator> cxCollectedIndicators,
      List<MetricSelectorResult> metricsDataResultList) {
    for (MetricSelectorResult metricSelectorResult : metricsDataResultList) {
      if (metricSelectorResult.getMetricId() != null && !metricSelectorResult.getData().isEmpty()) {
        CxAssetId cxAssetId = new CxAssetId(metricSelectorResult.getMetricId());
        processMetricSelectorDataExtraction(cxCollectedIndicators, metricSelectorResult, cxAssetId);
      }
    }
  }

  private void processMetricSelectorDataExtraction(List<CxCollectedIndicator> cxCollectedIndicators,
      MetricSelectorResult metricSelectorResult, CxAssetId cxAssetId) {
    for (MetricSelectorData metricSelectorData : metricSelectorResult.getData()) {

      if (!metricSelectorData.getDimensions().isEmpty()
          && !metricSelectorData.getTimestamps().isEmpty()
          && !metricSelectorData.getValues().isEmpty()) {

        processMetricDimensionExtraction(cxCollectedIndicators, metricSelectorResult, cxAssetId,
            metricSelectorData);
      }
    }
  }

  private void processMetricDimensionExtraction(List<CxCollectedIndicator> cxCollectedIndicators,
      MetricSelectorResult metricSelectorResult, CxAssetId cxAssetId,
      MetricSelectorData metricSelectorData) {

    for (String dimension : metricSelectorData.getDimensions()) {
      try {

        if (isConfigurationPhase) {
          entityManager.addToEntitiesSet(dimension);

        } else if (dimension != null && entityManager.isAnEntity(dimension)) {

          String hostDisplayname = "";

          hostDisplayname = getHostDisplayNameFromEntity(dimension, hostDisplayname);

          CxResourcePath resourcePath;

          if (!hostDisplayname.equals("")) {
            resourcePath = new CxResourcePath(hostDisplayname, metricSelectorResult.getMetricId());

          } else {
            resourcePath = new CxResourcePath(dimension, metricSelectorResult.getMetricId());
          }

          finalizeAndCollectDynatraceData(cxCollectedIndicators, metricSelectorData, resourcePath);

        }
      } catch (NullPointerException e) {
        log.error(e.getLocalizedMessage());
      }
    }
  }

  private String getHostDisplayNameFromEntity(String dimension, String hostDisplayname) {
    try {
      hostDisplayname = entityManager.getHostDisplaynameFromEntityId(dimension);
    } catch (EntityNotFoundException e) {
      log.error(e.getLocalizedMessage());
    }
    return hostDisplayname;
  }

  private void finalizeAndCollectDynatraceData(List<CxCollectedIndicator> cxCollectedIndicators,
      MetricSelectorData metricSelectorData, CxResourcePath resourcePath) {
    for (int i = 0; i < Math.min(metricSelectorData.getTimestamps().size(),
        metricSelectorData.getValues().size()); i++) {
      CxCollectedIndicator newIndicator =
          new CxCollectedIndicator(getTimestamp(metricSelectorData.getTimestamps(), i),
              getValue(metricSelectorData.getValues(), i), resourcePath, "DYNATRACE_COLLECTOR");
      cxCollectedIndicators.add(newIndicator);
    }
  }

  private Long getTimestamp(List<Long> timestampDataList, int i) {
    if (!timestampDataList.isEmpty() && timestampDataList.get(i) != null) {
      return timestampDataList.get(i);
    }
    return 0L;
  }

  private double getValue(List<Long> valuesDataList, int i) {
    if (!valuesDataList.isEmpty() && valuesDataList.get(i) != null) {
      return valuesDataList.get(i).doubleValue();
    }
    return 0.0;
  }

}
