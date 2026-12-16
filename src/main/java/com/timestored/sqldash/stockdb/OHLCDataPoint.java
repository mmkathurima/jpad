package com.timestored.sqldash.stockdb;

import org.apache.commons.lang3.builder.ToStringBuilder;
import net.jcip.annotations.Immutable;

import java.util.Date;

@Immutable
public class OHLCDataPoint {
    private final Date date;
    private final double open;
    private final double high;
    private final double low;
    private final double close;
    private final double vol;
    private final double adjClose;

    OHLCDataPoint(Date date, double open, double high, double low, double close, double vol, double adjClose) {
        this.date = date;
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
        this.vol = vol;
        this.adjClose = adjClose;
    }

    public Date getDate() {
        return this.date;
    }

    public double getOpen() {
        return this.open;
    }

    public double getHigh() {
        return this.high;
    }

    public double getLow() {
        return this.low;
    }

    public double getClose() {
        return this.close;
    }

    public double getVol() {
        return this.vol;
    }

    public double getAdjClose() {
        return this.adjClose;
    }

    public String toString() {
        return new ToStringBuilder(this).append("date", this.date).append("open", this.open).append("high", this.high).append("low", this.low).append("close", this.close).append("vol", this.vol).append("adjClose", this.adjClose).toString();
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\sqldash\stockdb\OHLCDataPoint.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */