package felixDEV.fasoSang.config;

import felixDEV.fasoSang.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

//Configuration de la securité
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

//Methode de filtrage pour la connexion au système
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/verify-email").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // CORRECTION des incohérences de l'ancienne config :
                        // - "/donneurs/recherche" ne correspondait à aucun endpoint réel
                        //   (les vrais chemins sont /donneurs/recherche/groupe et /recherche/localite)
                        // - "/campagnes/**" et "/besoins-urgents/**" étaient réservés au rôle CENTRE,
                        //   ce qui empêchait les DONNEURS de consulter les campagnes et alertes
                        //   (fonctionnalités exigées par le sujet : Module Donneur / Module Alertes)
                        // - "/centres/**" bloquait la consultation de la liste des centres

                        // Recherche de donneurs : réservée aux centres et à l'admin
                        .requestMatchers(HttpMethod.GET, "/donneurs/recherche/**").hasAnyRole("ADMIN", "CENTRE")
                        .requestMatchers(HttpMethod.GET, "/donneurs/repartition/**").hasAnyRole("ADMIN", "CENTRE")

                        // Écritures réservées aux centres/admin ; lecture ouverte aux connectés
                        .requestMatchers(HttpMethod.POST, "/campagnes/**").hasAnyRole("CENTRE", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/campagnes/**").hasAnyRole("CENTRE", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/campagnes/**").hasAnyRole("CENTRE", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/campagnes/**").hasAnyRole("CENTRE", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/besoins-urgents/**").hasAnyRole("CENTRE", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/besoins-urgents/**").hasAnyRole("CENTRE", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/besoins-urgents/**").hasAnyRole("CENTRE", "ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/centres/**").hasAnyRole("CENTRE", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/centres/**").hasAnyRole("CENTRE", "ADMIN")

                        // Statistiques et administration
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/statistiques/**").hasAnyRole("ADMIN", "CENTRE")

                        // All other requests need authentication
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider(userDetailsService))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    // CORRECTION: les origines étaient codées en dur et ignoraient la propriété
    // cors.allowed.origins du fichier application.properties.
    @org.springframework.beans.factory.annotation.Value("${cors.allowed.origins:http://localhost:4200}")
    private String allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }


    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService) {
        // Pass the service directly into the constructor
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);

        // Continue setting other configurations like the password encoder
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
