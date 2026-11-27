package com.smartretail.pos.service; import com.smartretail.pos.model.Models.User;
public final class Session{private static User user;private Session(){}public static User user(){if(user==null)throw new IllegalStateException("Not logged in");return user;}public static void login(User u){user=u;}public static void logout(){user=null;}public static boolean active(){return user!=null;}}
