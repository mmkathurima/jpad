package com.timestored.license;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@XStreamAlias("product")
class ProductLicense {
    @XStreamAsAttribute
    private final String title;
    @XStreamAsAttribute
    private final Date startDate;
    @XStreamAsAttribute
    private final Date endDate;
    @XStreamAsAttribute
    private final List<FeatureLicense> featureLicenses = new ArrayList<>();

    ProductLicense(String title, Date endDate, Date startDate) {
        this.title = Objects.requireNonNull(title);
        if (endDate != null && startDate != null) {
            Validate.isTrue(endDate.after(startDate));
        }
        this.startDate = startDate;
        this.endDate = endDate;
    }

    String getTitle() {
        return this.title;
    }

    void addFeature(FeatureLicense fl) {
        if (this.getFeatureLicense(fl.getTitle()) != null) {
            throw new IllegalArgumentException("Feature of that name already exists");
        }
        this.featureLicenses.add(fl);
    }

    List<FeatureLicense> getFeatureLicenses() {
        return this.featureLicenses;
    }

    boolean isPermitted() {
        return License.validStartEnd(this.startDate, this.endDate);
    }

    public boolean isExpired() {
        return (this.endDate != null && this.endDate.after(new Date()));
    }

    private FeatureLicense getFeatureLicense(String featureTitle) {
        for (FeatureLicense fl : this.featureLicenses) {
            if (fl.getTitle().equals(featureTitle)) {
                return fl;
            }
        }
        return null;
    }

    boolean isPermitted(String feature) {
        FeatureLicense fl = this.getFeatureLicense(feature);
        if (fl != null) {
            return fl.isPermitted();
        }
        return false;
    }

    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    public boolean equals(Object object) {
        return EqualsBuilder.reflectionEquals(this, object);
    }

    public Date getStartDate() {
        return this.startDate;
    }

    public Date getEndDate() {
        return this.endDate;
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\license\ProductLicense.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */