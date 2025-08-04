package ai.curix.collector.realApi;

import ai.curix.collector.entity.PathOfEntity;
import ai.curix.collector.service.CollectorService;
import ai.curix.collector.service.EntityManager;
import ai.curix.collector.service.MetricDefinitionManager;
import ai.curix.collector.utility.JsonFileLoader;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author chesterjavier
 */
@RunWith(SpringRunner.class)
@ActiveProfiles("test")
@SpringBootTest(properties = {
    "management.endpoint.restart.enabled=true", "management.endpoint.web.exposure.include=*",
    "curix.collector.dynatrace.nb_collector_thread=1",
    "curix.collector.dynatrace.uri=https://otr66686.live.dynatrace.com",
    "curix.collector.dynatrace.http_version=HTTP_2",
    "curix.collector.dynatrace.token_auth_type=CUSTOM_TOKEN",
    "curix.collector.dynatrace.token=",
    "curix.collector.dynatrace.filter.metric.filepath=src/test/data/dynatrace/filter",
    "curix.collector.dynatrace.endpoint.metric_data=/api/v2/metrics/query?metricSelector={metricSelector}&from={from}&to={to}&resolution=2m",
    "curix.collector.dynatrace.endpoint.entity=/api/v2/entities/{entityId}",
    "curix.collector.dynatrace.endpoint.metric_definition=/api/v2/metrics",
    "curix.collector.dynatrace.endpoint.metric_definition_params=?fields=unit,aggregationTypes,displayName&writtenSince=now-1d"
}, classes = {CollectorService.class, EntityManager.class,
    MetricDefinitionManager.class, JsonFileLoader.class})
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
@Slf4j
public class RealCollectionTest {

  @Autowired
  CollectorService collectorDynatrace;

  @Autowired
  private EntityManager entityManager;

  @Test
  public void testCollection() {

    try {

      do {
        Thread.sleep(500);
        // Give some time for configuration phase (get request definition and host
        // mapping)

      } while (!collectorDynatrace.isCollectorConfigured());

      // collect parameter
      long toTs = System.currentTimeMillis() - 10000;
      long fromTs = toTs - (1000 * 120); // 2 minutes cycle

      // trigger collection
      List<CxCollectedIndicator> indicators = collectorDynatrace.collect(fromTs, toTs);

      log.info("number of indicators: {}", new Object[] {indicators.size()});

      Assert.assertFalse(indicators.isEmpty());

    } catch (InterruptedException e) {
      log.error(e.getLocalizedMessage());
    }

  }

  // @Test
  public void testBuildPathFromEntity() {

    PathOfEntity pathOfEntity =
        entityManager.buildPathFromEntity("PROCESS_GROUP_INSTANCE-F060CC46AB08B245");

    log.info("number of path: {}", new Object[] {pathOfEntity.getPath().size()});

    log.info("hostId: {}", new Object[] {pathOfEntity.getHostId()});

    log.info("pathOfEntity: {}", new Object[] {pathOfEntity});

  }

  @Test
  public void testCollectionAbsoluteTimestamp() {

    try {

      do {
        Thread.sleep(500);// Give some time for configuration phase (get request definition and host
        // mapping)

      } while (!collectorDynatrace.isCollectorConfigured());

      // collect parameter
      long toTs = 1676538000000l;
      long fromTs = toTs - (1000 * 120); // 2 minutes cycle

      List<CxCollectedIndicator> indicators = collectorDynatrace.collect(fromTs, toTs);

      indicators.forEach(i -> {
        log.info("" + i);
      });

      log.info("number of indicators: {}", new Object[] {indicators.size()});

      Assert.assertFalse(indicators.isEmpty());

    } catch (InterruptedException e) {
      log.error(e.getLocalizedMessage());
    }
  }
}
