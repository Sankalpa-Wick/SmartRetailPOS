package com.smartretail.pos.config;
import java.io.*;import java.sql.*;import java.util.*;
public final class Database {
 private static final Properties P=new Properties();
 static{try(InputStream in=Database.class.getResourceAsStream("/db.properties")){if(in==null)throw new IllegalStateException("db.properties missing");P.load(in);Class.forName("com.mysql.cj.jdbc.Driver");}catch(Exception e){throw new ExceptionInInitializerError(e);}}
 private Database(){} public static Connection get() throws SQLException{return DriverManager.getConnection(P.getProperty("db.url"),P.getProperty("db.user"),P.getProperty("db.password"));}
 public static void rollback(Connection c){try{if(c!=null)c.rollback();}catch(SQLException ignored){}}
}
