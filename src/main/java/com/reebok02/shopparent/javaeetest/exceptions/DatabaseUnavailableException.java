package com.reebok02.shopparent.javaeetest.exceptions;

import java.sql.SQLException;

public class DatabaseUnavailableException extends SQLException {
    public DatabaseUnavailableException() {
        super("Something happened with the database, try again later!");
    }
}
