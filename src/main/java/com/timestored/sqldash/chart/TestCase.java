package com.timestored.sqldash.chart;

import org.apache.commons.lang3.builder.ToStringBuilder;

import java.sql.ResultSet;
import java.sql.SQLException;

class TestCase {
    private final String kdbQuery;
    private final String name;
    private final ResultSet resultSet;

    TestCase(String name, ResultSet resultSet, String kdbQuery) {
        this.kdbQuery = kdbQuery;
        this.resultSet = resultSet;
        this.name = name;
    }

    public String toString() {
        return new ToStringBuilder(this).append("kdbQuery", this.kdbQuery).append("name", this.name).append("resultSet", this.resultSet).toString();
    }

    public String getName() {
        return this.name;
    }

    public String getKdbQuery() {
        return this.kdbQuery;
    }

    public ResultSet getResultSet() {
        return this.resultSet;
    }

    public ChartResultSet getColResultSet() throws SQLException {
        return ChartResultSet.getInstance(this.resultSet);
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\sqldash\chart\TestCase.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */