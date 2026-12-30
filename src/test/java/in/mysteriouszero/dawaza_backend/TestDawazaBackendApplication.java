package in.mysteriouszero.dawaza_backend;

import org.springframework.boot.SpringApplication;

public class TestDawazaBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(DawazaBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
