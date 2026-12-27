package balance.config;

import balance.users.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.ConfigurableMockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.setup.MockMvcConfigurer;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.context.WebApplicationContext;

import java.util.Base64;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Base for @WebMvcTest tests that need to pass through UserStatusInterceptor.
 * Provides a fake JWT and mocks AppUserRepository to simulate a super-admin.
 */
public abstract class AuthenticatedControllerTestBase {

    protected static final String TEST_TOKEN;

    static {
        String header  = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\"}".getBytes());
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"test-keycloak-id\",\"preferred_username\":\"testuser\"}".getBytes());
        TEST_TOKEN = "Bearer " + header + "." + payload + ".";
    }

    @MockBean
    protected AppUserRepository appUserRepository;

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private WebApplicationContext wac;

    @BeforeEach
    void setUpAuthentication() {
        when(appUserRepository.findByKeycloakId(any())).thenReturn(Optional.empty());
        this.mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .apply(new MockMvcConfigurer() {
                    @Override
                    public RequestPostProcessor beforeMockMvcCreated(
                            ConfigurableMockMvcBuilder<?> builder, WebApplicationContext ctx) {
                        return request -> {
                            request.addHeader("Authorization", TEST_TOKEN);
                            return request;
                        };
                    }
                })
                .build();
    }
}
