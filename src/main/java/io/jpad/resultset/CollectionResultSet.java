package io.jpad.resultset;

import com.timestored.sqldash.chart.BaseResultSet;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

abstract class CollectionResultSet<T>
        extends BaseResultSet {
    protected final List<T> l;
    protected int i;

    public CollectionResultSet(Iterable<T> c) {
        this.l = StreamSupport.stream(c.spliterator(), false).collect(Collectors.toList());
    }

    public boolean next() {
        return (++this.i < this.l.size());
    }

    public boolean previous() {
        return (--this.i >= 0);
    }

    public void beforeFirst() {
        this.i = -1;
    }

    public boolean isBeforeFirst() {
        return (this.i < 0);
    }

    public boolean isAfterLast() {
        return (this.i >= this.l.size());
    }

    public boolean isFirst() {
        return (this.i == 0);
    }

    public boolean isLast() {
        return (this.i == this.l.size() - 1);
    }

    public void afterLast() {
        this.i = this.l.size();
    }

    public boolean first() {
        this.i = 0;
        return this.l.isEmpty();
    }

    public boolean last() {
        this.i = this.l.size() - 1;
        return this.l.isEmpty();
    }

    public int getRow() {

        return this.i + 1;
    }

    public boolean absolute(int row) {

        this.i = row + 1;

        return (this.i >= 0 && this.i < this.l.size());
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\io\jpad\resultset\CollectionResultSet.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */