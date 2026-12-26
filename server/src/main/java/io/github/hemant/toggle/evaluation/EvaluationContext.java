package io.github.hemant.toggle.evaluation;

import java.util.Map;

/** Who is asking: a user id plus any attributes the customer's app sends (country, email, plan...). */
public record EvaluationContext(String userId, Map<String, String> attributes) {

    public EvaluationContext {
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }

    /** Value of an attribute, or null if the user doesn't have it. "id" refers to the user id. */
    public String attribute(String name) {
        return "id".equals(name) ? userId : attributes.get(name);
    }
}