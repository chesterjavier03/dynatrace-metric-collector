package ai.curix.collector.service;

import static java.util.Collections.unmodifiableList;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.net.http.HttpClient.Version;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author chesterjavier
 */
@Service
@Slf4j
public class MetricDefinitionManager {

  private final String endpointMetricDefinition;
  private final String endpointMetricParams;
  private final List<IFilterItem> metricList = new CopyOnWriteArrayList<>();
  private final List<String> metricBatchList = new CopyOnWriteArrayList<>();
  @Value("${curix.collector.dynatrace.filter.metric.filepath}")
  private String filterJsonFilePath;
  private HttpConnectorWrapper httpConnectorWrapper;
  @Value("${curix.collector.dynatrace.uri}")
  private String connectorUri;
  @Value("${curix.collector.dynatrace.http_version}")
  private Version httpVersion;
  @Value("${curix.collector.dynatrace.token_auth_type}")
  private TokenAuthType tokenAuthType;
  @Value("${curix.collector.dynatrace.token}")
  private String token;

  public MetricDefinitionManager(
      @Value("${curix.collector.dynatrace.endpoint.metric_definition}") String endpointMetricDefinition,
      @Value("${curix.collector.dynatrace.endpoint.metric_definition_params}") String endpointMetricParams) {
    super();
    this.endpointMetricDefinition = endpointMetricDefinition;
    this.endpointMetricParams = endpointMetricParams;
  }

  public List<String> getMetricBatchList() {
    return metricBatchList;
  }

  public List<IFilterItem> getMetricList() {
    return metricList;
  }

  /**
   * Function to load list of metric name or ids which must be collected. If a filter is used we
   * should handle it inside this function to load metrics we define.
   */
  public void manageMetricDefinition() {

    List<MetricDefinitionObject> metricDefinitionlist = new ArrayList<>();

    String res;
    try {
      res = httpConnectorWrapper.get(endpointMetricDefinition + endpointMetricParams);

      JsonNode nodeNextPageKey = null;

      do {

        log.info("MetricDefinitionThread response: {}", res);

        ObjectNode result = Commons.MAPPER.readValue(res, ObjectNode.class);
        nodeNextPageKey = result.get("nextPageKey");


        List<MetricDefinitionObject> metricDefinitionObjectList =
            Commons.MAPPER.convertValue(result.get("metrics"), new TypeReference<>() {});

        metricDefinitionlist.addAll(metricDefinitionObjectList);

        log.info("metricDefinitionObjectList size: {}",
            metricDefinitionObjectList.size());

        if (nodeNextPageKey != null && !nodeNextPageKey.isNull()) {
          log.info("nextPageKey: {}", nodeNextPageKey.textValue());
          res = httpConnectorWrapper
              .get(endpointMetricDefinition + "?nextPageKey=" + nodeNextPageKey.textValue());
        }
      } while (nodeNextPageKey != null && !nodeNextPageKey.isNull());

    } catch (JsonProcessingException e1) {
      log.error("ERROR - {}", e1.getLocalizedMessage());
    }

    log.info("metricDefinitionlist size: {}", metricDefinitionlist.size());
    if (!metricDefinitionlist.isEmpty()) {
      metricList.clear();
      metricList.addAll(metricDefinitionlist);
      // Start filter
      List<IFilterItem> filteredList = initiateFilterProcess();
      if (!filteredList.isEmpty()) {
        metricList.clear();
        metricList.addAll(filteredList);
      }
      prepareMetricBatchList();
    }

  }

  private List<IFilterItem> initiateFilterProcess() {
    JavaType type =
        Commons.MAPPER.getTypeFactory().constructCollectionType(List.class, Filter.class);
    List<Filter> filterList = JsonFileLoader.loadAllJsonFile(filterJsonFilePath, type);

    return unmodifiableList(FilterListUtility.applyFilters(metricList,
        filterList.parallelStream().collect(Collectors.toSet())));
  }

  private void prepareMetricBatchList() {

    List<String> metricBatch = new ArrayList<>();

    int count = 0;
    String batchOfmetric = "";

    for (Iterator<IFilterItem> iterator = metricList.iterator(); iterator.hasNext();) {
      IFilterItem metric = iterator.next();

      if (batchOfmetric.length() > 0) {
        batchOfmetric = batchOfmetric + ",";
      }

      batchOfmetric = batchOfmetric + encodeValue(metric.getFilterField());

      count++;

      if (count % 10 == 0) {
        metricBatch.add(batchOfmetric);
        batchOfmetric = "";
      }
    }

    if (batchOfmetric.length() > 0) {
      metricBatch.add(batchOfmetric);
    }

    if (!metricBatch.isEmpty()) {
      metricBatchList.clear();
      metricBatchList.addAll(metricBatch);
    }
  }


  private String encodeValue(String value) {
    String res = value;
    try {
      res = URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
    } catch (UnsupportedEncodingException e) {
      log.error("ERROR - {}", e.getLocalizedMessage());
    }

    return res;
  }
}
