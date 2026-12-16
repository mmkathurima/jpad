package com.timestored.sqldash.model;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import java.util.Objects;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

public class WorkspaceModel
        implements Widget.Listener {
    private static final Logger LOG = Logger.getLogger(WorkspaceModel.class.getName());

    private final List<DesktopModelListener> listeners;
    private final List<Widget> apps = new CopyOnWriteArrayList<>();
    private Widget selectedApp;
    private String title;
    private String javaLayoutXml;

    public WorkspaceModel(String title, List<DesktopModelListener> listeners) {
        this.title = title;
        List<DesktopModelListener> l = listeners;
        if (l == null) {
            l = Collections.emptyList();
        }
        this.listeners = l;
    }

    void addApp(Widget app) {
        LOG.info("addApp: " + app.toString());
        this.apps.add(app);
        app.addListener(this);
        for (DesktopModelListener l : this.listeners) {
            l.appAdded(this, app);
        }
        this.setSelectedApp(app);
    }

    void removeApp(Widget app) {
        Objects.requireNonNull(app);
        LOG.info("removeApp: " + app);
        app.removeListener(this);

        if (app.equals(this.selectedApp)) {
            this.setSelectedApp(null);
        }

        boolean removed = this.apps.remove(app);
        if (removed) {
            for (DesktopModelListener l : this.listeners) {
                l.appRemoved(this, app);
            }
        }

        if (this.apps.size() > 0) {
            this.setSelectedApp(this.apps.iterator().next());
        }
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        LOG.info("setTitle: " + title);
        Objects.requireNonNull(title);
        if (!title.equals(this.title)) {
            this.title = title;
            for (DesktopModelListener l : this.listeners) {
                l.workspaceTitleChanged(this);
            }
        }
    }

    public Widget getSelectedApp() {
        return this.selectedApp;
    }

    void setSelectedApp(Widget selectedApp) {
        LOG.info("setSelectedApp: " + selectedApp);
        this.selectedApp = selectedApp;
        for (DesktopModelListener l : this.listeners) {
            l.appSelected(this, selectedApp);
        }
    }

    public Collection<Widget> getApps() {
        return this.apps;
    }

    public String toString() {
        return new ToStringBuilder(this).append("title", this.title).append("selectedApp", this.selectedApp).append("apps", this.apps).append("hasJavaLayoutXml", (this.javaLayoutXml != null && this.javaLayoutXml.length() > 0)).toString();
    }

    public void configChanged(Widget app) {
        for (DesktopModelListener l : this.listeners) {
            l.appEdited(this, app);
        }
    }

    public int hashCode() {
        return Objects.hash(this.apps, this.selectedApp, this.title, this.javaLayoutXml);
    }

    public boolean equals(Object object) {
        if (object instanceof WorkspaceModel) {
            WorkspaceModel that = (WorkspaceModel) object;
            return new EqualsBuilder().append(this.apps, that.apps).append(this.selectedApp, that.selectedApp).append(this.javaLayoutXml, that.javaLayoutXml).append(this.title, that.title).isEquals();
        }

        return false;
    }

    public String getJavaLayoutXml() {
        return this.javaLayoutXml;
    }

    public void setJavaLayoutXml(String javaLayoutXml) {
        this.javaLayoutXml = javaLayoutXml;
    }

    public String getDescription() {
        StringBuilder sb = new StringBuilder(this.title);
        sb.append(" containing " + this.apps.size() + " apps: \r\n");
        for (Widget w : this.apps) {
            sb.append(", ").append(w.getTitle());
        }
        return sb.toString();
    }

    public Collection<Queryable> getQueryables() {
        List<Queryable> r = new ArrayList<>();
        for (Widget w : this.getApps()) {
            r.addAll(w.getQueryables());
        }
        return r;
    }

    public Collection<Queryable> getQueryablesWithArgs(Set<String> keySet) {
        return QueryTranslator.filterByKeys(this.getQueryables(), keySet);
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\sqldash\model\WorkspaceModel.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */