package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.config;

import jakarta.servlet.DispatcherType;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.handlers.CustomOAuth2FailureHandler;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services.GitHubOAuth2UserService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, DaoAuthenticationProvider provider,
                                                   ObjectProvider<ClientRegistrationRepository> registrations,
                                                   GitHubOAuth2UserService githubUsers,
                                                   CustomOAuth2FailureHandler oauth2FailureHandler,
                                                   @Value("${app.password-reset.path}") String resetPath) throws Exception {
        http
                .authenticationProvider(provider)
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/", "/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/forgot-password", resetPath).permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/forgot", resetPath).permitAll()
                        .requestMatchers("/users/**", "/roles/**").hasRole("ADMIN")
                        .requestMatchers("/regions/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers("/provinces/**").hasRole("MANAGER")
                        .requestMatchers("/profile/**").hasRole("USER")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));

        ClientRegistrationRepository clients = registrations.getIfAvailable();
        if (clients != null && clients.findByRegistrationId("github") != null) {
            http.oauth2Login(oauth2 -> oauth2
                    .loginPage("/login")
                    .userInfoEndpoint(userInfo -> userInfo.userService(githubUsers))
                    .defaultSuccessUrl("/", true)
                    .failureHandler(oauth2FailureHandler));
        }

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
                                                            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    @Profile("memory")
    public InMemoryUserDetailsManager inMemoryUserDetailsService(PasswordEncoder passwordEncoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("user").password(passwordEncoder.encode("password")).roles("USER").build(),
                User.withUsername("admin").password(passwordEncoder.encode("password")).roles("ADMIN").build(),
                User.withUsername("manager").password(passwordEncoder.encode("password")).roles("MANAGER").build());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
