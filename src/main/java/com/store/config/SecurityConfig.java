package com.store.config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.store.services.UserService;

import java.util.List;

//This class tells Spring Security HOW to protect your application.,It creates the hierarchy of filterchain
@Configuration				//“This class contains Spring beans and security rules.”
public class SecurityConfig {

	
	 @Autowired
	private BCryptPasswordEncoder passwordEncoder;
    private final UserService userService;					//load users from DB
    private final JwtAuthenticationFilter jwtFilter;		//check JWT
    //private final BCryptPasswordEncoder passwordEncoder; // add this


    public SecurityConfig(				//constructor for loading all these elements
    		UserService userService,
    		JwtAuthenticationFilter jwtFilter
    		//BCryptPasswordEncoder passwordEncoder
            ) {
        this.userService = userService;
        this.jwtFilter = jwtFilter;
        //this.passwordEncoder = passwordEncoder;
    }
    
//    @Bean
//    public BCryptPasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173")); // frontend URL
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*")); // headers allow
        configuration.setAllowCredentials(true); // cookies/auth headers ke liye

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // sab endpoints ke liye
        return source;
    }

    
    //This method defines ALL security rules for HTTP requests.
    //This method creates the security filter chain
    // Spring uses this to decide how every request is handled
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource())) // Enable CORS
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/api/auth/signup", "/api/auth/login", "/css/**", "/js/**").permitAll()
            	    .requestMatchers("/images/**").permitAll()

            	    .anyRequest().authenticated()
            	)
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }



    
    //	User submits username & password
    //			↓
    //	AuthenticationManager
    //			↓
    //	DaoAuthenticationProvider
    //			↓
    //	UserDetailsService (DB)
    //			↓
    //	BCryptPasswordEncoder
    //			↓
    //	SUCCESS / FAILURE

   

    //DaoAuthenticationProvider :- “I know how to verify username & password using DB and BCrypt.”
    //“This method will give Spring an object (DaoAuthenticationProvider) that knows how to verify username & password.”
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
    	
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        //“Create a blank username–password checker.” , “Store this login checker in a variable.”
        
        provider.setUserDetailsService(userService);	//Load user from database
        provider.setPasswordEncoder(passwordEncoder); // ✅ call the method, not variable

        return provider;
    }

    //AuthenticationManager :- “I manage the login process and choose the right verifier.here we have daoAuthentication”
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();			
        //“Spring, give me the AuthenticationManager that YOU have already prepared.”
    }
}
