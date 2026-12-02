package org.example.backend.demo;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DemoUnsupportedFeatureGuardTest {

    @Test
    void blocksAiFeaturesWhenDemoFlagIsEnabled() {
        DemoUnsupportedFeatureGuard guard = new DemoUnsupportedFeatureGuard(
                true,
                false,
                "데모 사이트이기때문에 해당 기능은 지원이 되지않습니다."
        );

        assertThatThrownBy(guard::requireAiFeaturesEnabled)
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(exception.getReason()).isEqualTo("데모 사이트이기때문에 해당 기능은 지원이 되지않습니다.");
                });
    }

    @Test
    void allowsAiFeaturesWhenDemoFlagIsDisabled() {
        DemoUnsupportedFeatureGuard guard = new DemoUnsupportedFeatureGuard(
                false,
                false,
                "데모 사이트이기때문에 해당 기능은 지원이 되지않습니다."
        );

        guard.requireAiFeaturesEnabled();
    }

    @Test
    void blocksMatchingEvaluationWhenDemoFlagIsEnabled() {
        DemoUnsupportedFeatureGuard guard = new DemoUnsupportedFeatureGuard(
                false,
                true,
                "데모 사이트이기때문에 해당 기능은 지원이 되지않습니다."
        );

        assertThatThrownBy(guard::requireMatchingEvaluationEnabled)
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(exception.getReason()).isEqualTo("데모 사이트이기때문에 해당 기능은 지원이 되지않습니다.");
                });
    }
}
