package app.projectfilefilter;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupActivity;
import org.jetbrains.annotations.NotNull;

/** Installs the project-scoped UI after the project opens. */
public final class ProjectFilterStartup implements StartupActivity.DumbAware {
    @Override public void runActivity(@NotNull Project project) {
        ApplicationManager.getApplication().invokeLater(() -> {
            if (!project.isDisposed()) project.getService(ProjectFilterService.class).start();
        });
    }
}
