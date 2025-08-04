package ai.curix.collector;

import static org.mockserver.integration.ClientAndServer.startClientAndServer;

import ai.curix.collector.service.EntityManager;
import ai.curix.collector.thread.MetricValuesThread;
import java.net.http.HttpClient;
import java.util.List;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockserver.integration.ClientAndServer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author chesterjavier
 */
@RunWith(SpringRunner.class)
@ActiveProfiles("test")
@SpringBootTest(properties = {"curix.collector.dynatrace.uri=http://localhost",
    "curix.collector.dynatrace.http_version=HTTP_2",
    "curix.collector.dynatrace.token_auth_type=CUSTOM_TOKEN",
    "curix.collector.dynatrace.token=",
    "curix.collector.dynatrace.endpoint.metric_data=/api/v2/metrics/query?metricSelector={metricSelector}&from={from}&to={to}&resolution=2m",},
    classes = {EntityManager.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MetricValuesThreadTest {

  private static ClientAndServer mockServer;

  @Mock
  private EntityManager entityManager;

  @Value("${curix.collector.dynatrace.endpoint.metric_data}")
  private String enpointMetricData;

  @BeforeClass
  public static void setupMockServer() {
    mockServer = startClientAndServer(80);
    Expectations.returnMetricList(mockServer);
  }

  @AfterClass
  public static void stopServer() {
    mockServer.stop();
  }

  @Test
  public void testMetricValuesThreadCall() throws Exception {

    Mockito.when(entityManager.isAnEntity("PROCESS_GROUP_INSTANCE-B0A8FECFB74F9461"))
        .thenReturn(true);
    Mockito.when(entityManager.getHostDisplaynameFromEntityId(Mockito.anyString()))
        .thenReturn("MOCK_HOSTDISPLAYNAMEFROMENTITYID");

    HttpConnectorWrapper dynatraceConnector = new HttpConnectorWrapper("http://localhost",
        HttpClient.Version.HTTP_2, TokenAuthType.BASIC_AUTH, "username", "token");

    long toTs = System.currentTimeMillis() - 10000;
    long fromTs = toTs - (1000 * 120);

    String metrics =
        "builtin:billing.ddu.includedMetricDduPerHost,builtin%3Atech.generic.mem.pageFaults";

    MetricValuesThread metricValuesThread = new MetricValuesThread(fromTs, toTs, metrics,
        dynatraceConnector, entityManager, false, enpointMetricData);

    List<CxCollectedIndicator> result = metricValuesThread.call();

    Assert.assertEquals(2, result.size());
    Assert.assertEquals("DYNATRACE_COLLECTOR", result.get(0).getDataSource());

    Assert.assertEquals("MOCK_HOSTDISPLAYNAMEFROMENTITYID",
        result.get(0).getResourcePath().getPath(1));
    Assert.assertEquals(
        "MOCK_HOSTDISPLAYNAMEFROMENTITYID.builtin:billing.ddu.includedMetricDduPerHost",
        result.get(0).getResourcePath().getPath(2));
    Assert.assertEquals(2, result.get(0).getResourcePath().getNumberOfSegments());

    Assert.assertEquals(1677564720000L, result.get(0).getTimeStamp());

    Assert.assertEquals("DYNATRACE_COLLECTOR", result.get(1).getDataSource());

    Assert.assertEquals("MOCK_HOSTDISPLAYNAMEFROMENTITYID",
        result.get(1).getResourcePath().getPath(1));
    Assert.assertEquals(
        "MOCK_HOSTDISPLAYNAMEFROMENTITYID.builtin:billing.ddu.includedMetricDduPerHost",
        result.get(1).getResourcePath().getPath(2));
    Assert.assertEquals(2, result.get(1).getResourcePath().getNumberOfSegments());

    Assert.assertEquals(1677564840000L, result.get(1).getTimeStamp());

  }
}
