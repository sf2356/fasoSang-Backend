package felixDEV.fasoSang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

// CORRECTION: @EnableScheduling est obligatoire pour que la tâche planifiée
// (désactivation des besoins urgents expirés) s'exécute, et @EnableAsync pour
// que les emails partent en arrière-plan (@Async dans EmailService).
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class FasoSangApplication {

	public static void main(String[] args) {

		SpringApplication.run(FasoSangApplication.class, args);
		System.out.println("========================================");
		System.out.println("🩸 FASOSANG - API Démarrée avec succès !");
		System.out.println("========================================");
	}

}
