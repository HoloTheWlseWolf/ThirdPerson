package me.honchkrow.thirdperson.mysql;

import lombok.Getter;

public enum ColumnFlag {


    PRIMARY_KEY("PRIMARY KEY"),
    AUTO_INCREMENT("AUTO_INCREMENT", true),
    NOT_NULL("NOT NULL"),
    UNIQUE("UNIQUE"),
    DEFAULT_0("DEFAULT 0", true),
    DEFAULT_CURRENT_TIME("DEFAULT CURRENT_TIMESTAMP", true),
    DEFAULT_1("DEFAULT 1", true),
    DEFAULT_CITIZEN("DEFAULT 'citizen'", true);

    @Getter
    private final String string;
    @Getter
    private boolean defaultValue;
    ColumnFlag(String string) {
        this.string = string;
        defaultValue = false;
    }

    ColumnFlag(String string, boolean defaultValue) {
        this.string = string;
        this.defaultValue = defaultValue;
    }
}
