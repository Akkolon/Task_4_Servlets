package com.bazylev.bookshop.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Enumeration;
import java.util.Properties;
import java.util.Queue;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ConnectionPool {

  private static final Logger LOGGER = LogManager.getLogger(ConnectionPool.class);

  private static final String DB_PROPERTIES = "db.properties";
  private static final String PROP_URL = "db.url";
  private static final String PROP_USER = "db.user";
  private static final String PROP_PASSWORD = "db.password";
  private static final String PROP_POOL_SIZE = "db.pool.size";
  private static final int DEFAULT_POOL_SIZE = 8;

  private static ConnectionPool instance;
  private static final AtomicBoolean initialized = new AtomicBoolean(false);
  private static final AtomicBoolean created = new AtomicBoolean(false);

  private final BlockingDeque<ProxyConnection> freeConnections;
  private final Queue<ProxyConnection> givenAwayConnections;

  private ConnectionPool() {
    freeConnections = new LinkedBlockingDeque<>();
    givenAwayConnections = new ArrayDeque<>();
    init();
  }

  public static ConnectionPool getInstance() {
    if (!created.get()) {
      if (created.compareAndSet(false, true)) {
        instance = new ConnectionPool();
      }
    }
    return instance;
  }

  private void init() {
    Properties props = new Properties();
    try (InputStream in = ConnectionPool.class
        .getClassLoader().getResourceAsStream(DB_PROPERTIES)) {
      if (in == null) {
        throw new RuntimeException("Cannot find " + DB_PROPERTIES);
      }
      props.load(in);
    } catch (IOException e) {
      throw new RuntimeException("Failed to load database properties", e);
    }

    String url = props.getProperty(PROP_URL);
    String user = props.getProperty(PROP_USER);
    String password = props.getProperty(PROP_PASSWORD);
    int poolSize = DEFAULT_POOL_SIZE;
    String sizeStr = props.getProperty(PROP_POOL_SIZE);
    if (sizeStr != null && !sizeStr.isBlank()) {
      poolSize = Integer.parseInt(sizeStr.strip());
    }

    try {
      DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
    } catch (SQLException e) {
      LOGGER.error("Failed to register JDBC driver", e);
      throw new RuntimeException("Failed to register JDBC driver", e);
    }

    for (int i = 0; i < poolSize; i++) {
      try {
        Connection connection = DriverManager.getConnection(url, user, password);
        freeConnections.offer(new ProxyConnection(connection, this));
      } catch (SQLException e) {
        LOGGER.error("Failed to create connection #{}", i, e);
      }
    }

    if (freeConnections.isEmpty()) {
      throw new RuntimeException("Connection pool could not obtain any connections");
    }
    LOGGER.info("Connection pool initialized with {} connections", freeConnections.size());
  }

  public ProxyConnection getConnection() {
    ProxyConnection connection = null;
    try {
      connection = freeConnections.take();
      givenAwayConnections.offer(connection);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      LOGGER.error("Interrupted while waiting for a connection", e);
    }
    return connection;
  }

  public void releaseConnection(ProxyConnection connection) {
    givenAwayConnections.remove(connection);
    freeConnections.offer(connection);
  }

  public void destroyPool() {
    for (int i = 0; i < freeConnections.size() + givenAwayConnections.size(); i++) {
      try {
        ProxyConnection connection = freeConnections.take();
        connection.closeRealConnection();
      } catch (InterruptedException | SQLException e) {
        LOGGER.error("Error closing connection during pool shutdown", e);
      }
    }
    deregisterDrivers();
    LOGGER.info("Connection pool destroyed");
  }

  private void deregisterDrivers() {
    Enumeration<Driver> drivers = DriverManager.getDrivers();
    while (drivers.hasMoreElements()) {
      Driver driver = drivers.nextElement();
      try {
        DriverManager.deregisterDriver(driver);
      } catch (SQLException e) {
        LOGGER.error("Failed to deregister driver {}", driver, e);
      }
    }
  }
}
