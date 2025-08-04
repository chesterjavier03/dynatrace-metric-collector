package ai.curix.collector.exception;

/**
 * @author chesterjavier
 */
public class EntityNotFoundException extends Exception {

  private static final long serialVersionUID = -4485865811642169876L;

  public EntityNotFoundException(String errorMessage) {
    super(errorMessage);
  }

}
