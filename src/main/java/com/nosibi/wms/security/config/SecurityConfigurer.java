package com.nosibi.wms.security.config;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@EnableWebSecurity
@EnableMethodSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityConfigurer {

    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(
                        auth -> auth
                                .requestMatchers(HttpMethod.GET, "/signin").permitAll()
                                .requestMatchers(HttpMethod.POST, "/login").permitAll()
                                .requestMatchers("/api/v1/members/enroll").permitAll()
                                .requestMatchers("/api/v1/members/**").hasAnyRole("ADMIN","WAREHOUSE_MANAGER","USER")
                                .requestMatchers("/api/v1/admin/members/**").hasRole("ADMIN")
                                .requestMatchers("/api/v1/admin/inventory/**").hasRole("ADMIN")
                                .requestMatchers("/api/v1/admin/products/**").hasRole("ADMIN")
                                .requestMatchers("/api/v1/inventory/**").hasRole("WAREHOUSE_MANAGER")
                                .requestMatchers("/api/v1/products/**").hasRole("WAREHOUSE_MANAGER")
                                .requestMatchers(HttpMethod.GET,"/api/v1/stock-movement/**").hasAnyRole("ADMIN","WAREHOUSE_MANAGER")
                                .requestMatchers(HttpMethod.POST,"/api/v1/stock-movement").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.PUT,"/api/v1/stock-movement/process").hasRole("WAREHOUSE_MANAGER")
                                .requestMatchers(HttpMethod.PUT,"/api/v1/stock-movement/cancel").hasRole("ADMIN")
                                .requestMatchers("/api/v1/admin/warehouse/**").hasRole("ADMIN")
                                .requestMatchers("/api/v1/warehouse/**").hasRole("WAREHOUSE_MANAGER")
                                .anyRequest().authenticated())

                /* 로그인 설정 */
                .formLogin(login -> { login
                        //사용자가 로그인 화면을 요청하는 경로
                        .loginPage("/signin")
                        //프론트엔드가 아이디와 비밀번호를 제출하면 인증 필터가 처리하는 경로
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {
                            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                        })
                        .failureHandler((request, response, exception) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        });
                })

                /* 로그아웃 설정 */
                .logout(logout -> {
                    logout.deleteCookies("JSESSIONID","rememberCookie")
                            .invalidateHttpSession(true)
                            .clearAuthentication(true)
                            .logoutSuccessHandler((request, response, authentication) -> {
                                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                            });
                })

                /* 익명 사용자 설정*/
                .anonymous(anonymous
                        -> anonymous.principal("guest")
                        .authorities("ANONYMOUS_USER"))

                /* rememberMe 설정 */
                .rememberMe(rememberMe -> {
                    rememberMe
                            .alwaysRemember(false) //사용자가 기억하기 체크를 해야 활성화
                            .tokenValiditySeconds(3600) //토큰 유효시간 3600초
                            .userDetailsService(userDetailsService) //UserDetails를 조회하기 위한 UserDetailsService 지정
                            .rememberMeParameter("remember")
                            .rememberMeCookieName("rememberCookie")
                            .key("security");
                })

                /* csrf 설정 */
                .csrf(CsrfConfigurer::spa);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}