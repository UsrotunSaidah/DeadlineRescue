package rescue.model;
@FunctionalInterface
public interface WorkspaceSource {
    WorkspaceData load() throws Exception;
}
