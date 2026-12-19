package com.expense.ExpenseIQ;

import com.expense.ExpenseIQ.Repository.AppUserRepository;
import com.expense.ExpenseIQ.Config.JwtCookieFactory;
import com.expense.ExpenseIQ.Service.JwtTokenStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.ActiveProfiles;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:expenseiq-test;DB_CLOSE_DELAY=-1",
		"app.jwt.secret=MTIzNDU2Nzg5MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTI=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(ExpenseIqApplicationTests.TestJwtTokenStoreConfiguration.class)
class ExpenseIqApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AppUserRepository appUserRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void contextLoads() {
	}

	@Test
	void logoutRevokesTheCurrentJwt() throws Exception {
		String email = UUID.randomUUID() + "@example.com";
		String password = "logout-test-password";
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"password\":\"" + password
								+ "\",\"phoneNumber\":\"+15551234567\",\"name\":\"Logout Test\"}"))
				.andExpect(status().isCreated());

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
				.andExpect(status().isOk())
				.andReturn();
		jakarta.servlet.http.Cookie authCookie = loginResult.getResponse().getCookie(JwtCookieFactory.COOKIE_NAME);
		org.junit.jupiter.api.Assertions.assertNotNull(authCookie);
		org.junit.jupiter.api.Assertions.assertTrue(authCookie.isHttpOnly());
		org.junit.jupiter.api.Assertions.assertFalse(loginResult.getResponse().getContentAsString().contains("accessToken"));
		org.junit.jupiter.api.Assertions.assertTrue(loginResult.getResponse().getHeader("Set-Cookie").contains("SameSite=Lax"));
		String token = authCookie.getValue();
		String csrfToken = extractCsrfToken(loginResult.getResponse().getContentAsString());

		mockMvc.perform(post("/api/auth/logout").cookie(authCookie))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/auth/logout")
						.cookie(authCookie)
						.header("X-CSRF-TOKEN", csrfToken))
				.andExpect(status().isOk())
				.andExpect(result -> {
					String body = result.getResponse().getContentAsString();
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"status\":200"));
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"body\":null"));
					org.junit.jupiter.api.Assertions.assertTrue(
							result.getResponse().getHeader("Set-Cookie").contains("Max-Age=0"));
				});

		mockMvc.perform(get("/api/transactions")
						.param("startDate", "2026-01-01")
						.param("endDate", "2026-01-31")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void browserPreflightAllowsLocalFrontendPorts() throws Exception {
		mockMvc.perform(options("/expenseiq/auth/login")
						.header("Origin", "http://localhost:5173")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
	}

	@Test
	void browserPreflightAllowsLogoutAuthorizationHeader() throws Exception {
		mockMvc.perform(options("/expenseiq/api/auth/logout")
						.header("Origin", "http://localhost:5174")
						.header("Access-Control-Request-Method", "POST")
						.header("Access-Control-Request-Headers", "authorization,content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5174"))
				.andExpect(header().exists("Access-Control-Allow-Headers"))
				.andExpect(header().string("Access-Control-Allow-Credentials", "true"));
	}

	@Test
	void registrationLoginAndJwtProtectionWorkTogether() throws Exception {
		String email = UUID.randomUUID() + "@example.com";
		String password = "strong-password-123";

		mockMvc.perform(get("/api/transactions")
						.param("startDate", "2026-01-01")
						.param("endDate", "2026-01-31"))
				.andExpect(status().isUnauthorized())
				.andExpect(result -> {
					String body = result.getResponse().getContentAsString();
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"status\":401"));
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"message\":"));
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"body\":null"));
				});

		MvcResult registrationResult = mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"password\":\"" + password
								+ "\",\"phoneNumber\":\"+15551234567\",\"name\":\"Test User\"}"))
				.andExpect(status().isCreated())
				.andReturn();
		String registrationResponse = registrationResult.getResponse().getContentAsString();
		org.junit.jupiter.api.Assertions.assertTrue(registrationResponse.contains("\"status\":201"));
		org.junit.jupiter.api.Assertions.assertTrue(registrationResponse.contains("\"message\":\"User registered successfully.\""));
		org.junit.jupiter.api.Assertions.assertTrue(registrationResponse.contains("\"body\":"));
		org.junit.jupiter.api.Assertions.assertTrue(registrationResponse.contains("\"name\":\"Test User\""));
		org.junit.jupiter.api.Assertions.assertTrue(registrationResponse.contains("\"phoneNumber\":\"+15551234567\""));

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email.toUpperCase(Locale.ROOT) + "\",\"password\":\""
								+ password + "\",\"phoneNumber\":\"+15551234567\",\"name\":\"Test User\"}"))
				.andExpect(status().isConflict())
				.andExpect(result -> org.junit.jupiter.api.Assertions.assertTrue(
						result.getResponse().getContentAsString().contains("\"status\":409")));

		var user = appUserRepository.findByEmail(email).orElseThrow();
		org.junit.jupiter.api.Assertions.assertNotEquals(password, user.getPasswordHash());
		org.junit.jupiter.api.Assertions.assertTrue(user.getPasswordHash().startsWith("$2"));
		org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches(password, user.getPasswordHash()));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"password\":\"wrong-password\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(result -> org.junit.jupiter.api.Assertions.assertTrue(
						result.getResponse().getContentAsString().contains("\"status\":401")));

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
				.andExpect(status().isOk())
				.andReturn();
		org.junit.jupiter.api.Assertions.assertTrue(loginResult.getResponse().getContentAsString()
				.contains("\"message\":\"Login successful.\""));
		org.junit.jupiter.api.Assertions.assertTrue(loginResult.getResponse().getContentAsString().contains("\"body\":"));
		jakarta.servlet.http.Cookie authCookie = loginResult.getResponse().getCookie(JwtCookieFactory.COOKIE_NAME);
		org.junit.jupiter.api.Assertions.assertNotNull(authCookie);
		org.junit.jupiter.api.Assertions.assertFalse(loginResult.getResponse().getContentAsString().contains("accessToken"));
		String csrfToken = extractCsrfToken(loginResult.getResponse().getContentAsString());
		String token = authCookie.getValue();

		mockMvc.perform(get("/api/auth/me")
						.cookie(authCookie))
				.andExpect(status().isOk())
				.andExpect(result -> {
					String body = result.getResponse().getContentAsString();
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"email\":\"" + email + "\""));
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"name\":\"Test User\""));
					org.junit.jupiter.api.Assertions.assertFalse(body.contains("\"phoneNumber\""));
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"csrfToken\":\"" + csrfToken + "\""));
				});

		MockMultipartFile csv = new MockMultipartFile(
				"file",
				"transactions.csv",
				"text/csv",
				("date,time,received,paid,to,from,transactionId,amount\n"
						+ "2026-01-01,12:00,,,,,txn-unique-1,12.00\n").getBytes(StandardCharsets.UTF_8));
		mockMvc.perform(multipart("/api/transactions/upload")
						.file(csv)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(multipart("/api/transactions/upload")
						.file(csv)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isConflict())
				.andExpect(result -> {
					String body = result.getResponse().getContentAsString();
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("\"status\":409"));
					org.junit.jupiter.api.Assertions.assertTrue(body.contains("txn-unique-1"));
				});

		mockMvc.perform(get("/api/transactions")
						.param("startDate", "2026-01-01")
						.param("endDate", "2026-01-31")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(result -> org.junit.jupiter.api.Assertions.assertTrue(
						result.getResponse().getContentAsString().contains("\"status\":200")));

		mockMvc.perform(get("/api/transactions")
						.param("startDate", "2026-01-01")
						.param("endDate", "2026-01-31")
						.header("Authorization", "Bearer invalid-token"))
				.andExpect(status().isUnauthorized());
	}

	private String extractCsrfToken(String responseBody) {
		Matcher matcher = Pattern.compile("\"csrfToken\":\"([^\"]+)\"").matcher(responseBody);
		org.junit.jupiter.api.Assertions.assertTrue(matcher.find());
		return matcher.group(1);
	}

	@TestConfiguration
	static class TestJwtTokenStoreConfiguration {

		@Bean
		@Primary
		JwtTokenStore jwtTokenStore() {
			return new JwtTokenStore() {
				private final ConcurrentHashMap<String, Instant> activeTokens = new ConcurrentHashMap<>();

				@Override
				public void store(String tokenId, long ttlSeconds) {
					activeTokens.put(tokenId, Instant.now().plusSeconds(ttlSeconds));
				}

				@Override
				public boolean contains(String tokenId) {
					Instant expiry = activeTokens.get(tokenId);
					if (expiry == null) {
						return false;
					}
					if (expiry.isAfter(Instant.now())) {
						return true;
					}
					activeTokens.remove(tokenId, expiry);
					return false;
				}

				@Override
				public void delete(String tokenId) {
					activeTokens.remove(tokenId);
				}
			};
		}
	}
}
