package edufulldev.contractanalyzer.metrics;

import edufulldev.contractanalyzer.domain.enums.RiskLevel;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

@Component
public class ContractAiMetrics {

    private final MeterRegistry meterRegistry;

    private final Counter requests;
    private final Counter success;
    private final Counter errors;

    private final Timer duration;

    private final Map<RiskLevel, Counter> riskCounters =
            new EnumMap<>(RiskLevel.class);

    public ContractAiMetrics(MeterRegistry meterRegistry) {

        this.meterRegistry = meterRegistry;
        this.requests = Counter.builder("ai.contract.analysis.requests")
                .description("Total AI contract analysis requests")
                .register(meterRegistry);

        this.success = Counter.builder("ai.contract.analysis.success")
                .description("Successful AI contract analyses")
                .register(meterRegistry);

        this.errors = Counter.builder("ai.contract.analysis.errors")
                .description("Failed AI contract analyses")
                .register(meterRegistry);

        this.duration = Timer.builder("ai.contract.analysis.duration")
                .description("AI contract analysis processing duration")
                .register(meterRegistry);

        for (RiskLevel riskLevel : RiskLevel.values()) {

            Counter counter = Counter.builder("ai.contract.analysis.risk")
                    .description("AI analyses by risk classification")
                    .tag("riskLevel", riskLevel.name())
                    .register(meterRegistry);

            riskCounters.put(riskLevel, counter);
        }
    }

    public void incrementRequests() {
        requests.increment();
    }

    public void incrementSuccess() {
        success.increment();
    }

    public void incrementErrors() {
        errors.increment();
    }

    public void incrementRisk(RiskLevel riskLevel) {
        riskCounters.get(riskLevel).increment();
    }

    public Timer.Sample startTimer() {
        return Timer.start(meterRegistry);
    }

    public void stopTimer(Timer.Sample sample) {
        sample.stop(duration);
    }
}