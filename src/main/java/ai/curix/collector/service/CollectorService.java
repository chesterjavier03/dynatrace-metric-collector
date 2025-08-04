package ai.curix.collector.service;

import java.net.http.HttpClient.Version;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author chesterjavier
 */
@Service
@Slf4j
public class CollectorService implements Collection<List> {

  private final String endpointMetricData;

  @Autowired
  EntityManager entityManager;

  @Autowired
  MetricDefinitionManager metricDefinitionManager;

  // HTTP connector
  HttpConnectorWrapper httpConnectorWrapper;

  @Value("${curix.collector.dynatrace.uri}")
  String connectorUri;
  @Value("${curix.collector.dynatrace.http_version}")
  Version httpVersion;
  @Value("${curix.collector.dynatrace.token_auth_type}")
  TokenAuthType tokenAuthType;
  @Value("${curix.collector.dynatrace.token}")
  String token;
  @Value("${curix.collector.dynatrace.nb_collector_thread:4}")
  private int nbCollectorThread;
  @Autowired
  private BackgroundProcessCollector backgroundProcess;
  private boolean isCollectorConfigured = false;

  public CollectorService(
      @Value("${curix.collector.dynatrace.endpoint.metric_data}") String endpointMetricData) {
    super();
    this.endpointMetricData = endpointMetricData;
  }

  public boolean isCollectorConfigured() {
    return isCollectorConfigured;
  }

  public void setCollectorConfigured(boolean isCollectorConfigured) {
    this.isCollectorConfigured = isCollectorConfigured;
  }

  public List<CxCollectedIndicator> collect(long startTimestamp, long endTimestamp) {

    List<CxCollectedIndicator> cxCollectedIndicators = new ArrayList<>();
    if (isCollectorConfigured) {
      cxCollectedIndicators.addAll(collect(startTimestamp, endTimestamp, false));
    } else {
      log.error("Configuration phase not completed. Skip collection cycle.");
    }
    return cxCollectedIndicators;
  }

  public void startConfigurationCollection() {
    long endTimestamp = System.currentTimeMillis() - 30000;
    collect(endTimestamp - 60000, endTimestamp, true);
  }

  /**
   * Function which manage threads for metric value collection.
   *
   * @param startTimestamp
   * @param endTimestamp
   * @return List of CxCollectedIndicator
   */
  private List<CxCollectedIndicator> collect(long startTimestamp, long endTimestamp,
      boolean isConfigurationPhase) {


    List<CxCollectedIndicator> cxCollectedIndicators = new ArrayList<>();

    try (ExecutorService threadPool = Executors.newFixedThreadPool(nbCollectorThread)) {
      List<Callable<List<CxCollectedIndicator>>> callables = new ArrayList<>();

      for (Iterator<String> iterator =
          metricDefinitionManager.getMetricBatchList().iterator(); iterator.hasNext();) {
        String metricList = iterator.next();
        callables.add(new MetricValuesThread(startTimestamp, endTimestamp, metricList,
            httpConnectorWrapper, entityManager, isConfigurationPhase, endpointMetricData));
      }

      try {
        List<Future<List<CxCollectedIndicator>>> futures = threadPool.invokeAll(callables);

        for (Future<List<CxCollectedIndicator>> future : futures) {
          List<CxCollectedIndicator> cxCollectedIndicatorsFetched = future.get();
          cxCollectedIndicators.addAll(cxCollectedIndicatorsFetched);
        }

      } catch (InterruptedException | ExecutionException e) {
        log.info("Cannot run collector threads correctly {}",
            e.getLocalizedMessage());
      }
    }
    return cxCollectedIndicators;
  }
}
