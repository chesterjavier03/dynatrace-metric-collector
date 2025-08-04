package ai.curix.collector;

import static org.mockserver.integration.ClientAndServer.startClientAndServer;

import ai.curix.collector.service.CollectorService;
import ai.curix.collector.service.EntityManager;
import ai.curix.collector.service.MetricDefinitionManager;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockserver.integration.ClientAndServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@ActiveProfiles("test")
@SpringBootTest(properties = {"curix.collector.dynatrace.uri=http://localhost",
    "curix.collector.dynatrace.http_version=HTTP_2",
    "curix.collector.dynatrace.token_auth_type=CUSTOM_TOKEN",
    "curix.collector.dynatrace.token=",
    "curix.collector.dynatrace.endpoint.metric_data=/api/v2/metrics/query?metricSelector={metricSelector}&from={from}&to={to}&resolution=2m",
    "curix.collector.dynatrace.endpoint.entity=/api/v2/entities/{entityId}"


}, classes = {CollectorService.class, EntityManager.class, MetricDefinitionManager.class})
class DynatraceApplicationTests {

  private static ClientAndServer mockServer;

  @Autowired
  private CollectorService collectorDynatrace;

  @Mock
  private MetricDefinitionManager metricDefinitionManager;

  @Autowired
  private EntityManager entityManager;

  @BeforeClass
  public static void setupMockServer() {
    mockServer = startClientAndServer(80);
    Expectations.returnMetricList(mockServer);
    Expectations.returnEndpointHostEntityForCollector(mockServer);
  }

  @AfterClass
  public static void stopServer() {
    mockServer.stop();
  }

  @Test
  public void collectTest() {

    Logger logger = Logger.getLogger(getClass().getSimpleName());

    Mockito.when(metricDefinitionManager.getMetricBatchList()).thenReturn(Arrays.asList(
        "builtin:billing.ddu.includedMetricDduPerHost", "builtin%3Atech.generic.mem.pageFaults"));

    do {
      try {
        Thread.sleep(500);
      } catch (InterruptedException e) {
        logger.log(Level.SEVERE, e.getLocalizedMessage());
        e.printStackTrace();
      }

    } while (!collectorDynatrace.isCollectorConfigured());

    collectorDynatrace.startConfigurationCollection();
    entityManager.buildPathMapping();

    long toTs = System.currentTimeMillis() - 10000;
    long fromTs = toTs - (1000 * 120); // 2 minutes cycle

    List<CxCollectedIndicator> result = collectorDynatrace.collect(fromTs, toTs);

    Assert.assertEquals(4, result.size());
  }
}
