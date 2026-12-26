package io.github.hemant.toggle.flag;

import java.util.List;

public enum Operator {

    EQUALS {
        @Override
        public boolean matches(String actual, List<String> values) {
            return !values.isEmpty() && values.get(0).equals(actual);
        }
    },
    IN {
        @Override
        public boolean matches(String actual, List<String> values) {
            return values.contains(actual);
        }
    },
    NOT_IN {
        @Override
        public boolean matches(String actual, List<String> values) {
            return !values.contains(actual);
        }
    },
    STARTS_WITH {
        @Override
        public boolean matches(String actual, List<String> values) {
            return values.stream().anyMatch(actual::startsWith);
        }
    },
    ENDS_WITH {
        @Override
        public boolean matches(String actual, List<String> values) {
            return values.stream().anyMatch(actual::endsWith);
        }
    },
    CONTAINS {
        @Override
        public boolean matches(String actual, List<String> values) {
            return values.stream().anyMatch(actual::contains);
        }
    };

    /** Whether the user's attribute value satisfies this operator against the rule's values. */
    public abstract boolean matches(String actual, List<String> values);
}