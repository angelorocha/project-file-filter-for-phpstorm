package app.projectfilefilter;

import com.intellij.ide.projectView.ProjectView;
import com.intellij.ide.projectView.impl.AbstractProjectViewPane;
import com.intellij.ide.util.treeView.TreeState;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.roots.ProjectFileIndex;
import com.intellij.openapi.roots.ModuleRootListener;
import com.intellij.openapi.roots.ModuleRootEvent;
import com.intellij.ProjectTopics;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileContentChangeEvent;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.tree.TreeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.concurrency.CancellablePromise;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

/** Owns the search bar, cancellable background searches, and native tree refreshes. */
public final class ProjectFilterService implements Disposable {
    private final Project project;
    private volatile FilterSnapshot snapshot = FilterSnapshot.EMPTY;
    private volatile boolean disposed;
    private final Timer attachTimer = new Timer(750, e -> attach());
    private final Timer debounce = new Timer(160, e -> search());
    private JPanel bar;
    private JBTextField field;
    private JBLabel status;
    private JButton clear;
    private JScrollPane scroll;
    private JViewport previousHeader;
    private Container host;
    private JTree tree;
    private AbstractProjectViewPane pane;
    private TreeState originalState;
    private CancellablePromise<FilterSnapshot> pending;
    private long generation;
    private boolean started;

    public ProjectFilterService(Project project) {
        this.project = project;
        debounce.setRepeats(false);
    }
    public FilterSnapshot snapshot() { return snapshot; }

    public void start() {
        if (started || disposed) return;
        started = true;
        ApplicationManager.getApplication().getMessageBus().connect(this)
            .subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
                @Override public void after(@NotNull List<? extends VFileEvent> events) {
                    if (events.stream().anyMatch(e -> !(e instanceof VFileContentChangeEvent))) scheduleRescan();
                }
            });
        project.getMessageBus().connect(this).subscribe(ProjectTopics.PROJECT_ROOTS, new ModuleRootListener() {
            @Override public void rootsChanged(@NotNull ModuleRootEvent event) { scheduleRescan(); }
        });
        attachTimer.start();
        attach();
    }

    private void scheduleRescan() {
        SwingUtilities.invokeLater(() -> {
            if (!disposed && field != null && !FilterSnapshot.normalize(field.getText()).isEmpty()) changed();
        });
    }

    /** Attach above the native tree when the standard Project pane is present. */
    private void attach() {
        if (disposed || project.isDisposed()) return;
        AbstractProjectViewPane current = ProjectView.getInstance(project).getCurrentProjectViewPane();
        if (current == null || !"ProjectPane".equals(current.getId())) {
            if (bar != null) detach(true);
            return;
        }
        JTree candidate = current.getTree();
        if (candidate == null) return;
        JScrollPane target = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, candidate);
        if (target == null) return;
        if (tree == candidate && scroll == target && bar != null && bar.getParent() != null) return;
        if (bar != null) detach(true);
        pane = current;
        tree = candidate;
        scroll = target;
        createBar();
        Container parent = scroll.getParent();
        if (parent != null && parent.getLayout() instanceof BorderLayout layout
                && layout.getLayoutComponent(BorderLayout.NORTH) == null
                && layout.getLayoutComponent(BorderLayout.PAGE_START) == null) {
            host = parent;
            host.add(bar, BorderLayout.NORTH);
            host.revalidate();
            host.repaint();
        } else {
            previousHeader = scroll.getColumnHeader();
            if (previousHeader != null && previousHeader.getView() != null) {
                // Leave existing IDE-owned headers alone; use the available header only when empty.
                detach(false);
                return;
            }
            scroll.setColumnHeaderView(bar);
            scroll.revalidate();
        }
    }

    private void createBar() {
        bar = new JPanel(new BorderLayout(JBUI.scale(4), 0));
        bar.setBorder(JBUI.Borders.empty(5, 6));
        field = new JBTextField();
        field.getEmptyText().setText("Filter project files...");
        field.setToolTipText("Filter by file name (case-insensitive). Press Esc to clear.");
        field.getAccessibleContext().setAccessibleName("Filter project files");
        clear = new JButton("×");
        clear.setToolTipText("Clear filter");
        clear.getAccessibleContext().setAccessibleName("Clear filter");
        clear.setMargin(JBUI.insets(0, 5));
        clear.setFocusable(false);
        clear.setEnabled(false);
        status = new JBLabel("");
        JPanel right = new JPanel(new BorderLayout(JBUI.scale(4), 0));
        right.setOpaque(false);
        right.add(status, BorderLayout.CENTER);
        right.add(clear, BorderLayout.EAST);
        bar.add(field, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }
        });
        clear.addActionListener(e -> field.setText(""));
        field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearFilter");
        field.getActionMap().put("clearFilter", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                if (!field.getText().isEmpty()) field.setText("");
                else if (tree != null) tree.requestFocusInWindow();
            }
        });
    }

    private void changed() {
        if (disposed || field == null) return;
        generation++;
        if (pending != null) pending.cancel();
        debounce.stop();
        String query = FilterSnapshot.normalize(field.getText());
        clear.setEnabled(!query.isEmpty());
        if (query.isEmpty()) {
            status.setText("");
            resetTree();
        } else {
            if (originalState == null && tree != null) originalState = TreeState.createOn(tree);
            status.setText("…");
            debounce.restart();
        }
    }

    private void search() {
        if (disposed || field == null || pane == null) return;
        String query = FilterSnapshot.normalize(field.getText());
        if (query.isEmpty()) return;
        long token = generation;
        pending = ReadAction.nonBlocking(() -> scan(query))
            .expireWith(this).coalesceBy(this)
            .finishOnUiThread(ModalityState.any(), result -> {
                if (disposed || field == null || token != generation) return;
                snapshot = result;
                status.setText(Integer.toString(result.files().size()));
                status.setToolTipText(result.files().size() + " matching project files");
                if (pane != null) {
                    JTree activeTree = tree;
                    pane.updateFromRoot(true).doWhenDone(() -> SwingUtilities.invokeLater(() -> {
                        if (!disposed && token == generation && activeTree == tree && activeTree != null
                                && result.files().size() > 0 && result.files().size() <= 100) {
                            TreeUtil.promiseExpand(activeTree, Integer.MAX_VALUE,
                                path -> !disposed && token == generation && activeTree == tree);
                        }
                    }));
                }
            }).submit(AppExecutorUtil.getAppExecutorService());
    }

    private FilterSnapshot scan(String query) {
        FilterSnapshot.Builder builder = new FilterSnapshot.Builder(query);
        ProjectFileIndex.getInstance(project).iterateContent(file -> {
            ProgressManager.checkCanceled();
            if (file.isValid() && !file.isDirectory()) builder.add(file.getName(), file.getPath());
            return true;
        });
        return builder.build();
    }

    private void resetTree() {
        boolean active = snapshot.active();
        snapshot = FilterSnapshot.EMPTY;
        TreeState saved = originalState;
        originalState = null;
        AbstractProjectViewPane previousPane = pane;
        JTree previousTree = tree;
        if (active && previousPane != null && !project.isDisposed()) {
            previousPane.updateFromRoot(false).doWhenDone(() -> SwingUtilities.invokeLater(() -> {
                if (!disposed && !project.isDisposed() && !snapshot.active() && saved != null
                        && previousTree != null && originalState == null) saved.applyTo(previousTree);
            }));
        }
    }

    private void detach(boolean refresh) {
        generation++;
        debounce.stop();
        if (pending != null) pending.cancel();
        if (refresh) resetTree(); else { snapshot = FilterSnapshot.EMPTY; originalState = null; }
        if (host != null && bar != null) {
            host.remove(bar); host.revalidate(); host.repaint();
        } else if (scroll != null && scroll.getColumnHeader() != null
                && scroll.getColumnHeader().getView() == bar) {
            scroll.setColumnHeader(previousHeader); scroll.revalidate(); scroll.repaint();
        }
        bar = null; field = null; status = null; clear = null;
        host = null; scroll = null; previousHeader = null; tree = null; pane = null;
    }

    @Override public void dispose() {
        disposed = true;
        snapshot = FilterSnapshot.EMPTY;
        if (SwingUtilities.isEventDispatchThread()) { attachTimer.stop(); detach(false); }
        else SwingUtilities.invokeLater(() -> { attachTimer.stop(); detach(false); });
    }
}
