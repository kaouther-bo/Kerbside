package com.kerbside.web;

import com.kerbside.store.Db;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInit implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent e) { Db.init(); }
}
