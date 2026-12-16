package com.timestored.connections;

import com.timestored.plugins.ConnectionDetails;
import net.jcip.annotations.Immutable;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Immutable
public class ServerConfig {
    private static final Color DEFAULT_COLOR = Color.WHITE;
    private final String name;
    private final String username;
    private final String password;
    private final String host;
    private final int port;
    private final String database;
    private final JdbcTypes jdbcType;
    private final Color color;

    public ServerConfig(String host, int port, String username, String password, String name, JdbcTypes jdbcType) {
        this(host, port, username, password, name, jdbcType, DEFAULT_COLOR, null, null);
    }

    public ServerConfig(String host, int port, String username, String password, String name, JdbcTypes jdbcType, Color color, String database) {
        this(host, port, username, password, name, jdbcType, DEFAULT_COLOR, database, null);
    }

    public ServerConfig(String host, int port, String username, String password, String name, JdbcTypes jdbcType, Color color, String database, String folder) {
        if (port < 0) {
            throw new IllegalArgumentException("Must specify positive port");
        }
        if (name.endsWith("/")) {
            throw new IllegalArgumentException("Name cannot end with a /");
        }

        this.database = database;
        this.color = (color == null) ? DEFAULT_COLOR : color;
        this.host = Objects.requireNonNull(host);
        this.port = port;
        this.username = username;
        this.password = password;

        String n = name;
        if (n == null || n.length() == 0) {
            n = host + ":" + port;
        }

        if (folder != null) {
            if (n.contains("/")) {
                throw new IllegalArgumentException("Cant specify name with path and separate folder");
            }
            String cf = cleanFolderName(folder);
            n = ((cf.length() > 0) ? (cf + "/") : "") + n;
        } else {
            n = String.join("/", extractParts(n));
        }
        this.name = n;

        this.jdbcType = Objects.requireNonNull(jdbcType);
    }

    public ServerConfig(String host, int port, String username, String password, String name) {
        this(host, port, username, password, name, JdbcTypes.KDB, null, null, null);
    }

    public ServerConfig(String host, int port, String username, String password) {
        this(host, port, username, password, host + ":" + port, JdbcTypes.KDB, null, null, null);
    }

    public ServerConfig(String host, int port) {
        this(host, port, "", "", host + ":" + port, JdbcTypes.KDB, null, null, null);
    }

    public static List<String> extractParts(String name) {
        if (!name.contains("/")) {
            List<String> list = new ArrayList<>(1);
            list.add(name);
            return list;
        }
        String[] a = name.split("/");
        List<String> r = new ArrayList<>(a.length);
        for (String s : a) {
            if (s.length() > 0) {
                r.add(s);
            }
        }
        return r;
    }

    public static String cleanFolderName(String folder) {
        List<String> folds = extractParts(folder);
        return String.join("/", folds);
    }

    public String getName() {
        return this.name;
    }

    public String getUsername() {
        return (this.username == null) ? "" : this.username;
    }

    public String getPassword() {
        return (this.password == null) ? "" : this.password;
    }

    public String getHost() {
        return this.host;
    }

    public int getPort() {
        return this.port;
    }

    public String getDatabase() {
        return (this.database == null) ? "" : this.database;
    }

    ConnectionDetails getConnectionDetails() {
        return new ConnectionDetails(this.host, this.port, this.database, this.username, this.password);
    }

    public String getFolder() {
        int p = this.name.lastIndexOf("/");
        return (p > -1) ? this.name.substring(0, p) : "";
    }

    public List<String> getFolders() {
        List<String> l = extractParts(this.name);
        return l.subList(0, l.size() - 1);
    }

    public String getShortName() {
        int p = this.name.lastIndexOf("/");
        return (p > -1) ? this.name.substring(p + 1) : this.name;
    }

    public JdbcTypes getJdbcType() {
        return this.jdbcType;
    }

    public String toString() {
        return new ToStringBuilder(this).append("name", this.name).append("username", this.username).append("host", this.host).append("port", this.port).append("cstoreType", this.jdbcType).append("database", this.database).toString();
    }

    public String getUrl() {
        return this.jdbcType.getURL(this);
    }

    public Color getColor() {
        return (this.color == null) ? DEFAULT_COLOR : this.color;
    }

    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    public boolean equals(Object object) {
        if (object instanceof ServerConfig) {
            ServerConfig that = (ServerConfig) object;
            return new EqualsBuilder().append(this.name, that.name)
                    .append(this.username, that.username)
                    .append(this.password, that.password)
                    .append(this.host, that.host)
                    .append(this.port, that.port)
                    .append(this.getDatabase(), that.getDatabase())
                    .append(this.getFolder(), that.getFolder())
                    .append(this.jdbcType, that.jdbcType)
                    .append(this.color, that.color)
                    .isEquals();
        }

        return false;
    }

    public boolean isKDB() {
        return this.jdbcType.isKDB();
    }

    public boolean hasLogin() {
        return ((this.username != null && this.username.length() > 0) || (this.password != null && this.password.length() > 0));
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\connections\ServerConfig.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */