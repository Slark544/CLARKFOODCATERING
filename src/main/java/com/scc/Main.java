
package com.scc;

import com.scc.dao.DatabaseInitializer;
import com.scc.dao.UserDao;
import com.scc.dao.CateringDao;
import com.scc.ui.Authentication;

public class Main {

    public static void main(String[] args) {

        // Initialize database tables.
        DatabaseInitializer initializer = new DatabaseInitializer();
        initializer.initialize();

        // Create DAO objects.
        UserDao userDao = new UserDao();
        CateringDao cateringDao = new CateringDao();

        // Start authentication.
        Authentication authentication =
                new Authentication(userDao, cateringDao);

        authentication.start();
    }
}