package com.pinsoul.pinsoul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.jayway.jsonpath.JsonPath;

import com.pinsoul.pinsoul.Model.AdminDashboardSummary;
import com.pinsoul.pinsoul.Service.AdminService;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
	"pinsoul.admin.username=admin",
	"pinsoul.admin.password=admin123"
})
class PinsoulApplicationTests {
	@Autowired
	private AdminService adminService;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private com.pinsoul.pinsoul.Security.JwtService jwtService;

	@Test
	void contextLoads() {
	}

	@Test
	void dashboardSummaryIncludesSevenDaysOfActivity() {
		AdminDashboardSummary summary = adminService.getDashboardSummary();

		assertNotNull(summary);
		assertEquals(7, summary.activityLast7Days().size());
		assertTrue(summary.totalUsers() >= 0);
		assertTrue(summary.totalLocations() >= 0);
	}

	@Test
	void adminCredentialsAreValidated() {
		assertTrue(adminService.authenticate("admin", "admin123"));
		assertFalse(adminService.authenticate("admin", "wrong-password"));
		assertFalse(adminService.authenticate("user", "admin123"));
	}

	@Test
	void adminEndpointsRequireSuccessfulLoginSession() throws Exception {
		mockMvc.perform(get("/admin-api/dashboard"))
			.andExpect(status().isUnauthorized());

		MvcResult loginResult = mockMvc.perform(post("/admin-api/login")
				.header("Origin", "http://localhost:5174")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
			.andExpect(status().isOk())
			.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5174"))
			.andExpect(header().string("Access-Control-Allow-Credentials", "true"))
			.andReturn();

		String token = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.token");
		mockMvc.perform(get("/admin-api/dashboard")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk());
	}

	@Test
	void userSignInDoesNotAuthenticateAdmin() throws Exception {
		mockMvc.perform(post("/user/signin")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
			.andExpect(status().isForbidden());
	}

	@Test
	void legacyLocationCollectionEndpointRequiresAUserSession() throws Exception {
		mockMvc.perform(get("/location/get-locations/17"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void geocodingRejectsBlankPlaceNames() throws Exception {
		String token = jwtService.generateToken("17", "USER");
		mockMvc.perform(get("/location/geocode")
				.header("Authorization", "Bearer " + token)
				.param("place", " "))
			.andExpect(status().isBadRequest());
	}

	@Test
	void privateRoutePlannerLocationsRequireAnAuthenticatedUserSession() throws Exception {
		mockMvc.perform(get("/location/my-locations"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void locationDeletionRequiresAnAuthenticatedUserSession() throws Exception {
		mockMvc.perform(delete("/location/my-locations/1"))
			.andExpect(status().isUnauthorized());
	}

}
