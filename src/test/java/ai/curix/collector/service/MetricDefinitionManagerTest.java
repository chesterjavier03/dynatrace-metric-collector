package ai.curix.collector.service;

import static org.mockserver.integration.ClientAndServer.startClientAndServer;

import ai.curix.collector.Expectations;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockserver.integration.ClientAndServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author chesterjavier
 */
@RunWith(SpringRunner.class)
@ActiveProfiles("test")
@SpringBootTest(properties = {"curix.collector.dynatrace.nb_collector_thread=1",
    "curix.collector.dynatrace.uri=http://localhost",
    "curix.collector.dynatrace.http_version=HTTP_2",
    "curix.collector.dynatrace.token_auth_type=CUSTOM_TOKEN",
    "curix.collector.dynatrace.token=",
    "curix.collector.dynatrace.filter.metric.filepath=src/test/data/dynatrace/filter",

    "curix.collector.dynatrace.endpoint.metric_definition=/api/v2/metrics",
    "curix.collector.dynatrace.endpoint.metric_definition_params=?fields=unit,aggregationTypes,displayName&writtenSince=now-1d"},
    classes = {MetricDefinitionManager.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class MetricDefinitionManagerTest {

  private static ClientAndServer mockServer;

  @Autowired
  private MetricDefinitionManager metricDefinitionManager;

  @BeforeClass
  public static void setupMockServer() {
    mockServer = startClientAndServer(80);
    Expectations.returnBaseMetricList(mockServer);
  }

  @AfterClass
  public static void stopServer() {
    mockServer.stop();
  }

  @Test
  public void testMetricDefinitionManager() {
    metricDefinitionManager.manageMetricDefinition();

    Assert.assertEquals(1, metricDefinitionManager.getMetricList().size());
    Assert.assertEquals("builtin:billing.ddu.includedMetricDduPerHost",
        metricDefinitionManager.getMetricList().get(0).getFilterField());

    Assert.assertEquals(1, metricDefinitionManager.getMetricBatchList().size());
    Assert.assertEquals("builtin%3Abilling.ddu.includedMetricDduPerHost",
        metricDefinitionManager.getMetricBatchList().get(0));
  }

}
