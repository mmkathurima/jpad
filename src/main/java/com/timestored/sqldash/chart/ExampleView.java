package com.timestored.sqldash.chart;

import org.apache.commons.lang3.builder.ToStringBuilder;
import net.jcip.annotations.Immutable;

@Immutable
class ExampleView {
    private final TestCase testCase;
    private final String name;
    private final String description;

    ExampleView(String name, String description, TestCase testCase) {
        this.name = name;
        this.description = description;
        this.testCase = testCase;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public TestCase getTestCase() {
        return this.testCase;
    }

    public String toString() {
        return new ToStringBuilder(this).append("name", this.name).append("description", this.description).append("testCase", this.testCase).toString();
    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\sqldash\chart\ExampleView.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */