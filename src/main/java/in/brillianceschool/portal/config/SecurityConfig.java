package in.brillianceschool.portal.config;

import in.brillianceschool.portal.model.User;
import in.brillianceschool.portal.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository users) {
        return rawUsername -> {
            String normalized = rawUsername == null ? "" : rawUsername.trim();
            User user = users.findByUsernameIgnoreCase(normalized)
                    .orElseThrow(() -> new UsernameNotFoundException("Account not found: " + normalized));

            if (!user.isActive()) {
                throw new UsernameNotFoundException("Account is deactivated: " + normalized);
            }

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPasswordHash())
                    .authorities(user.getRole().toDatabaseValue())
                    .disabled(!user.isActive())
                    .build();
        };
    }

    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return (HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
            boolean isStudent = hasAuthority(authentication, "ROLE_STUDENT")
                    || hasAuthority(authentication, "STUDENT");
            boolean isAdmin = hasAuthority(authentication, "ROLE_ADMIN")
                    || hasAuthority(authentication, "ADMIN")
                    || hasAuthority(authentication, "ROLE_PRINCIPAL");

            if (isStudent) {
                response.sendRedirect(request.getContextPath() + "/portal/student");
            } else if (isAdmin) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            } else {
                response.sendRedirect(request.getContextPath() + "/");
            }
        };
    }

    @Bean
    public AuthenticationFailureHandler portalAwareFailureHandler() {
        return (HttpServletRequest request, HttpServletResponse response, org.springframework.security.core.AuthenticationException exception) -> {
            String portal = request.getParameter("portal");
            String username = request.getParameter("username");
            boolean studentAttempt = "student".equalsIgnoreCase(portal)
                    || (username != null && username.trim().toUpperCase(Locale.ROOT).startsWith("BHS-"));

            String targetPortal = studentAttempt ? "student" : "staff";
            response.sendRedirect(request.getContextPath() + "/login?error=true&portal=" + targetPortal);
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationSuccessHandler roleBasedSuccessHandler,
            AuthenticationFailureHandler portalAwareFailureHandler) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/about", "/academics", "/admissions", "/admissions/apply", "/admissions/track",
                    "/notices", "/gallery", "/calendar", "/events",
                    "/contact", "/contact/submit", "/contact/send",
                    "/login", "/error", "/css/**", "/js/**", "/images/**", "/uploads/**"
                ).permitAll()
                .requestMatchers("/portal/student/**", "/student/**").hasAuthority("ROLE_STUDENT")
                .requestMatchers("/admin/**", "/principal/**", "/office/**").hasAuthority("ROLE_ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(roleBasedSuccessHandler)
                .failureHandler(portalAwareFailureHandler)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }

    private boolean hasAuthority(Authentication auth, String expected) {
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (expected.equalsIgnoreCase(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}