package ai.curix.collector.service;

import ai.curix.collector.entity.PathOfEntity;
import ai.curix.collector.exception.EntityNotFoundException;
import ai.curix.collector.utility.Commons;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.http.HttpClient.Version;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author chesterjavier
 */
@Service
@Slf4j
public class EntityManager {

  private final String endpointEntity;
  private final Map<String, PathOfEntity> pathOfEntityMap = new ConcurrentHashMap<>();
  private final Set<String> entitiesSet = new HashSet<>();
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

  public EntityManager(
      @Value("${curix.collector.dynatrace.endpoint.entity}") String endpointEntity) {
    super();
    this.endpointEntity = endpointEntity;
  }

  public boolean isAnEntity(String entityToTest) {
    return pathOfEntityMap.get(entityToTest) != null;
  }

  public void addToEntitiesSet(String entity) {
    entitiesSet.add(entity);
  }

  public PathOfEntity getPathFromEntityId(String entityId) throws EntityNotFoundException {

    if (pathOfEntityMap.get(entityId) == null) {
      throw new EntityNotFoundException("entityId " + entityId + " not found");
    }
    return pathOfEntityMap.get(entityId);
  }

  public PathOfEntity getHostFromEntityId(String entityId) throws EntityNotFoundException {
    PathOfEntity pathOfEntity = getPathFromEntityId(entityId);
    if (pathOfEntity.getHostId() == null) {
      throw new EntityNotFoundException("HostId of entityId" + entityId + " not found");
    }
    return getPathFromEntityId(pathOfEntity.getHostId());
  }

  public String getHostDisplaynameFromEntityId(String entityId) throws EntityNotFoundException {
    PathOfEntity pathOfHostEntity = getHostFromEntityId(entityId);
    return pathOfHostEntity.getDisplayName();
  }

  public void buildPathMapping() {
    log.info( "buildPathMapping");
    entitiesSet.forEach(entity -> {
      PathOfEntity pathOfEntity = buildPathFromEntity(entity);

      if (pathOfEntity != null) {
        pathOfEntityMap.put(pathOfEntity.getId(), pathOfEntity);
      }
    });

    log.info("buildPathMapping end");

  }

  public PathOfEntity buildPathFromEntity(String entityId) {

    PathOfEntity pathOfEntity = null;
    boolean isEntitySet = false;
    String entityType = null;
    String entityDisplayname = null;

    List<String> entityIds = new ArrayList<>();
    int nbLevel = 0; // avoid infinite loop

    try {
      String type;
      String entId = entityId;
      String previousEntityId = "";


      do {
        String response = httpConnectorWrapper.get(endpointEntity.replace("{entityId}", entId));
        entityIds.add(0, entId);

        ObjectNode result = Commons.MAPPER.readValue(response, ObjectNode.class);

        type = result.get("type").asText();

        if (!isEntitySet) {
          entityType = type;
          entityDisplayname = result.get("displayName").asText();
          isEntitySet = true;
        }

        previousEntityId = entId;
        entId = extractEntityId(result);

        nbLevel++;

      } while (type != null && !type.equalsIgnoreCase("HOST") && entId != null
          && !previousEntityId.equals(entId) && nbLevel < 25);

      if (nbLevel >= 25) {
        log.error("Entity path with more than 25 level. Limit reached for: {}",
            entityId);
      }
      pathOfEntity = new PathOfEntity(entityId, entityIds, entityType, entityDisplayname);

    } catch (JsonProcessingException e) {
      log.error("{}", e.getLocalizedMessage());
    }


    return pathOfEntity;


  }

  private String extractEntityId(ObjectNode result) {
    String entId;
    try {
      entId = result.get("toRelationships").elements().next().get(0).get("id").asText();
    } catch (Exception e) {
      entId = null;
      log.error("{}", e.getLocalizedMessage());
    }
    return entId;
  }

}
