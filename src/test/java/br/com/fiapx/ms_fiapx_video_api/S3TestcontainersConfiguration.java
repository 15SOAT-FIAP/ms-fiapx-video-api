package br.com.fiapx.ms_fiapx_video_api;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.localstack.LocalStackContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

@TestConfiguration(proxyBeanMethods = false)
public class S3TestcontainersConfiguration {

	@Bean
	@ServiceConnection
	LocalStackContainer localStackContainer() {
		return new LocalStackContainer(DockerImageName.parse("localstack/localstack:4.13.1"))
				.withServices("s3")
				// Por padrão o LocalStack aceita URLs com assinatura inválida
				.withEnv("S3_SKIP_SIGNATURE_VALIDATION", "0")
				.withCopyFileToContainer(
						MountableFile.forHostPath("localstack/init/ready.d/01-s3.sh", 0755),
						"/etc/localstack/init/ready.d/01-s3.sh")
				.waitingFor(Wait.forHttp("/_localstack/init/ready")
						.forPort(4566)
						.forResponsePredicate(body -> body.contains("\"completed\": true")));
	}

}
