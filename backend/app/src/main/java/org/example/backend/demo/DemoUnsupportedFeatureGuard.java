package org.example.backend.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class DemoUnsupportedFeatureGuard {
    private final boolean aiFeaturesDisabled;
    private final boolean matchingEvaluationDisabled;
    private final String unsupportedMessage;

    public DemoUnsupportedFeatureGuard(
            @Value("${app.demo.disable-ai-features:true}") boolean aiFeaturesDisabled,
            @Value("${app.demo.disable-matching-evaluation:true}") boolean matchingEvaluationDisabled,
            @Value("${app.demo.unsupported-message:데모 사이트이기때문에 해당 기능은 지원이 되지않습니다.}") String unsupportedMessage
    ) {
        this.aiFeaturesDisabled = aiFeaturesDisabled;
        this.matchingEvaluationDisabled = matchingEvaluationDisabled;
        this.unsupportedMessage = unsupportedMessage;
    }

    public void requireAiFeaturesEnabled() {
        if (aiFeaturesDisabled) {
            throw unsupported();
        }
    }

    public void requireMatchingEvaluationEnabled() {
        if (matchingEvaluationDisabled) {
            throw unsupported();
        }
    }

    private ResponseStatusException unsupported() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, unsupportedMessage);
    }
}
