package com.timestored.sqldash.stockdb;

import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Date;

public class DividendDatapoint {
    private final Date date;
    private final double div;

    DividendDatapoint(Date date, double div) {
        this.date = date;
        this.div = div;
    }

    public Date getDate() {
        return this.date;
    }

    public double getDiv() {
        return this.div;
    }

    public String toString() {
        return new ToStringBuilder(this).append("date", this.date).append("div", this.div).toString();
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\sqldash\stockdb\DividendDatapoint.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */