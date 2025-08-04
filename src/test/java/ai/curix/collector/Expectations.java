package ai.curix.collector;

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

import org.mockserver.integration.ClientAndServer;

/**
 * @author chesterjavier
 */
public class Expectations {

  public static void createDefaultExpectations(ClientAndServer mockServer) {
    returnRequestSelector(mockServer);
    returnMetricList(mockServer);
    returnMetricNextPage(mockServer);
    returnBaseMetricList(mockServer);
    returnEndpointEntity(mockServer);
    returnEndpointHostEntity(mockServer);
  }

  public static void returnMetricNextPage(ClientAndServer mockServer) {
    String res = """
        {
             "totalCount": 176,
             "nextPageKey": null,
             "metrics": [
                 {
                     "metricId": "builtin:billing.ddu.includedMetricDduPerHost",
                     "displayName": "DDU included per host",
                     "unit": "Unspecified",
                     "aggregationTypes": [
                         "auto",
                         "value"
                     ]
                 }
             ]
         }
         """;

    mockServer.when(request().withMethod("GET").withPath(".*/api/v2/metrics?nextPageKey=*"))
        .respond(response().withStatusCode(200).withBody(res));
  }

  public static void returnRequestSelector(ClientAndServer mockServer) {
    String res = """
        {
            "totalCount": 176,
            "nextPageKey": "__-rq96t3q0G",
            "metrics": [
                {
                    "metricId": "builtin:billing.ddu.includedMetricDduPerHost",
                    "displayName": "DDU included per host",
                    "unit": "Unspecified",
                    "aggregationTypes": [
                        "auto",
                        "value"
                    ]
                }
            ]
        }
        """;

    mockServer.when(request().withMethod("GET").withPath(".*/api/v2/metrics?fields=*"))
        .respond(response().withStatusCode(200).withBody(res));

  }

  public static void returnMetricList(ClientAndServer mockServer) {
    String res =
        """
            {
                "totalCount": 292,
                "nextPageKey": null,
                "resolution": "2m",
                "result": [
                    {
                        "metricId": "builtin:billing.ddu.includedMetricDduPerHost",
                        "dataPointCountRatio": 7.35E-6,
                        "dimensionCountRatio": 4.9E-4,
                        "data": [
                            {
                                "dimensions": [
                                    "PROCESS_GROUP_INSTANCE-B0A8FECFB74F9461"
                                ],
                                "dimensionMap": {
                                    "dt.entity.process_group_instance": "PROCESS_GROUP_INSTANCE-B0A8FECFB74F9461"
                                },
                                "timestamps": [
                                    1677564720000,
                                    1677564840000
                                ],
                                "values": [
                                    0,
                                    0
                                ]
                            }
                        ]
                    }
                ]
            }
            """;

    mockServer.when(request().withMethod("GET").withPath(".*/api/v2/metrics/query"))
        .respond(response().withStatusCode(200).withBody(res));
  }

  public static void returnBaseMetricList(ClientAndServer mockServer) {
    String res = """
        {
            "totalCount": 176,
            "nextPageKey": null,
            "metrics": [
                {
                    "metricId": "builtin:billing.ddu.includedMetricDduPerHost",
                    "displayName": "DDU included per host",
                    "unit": "Unspecified",
                    "aggregationTypes": [
                        "auto",
                        "value"
                    ]
                }
            ]
        }
        """;

    mockServer.when(request().withMethod("GET").withPath(".*/api/v2/metrics*"))
        .respond(response().withStatusCode(200).withBody(res));
  }

  public static void returnEndpointEntity(ClientAndServer mockServer) {
    String res = """
        {
             "entityId": "DOCKER_CONTAINER_GROUP_INSTANCE-6980929743422E07",
             "type": "DOCKER_CONTAINER_GROUP_INSTANCE",
             "displayName": "docker.curix.ai:5000/curix/docker/base-images/portainer/agent",
             "properties": {
                 "detectedName": "docker.curix.ai:5000/curix/docker/base-images/portainer/agent"
             },
             "toRelationships": {
                 "isHostOfContainer": [
                     {
                         "id": "HOST-F038F55B804F1D20",
                         "type": "HOST"
                     }
                 ]
             }
         }
        """;

    mockServer.when(request().withMethod("GET").withPath(".*/api/v2/entities/ENTITYID"))
        .respond(response().withStatusCode(200).withBody(res));
  }

  public static void returnEndpointHostEntity(ClientAndServer mockServer) {
    String res = """
        {
              "entityId": "HOST-F038F55B804F1D20",
              "type": "HOST",
              "displayName": "curixcurixresdev04",
              "firstSeenTms": 1676278020996,
              "lastSeenTms": 1677824119875
        }
        """;

    mockServer
        .when(request().withMethod("GET").withPath(".*/api/v2/entities/HOST-F038F55B804F1D20"))
        .respond(response().withStatusCode(200).withBody(res));
  }

  public static void returnEndpointHostEntityForCollector(ClientAndServer mockServer) {
    String res = """
        {
              "entityId": "HOST-F038F55B804F1D20",
              "type": "HOST",
              "displayName": "curixcurixresdev04",
              "firstSeenTms": 1676278020996,
              "lastSeenTms": 1677824119875
        }
        """;

    mockServer
        .when(request().withMethod("GET")
            .withPath(".*/api/v2/entities/PROCESS_GROUP_INSTANCE-B0A8FECFB74F9461"))
        .respond(response().withStatusCode(200).withBody(res));
  }

}
