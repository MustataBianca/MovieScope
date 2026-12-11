package ro.upb.moviescope.configurare;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class ConfigurareSecuritate {

    @Bean
    public PasswordEncoder codificatorParola() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain lantFiltreSecuritate(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Permite testarea cererilor POST/PUT/DELETE in Postman
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/inregistrare", "/api/autentificare/inregistrare", "/css/**").permitAll()
                        .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMINISTRATOR")
                        .requestMatchers("/moderator/**", "/api/moderator/**").hasRole("MODERATOR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .httpBasic(Customizer.withDefaults())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                );


        return http.build();
    }
}