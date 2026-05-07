package com.cl.config;

import com.alibaba.fastjson.JSONObject;
import com.cl.security.JwtAuthenticationFilter;
import com.cl.utils.R;
import java.util.Arrays;
import javax.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Override
    public void configure(WebSecurity web) {
        web.ignoring().antMatchers(
            "/manage/**",
            "/client/**",
            "/h5/**",
            "/static/**",
            "/file/**",
            "/upload/**",
            "/favicon.ico",
            "/**/*.css",
            "/**/*.js",
            "/**/*.map",
            "/**/*.png",
            "/**/*.jpg",
            "/**/*.jpeg",
            "/**/*.gif",
            "/**/*.svg",
            "/**/*.ico",
            "/**/*.woff",
            "/**/*.woff2",
            "/**/*.ttf",
            "/**/*.html"
        );
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors()
            .and()
            .csrf().disable()
            .httpBasic().disable()
            .formLogin().disable()
            .logout().disable()
            .exceptionHandling()
            .authenticationEntryPoint(restAuthenticationEntryPoint())
            .and()
            .sessionManagement()
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
            .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .antMatchers("/auth/refresh").permitAll()
            .antMatchers("/users/login", "/users/register", "/users/resetPass").permitAll()
            .antMatchers("/yonghu/login", "/yonghu/register", "/yonghu/resetPass", "/yonghu/sendemail").permitAll()
            .antMatchers("/shangjia/login", "/shangjia/resetPass").permitAll()
            .antMatchers("/menu/list").permitAll()
            .antMatchers(HttpMethod.GET,
                "/config/list",
                "/shangpinleixing/list",
                "/shangpinleixing/detail/*",
                "/shangpinxinxi/list",
                "/shangpinxinxi/detail/*",
                "/discussshangpinxinxi/list",
                "/discussshangpinxinxi/detail/*"
            ).permitAll()
            .anyRequest().authenticated();

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowCredentials(false);
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList(
            "Origin",
            "Content-Type",
            "Accept",
            "Token",
            "Refresh-Token",
            "Authorization",
            "x-requested-with",
            "request-source",
            "imgType",
            "cache-control",
            "postman-token",
            "Cookie"
        ));
        configuration.setExposedHeaders(Arrays.asList("Token", "Refresh-Token", "Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationEntryPoint restAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json; charset=utf-8");
            response.getWriter().print(JSONObject.toJSONString(R.error(401, "????")));
        };
    }
}

