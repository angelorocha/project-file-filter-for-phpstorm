package app.projectfilefilter;

import com.intellij.ide.projectView.ProjectViewNode;
import com.intellij.ide.projectView.TreeStructureProvider;
import com.intellij.ide.projectView.ViewSettings;
import com.intellij.ide.util.treeView.AbstractTreeNode;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Filters existing native nodes rather than replacing the IDE's project tree. */
public final class ProjectFilterProvider implements TreeStructureProvider, DumbAware {
    private final Project project;
    public ProjectFilterProvider(Project project) { this.project = project; }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public @NotNull Collection modify(@NotNull AbstractTreeNode parent,
                                      @NotNull Collection children, ViewSettings settings) {
        FilterSnapshot snapshot = project.getService(ProjectFilterService.class).snapshot();
        if (!snapshot.active()) return children;
        List<Object> result = new ArrayList<>();
        for (Object child : children) {
            if (child instanceof ProjectViewNode<?> node) {
                VirtualFile file = node.getVirtualFile();
                if (file != null) {
                    if (snapshot.includes(file.getPath(), file.isDirectory())) result.add(child);
                    continue;
                }
                String type = node.getClass().getSimpleName();
                if (type.equals("ExternalLibrariesNode") || type.equals("ScratchNode")
                    || type.equals("ScratchesAndConsolesNode")) continue;
            }
            // Keep structural nodes without a file (modules and IDE-specific groups).
            result.add(child);
        }
        return result;
    }
}
