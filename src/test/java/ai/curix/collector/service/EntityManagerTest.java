package ai.curix.collector.service;

import static org.mockserver.integration.ClientAndServer.startClientAndServer;

import ai.curix.collector.Expectations;
import ai.curix.collector.entity.PathOfEntity;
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
@SpringBootTest(properties = {"curix.collector.dynatrace.uri=http://localhost",
    "curix.collector.dynatrace.http_version=HTTP_2",
    "curix.collector.dynatrace.token_auth_type=CUSTOM_TOKEN",
    "curix.collector.dynatrace.token=",
    "curix.collector.dynatrace.endpoint.entity=/api/v2/entities/{entityId}"},
    classes = {EntityManager.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class EntityManagerTest {

  private static ClientAndServer mockServer;

  @Autowired
  public EntityManager entityManager;

  @BeforeClass
  public static void setupMockServer() {
    mockServer = startClientAndServer(80);
    Expectations.returnEndpointEntity(mockServer);
    Expectations.returnEndpointHostEntity(mockServer);
  }

  @AfterClass
  public static void stopServer() {
    mockServer.stop();
  }

  @Test
  public void testBuildPathFromEntity() {

    PathOfEntity result = entityManager.buildPathFromEntity("ENTITYID");

    Assert.assertEquals("DOCKER_CONTAINER_GROUP_INSTANCE", result.getType());
    Assert.assertEquals(2, result.getPath().size());
    Assert.assertEquals("HOST-F038F55B804F1D20", result.getHostId());
    Assert.assertEquals("docker.curix.ai:5000/curix/docker/base-images/portainer/agent",
        result.getDisplayName());
  }

}
