package com.timestored.license;

import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import java.util.Objects;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;

import java.util.Date;

@XStreamAlias("feature")
class FeatureLicense {
    @XStreamAsAttribute
    private final String title;
    @XStreamAsAttribute
    private final Date startDate;
    @XStreamAsAttribute
    private final Date endDate;

    FeatureLicense(String title, Date endDate, Date startDate) {
        this.title = Objects.requireNonNull(title);
        if (endDate != null && startDate != null) {
            Validate.isTrue(endDate.after(startDate));
        }
        this.startDate = startDate;
        this.endDate = endDate;
    }

    FeatureLicense(String title, Date endDate) {
        this(title, endDate, null);
    }

    FeatureLicense(String title) {
        this(title, null);
    }

    String getTitle() {
        return this.title;
    }

    boolean isPermitted() {
        return License.validStartEnd(this.startDate, this.endDate);
    }

    public String toString() {
        return new ToStringBuilder(this).append("title", this.title).append("startDate", this.startDate).append("endDate", this.endDate).toString();
    }

    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    public boolean equals(Object object) {
        if (object instanceof FeatureLicense) {
            FeatureLicense that = (FeatureLicense) object;
            return (new EqualsBuilder().append(this.title, that.title).append(this.startDate, that.startDate).append(this.endDate, that.endDate).isEquals());
        }

        return false;
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\license\FeatureLicense.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */