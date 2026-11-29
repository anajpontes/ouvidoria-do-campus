package br.com.senac.ouvidoria;

import br.com.senac.ouvidoria.model.AcompanhamentoPrivado;
import br.com.senac.ouvidoria.model.Chamado;
import br.com.senac.ouvidoria.model.StatusChamado;
import br.com.senac.ouvidoria.repository.AcompanhamentoPrivadoRepository;
import br.com.senac.ouvidoria.repository.ChamadoRepository;
import br.com.senac.ouvidoria.service.EmailCipher;
import br.com.senac.ouvidoria.service.FollowUpCodeService;
import br.com.senac.ouvidoria.service.RegistrarChamadoService;
import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
		"app.crypto.follow-up-email-key=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
		"spring.datasource.url=jdbc:h2:mem:ouvidoria-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"app.admin.username=demo-admin",
		"app.admin.password=demo-password",
		"app.ai.gemini.api-key="
})
@AutoConfigureMockMvc
class OuvidoriaApplicationTests {

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private RegistrarChamadoService registrarChamadoService;

	@Autowired
	private AcompanhamentoPrivadoRepository acompanhamentoRepository;

	@Autowired
	private ChamadoRepository chamadoRepository;

	@Autowired
	private EmailCipher emailCipher;

	@Autowired
	private FollowUpCodeService followUpCodeService;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void persistsReportWithDefaultStatusAndTimestamps() {
		Chamado chamado = novoChamado("TEST-REPORT-001");
		registrarChamadoService.registrar(chamado, "reclamante@example.com");
		entityManager.flush();
		entityManager.clear();

		Chamado saved = entityManager.find(Chamado.class, chamado.getId());
		AcompanhamentoPrivado savedFollowUp = acompanhamentoRepository
				.findById(chamado.getId())
				.orElseThrow();

		assertNotNull(saved.getId());
		assertEquals(StatusChamado.RECEBIDO, saved.getStatus());
		assertNotNull(saved.getCreatedAt());
		assertNotNull(saved.getUpdatedAt());
		assertEquals("Bloco A, sala 4", saved.getLocalizacao());
		assertNotEquals("reclamante@example.com", savedFollowUp.getEmailCifrado());
		assertEquals("reclamante@example.com", emailCipher.decrypt(savedFollowUp.getEmailCifrado()));
		assertEquals(chamado.getId(), savedFollowUp.getChamado().getId());
	}

	@Test
	@Transactional
	void publicSubmissionReturnsProtocolWithoutPrivateEmail() throws Exception {
		long countBefore = chamadoRepository.count();
		String response = mockMvc.perform(post("/api/chamados")
						.contentType(APPLICATION_JSON)
						.content("""
								{
								  "title": "Projetor com defeito",
								  "description": "O projetor não liga.",
								  "location": "Bloco B, sala 12",
								  "email": "reclamante@example.com"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.protocol").isNotEmpty())
				.andExpect(jsonPath("$.accessCode").isNotEmpty())
				.andExpect(jsonPath("$.status").value("RECEBIDO"))
				.andExpect(jsonPath("$.createdAt").isNotEmpty())
				.andExpect(jsonPath("$.email").doesNotExist())
				.andReturn()
				.getResponse()
				.getContentAsString();

		String protocol = objectMapper.readTree(response).get("protocol").asText();
		String accessCode = objectMapper.readTree(response).get("accessCode").asText();
		assertTrue(protocol.matches("OUV-[A-Za-z0-9_-]{22}"));
		assertEquals(22, accessCode.length());
		Chamado chamado = chamadoRepository.findByProtocolo(protocol).orElseThrow();
		assertNull(chamado.getTipoSugerido());
		assertNull(chamado.getPrioridadeSugerida());
		AcompanhamentoPrivado acompanhamento = acompanhamentoRepository
				.findById(chamado.getId())
				.orElseThrow();

		mockMvc.perform(post("/api/chamados/consulta")
						.contentType(APPLICATION_JSON)
						.content("""
								{
								  "protocol": "%s",
								  "accessCode": "%s"
								}
								""".formatted(protocol, accessCode)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.protocol").value(protocol));

		assertEquals(countBefore + 1, chamadoRepository.count());
		assertEquals("reclamante@example.com", emailCipher.decrypt(
				acompanhamento.getEmailCifrado()));
	}

	@Test
	@Transactional
	void publicSubmissionRejectsInvalidEmail() throws Exception {
		long countBefore = chamadoRepository.count();

		mockMvc.perform(post("/api/chamados")
						.contentType(APPLICATION_JSON)
						.content("""
								{
								  "title": "Projetor com defeito",
								  "description": "O projetor não liga.",
								  "location": "Bloco B, sala 12",
								  "email": "not-an-email"
								}
								"""))
				.andExpect(status().isBadRequest());

		assertEquals(countBefore, chamadoRepository.count());
	}

	@Test
	void allowsConfiguredFrontendOriginForCorsPreflight() throws Exception {
		mockMvc.perform(options("/api/chamados")
						.header("Origin", "http://localhost:5500")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "authorization,content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
	}

	@Test
	void rejectsNullOriginForCorsPreflight() throws Exception {
		mockMvc.perform(options("/api/chamados")
						.header("Origin", "null")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "content-type"))
				.andExpect(status().isForbidden())
				.andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
	}

	@Test
	@Transactional
	void followUpReturnsStatusWithoutPrivateEmailForMatchingProtocolAndCode() throws Exception {
		String protocol = "TEST-FOLLOW-UP-001";
		Chamado chamado = novoChamado(protocol);
		registrarChamadoService.registrar(chamado, "reclamante@example.com");
		entityManager.flush();
		String code = followUpCodeService.generate(protocol);

		mockMvc.perform(post("/api/chamados/consulta")
						.contentType(APPLICATION_JSON)
						.content("""
								{
								  "protocol": "TEST-FOLLOW-UP-001",
								  "accessCode": "%s"
								}
								""".formatted(code)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.protocol").value("TEST-FOLLOW-UP-001"))
				.andExpect(jsonPath("$.status").value("RECEBIDO"))
				.andExpect(jsonPath("$.email").doesNotExist());
	}

	@Test
	void followUpCodesAreStableAndDifferentForEachProtocol() {
		String firstCode = followUpCodeService.generate("TEST-FOLLOW-UP-A");
		String secondCode = followUpCodeService.generate("TEST-FOLLOW-UP-B");

		assertEquals(firstCode, followUpCodeService.generate("TEST-FOLLOW-UP-A"));
		assertNotEquals(firstCode, secondCode);
		assertTrue(followUpCodeService.matches("TEST-FOLLOW-UP-A", firstCode));
		assertFalse(followUpCodeService.matches("TEST-FOLLOW-UP-B", firstCode));
	}

	@Test
	void acceptsPreviouslyIssuedFullLengthFollowUpCode() {
		assertTrue(followUpCodeService.matches(
				"TEST-FOLLOW-UP-LEGACY",
				"r8Inq_3HVbIQblx07JTaIkmfgOn0DT0kCRLthrecqSM"));
	}

	@Test
	@Transactional
	void followUpDoesNotRevealWhetherProtocolExistsWhenCodeIsWrong() throws Exception {
		registrarChamadoService.registrar(
				novoChamado("TEST-FOLLOW-UP-002"), "reclamante@example.com");

		mockMvc.perform(post("/api/chamados/consulta")
						.contentType(APPLICATION_JSON)
						.content("""
								{
								  "protocol": "TEST-FOLLOW-UP-002",
								  "accessCode": "wrong-code"
								}
								"""))
				.andExpect(status().isNotFound());
	}

	@Test
	void adminQueueRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/api/admin/chamados"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@Transactional
	void adminQueueFiltersReportsAndNeverReturnsPrivateEmail() throws Exception {
		Chamado chamado = novoChamado("TEST-ADMIN-001");
		registrarChamadoService.registrar(chamado, "reclamante@example.com");
		entityManager.flush();

		mockMvc.perform(get("/api/admin/chamados")
						.param("status", "RECEBIDO")
						.with(httpBasic("demo-admin", "demo-password")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].protocol").value("TEST-ADMIN-001"))
				.andExpect(jsonPath("$[0].status").value("RECEBIDO"))
				.andExpect(jsonPath("$[0].email").doesNotExist())
				.andExpect(jsonPath("$[0].description").value("Descrição do problema."));
	}

	@Test
	@Transactional
	void adminQueueFiltersByReviewedTypeAndPriority() throws Exception {
		Chamado matched = novoChamado("TEST-ADMIN-FILTER-001");
		matched.setTipoRevisado("Acessibilidade");
		matched.setPrioridadeRevisada("Alta");
		registrarChamadoService.registrar(matched, "reclamante@example.com");
		registrarChamadoService.registrar(
				novoChamado("TEST-ADMIN-FILTER-002"), "outro@example.com");
		entityManager.flush();

		mockMvc.perform(get("/api/admin/chamados")
						.param("type", "acessibilidade")
						.param("priority", "alta")
						.with(httpBasic("demo-admin", "demo-password")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].protocol").value("TEST-ADMIN-FILTER-001"));
	}

	@Test
	@Transactional
	void adminCanUpdateStatusCategoryPriorityAndTeamResponse() throws Exception {
		Chamado chamado = novoChamado("TEST-ADMIN-002");
		registrarChamadoService.registrar(chamado, "reclamante@example.com");
		entityManager.flush();

		mockMvc.perform(patch("/api/admin/chamados/" + chamado.getId())
						.with(httpBasic("demo-admin", "demo-password"))
						.contentType(APPLICATION_JSON)
						.content("""
								{
								  "status": "EM_ANDAMENTO",
								  "type": "Equipamento de sala",
								  "priority": "Alta",
								  "humanReviewConfirmed": true,
								  "teamResponse": "A equipe está avaliando o relato."
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("EM_ANDAMENTO"))
				.andExpect(jsonPath("$.type").value("Equipamento de sala"))
				.andExpect(jsonPath("$.priority").value("Alta"))
				.andExpect(jsonPath("$.reviewedType").value("Equipamento de sala"))
				.andExpect(jsonPath("$.reviewedPriority").value("Alta"))
				.andExpect(jsonPath("$.teamResponse")
						.value("A equipe está avaliando o relato."))
				.andExpect(jsonPath("$.email").doesNotExist());
	}

	@Test
	@Transactional
	void adminMustChooseTypeAndPriorityBeforeSavingReview() throws Exception {
		Chamado chamado = novoChamado("TEST-ADMIN-REVIEW-001");
		chamado.setTipoSugerido("Elétrico");
		chamado.setPrioridadeSugerida("Alta");
		registrarChamadoService.registrar(chamado, "reclamante@example.com");
		entityManager.flush();

		mockMvc.perform(patch("/api/admin/chamados/" + chamado.getId())
						.with(httpBasic("demo-admin", "demo-password"))
						.contentType(APPLICATION_JSON)
						.content("""
								{
								  "status": "EM_ANDAMENTO"
								}
								"""))
				.andExpect(status().isBadRequest());

		entityManager.refresh(chamado);
		assertNull(chamado.getTipoRevisado());
		assertNull(chamado.getPrioridadeRevisada());
		assertEquals(StatusChamado.RECEBIDO, chamado.getStatus());
	}

	@Test
	@Transactional
	void adminMustConfirmHumanReviewBeforeSavingClassification() throws Exception {
		Chamado chamado = novoChamado("TEST-ADMIN-CONFIRMATION-001");
		chamado.setTipoSugerido("Elétrico");
		chamado.setPrioridadeSugerida("Alta");
		registrarChamadoService.registrar(chamado, "reclamante@example.com");
		entityManager.flush();

		mockMvc.perform(patch("/api/admin/chamados/" + chamado.getId())
						.with(httpBasic("demo-admin", "demo-password"))
						.contentType(APPLICATION_JSON)
						.content("""
								{
								  "status": "EM_ANDAMENTO",
								  "type": "Elétrico",
								  "priority": "Alta"
								}
								"""))
				.andExpect(status().isBadRequest());

		entityManager.refresh(chamado);
		assertNull(chamado.getTipoRevisado());
		assertNull(chamado.getPrioridadeRevisada());
		assertEquals(StatusChamado.RECEBIDO, chamado.getStatus());
	}

	@Test
	@Transactional
	void rejectsInvalidFollowUpEmailBeforePersistingReport() {
		Chamado missingEmail = novoChamado("TEST-REPORT-002");
		Chamado malformedEmail = novoChamado("TEST-REPORT-003");

		assertThrows(ConstraintViolationException.class, () -> {
			registrarChamadoService.registrar(missingEmail, " ");
		});
		assertNull(missingEmail.getId());
		assertThrows(ConstraintViolationException.class, () -> {
			registrarChamadoService.registrar(malformedEmail, "not-an-email");
		});
		assertNull(malformedEmail.getId());
	}

	@Test
	@Transactional
	void rejectsRegisteringAnAlreadyPersistedReport() {
		Chamado chamado = novoChamado("TEST-REPORT-004");
		entityManager.persist(chamado);
		entityManager.flush();

		assertThrows(IllegalArgumentException.class, () -> {
			registrarChamadoService.registrar(chamado, "reclamante@example.com");
		});
	}

	private Chamado novoChamado(String protocolo) {
		Chamado chamado = new Chamado();
		chamado.setProtocolo(protocolo);
		chamado.setTitulo("Problema no campus");
		chamado.setDescricao("Descrição do problema.");
		chamado.setLocalizacao("Bloco A, sala 4");
		return chamado;
	}
}
