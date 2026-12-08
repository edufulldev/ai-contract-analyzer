package edufulldev.contractanalyzer;

import org.springframework.boot.SpringApplication;

public class TestAiContractAnalyzerApplication {

	public static void main(String[] args) {
		SpringApplication.from(AiContractAnalyzerApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
